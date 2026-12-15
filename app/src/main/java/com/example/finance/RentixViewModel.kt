package com.example.finance

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiExtractedParams
import com.example.ai.AiSolutionResult
import com.example.ai.AiUiState
import com.example.ai.RentixAiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class U4Input(
    val mode: U4Mode = U4Mode.NOMINAL_EFECTIVA,
    val rate1: String = "24",
    val m: String = "12",
    val p: String = "10000",
    val t: String = "3",
    val extra1: String = "6",
    val extra2: String = "6.96"
)

data class U5Input(
    val system: U5System = U5System.FRANCES,
    val p: String = "40000",
    val iPct: String = "1.5",
    val n: String = "12",
    val grace: String = "2",
    val g: String = "150"
)

data class U6Input(
    val wd: String = "40",
    val kd: String = "12",
    val ke: String = "18",
    val tmar: String = "15",
    val i0: String = "-100000",
    val flows: String = "32000, 36000, 40000, 44000",
    val lifeA: String = "4",
    val vaueB: String = "11500",
    val lifeB: String = "6"
)

data class U7Input(
    val capex: String = "120000",
    val wc: String = "20000",
    val salvage: String = "15000",
    val years: String = "5",
    val rev: String = "95000",
    val opex: String = "48000",
    val taxPct: String = "25",
    val debtPct: String = "50",
    val kdPct: String = "10",
    val tmarPct: String = "14",
    val deprMethod: DeprMethod = DeprMethod.LINEAL
)

data class U8Input(
    val tmar: String = "12",
    val defMv: String = "18000",
    val defCao: String = "14500",
    val defLife: String = "3",
    val retP: String = "55000",
    val retCao: String = "8200",
    val retS: String = "10000",
    val retN: String = "5",
    val bcInv: String = "200000",
    val bcBen: String = "68000",
    val bcOm: String = "16000",
    val bcI: String = "10",
    val bcN: String = "10"
)

data class U9Input(
    val tmar: String = "12",
    val n: String = "5",
    val budget: String = "150000",
    val alts: List<AlternativeItem> = listOf(
        AlternativeItem(1, "Alt A (Básica)", 40000.0, 14500.0),
        AlternativeItem(2, "Alt B (Intermedia)", 75000.0, 25500.0),
        AlternativeItem(3, "Alt C (Automatizada)", 115000.0, 36800.0)
    ),
    val nextId: Int = 4
)

data class U10Input(
    val inv: String = "80000",
    val tmar: String = "14",
    val n: String = "5",
    val pess: String = "18000",
    val most: String = "28000",
    val opt: String = "36000",
    val sensPct: String = "20",
    val iters: Int = 3000,
    val seed: Int = 42
)

data class IdeaInput(
    val name: String = "Cafetería de Especialidad Local",
    val desc: String = "Venta de café de origen, bebidas frías y repostería artesanal con retiro y delivery.",
    val inv: String = "25000",
    val tmar: String = "16",
    val price: String = "18",
    val varCost: String = "6.5",
    val fixedCost: String = "14000",
    val units1: String = "2400",
    val growth: String = "12",
    val years: String = "5",
    val taxPct: String = "25",
    val volPct: String = "25",
    val seed: Int = 77
)

data class AnexoInput(
    val iPct: String = "8",
    val nMax: String = "15",
    val factorType: FactorType = FactorType.FP,
    val nPoint: String = "10",
    val amount: String = "1000"
)

data class RentixMainState(
    val currentDestination: RentixDestination = RentixDestination.AI_SOLVER,
    val aiPromptText: String = "",
    val selectedBitmap: Bitmap? = null,
    val aiUiState: AiUiState = AiUiState.Idle,
    val helpModalDestination: RentixDestination? = null,
    val u4Input: U4Input = U4Input(),
    val u4Result: U4Result = FinancialEngine.calcUnit4(U4Mode.NOMINAL_EFECTIVA, 24.0, 12.0, 10000.0, 3.0, 6.0, 6.96),
    val u5Input: U5Input = U5Input(),
    val u5Result: U5Result = FinancialEngine.calcUnit5(U5System.FRANCES, 40000.0, 1.5, 12, 2, 150.0),
    val u6Input: U6Input = U6Input(),
    val u6Result: U6Result = FinancialEngine.calcUnit6(15.0, -100000.0, listOf(32000.0, 36000.0, 40000.0, 44000.0), 4, 11500.0, 6),
    val u7Input: U7Input = U7Input(),
    val u7Result: U7Result = FinancialEngine.calcUnit7(120000.0, 20000.0, 15000.0, 5, 95000.0, 48000.0, 25.0, 50.0, 10.0, 14.0, DeprMethod.LINEAL),
    val u8Input: U8Input = U8Input(),
    val u8Result: U8Result = FinancialEngine.calcUnit8(12.0, 18000.0, 14500.0, 3, 55000.0, 8200.0, 10000.0, 5, 200000.0, 68000.0, 16000.0, 10.0, 10),
    val u9Input: U9Input = U9Input(),
    val u9Result: U9Result = FinancialEngine.calcUnit9(12.0, 5, 150000.0, U9Input().alts),
    val u10Input: U10Input = U10Input(),
    val u10Result: U10Result = FinancialEngine.calcUnit10(80000.0, 14.0, 5, 18000.0, 28000.0, 36000.0, 20.0, 3000),
    val ideaInput: IdeaInput = IdeaInput(),
    val ideaResult: IdeaResult = FinancialEngine.calcIdeaAnalyzer(25000.0, 16.0, 18.0, 6.5, 14000.0, 2400.0, 12.0, 5, 25.0, 25.0),
    val anexoInput: AnexoInput = AnexoInput(),
    val anexoResult: AnexoResult = FinancialEngine.calcAnexoFactors(8.0, 15, FactorType.FP, 10, 1000.0)
)

