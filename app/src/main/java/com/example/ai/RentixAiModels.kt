package com.example.ai

enum class ProfitabilityStatus {
    RENTABLE,
    ZONA_AJUSTADA,
    NO_RENTABLE,
    SOLO_CALCULO
}

data class AiStep(
    val title: String,
    val formula: String,
    val detail: String
)

data class AiExtractedParams(
    val i0: Double? = null,
    val tmarPct: Double? = null,
    val flowsCsv: String? = null,
    val ratePct: Double? = null,
    val periods: Int? = null,
    val capex: Double? = null,
    val revenue: Double? = null,
    val opex: Double? = null,
    val taxPct: Double? = null,
    val unitPrice: Double? = null,
    val unitVarCost: Double? = null,
    val fixedCost: Double? = null,
    val unitsYear1: Double? = null
)

data class AiSolutionResult(
    val transcribedProblem: String,
    val detectedModule: String,
    val moduleLabel: String,
    val profitabilityStatus: ProfitabilityStatus,
    val profitabilityVerdict: String,
    val recommendations: List<String>,
    val steps: List<AiStep>,
    val finalAnswer: String,
    val extractedParams: AiExtractedParams
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data class Loading(val partialPreview: String = "") : AiUiState
    data class Success(val result: AiSolutionResult) : AiUiState
    data class Error(val message: String) : AiUiState
}
