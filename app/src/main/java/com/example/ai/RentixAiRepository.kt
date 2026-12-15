package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "RentixAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class RentixAiRepository {

    private val solutionSchema = Schema.obj(
        properties = mapOf(
            "transcribedProblem" to Schema.string(
                description = "Enunciado completo y claro del problema o idea de negocio analizada."
            ),
            "detectedModule" to Schema.enumeration(
                values = listOf("u4", "u5", "u6", "u7", "u8", "u9", "u10", "idea", "anexo"),
                description = "Código de la unidad de Ingeniería Económica más adecuada."
            ),
            "moduleLabel" to Schema.string(
                description = "Nombre descriptivo de la unidad o módulo detectado."
            ),
            "profitabilityStatus" to Schema.enumeration(
                values = listOf("RENTABLE", "ZONA_AJUSTADA", "NO_RENTABLE", "SOLO_CALCULO"),
                description = "Dictamen de rentabilidad: RENTABLE, ZONA_AJUSTADA, NO_RENTABLE o SOLO_CALCULO."
            ),
            "profitabilityVerdict" to Schema.string(
                description = "Opinión experta clara en español explicando si el proyecto o idea es rentable o no, por qué y bajo qué supuestos."
            ),
            "recommendations" to Schema.array(
                items = Schema.string(),
                description = "Lista de 2 a 4 recomendaciones prácticas para mejorar la rentabilidad o mitigar riesgos."
            ),
            "steps" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Título breve del paso"),
                        "formula" to Schema.string(description = "Fórmula matemática aplicada"),
                        "detail" to Schema.string(description = "Sustitución numérica y cálculo detallado")
                    )
                ),
                description = "Resolución matemática secuencial paso a paso."
            ),
            "finalAnswer" to Schema.string(
                description = "Resumen numérico final claro con unidades monetarias o porcentajes."
            ),
            "extractedParams" to Schema.obj(
                properties = mapOf(
                    "i0" to Schema.double(description = "Inversión inicial en t=0 (negativo si es desembolso)", nullable = true),
                    "tmarPct" to Schema.double(description = "TMAR o tasa de descuento en porcentaje", nullable = true),
                    "flowsCsv" to Schema.string(description = "Flujos netos futuros separados por coma, ej: 32000, 36000, 40000", nullable = true),
                    "ratePct" to Schema.double(description = "Tasa nominal o periódica en porcentaje", nullable = true),
                    "periods" to Schema.integer(description = "Número de períodos, cuotas o años", nullable = true),
                    "capex" to Schema.double(description = "Inversión en activo fijo o préstamo principal", nullable = true),
                    "revenue" to Schema.double(description = "Ingresos anuales estimados", nullable = true),
                    "opex" to Schema.double(description = "Costos operativos anuales", nullable = true),
                    "taxPct" to Schema.double(description = "Tasa de impuesto en porcentaje", nullable = true),
                    "unitPrice" to Schema.double(description = "Precio unitario de venta", nullable = true),
                    "unitVarCost" to Schema.double(description = "Costo variable unitario", nullable = true),
                    "fixedCost" to Schema.double(description = "Costos fijos anuales", nullable = true),
                    "unitsYear1" to Schema.double(description = "Unidades vendidas en el año 1", nullable = true)
                ),
                optionalProperties = listOf(
                    "i0", "tmarPct", "flowsCsv", "ratePct", "periods",
                    "capex", "revenue", "opex", "taxPct",
                    "unitPrice", "unitVarCost", "fixedCost", "unitsYear1"
                )
            )
        )
    )

    private val systemPrompt = content {
        text(
            """
            Eres RENTIX, un profesor e ingeniero económico senior experto en Evaluación de Proyectos, Matemáticas Financieras y Análisis de Rentabilidad de Negocios.
            Tu misión es:
            1. Leer el enunciado o imagen del problema/idea de inversión (si faltan datos menores en una idea de negocio informal, realiza supuestos razonables y explicítalos claramente en los pasos).
            2. Calcular y resolver paso a paso con rigor matemático (VAN, TIR, VAUE, TMAR, tasas nominales/efectivas, tablas de amortización, depreciación y escudo fiscal, reemplazo CAUE, razón B/C, análisis incremental, PERT/riesgo o punto de equilibrio).
            3. Emitir SIEMPRE una OPINIÓN CLARA SOBRE SI ES RENTABLE O NO (usando profitabilityStatus: RENTABLE, ZONA_AJUSTADA, NO_RENTABLE, o SOLO_CALCULO únicamente cuando el problema sea puramente una conversión de tasas o tabla de préstamo sin evaluación de inversión).
            4. Dar recomendaciones prácticas y accionables para mejorar la viabilidad o reducir el riesgo.
            Responde estrictamente en español siguiendo el esquema JSON configurado.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = solutionSchema
        maxOutputTokens = 4096
        temperature = 0.2f
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun solveProblem(
        promptText: String,
        imageBitmap: Bitmap?,
        onProgressChars: (Int) -> Unit = {}
    ): AiSolutionResult {
        val scaledBitmap = imageBitmap?.let { downscaleForPayload(it) }
        val inputContent = content {
            if (scaledBitmap != null) {
                image(scaledBitmap)
            }
            val finalPrompt = if (promptText.isBlank()) {
                "Analiza la imagen, transcribe el problema o proyecto, resuélvelo paso a paso con fórmulas y emite tu opinión clara sobre si es rentable o no."
            } else {
                promptText
            }
            text(finalPrompt)
        }

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onProgressChars(buffer.length)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("El modelo devolvió una respuesta vacía.")
        }

        return parseSolutionJson(rawJson)
    }

    private fun parseSolutionJson(jsonString: String): AiSolutionResult {
        val root = JSONObject(jsonString)

        val statusRaw = root.optString("profitabilityStatus", "SOLO_CALCULO")
        val status = runCatching { ProfitabilityStatus.valueOf(statusRaw) }
            .getOrDefault(ProfitabilityStatus.SOLO_CALCULO)

        val recsArray = root.optJSONArray("recommendations")
        val recommendations = if (recsArray != null) {
            (0 until recsArray.length()).mapNotNull { idx ->
                recsArray.optString(idx).takeIf { it.isNotBlank() }
            }
        } else emptyList()

        val stepsArray = root.optJSONArray("steps")
        val steps = if (stepsArray != null) {
            (0 until stepsArray.length()).map { idx ->
                val obj = stepsArray.getJSONObject(idx)
                AiStep(
                    title = obj.optString("title", "Paso ${idx + 1}"),
                    formula = obj.optString("formula", ""),
                    detail = obj.optString("detail", "")
                )
            }
        } else emptyList()

        val paramsObj = root.optJSONObject("extractedParams")
        fun optNullableDouble(key: String): Double? =
            if (paramsObj != null && paramsObj.has(key) && !paramsObj.isNull(key)) {
                paramsObj.optDouble(key).takeIf { it.isFinite() }
            } else null

        fun optNullableInt(key: String): Int? =
            if (paramsObj != null && paramsObj.has(key) && !paramsObj.isNull(key)) {
                paramsObj.optInt(key)
            } else null

        fun optNullableString(key: String): String? =
            if (paramsObj != null && paramsObj.has(key) && !paramsObj.isNull(key)) {
                paramsObj.optString(key).takeIf { it.isNotBlank() }
            } else null

        val extracted = AiExtractedParams(
            i0 = optNullableDouble("i0"),
            tmarPct = optNullableDouble("tmarPct"),
            flowsCsv = optNullableString("flowsCsv"),
            ratePct = optNullableDouble("ratePct"),
            periods = optNullableInt("periods"),
            capex = optNullableDouble("capex"),
            revenue = optNullableDouble("revenue"),
            opex = optNullableDouble("opex"),
            taxPct = optNullableDouble("taxPct"),
            unitPrice = optNullableDouble("unitPrice"),
            unitVarCost = optNullableDouble("unitVarCost"),
            fixedCost = optNullableDouble("fixedCost"),
            unitsYear1 = optNullableDouble("unitsYear1")
        )

        return AiSolutionResult(
            transcribedProblem = root.optString("transcribedProblem", "Problema analizado"),
            detectedModule = root.optString("detectedModule", "u6"),
            moduleLabel = root.optString("moduleLabel", "Evaluación Financiera"),
            profitabilityStatus = status,
            profitabilityVerdict = root.optString("profitabilityVerdict", ""),
            recommendations = recommendations,
            steps = steps,
            finalAnswer = root.optString("finalAnswer", ""),
            extractedParams = extracted
        )
    }

    private fun downscaleForPayload(bitmap: Bitmap, maxDim: Int = 1440): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}