class RentixViewModel(
    private val aiRepository: RentixAiRepository = RentixAiRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(RentixMainState())
    val state: StateFlow<RentixMainState> = _state.asStateFlow()

    fun navigateTo(destination: RentixDestination) {
        _state.update { it.copy(currentDestination = destination) }
    }

    fun openHelpModal(destination: RentixDestination = _state.value.currentDestination) {
        _state.update { it.copy(helpModalDestination = destination) }
    }

    fun closeHelpModal() {
        _state.update { it.copy(helpModalDestination = null) }
    }

    fun updateAiPrompt(text: String) {
        _state.update { it.copy(aiPromptText = text) }
    }

    fun setSelectedBitmap(bitmap: Bitmap?) {
        _state.update { it.copy(selectedBitmap = bitmap) }
    }

    fun fillAiSample(sampleKey: String) {
        val sampleText = when (sampleKey) {
            "idea" -> "Quiero abrir una cafetería de especialidad con inversión de $25,000, precio promedio $18, costo variable $6.50, costos fijos de $14,000 al año y venta estimada de 2,400 unidades el año 1 creciendo 12% anual por 5 años. TMAR 16%, impuesto 25%. ¿Es rentable o no?"
            "u4" -> "Un banco ofrece una tasa nominal anual del 24% capitalizable mensualmente. Calcula la tasa efectiva mensual, la TEA y el monto futuro de $10,000 en 3 años."
            "u5" -> "Se obtiene un préstamo de $40,000 al 1.5% efectivo mensual en 12 cuotas con 2 meses de gracia total. Calcula las cuotas y el interés total."
            "u6" -> "Un proyecto requiere $100,000 de inversión inicial y genera flujos netos de $32,000, $36,000, $40,000 y $44,000 en 4 años. Con TMAR de 15%, calcula VAN, TIR, VAUE y opina si es rentable."
            else -> "Proyecto industrial con activo fijo de $120,000, capital de trabajo de $20,000, salvamento de $15,000 a 5 años, ingresos $95,000/año, costos $48,000/año, impuesto 25%, TMAR 14% y 50% deuda al 10%. Evalúa si conviene."
        }
        _state.update { it.copy(aiPromptText = sampleText) }
    }

    fun solveWithAi() {
        val current = _state.value
        if (current.aiPromptText.isBlank() && current.selectedBitmap == null) {
            _state.update {
                it.copy(
                    aiUiState = AiUiState.Error("Escribe un enunciado o adjunta una foto del problema o proyecto para analizarlo.")
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(aiUiState = AiUiState.Loading()) }
            try {
                val result = aiRepository.solveProblem(
                    promptText = current.aiPromptText,
                    imageBitmap = current.selectedBitmap,
                    onProgressChars = { count ->
                        _state.update {
                            if (it.aiUiState is AiUiState.Loading) {
                                it.copy(aiUiState = AiUiState.Loading("Analizando datos y calculando ($count caracteres)..."))
                            } else it
                        }
                    }
                )
                _state.update { it.copy(aiUiState = AiUiState.Success(result)) }
            } catch (e: TimeoutCancellationException) {
                _state.update {
                    it.copy(aiUiState = AiUiState.Error("La consulta superó el tiempo límite. Intenta con una imagen más nítida o un enunciado más breve."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(aiUiState = AiUiState.Error(e.localizedMessage ?: "No se pudo completar el análisis con Gemini AI."))
                }
            }
        }
    }

    fun askAiOpinionOnCurrentIdea() {
        val inp = _state.value.ideaInput
        val res = _state.value.ideaResult
        val prompt = """
            Evalúa esta idea de negocio y dime claramente si es rentable o no, sus puntos fuertes, riesgos principales y recomendaciones prácticas:
            - Idea: ${inp.name}
            - Descripción: ${inp.desc}
            - Inversión inicial: $${inp.inv}
            - TMAR exigida: ${inp.tmar}%
            - Precio unitario: $${inp.price}, Costo variable unitario: $${inp.varCost}, Costos fijos anuales: $${inp.fixedCost}
            - Volumen año 1: ${inp.units1} unidades con crecimiento ${inp.growth}% anual por ${inp.years} años (Impuesto ${inp.taxPct}%)
            - Resultados calculados: VAN = ${Formatters.money(res.van)}, TIR = ${Formatters.pct(res.tirPct)}, Equilibrio = ${Formatters.number(res.breakEvenUnits, 0)} unidades/año, Probabilidad de rentabilidad (volatilidad ±${inp.volPct}%) = ${Formatters.pct(res.probProfitPct, 1)}.
        """.trimIndent()
        _state.update {
            it.copy(
                currentDestination = RentixDestination.AI_SOLVER,
                aiPromptText = prompt,
                selectedBitmap = null
            )
        }
        solveWithAi()
    }

    fun askAiOpinionOnU6Project() {
        val inp = _state.value.u6Input
        val res = _state.value.u6Result
        val prompt = """
            Analiza este proyecto de inversión y dime si es rentable o no y qué decisiones recomiendas:
            - Inversión inicial (t=0): ${inp.i0}
            - Flujos netos futuros: ${inp.flows}
            - TMAR: ${inp.tmar}%
            - Indicadores obtenidos: VAN = ${Formatters.money(res.van)}, TIR = ${Formatters.pct(res.tirPct)}, VAUE = ${Formatters.money(res.vaue)}, Payback descontado = ${if (res.paybackYears.isFinite()) Formatters.number(res.paybackYears, 2) + " años" else "No recupera"}.
        """.trimIndent()
        _state.update {
            it.copy(
                currentDestination = RentixDestination.AI_SOLVER,
                aiPromptText = prompt,
                selectedBitmap = null
            )
        }
        solveWithAi()
    }

    fun applyAiExtractedParams(result: AiSolutionResult) {
        val p: AiExtractedParams = result.extractedParams
        val target = when (result.detectedModule) {
            "u4" -> RentixDestination.U4_RATES
            "u5" -> RentixDestination.U5_AMORTIZATION
            "u6" -> RentixDestination.U6_DETERMINISTIC
            "u7" -> RentixDestination.U7_INDUSTRIAL
            "u8" -> RentixDestination.U8_REPLACE_BC
            "u9" -> RentixDestination.U9_ALTERNATIVES
            "u10" -> RentixDestination.U10_RISK
            "idea" -> RentixDestination.IDEA_ANALYZER
            "anexo" -> RentixDestination.ANEXO_FACTORS
            else -> RentixDestination.U6_DETERMINISTIC
        }

        when (target) {
            RentixDestination.U4_RATES -> updateU4 {
                copy(
                    rate1 = p.ratePct?.toString() ?: rate1,
                    p = p.capex?.toString() ?: p.i0?.let { kotlin.math.abs(it).toString() } ?: this.p,
                    t = p.periods?.toString() ?: t
                )
            }
            RentixDestination.U5_AMORTIZATION -> updateU5 {
                copy(
                    p = p.capex?.toString() ?: p.i0?.let { kotlin.math.abs(it).toString() } ?: this.p,
                    iPct = p.ratePct?.toString() ?: iPct,
                    n = p.periods?.toString() ?: n
                )
            }
            RentixDestination.U6_DETERMINISTIC -> updateU6 {
                copy(
                    tmar = p.tmarPct?.toString() ?: p.ratePct?.toString() ?: tmar,
                    i0 = p.i0?.let { (-kotlin.math.abs(it)).toString() } ?: p.capex?.let { (-kotlin.math.abs(it)).toString() } ?: i0,
                    flows = p.flowsCsv ?: flows
                )
            }
            RentixDestination.U7_INDUSTRIAL -> updateU7 {
                copy(
                    capex = p.capex?.toString() ?: p.i0?.let { kotlin.math.abs(it).toString() } ?: capex,
                    years = p.periods?.toString() ?: years,
                    rev = p.revenue?.toString() ?: rev,
                    opex = p.opex?.toString() ?: opex,
                    taxPct = p.taxPct?.toString() ?: taxPct,
                    tmarPct = p.tmarPct?.toString() ?: tmarPct
                )
            }
            RentixDestination.IDEA_ANALYZER -> updateIdea {
                copy(
                    name = result.transcribedProblem.take(60),
                    inv = p.i0?.let { kotlin.math.abs(it).toString() } ?: p.capex?.toString() ?: inv,
                    tmar = p.tmarPct?.toString() ?: tmar,
                    price = p.unitPrice?.toString() ?: price,
                    varCost = p.unitVarCost?.toString() ?: varCost,
                    fixedCost = p.fixedCost?.toString() ?: fixedCost,
                    units1 = p.unitsYear1?.toString() ?: units1,
                    years = p.periods?.toString() ?: years
                )
            }
            else -> Unit
        }
        navigateTo(target)
    }

    fun updateU4(transform: U4Input.() -> U4Input) {
        _state.update { s ->
            val next = s.u4Input.transform()
            val res = FinancialEngine.calcUnit4(
                mode = next.mode,
                rate1 = next.rate1.toDoubleOrNull() ?: 0.0,
                mInput = next.m.toDoubleOrNull() ?: 1.0,
                p = next.p.toDoubleOrNull() ?: 0.0,
                tInput = next.t.toDoubleOrNull() ?: 1.0,
                extra1 = next.extra1.toDoubleOrNull() ?: 0.0,
                extra2 = next.extra2.toDoubleOrNull() ?: 0.0
            )
            s.copy(u4Input = next, u4Result = res)
        }
    }

    fun updateU5(transform: U5Input.() -> U5Input) {
        _state.update { s ->
            val next = s.u5Input.transform()
            val res = FinancialEngine.calcUnit5(
                system = next.system,
                p0Input = next.p.toDoubleOrNull() ?: 0.0,
                iPct = next.iPct.toDoubleOrNull() ?: 0.0,
                nInput = next.n.toIntOrNull() ?: 1,
                graceInput = next.grace.toIntOrNull() ?: 0,
                g = next.g.toDoubleOrNull() ?: 0.0
            )
            s.copy(u5Input = next, u5Result = res)
        }
    }

    fun updateU6(transform: U6Input.() -> U6Input) {
        _state.update { s ->
            val next = s.u6Input.transform()
            val flows = next.flows.split(",").mapNotNull { it.trim().toDoubleOrNull() }
            val res = FinancialEngine.calcUnit6(
                tmarPct = next.tmar.toDoubleOrNull() ?: 0.0,
                i0 = next.i0.toDoubleOrNull() ?: 0.0,
                flows = flows,
                lifeAInput = next.lifeA.toIntOrNull() ?: flows.size.coerceAtLeast(1),
                vaueB = next.vaueB.toDoubleOrNull() ?: 0.0,
                lifeBInput = next.lifeB.toIntOrNull() ?: 6
            )
            s.copy(u6Input = next, u6Result = res)
        }
    }

    fun applyEstimatedTmar() {
        val inp = _state.value.u6Input
        val cppc = FinancialEngine.computeCppc(
            wdPct = inp.wd.toDoubleOrNull() ?: 0.0,
            kdPct = inp.kd.toDoubleOrNull() ?: 0.0,
            kePct = inp.ke.toDoubleOrNull() ?: 0.0
        )
        updateU6 { copy(tmar = String.format(java.util.Locale.US, "%.2f", cppc)) }
    }

    fun updateU7(transform: U7Input.() -> U7Input) {
        _state.update { s ->
            val next = s.u7Input.transform()
            val res = FinancialEngine.calcUnit7(
                capex = next.capex.toDoubleOrNull() ?: 0.0,
                wc = next.wc.toDoubleOrNull() ?: 0.0,
                salvage = next.salvage.toDoubleOrNull() ?: 0.0,
                yearsInput = next.years.toIntOrNull() ?: 5,
                rev = next.rev.toDoubleOrNull() ?: 0.0,
                opex = next.opex.toDoubleOrNull() ?: 0.0,
                taxPct = next.taxPct.toDoubleOrNull() ?: 0.0,
                debtPctInput = next.debtPct.toDoubleOrNull() ?: 0.0,
                kdPct = next.kdPct.toDoubleOrNull() ?: 0.0,
                tmarPct = next.tmarPct.toDoubleOrNull() ?: 0.0,
                deprMethod = next.deprMethod
            )
            s.copy(u7Input = next, u7Result = res)
        }
    }

    fun updateU8(transform: U8Input.() -> U8Input) {
        _state.update { s ->
            val next = s.u8Input.transform()
            val res = FinancialEngine.calcUnit8(
                tmarPct = next.tmar.toDoubleOrNull() ?: 0.0,
                defMv = next.defMv.toDoubleOrNull() ?: 0.0,
                defCao = next.defCao.toDoubleOrNull() ?: 0.0,
                defLifeInput = next.defLife.toIntOrNull() ?: 1,
                retP = next.retP.toDoubleOrNull() ?: 0.0,
                retCao = next.retCao.toDoubleOrNull() ?: 0.0,
                retS = next.retS.toDoubleOrNull() ?: 0.0,
                retNInput = next.retN.toIntOrNull() ?: 1,
                bcInv = next.bcInv.toDoubleOrNull() ?: 0.0,
                bcBen = next.bcBen.toDoubleOrNull() ?: 0.0,
                bcOm = next.bcOm.toDoubleOrNull() ?: 0.0,
                bcIPct = next.bcI.toDoubleOrNull() ?: 0.0,
                bcNInput = next.bcN.toIntOrNull() ?: 1
            )
            s.copy(u8Input = next, u8Result = res)
        }
    }

    fun updateU9(transform: U9Input.() -> U9Input) {
        _state.update { s ->
            val next = s.u9Input.transform()
            val res = FinancialEngine.calcUnit9(
                tmarPct = next.tmar.toDoubleOrNull() ?: 0.0,
                nInput = next.n.toIntOrNull() ?: 5,
                budget = next.budget.toDoubleOrNull() ?: 0.0,
                alts = next.alts
            )
            s.copy(u9Input = next, u9Result = res)
        }
    }

    fun addU9Alternative() {
        updateU9 {
            val letter = ('A' + alts.size).toString()
            copy(
                alts = alts + AlternativeItem(nextId, "Alt $letter", 50000.0, 17000.0),
                nextId = nextId + 1
            )
        }
    }

    fun removeU9Alternative(id: Int) {
        if (_state.value.u9Input.alts.size <= 2) return
        updateU9 {
            copy(alts = alts.filterNot { it.id == id })
        }
    }

    fun updateU9Alternative(id: Int, name: String, inv: Double, fne: Double) {
        updateU9 {
            copy(
                alts = alts.map { if (it.id == id) it.copy(name = name, inv = inv, fne = fne) else it }
            )
        }
    }

    fun updateU10(transform: U10Input.() -> U10Input) {
        _state.update { s ->
            val next = s.u10Input.transform()
            val res = FinancialEngine.calcUnit10(
                inv = next.inv.toDoubleOrNull() ?: 0.0,
                tmarPct = next.tmar.toDoubleOrNull() ?: 0.0,
                nInput = next.n.toIntOrNull() ?: 5,
                pess = next.pess.toDoubleOrNull() ?: 0.0,
                most = next.most.toDoubleOrNull() ?: 0.0,
                opt = next.opt.toDoubleOrNull() ?: 0.0,
                sensPctInput = next.sensPct.toDoubleOrNull() ?: 20.0,
                iters = next.iters,
                seed = next.seed
            )
            s.copy(u10Input = next, u10Result = res)
        }
    }

    fun rerunMonteCarlo() {
        updateU10 { copy(seed = seed + 13) }
    }

    fun updateIdea(transform: IdeaInput.() -> IdeaInput) {
        _state.update { s ->
            val next = s.ideaInput.transform()
            val res = FinancialEngine.calcIdeaAnalyzer(
                invInput = next.inv.toDoubleOrNull() ?: 0.0,
                tmarPct = next.tmar.toDoubleOrNull() ?: 0.0,
                price = next.price.toDoubleOrNull() ?: 0.0,
                varCost = next.varCost.toDoubleOrNull() ?: 0.0,
                fixedCost = next.fixedCost.toDoubleOrNull() ?: 0.0,
                units1Input = next.units1.toDoubleOrNull() ?: 0.0,
                growthPct = next.growth.toDoubleOrNull() ?: 0.0,
                yearsInput = next.years.toIntOrNull() ?: 5,
                taxPctInput = next.taxPct.toDoubleOrNull() ?: 0.0,
                volPctInput = next.volPct.toDoubleOrNull() ?: 25.0,
                seed = next.seed
            )
            s.copy(ideaInput = next, ideaResult = res)
        }
    }

    fun updateAnexo(transform: AnexoInput.() -> AnexoInput) {
        _state.update { s ->
            val next = s.anexoInput.transform()
            val res = FinancialEngine.calcAnexoFactors(
                iPct = next.iPct.toDoubleOrNull() ?: 0.0,
                nMaxInput = next.nMax.toIntOrNull() ?: 15,
                factorType = next.factorType,
                nPointInput = next.nPoint.toIntOrNull() ?: 10,
                amount = next.amount.toDoubleOrNull() ?: 0.0
            )
            s.copy(anexoInput = next, anexoResult = res)
        }
    }

    fun loadPreset(destination: RentixDestination) {
        when (destination) {
            RentixDestination.U4_RATES -> updateU4 { U4Input() }
            RentixDestination.U5_AMORTIZATION -> updateU5 { U5Input() }
            RentixDestination.U6_DETERMINISTIC -> updateU6 { U6Input() }
            RentixDestination.U7_INDUSTRIAL -> updateU7 { U7Input() }
            RentixDestination.U8_REPLACE_BC -> updateU8 { U8Input() }
            RentixDestination.U9_ALTERNATIVES -> updateU9 { U9Input() }
            RentixDestination.U10_RISK -> updateU10 { U10Input() }
            RentixDestination.IDEA_ANALYZER -> updateIdea { IdeaInput() }
            RentixDestination.ANEXO_FACTORS -> updateAnexo { AnexoInput() }
            RentixDestination.AI_SOLVER -> fillAiSample("idea")
        }
    }

    fun buildHelpGuide(dest: RentixDestination): HelpGuideData {
        val s = _state.value
        return when (dest) {
            RentixDestination.AI_SOLVER -> HelpGuideData(
                badge = "RENTIX · Solver Visual IA",
                title = "Resolución con Inteligencia Artificial Gemini",
                formulas = listOf(
                    HelpFormulaItem("Equivalencia de Tasas", "TEA = (1 + J / m)^m - 1"),
                    HelpFormulaItem("Valor Actual Neto", "VAN = -I₀ + Σ FNE_t / (1 + TMAR)^t")
                ),
                steps = listOf(
                    "Sube una foto de tu examen, ejercicio o pizarra, toma una foto con la cámara o describe tu idea de negocio.",
                    "Gemini AI transcribe los datos, aplica las fórmulas de Ingeniería Económica paso a paso y emite un dictamen de si es rentable o no.",
                    "Pulsa \"Cargar en Calculadora\" para simular variaciones de tasas, flujos o sensibilidad al instante."
                ),
                substitution = "Motor activo: Gemini 4 Hydrogen (con respaldo automático Gemini 3.5 Flash-Lite) vía Firebase AI Logic."
            )
            RentixDestination.IDEA_ANALYZER -> HelpGuideData(
                badge = "RENTIX · Analizador de Idea",
                title = "Rentabilidad, Punto de Equilibrio y Riesgo",
                formulas = listOf(
                    HelpFormulaItem("Punto de Equilibrio (Unidades)", "Q_PE = Costos Fijos / (Precio - Costo Variable)"),
                    HelpFormulaItem("VAN de la Idea", "VAN = -I₀ + Σ FNE_t / (1 + TMAR)^t")
                ),
                steps = listOf(
                    "Calcula el margen de contribución unitario (Precio − Costo Variable) y cuántas unidades necesitas vender para no perder dinero.",
                    "Proyecta ingresos, costos e impuestos año a año según tu tasa de crecimiento de demanda.",
                    "Evalúa VAN, TIR y simula 1,200 escenarios de volatilidad para estimar la probabilidad de rentabilidad."
                ),
                substitution = "Dictamen: ${s.ideaResult.verdictTitle} | VAN: ${Formatters.money(s.ideaResult.van)} | TIR: ${Formatters.pct(s.ideaResult.tirPct)} | Probabilidad: ${Formatters.pct(s.ideaResult.probProfitPct, 1)}."
            )
            RentixDestination.U4_RATES -> HelpGuideData(
                badge = "RENTIX · Unidad 4",
                title = "Tasas de Interés y Equivalencias",
                formulas = listOf(
                    HelpFormulaItem("Efectiva Anual", "TEA = (1 + J/m)^m - 1"),
                    HelpFormulaItem("Capitalización Continua", "F = P · e^(r·t)"),
                    HelpFormulaItem("Tasa Real (Fisher)", "i_real = (1 + i) / (1 + π) - 1")
                ),
                steps = listOf(
                    "Identifica la tasa nominal (J) y la frecuencia de capitalización por año (m).",
                    "Convierte la tasa a la misma unidad temporal de los flujos del proyecto.",
                    "Aplica Fisher cuando exista inflación o devaluación cambiaria."
                ),
                substitution = s.u4Result.steps.joinToString(" ")
            )
            RentixDestination.U5_AMORTIZATION -> HelpGuideData(
                badge = "RENTIX · Unidad 5",
                title = "Sistemas de Amortización de Deudas",
                formulas = listOf(
                    HelpFormulaItem("Cuota Francés", "A = P · [i(1+i)^n] / [(1+i)^n - 1]"),
                    HelpFormulaItem("Interés y Amortización", "I_t = S_{t-1} · i   |   Ab_t = A_t - I_t")
                ),
                steps = listOf(
                    "Si hay gracia total, capitaliza los intereses al saldo; si es parcial, paga solo los intereses durante k períodos.",
                    "En método Francés la cuota es constante; en Alemán la amortización a capital es fija (P/n).",
                    "Verifica que el saldo final llegue a $0.00 al término del plazo."
                ),
                substitution = "Total intereses: ${Formatters.money(s.u5Result.totalInterest)} | Total pagado: ${Formatters.money(s.u5Result.totalPayment)}."
            )
            RentixDestination.U6_DETERMINISTIC -> HelpGuideData(
                badge = "RENTIX · Unidad 6",
                title = "VAN, TIR, VAUE, Payback y Vidas Útiles",
                formulas = listOf(
                    HelpFormulaItem("VAN", "VAN = -I₀ + Σ FNE_t / (1 + TMAR)^t"),
                    HelpFormulaItem("VAUE", "VAUE = VAN · [k(1+k)^n] / [(1+k)^n - 1]")
                ),
                steps = listOf(
                    "Estima la TMAR (o usa el estimador CPPC ponderando Deuda y Capital Propio).",
                    "Un proyecto es rentable cuando VAN > 0 y TIR > TMAR.",
                    "Para comparar vidas útiles distintas, utiliza el Mínimo Común Múltiplo (MCM) o compara sus VAUE."
                ),
                substitution = "VAN: ${Formatters.money(s.u6Result.van)} | TIR: ${Formatters.pct(s.u6Result.tirPct)} | VAUE: ${Formatters.money(s.u6Result.vaue)}."
            )
            RentixDestination.U7_INDUSTRIAL -> HelpGuideData(
                badge = "RENTIX · Unidad 7",
                title = "Depreciación, Escudo Fiscal y Flujo Industrial",
                formulas = listOf(
                    HelpFormulaItem("Depreciación Lineal", "D = (Activo Fijo - Salvamento) / n"),
                    HelpFormulaItem("FNE Proyecto Puro", "FNE_t = (Ing - Costos - D)(1 - T) + D")
                ),
                steps = listOf(
                    "Resta la depreciación antes de impuestos para aprovechar el escudo fiscal y luego súmala nuevamente al flujo.",
                    "Recupera el capital de trabajo y el valor de rescate en el último año.",
                    "Descuenta el servicio de deuda (interés y amortización) para obtener el FNE del Inversionista."
                ),
                substitution = "VAN Puro: ${Formatters.money(s.u7Result.vanPuro)} | VAN Inversionista: ${Formatters.money(s.u7Result.vanInversionista)}."
            )
            RentixDestination.U8_REPLACE_BC -> HelpGuideData(
                badge = "RENTIX · Unidad 8",
                title = "Reemplazo (CAUE) y Razón Beneficio / Costo",
                formulas = listOf(
                    HelpFormulaItem("CAUE Retador", "CAUE = P(A/P,i,n) + CAO - S(A/F,i,n)"),
                    HelpFormulaItem("B/C Convencional", "B/C = VP(Beneficios) / [I₀ + VP(Costos O&M)]")
                ),
                steps = listOf(
                    "En reemplazo, usa el Valor de Mercado actual del Defensor como costo de oportunidad (no su valor histórico).",
                    "Elige la alternativa con menor Costo Anual Uniforme Equivalente (CAUE).",
                    "En proyectos públicos/sociales, acepta cuando B/C ≥ 1.00."
                ),
                substitution = "Decisión reemplazo: ${s.u8Result.replaceWinner} | B/C Convencional: ${Formatters.number(s.u8Result.bcConv, 2)}."
            )
            RentixDestination.U9_ALTERNATIVES -> HelpGuideData(
                badge = "RENTIX · Unidad 9",
                title = "Múltiples Alternativas (Incremental y Presupuesto)",
                formulas = listOf(
                    HelpFormulaItem("Flujo Incremental", "ΔFNE_t = FNE_{B,t} - FNE_{A,t}"),
                    HelpFormulaItem("Regla de Decisión", "Aceptar B sobre A si ΔVAN > 0 (ΔTIR > TMAR)")
                ),
                steps = listOf(
                    "Ordena las alternativas mutuamente excluyentes de menor a mayor inversión inicial.",
                    "Compara incrementalmente contra la campeona vigente; no basta elegir la de mayor TIR individual.",
                    "Para proyectos independientes con presupuesto limitado, selecciona el paquete factible de mayor VAN acumulado."
                ),
                substitution = "Mejor excluyente: ${s.u9Result.bestExclusiveName} (${Formatters.money(s.u9Result.bestExclusiveVan)}) | Cartera óptima: ${s.u9Result.budgetCombo.label}."
            )
            RentixDestination.U10_RISK -> HelpGuideData(
                badge = "RENTIX · Unidad 10",
                title = "Sensibilidad, PERT y Monte Carlo",
                formulas = listOf(
                    HelpFormulaItem("Media PERT", "μ = (a + 4m + b) / 6"),
                    HelpFormulaItem("Desviación PERT", "σ = (b - a) / 6")
                ),
                steps = listOf(
                    "Mide cuánto cambia el VAN ante variaciones porcentuales en flujos o inversión.",
                    "Combina estimaciones pesimista (a), probable (m) y optimista (b).",
                    "Ejecuta miles de iteraciones triangulares para conocer el porcentaje de escenarios rentables (VAN > 0)."
                ),
                substitution = "FNE PERT: ${Formatters.money(s.u10Result.pertMean)} | VAN Promedio MC: ${Formatters.money(s.u10Result.mcMeanVan)} | Prob(VAN>0): ${Formatters.pct(s.u10Result.probProfitPct, 1)}."
            )
            RentixDestination.ANEXO_FACTORS -> HelpGuideData(
                badge = "RENTIX · Anexo de Factores",
                title = "Tablas de Factores Discretos",
                formulas = listOf(
                    HelpFormulaItem("Pago Único", "(F/P,i,n) = (1+i)^n  |  (P/F,i,n) = (1+i)^(-n)"),
                    HelpFormulaItem("Serie Uniforme", "(P/A,i,n) = [(1+i)^n - 1] / [i(1+i)^n]")
                ),
                steps = listOf(
                    "Ingresa la tasa efectiva i% por período y el horizonte n.",
                    "Evalúa el factor puntual sobre un monto base o consulta la tabla completa."
                ),
                substitution = "Factor ${s.anexoInput.factorType.code} = ${Formatters.number(s.anexoResult.selectedFactorValue, 4)} → Resultado: ${Formatters.money(s.anexoResult.convertedAmount)}."
            )
        }
    }

    fun buildShareReportText(): String {
        val s = _state.value
        val d = s.currentDestination
        val body = when (d) {
            RentixDestination.AI_SOLVER -> {
                val ui = s.aiUiState
                if (ui is AiUiState.Success) {
                    val r = ui.result
                    """
                    Enunciado: ${r.transcribedProblem}
                    Módulo: ${r.moduleLabel}
                    Dictamen de Rentabilidad (${r.profitabilityStatus}): ${r.profitabilityVerdict}
                    Respuesta Final: ${r.finalAnswer}
                    Recomendaciones:
                    ${r.recommendations.joinToString("\n") { "• $it" }}
                    """.trimIndent()
                } else {
                    "Consulta pendiente en Rentix IA."
                }
            }
            RentixDestination.IDEA_ANALYZER -> {
                val r = s.ideaResult
                """
                Idea: ${s.ideaInput.name}
                Dictamen: ${r.verdictTitle}
                VAN: ${Formatters.money(r.van)} | TIR: ${Formatters.pct(r.tirPct)}
                Punto de Equilibrio: ${Formatters.number(r.breakEvenUnits, 0)} unid/año (${Formatters.money(r.breakEvenSales)})
                Probabilidad de Rentabilidad: ${Formatters.pct(r.probProfitPct, 1)}
                Recomendación: ${r.recommendation}
                """.trimIndent()
            }
            RentixDestination.U6_DETERMINISTIC -> {
                val r = s.u6Result
                "VAN: ${Formatters.money(r.van)} | TIR: ${Formatters.pct(r.tirPct)} | VAUE: ${Formatters.money(r.vaue)} | ${r.verdictMessage}"
            }
            RentixDestination.U7_INDUSTRIAL -> {
                val r = s.u7Result
                "VAN Puro: ${Formatters.money(r.vanPuro)} (TIR ${Formatters.pct(r.tirPuroPct)}) | VAN Inversionista: ${Formatters.money(r.vanInversionista)} (TIR ${Formatters.pct(r.tirInversionistaPct)})"
            }
            RentixDestination.U8_REPLACE_BC -> {
                val r = s.u8Result
                "CAUE Defensor: ${Formatters.money(r.caueDefensor)} | CAUE Retador: ${Formatters.money(r.caueRetador)} (${r.replaceWinner}) | B/C Conv: ${Formatters.number(r.bcConv, 2)}"
            }
            RentixDestination.U9_ALTERNATIVES -> {
                val r = s.u9Result
                "Mejor Excluyente: ${r.bestExclusiveName} (${Formatters.money(r.bestExclusiveVan)}) | Cartera Presupuesto: ${r.budgetCombo.label} (${Formatters.money(r.budgetCombo.totalVan)})"
            }
            RentixDestination.U10_RISK -> {
                val r = s.u10Result
                "FNE PERT: ${Formatters.money(r.pertMean)} | VAN Promedio MC: ${Formatters.money(r.mcMeanVan)} | Prob(VAN>0): ${Formatters.pct(r.probProfitPct, 1)}"
            }
            RentixDestination.U5_AMORTIZATION -> {
                val r = s.u5Result
                "Sistema: ${s.u5Input.system.label} | Total Interés: ${Formatters.money(r.totalInterest)} | Total Pagado: ${Formatters.money(r.totalPayment)}"
            }
            RentixDestination.U4_RATES -> s.u4Result.steps.joinToString("\n")
            RentixDestination.ANEXO_FACTORS -> "Factor ${s.anexoInput.factorType.code} = ${Formatters.number(s.anexoResult.selectedFactorValue, 4)} -> ${Formatters.money(s.anexoResult.convertedAmount)}"
        }
        return "RENTIX — ${d.title}\n\n$body"
    }
}
