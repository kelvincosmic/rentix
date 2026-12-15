package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.finance.Formatters
import com.example.finance.IdeaInput
import com.example.finance.IdeaResult
import com.example.finance.IdeaVerdictTone
import com.example.finance.KpiMetric
import com.example.finance.KpiTone
import com.example.ui.components.ComboFlowChartView
import com.example.ui.components.KpiGrid
import com.example.ui.components.RentixNumberField
import com.example.ui.components.RentixTextField
import com.example.ui.components.SectionCard
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber50
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose700

@Composable
fun IdeaAnalyzerScreen(
    input: IdeaInput,
    result: IdeaResult,
    onUpdateInput: (IdeaInput.() -> IdeaInput) -> Unit,
    onPresetClick: () -> Unit,
    onHelpClick: () -> Unit,
    onAskAiOpinion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bannerBg, bannerBorder, bannerFg) = when (result.verdictTone) {
        IdeaVerdictTone.PROFITABLE -> Triple(Emerald50, Emerald100, Emerald700)
        IdeaVerdictTone.BORDERLINE -> Triple(Amber50, Amber100, Color(0xFF92400E))
        IdeaVerdictTone.NOT_PROFITABLE -> Triple(Rose50, Rose100, Rose700)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Verdict Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(bannerBg)
                .border(1.5.dp, bannerBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = result.verdictTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = bannerFg,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Éxito: ${Formatters.pct(result.probProfitPct, 1)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = bannerFg
                )
            }
            Text(
                text = input.name.ifBlank { "Idea de Proyecto" },
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF0F172A)
            )
            if (input.desc.isNotBlank()) {
                Text(
                    text = input.desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF334155)
                )
            }
            Button(
                onClick = onAskAiOpinion,
                colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("ask_ai_idea_opinion_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Pedir Opinión Profunda a Gemini IA")
            }
        }

        // KPIs
        SectionCard(
            title = "Métricas Clave de Rentabilidad",
            onHelpClick = onHelpClick
        ) {
            KpiGrid(
                metrics = listOf(
                    KpiMetric(
                        "VAN de la Idea",
                        Formatters.money(result.van),
                        if (result.van >= 0) KpiTone.POSITIVE else KpiTone.NEGATIVE
                    ),
                    KpiMetric(
                        "TIR Estimada",
                        if (result.tirPct.isNaN()) "N/A" else Formatters.pct(result.tirPct),
                        if (!result.tirPct.isNaN() && result.tirPct > (input.tmar.toDoubleOrNull() ?: 0.0)) KpiTone.POSITIVE else KpiTone.NEUTRAL
                    ),
                    KpiMetric(
                        "Equilibrio Anual",
                        if (result.breakEvenUnits.isFinite()) "${Formatters.number(result.breakEvenUnits, 0)} u." else "Margen ≤ 0",
                        KpiTone.ACCENT
                    ),
                    KpiMetric(
                        "Margen Unitario",
                        Formatters.money(result.contribMargin),
                        if (result.contribMargin > 0) KpiTone.POSITIVE else KpiTone.NEGATIVE
                    )
                ),
                columns = 2
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Diagnóstico y Punto de Equilibrio",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Ventas de equilibrio: ${if (result.breakEvenSales.isFinite()) Formatters.money(result.breakEvenSales) + "/año" else "No alcanzable"}. Escala Año 1: ${if (result.year1RatioToBreakEven.isFinite()) Formatters.number(result.year1RatioToBreakEven, 2) + "x el equilibrio" else "—"}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = result.recommendation,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Chart
        SectionCard(
            title = "Proyección de Flujo Neto y Acumulado",
            onHelpClick = onHelpClick
        ) {
            ComboFlowChartView(
                labels = result.yearLabels,
                barFlows = result.annualFlows,
                lineCumulative = result.cumulativeFlows
            )
        }

        // Inputs
        SectionCard(
            title = "Parámetros de tu Idea de Negocio",
            onPresetClick = onPresetClick,
            presetLabel = "Ejemplo",
            onHelpClick = onHelpClick
        ) {
            RentixTextField(
                label = "Nombre de la Idea",
                value = input.name,
                onValueChange = { v -> onUpdateInput { copy(name = v) } }
            )
            RentixTextField(
                label = "Descripción breve",
                value = input.desc,
                onValueChange = { v -> onUpdateInput { copy(desc = v) } },
                singleLine = false,
                minLines = 2
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField(
                    label = "Inversión ($)",
                    value = input.inv,
                    onValueChange = { v -> onUpdateInput { copy(inv = v) } },
                    modifier = Modifier.weight(1f)
                )
                RentixNumberField(
                    label = "TMAR (%)",
                    value = input.tmar,
                    onValueChange = { v -> onUpdateInput { copy(tmar = v) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField(
                    label = "Precio Unit. ($)",
                    value = input.price,
                    onValueChange = { v -> onUpdateInput { copy(price = v) } },
                    modifier = Modifier.weight(1f)
                )
                RentixNumberField(
                    label = "Costo Var. ($)",
                    value = input.varCost,
                    onValueChange = { v -> onUpdateInput { copy(varCost = v) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField(
                    label = "Costos Fijos/Año",
                    value = input.fixedCost,
                    onValueChange = { v -> onUpdateInput { copy(fixedCost = v) } },
                    modifier = Modifier.weight(1f)
                )
                RentixNumberField(
                    label = "Unidades Año 1",
                    value = input.units1,
                    onValueChange = { v -> onUpdateInput { copy(units1 = v) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField(
                    label = "Crec. Ventas (%/a)",
                    value = input.growth,
                    onValueChange = { v -> onUpdateInput { copy(growth = v) } },
                    modifier = Modifier.weight(1f)
                )
                RentixNumberField(
                    label = "Horizonte (años)",
                    value = input.years,
                    onValueChange = { v -> onUpdateInput { copy(years = v) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField(
                    label = "Impuesto (%)",
                    value = input.taxPct,
                    onValueChange = { v -> onUpdateInput { copy(taxPct = v) } },
                    modifier = Modifier.weight(1f)
                )
                RentixNumberField(
                    label = "Volatilidad (±%)",
                    value = input.volPct,
                    onValueChange = { v -> onUpdateInput { copy(volPct = v) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
