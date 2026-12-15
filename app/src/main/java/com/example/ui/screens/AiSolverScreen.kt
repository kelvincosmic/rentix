package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.R
import com.example.ai.AiSolutionResult
import com.example.ai.AiUiState
import com.example.ai.ProfitabilityStatus
import com.example.finance.RentixDestination
import com.example.finance.RentixMainState
import com.example.ui.components.RentixTextField
import com.example.ui.components.SectionCard
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Indigo700
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Navy850
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose700
import java.io.File

@Composable
fun AiSolverScreen(
    state: RentixMainState,
    onPromptChange: (String) -> Unit,
    onBitmapSelected: (Bitmap?) -> Unit,
    onFillSample: (String) -> Unit,
    onSolve: () -> Unit,
    onApplyParams: (AiSolutionResult) -> Unit,
    onOpenHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var permissionError by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            permissionError = null
            decodeBitmapFromUri(context, uri)?.let { onBitmapSelected(it) }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            permissionError = null
            decodeBitmapFromUri(context, uri)?.let { onBitmapSelected(it) }
        }
    }

    val launchCameraCapture = {
        val uri = createTempCameraUri(context)
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionError = null
            launchCameraCapture()
        } else {
            permissionError = "Permiso de cámara denegado. Puedes usar \"Subir Foto\" desde tu galería."
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Navy950, Navy900, Navy850)
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Amber500,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "ASISTENTE FINANCIERO IA · GEMINI",
                        style = MaterialTheme.typography.labelSmall,
                        color = Amber500
                    )
                }
                Text(
                    text = "Calcula, resuelve y recibe un dictamen de rentabilidad",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = "Toma una foto de un ejercicio, sube una imagen o describe tu idea de inversión. Rentix calcula paso a paso y te dice si es rentable o no.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )
            }
        }

        // Input Card
        SectionCard(
            title = "1. Captura o Describe tu Proyecto / Problema",
            onHelpClick = onOpenHelp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            launchCameraCapture()
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("camera_capture_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = stringResource(R.string.cd_camera_capture),
                        tint = Amber500,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Cámara", maxLines = 1)
                }

                FilledTonalButton(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("gallery_pick_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = stringResource(R.string.cd_gallery_pick),
                        tint = Emerald700,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Subir Foto", maxLines = 1)
                }
            }

            if (permissionError != null) {
                Text(
                    text = permissionError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Rose700
                )
            }

            AnimatedVisibility(visible = state.selectedBitmap != null) {
                state.selectedBitmap?.let { bmp ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(8.dp)
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Imagen del problema financiero",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        IconButton(
                            onClick = { onBitmapSelected(null) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(48.dp)
                                .testTag("clear_image_button")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Navy900.copy(alpha = 0.85f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cd_clear_image),
                                    tint = Color.White,
                                    modifier = Modifier.padding(6.dp).size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            RentixTextField(
                label = "Enunciado, flujos o idea de negocio",
                value = state.aiPromptText,
                onValueChange = onPromptChange,
                singleLine = false,
                minLines = 3,
                placeholder = "Ej: Invierto $30,000 en un negocio que genera $12,000 al año por 4 años con TMAR 15%. ¿Es rentable?",
                modifier = Modifier.testTag("ai_prompt_input")
            )

            Text(
                text = "Ejemplos rápidos:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val samples = listOf(
                    "idea" to "Idea Cafetería",
                    "u6" to "U6: VAN y TIR",
                    "u4" to "U4: Tasas",
                    "u5" to "U5: Préstamo",
                    "u7" to "U7: Industrial"
                )
                samples.forEach { (key, label) ->
                    AssistChip(
                        onClick = { onFillSample(key) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    )
                }
            }

            Button(
                onClick = onSolve,
                enabled = state.aiUiState !is AiUiState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("solve_with_ai_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Calcular, Resolver y Opinar con IA",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Result Section
        when (val ui = state.aiUiState) {
            is AiUiState.Idle -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Listo para analizar",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Toca un ejemplo rápido arriba, escribe los datos de tu proyecto o toma una foto de un ejercicio para ver el cálculo completo y la opinión de rentabilidad.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is AiUiState.Loading -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = Emerald600)
                        Text(
                            text = ui.partialPreview.ifBlank { "Calculando indicadores y evaluando rentabilidad con Gemini..." },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            is AiUiState.Error -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Rose50),
                    border = BorderStroke(1.dp, Rose100)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No se pudo completar el análisis IA",
                            style = MaterialTheme.typography.titleSmall,
                            color = Rose700
                        )
                        Text(
                            text = ui.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4C0519)
                        )
                        OutlinedButton(
                            onClick = onSolve,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is AiUiState.Success -> {
                AiResultContent(
                    result = ui.result,
                    onApplyParams = { onApplyParams(ui.result) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun AiResultContent(
    result: AiSolutionResult,
    onApplyParams: () -> Unit
) {
    // 1. Dictamen de Rentabilidad (Opinión IA)
    val (bg, border, fg, badgeLabel, icon) = when (result.profitabilityStatus) {
        ProfitabilityStatus.RENTABLE -> VerdictStyle(
            Emerald50, Emerald100, Emerald700, "RENTABLE · RECOMENDADO", Icons.Default.TrendingUp
        )
        ProfitabilityStatus.ZONA_AJUSTADA -> VerdictStyle(
            Amber50, Amber100, Color(0xFF92400E), "ZONA AJUSTADA · PRECAUCIÓN", Icons.Default.Warning
        )
        ProfitabilityStatus.NO_RENTABLE -> VerdictStyle(
            Rose50, Rose100, Rose700, "NO RENTABLE · NO RECOMENDADO", Icons.Default.TrendingDown
        )
        ProfitabilityStatus.SOLO_CALCULO -> VerdictStyle(
            Indigo50, Indigo100, Indigo700, "CÁLCULO FINANCIERO", Icons.Default.CheckCircle
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(bg)
                .border(1.5.dp, border, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = fg
                )
            }
            Text(
                text = "Opinión sobre Rentabilidad:",
                style = MaterialTheme.typography.labelSmall,
                color = fg
            )
            Text(
                text = result.profitabilityVerdict,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0F172A)
            )

            if (result.recommendations.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Recomendaciones Clave:",
                    style = MaterialTheme.typography.labelSmall,
                    color = fg
                )
                result.recommendations.forEach { rec ->
                    Text(
                        text = "• $rec",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1E293B)
                    )
                }
            }
        }

        // 2. Enunciado y Módulo Detectado
        SectionCard(title = "2. Enunciado Interpretado (${result.moduleLabel})") {
            Text(
                text = result.transcribedProblem,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // 3. Paso a Paso Matemático
        SectionCard(title = "3. Procedimiento Paso a Paso") {
            result.steps.forEachIndexed { idx, step ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = step.title.ifBlank { "Paso ${idx + 1}" },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (step.formula.isNotBlank()) {
                        Text(
                            text = step.formula,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Indigo700,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Indigo50)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = step.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Respuesta Final
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Navy900)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "RESPUESTA NUMÉRICA FINAL",
                style = MaterialTheme.typography.labelSmall,
                color = Emerald500
            )
            Text(
                text = result.finalAnswer,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White
            )
        }

        // 5. Transferir a calculadora interactiva
        val targetName = when (result.detectedModule) {
            "u4" -> RentixDestination.U4_RATES.title
            "u5" -> RentixDestination.U5_AMORTIZATION.title
            "u6" -> RentixDestination.U6_DETERMINISTIC.title
            "u7" -> RentixDestination.U7_INDUSTRIAL.title
            "idea" -> RentixDestination.IDEA_ANALYZER.title
            else -> "Calculadora"
        }
        Button(
            onClick = onApplyParams,
            colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("apply_ai_params_button")
        ) {
            Text("Simular en $targetName")
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

private data class VerdictStyle(
    val bg: Color,
    val border: Color,
    val fg: Color,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private fun createTempCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera").apply { mkdirs() }
    val file = File(dir, "rentix_capture_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

private fun decodeBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    }.getOrNull()
}
