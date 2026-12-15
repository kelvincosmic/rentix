package com.example.finance

import kotlin.math.abs

enum class RentixDestination(
    val code: String,
    val badge: String,
    val title: String,
    val subtitle: String
) {
    AI_SOLVER(
        code = "ai",
        badge = "IA",
        title = "Resolver y Evaluar con IA",
        subtitle = "Foto o enunciado · Paso a paso y opinión de rentabilidad"
    ),
    IDEA_ANALYZER(
        code = "idea",
        badge = "IDEA",
        title = "Analizador de Idea",
        subtitle = "Rentabilidad, punto de equilibrio y probabilidad de éxito"
    ),
    U4_RATES(
        code = "u4",
        badge = "U4",
        title = "Tasas y Equivalencias",
        subtitle = "Nominal, efectiva, continua, anticipada/flat, moneda"
    ),
    U5_AMORTIZATION(
        code = "u5",
        badge = "U5",
        title = "Amortización de Deudas",
        subtitle = "Francés, Alemán, Gracia total/parcial, Gradiente"
    ),
    U6_DETERMINISTIC(
        code = "u6",
        badge = "U6",
        title = "Métodos Determinísticos",
        subtitle = "TMAR/CPPC, VAN, TIR, VAUE, Payback y Vidas Útiles"
    ),
    U7_INDUSTRIAL(
        code = "u7",
        badge = "U7",
        title = "Proyectos Industriales",
        subtitle = "Depreciación, escudo fiscal y FNE Puro vs Inversionista"
    ),
    U8_REPLACE_BC(
        code = "u8",
        badge = "U8",
        title = "Reemplazo y Razón B/C",
        subtitle = "Defensor vs Retador (CAUE) y B/C Convencional/Modificado"
    ),
    U9_ALTERNATIVES(
        code = "u9",
        badge = "U9",
        title = "Múltiples Alternativas",
        subtitle = "Análisis incremental y optimización bajo presupuesto"
    ),
    U10_RISK(
        code = "u10",
        badge = "U10",
        title = "Riesgo e Incertidumbre",
        subtitle = "Sensibilidad, PERT y Simulación Monte Carlo"
    ),
    ANEXO_FACTORS(
        code = "anexo",
        badge = "TAB",
        title = "Tablas de Factores",
        subtitle = "Factores discretos F/P, P/F, F/A, A/F, P/A, A/P, P/G, A/G"
    )
}

data class KpiMetric(
    val label: String,
    val value: String,
    val tone: KpiTone = KpiTone.NEUTRAL
)

enum class KpiTone {
    NEUTRAL,
    POSITIVE,
    NEGATIVE,
    ACCENT,
    WARNING
}

// --- U4 ---
enum class U4Mode(val label: String) {
    NOMINAL_EFECTIVA("1. Nominal (J) ↔ Efectiva (TEA)"),
    CONTINUA("2. Capitalización Continua"),
    ANTICIPADA_FLAT("3. Tasa Anticipada (d) y Flat"),
    PERPETUA("4. Anualidades y Perpetuas"),
    MONEDA_INFLACION("5. Moneda (Bs/$) e Inflación (Fisher)")
}

data class U4Result(
    val formulaText: String,
    val kpis: List<KpiMetric>,
    val steps: List<String>,
    val chartLabels: List<String>,
    val seriesA: List<Double>,
    val seriesB: List<Double>,
    val labelA: String,
    val labelB: String
)

// --- U5 ---
enum class U5System(val label: String) {
    FRANCES("Método Francés (Cuota Constante)"),
    ALEMAN("Método Alemán (Amortización Constante)"),
    GRACIA_TOTAL("Período de Gracia Total (Capitalizable)"),
    GRACIA_PARCIAL("Período de Gracia Parcial (Solo Interés)"),
    GRADIENTE_ARITMETICO("Gradiente Aritmético Creciente (G)")
}

data class AmortizationRow(
    val period: Int,
    val beginningBalance: Double,
    val interest: Double,
    val amortization: Double,
    val payment: Double,
    val endingBalance: Double
)

data class U5Result(
    val rows: List<AmortizationRow>,
    val totalInterest: Double,
    val totalAmortization: Double,
    val totalPayment: Double
)

// --- U6 ---
data class U6Result(
    val van: Double,
    val tirPct: Double,
    val vaue: Double,
    val paybackYears: Double,
    val mcmYears: Int,
    val vanMcmA: Double,
    val vanMcmB: Double,
    val betterAlternative: String,
    val isViable: Boolean,
    val verdictMessage: String,
    val profileRates: List<String>,
    val profileVans: List<Double>
)

// --- U7 ---
enum class DeprMethod(val label: String) {
    LINEAL("Línea Recta"),
    SDA("Suma de Dígitos (SDA)")
}

data class U7Result(
    val vanPuro: Double,
    val vanInversionista: Double,
    val tirPuroPct: Double,
    val tirInversionistaPct: Double,
    val yearLabels: List<String>,
    val depreciation: List<Double>,
    val fnePuro: List<Double>,
    val fneInversionista: List<Double>
)

// --- U8 ---
data class U8Result(
    val caueDefensor: Double,
    val caueRetador: Double,
    val replaceWinner: String,
    val annualSavings: Double,
    val vpBenefits: Double,
    val vpOm: Double,
    val bcConv: Double,
    val bcMod: Double,
    val bcViable: Boolean
)

// --- U9 ---
data class AlternativeItem(
    val id: Int,
    val name: String,
    val inv: Double,
    val fne: Double
)

data class EnrichedAlternative(
    val item: AlternativeItem,
    val van: Double,
    val tirPct: Double
)

data class IncrementalStep(
    val challengerName: String,
    val defenderName: String,
    val deltaInv: Double,
    val deltaVan: Double,
    val deltaTirPct: Double,
    val accepted: Boolean
)

data class BudgetComboResult(
    val label: String,
    val totalInv: Double,
    val totalVan: Double
)

data class U9Result(
    val alternatives: List<EnrichedAlternative>,
    val incrementalSteps: List<IncrementalStep>,
    val bestExclusiveName: String,
    val bestExclusiveVan: Double,
    val budgetCombo: BudgetComboResult
)

// --- U10 ---
data class U10Result(
    val pertMean: Double,
    val pertStd: Double,
    val vanPert: Double,
    val vanBase: Double,
    val mcMeanVan: Double,
    val probProfitPct: Double,
    val p10: Double,
    val p90: Double,
    val sensitivityLabels: List<String>,
    val sensitivityValues: List<Double>,
    val histogramLabels: List<String>,
    val histogramCounts: List<Int>
)

// --- Idea Analyzer ---
enum class IdeaVerdictTone {
    PROFITABLE,
    BORDERLINE,
    NOT_PROFITABLE
}

data class IdeaResult(
    val van: Double,
    val tirPct: Double,
    val contribMargin: Double,
    val breakEvenUnits: Double,
    val breakEvenSales: Double,
    val year1RatioToBreakEven: Double,
    val probProfitPct: Double,
    val verdictTitle: String,
    val verdictTone: IdeaVerdictTone,
    val recommendation: String,
    val yearLabels: List<String>,
    val annualFlows: List<Double>,
    val cumulativeFlows: List<Double>
)

// --- Anexo ---
enum class FactorType(val code: String, val label: String) {
    FP("FP", "(F/P, i%, n) Pago Único Futuro"),
    PF("PF", "(P/F, i%, n) Valor Presente Futuro"),
    FA("FA", "(F/A, i%, n) Cantidad Compuesta Serie"),
    AF("AF", "(A/F, i%, n) Fondo de Amortización"),
    PA("PA", "(P/A, i%, n) Valor Presente Serie"),
    AP("AP", "(A/P, i%, n) Recuperación de Capital"),
    PG("PG", "(P/G, i%, n) Gradiente Presente"),
    AG("AG", "(A/G, i%, n) Gradiente Anual")
}

data class FactorRow(
    val n: Int,
    val fp: Double,
    val pf: Double,
    val fa: Double,
    val af: Double,
    val pa: Double,
    val ap: Double,
    val pg: Double,
    val ag: Double
) {
    fun valueFor(type: FactorType): Double = when (type) {
        FactorType.FP -> fp
        FactorType.PF -> pf
        FactorType.FA -> fa
        FactorType.AF -> af
        FactorType.PA -> pa
        FactorType.AP -> ap
        FactorType.PG -> pg
        FactorType.AG -> ag
    }
}

data class AnexoResult(
    val selectedFactorValue: Double,
    val convertedAmount: Double,
    val rows: List<FactorRow>
)

data class HelpFormulaItem(
    val label: String,
    val formula: String
)

data class HelpGuideData(
    val badge: String,
    val title: String,
    val formulas: List<HelpFormulaItem>,
    val steps: List<String>,
    val substitution: String
)

object Formatters {
    fun money(num: Double): String {
        if (!num.isFinite()) return "—"
        val sign = if (num < 0) "-" else ""
        return sign + "$" + String.format(java.util.Locale.US, "%,.2f", abs(num))
    }

    fun number(num: Double, dec: Int = 2): String {
        if (!num.isFinite()) return "—"
        return String.format(java.util.Locale.US, "%,.${dec}f", num)
    }

    fun pct(num: Double, dec: Int = 2): String {
        if (!num.isFinite()) return "—"
        return number(num, dec) + "%"
    }
}
