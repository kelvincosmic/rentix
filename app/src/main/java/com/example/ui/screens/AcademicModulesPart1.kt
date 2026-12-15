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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finance.DeprMethod
import com.example.finance.FinancialEngine
import com.example.finance.Formatters
import com.example.finance.KpiMetric
import com.example.finance.KpiTone
import com.example.finance.U4Input
import com.example.finance.U4Mode
import com.example.finance.U4Result
import com.example.finance.U5Input
import com.example.finance.U5Result
import com.example.finance.U5System
import com.example.finance.U6Input
import com.example.finance.U6Result
import com.example.finance.U7Input
import com.example.finance.U7Result
import com.example.ui.components.BarChartView
import com.example.ui.components.FormulaBox
import com.example.ui.components.KpiGrid
import com.example.ui.components.LineChartView
import com.example.ui.components.RentixDropdown
import com.example.ui.components.RentixNumberField
import com.example.ui.components.RentixTextField
import com.example.ui.components.SectionCard
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Indigo700
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose600
import com.example.ui.theme.Rose700

@Composable
fun U4RatesScreen(
    input: U4Input,
    result: U4Result,
    onUpdate: (U4Input.() -> U4Input) -> Unit,
    onPreset: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labels = when (input.mode) {
        U4Mode.NOMINAL_EFECTIVA -> listOf("Tasa Nominal J (%)", "Cap. por año (m)", "Capital P ($)", "Plazo (años)", "Comparar (%)", "Subperíodos")
        U4Mode.CONTINUA -> listOf("Tasa Continua r (%)", "Anualidad ($)", "Capital P ($)", "Tiempo t (años)", "Discreta (%)", "Frecuencia m")
        U4Mode.ANTICIPADA_FLAT -> listOf("Tasa Ant. d / Flat (%)", "Períodos/año", "Monto Crédito ($)", "Plazo (años)", "Comisión (%)", "N° Cuotas")
        U4Mode.PERPETUA -> listOf("Tasa Período i (%)", "Años a graficar", "Pago A1 ($)", "Pagos/año", "Crecimiento g (%)", "Diferimiento")
        U4Mode.MONEDA_INFLACION -> listOf("Tasa Local i_Bs (%)", "Horizonte (años)", "Monto Inicial Bs", "TC Inicial Bs/$", "Inflación π (%)", "Devaluación δ (%)")
    }
    val lblR1 = labels[0]
    val lblM = labels[1]
    val lblP = labels[2]
    val lblT = labels[3]
    val lblE1 = labels[4]
    val lblE2 = labels[5]

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionCard(
            title = "Parámetros de Tasas y Equivalencia",
            onPresetClick = onPreset,
            onHelpClick = onHelp
        ) {
            RentixDropdown(
                label = "Modalidad de Cálculo (U4)",
                selectedLabel = input.mode.label,
                options = U4Mode.entries.map { it to it.label },
                onSelect = { mode -> onUpdate { copy(mode = mode) } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField(lblR1, input.rate1, { onUpdate { copy(rate1 = it) } }, Modifier.weight(1f))
                RentixNumberField(lblM, input.m, { onUpdate { copy(m = it) } }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField(lblP, input.p, { onUpdate { copy(p = it) } }, Modifier.weight(1f))
                RentixNumberField(lblT, input.t, { onUpdate { copy(t = it) } }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField(lblE1, input.extra1, { onUpdate { copy(extra1 = it) } }, Modifier.weight(1f))
                RentixNumberField(lblE2, input.extra2, { onUpdate { copy(extra2 = it) } }, Modifier.weight(1f))
            }
            FormulaBox(formula = result.formulaText, onHelpClick = onHelp)
        }

        SectionCard(title = "Resultados de Equivalencia", onHelpClick = onHelp) {
            KpiGrid(metrics = result.kpis, columns = 2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Procedimiento Paso a Paso", style = MaterialTheme.typography.titleSmall)
                result.steps.forEach { step ->
                    Text(step, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        SectionCard(title = "Evolución de Capital / Equivalencia", onHelpClick = onHelp) {
            LineChartView(
                labels = result.chartLabels,
                seriesA = result.seriesA,
                seriesB = result.seriesB,
                labelA = result.labelA,
                labelB = result.labelB
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun U5AmortizationScreen(
    input: U5Input,
    result: U5Result,
    onUpdate: (U5Input.() -> U5Input) -> Unit,
    onPreset: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionCard(
            title = "Parámetros del Préstamo",
            onPresetClick = onPreset,
            onHelpClick = onHelp
        ) {
            RentixDropdown(
                label = "Sistema de Amortización",
                selectedLabel = input.system.label,
                options = U5System.entries.map { it to it.label },
                onSelect = { sys -> onUpdate { copy(system = sys) } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("Monto Préstamo ($)", input.p, { onUpdate { copy(p = it) } }, Modifier.weight(1f))
                RentixNumberField("Tasa Periódica (%)", input.iPct, { onUpdate { copy(iPct = it) } }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("N° Cuotas (n)", input.n, { onUpdate { copy(n = it) } }, Modifier.weight(1f))
                RentixNumberField("Períodos Gracia (k)", input.grace, { onUpdate { copy(grace = it) } }, Modifier.weight(1f))
            }
            if (input.system == U5System.GRADIENTE_ARITMETICO) {
                RentixNumberField("Gradiente Aritmético (G)", input.g, { onUpdate { copy(g = it) } })
            }
            KpiGrid(
                metrics = listOf(
                    KpiMetric("Total Intereses", Formatters.money(result.totalInterest), KpiTone.NEGATIVE),
                    KpiMetric("Total Pagado", Formatters.money(result.totalPayment), KpiTone.ACCENT)
                ),
                columns = 2
            )
        }

        SectionCard(title = "Composición de Cuota: Amortización vs Interés", onHelpClick = onHelp) {
            BarChartView(
                labels = result.rows.map { "P${it.period}" },
                values = result.rows.map { it.amortization },
                secondaryValues = result.rows.map { it.interest },
                primaryLabel = "Amortización",
                secondaryLabel = "Interés",
                primaryColor = Emerald500,
                secondaryColor = Rose600,
                stacked = true
            )
        }

        SectionCard(title = "Cronograma de Pagos", onHelpClick = onHelp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Per", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.6f))
                Text("Interés", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                Text("Amort.", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                Text("Cuota", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                Text("Saldo", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
            }
            HorizontalDivider()
            result.rows.take(24).forEach { r ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${r.period}", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, modifier = Modifier.weight(0.6f))
                    Text(Formatters.number(r.interest, 0), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = Rose700, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    Text(Formatters.number(r.amortization, 0), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = Emerald700, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    Text(Formatters.number(r.payment, 0), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    Text(Formatters.number(r.endingBalance, 0), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            }
            if (result.rows.size > 24) {
                Text(
                    text = "Mostrando los primeros 24 de ${result.rows.size} períodos.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun U6DeterministicScreen(
    input: U6Input,
    result: U6Result,
    onUpdate: (U6Input.() -> U6Input) -> Unit,
    onApplyTmar: () -> Unit,
    onAskAiOpinion: () -> Unit,
    onPreset: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cppcPreview = FinancialEngine.computeCppc(
        wdPct = input.wd.toDoubleOrNull() ?: 0.0,
        kdPct = input.kd.toDoubleOrNull() ?: 0.0,
        kePct = input.ke.toDoubleOrNull() ?: 0.0
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionCard(
            title = "Flujos, TMAR y Vidas Útiles",
            onPresetClick = onPreset,
            onHelpClick = onHelp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Estimador TMAR / CPPC", style = MaterialTheme.typography.titleSmall)
                    TextButton(onClick = onApplyTmar) {
                        Text("Usar (${Formatters.pct(cppcPreview)})")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RentixNumberField("Deuda D (%)", input.wd, { onUpdate { copy(wd = it) } }, Modifier.weight(1f))
                    RentixNumberField("Kd (%)", input.kd, { onUpdate { copy(kd = it) } }, Modifier.weight(1f))
                    RentixNumberField("Ke (%)", input.ke, { onUpdate { copy(ke = it) } }, Modifier.weight(1f))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("TMAR (%)", input.tmar, { onUpdate { copy(tmar = it) } }, Modifier.weight(1f))
                RentixNumberField("Inversión t=0", input.i0, { onUpdate { copy(i0 = it) } }, Modifier.weight(1f), allowSigned = true)
            }
            RentixTextField(
                label = "Flujos Netos Futuros (separados por coma)",
                value = input.flows,
                onValueChange = { v -> onUpdate { copy(flows = v) } }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Indigo50)
                    .border(1.dp, Indigo100, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Comparación Vidas Útiles (MCM / VAUE)", style = MaterialTheme.typography.titleSmall, color = Indigo700)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RentixNumberField("Vida A (a)", input.lifeA, { onUpdate { copy(lifeA = it) } }, Modifier.weight(1f))
                    RentixNumberField("VAUE B ($)", input.vaueB, { onUpdate { copy(vaueB = it) } }, Modifier.weight(1f))
                    RentixNumberField("Vida B (a)", input.lifeB, { onUpdate { copy(lifeB = it) } }, Modifier.weight(1f))
                }
                Text(
                    text = "MCM: ${result.mcmYears} años | VAN MCM A: ${Formatters.money(result.vanMcmA)} vs B: ${Formatters.money(result.vanMcmB)} → Mejor: ${result.betterAlternative}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF1E1B4B)
                )
            }
        }

        SectionCard(title = "Indicadores Determinísticos", onHelpClick = onHelp) {
            KpiGrid(
                metrics = listOf(
                    KpiMetric("VAN", Formatters.money(result.van), if (result.van >= 0) KpiTone.POSITIVE else KpiTone.NEGATIVE),
                    KpiMetric("TIR", if (result.tirPct.isNaN()) "N/A" else Formatters.pct(result.tirPct), KpiTone.NEUTRAL),
                    KpiMetric("VAUE", Formatters.money(result.vaue), KpiTone.ACCENT),
                    KpiMetric("Payback Desc.", if (result.paybackYears.isFinite()) "${Formatters.number(result.paybackYears, 2)} a" else "—", KpiTone.NEUTRAL)
                ),
                columns = 2
            )

            val (vBg, vBorder, vFg) = if (result.isViable) {
                Triple(Emerald50, Emerald100, Emerald700)
            } else {
                Triple(Rose50, Rose100, Rose700)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(vBg)
                    .border(1.dp, vBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(result.verdictMessage, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = vFg)
                Button(
                    onClick = onAskAiOpinion,
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("ask_ai_u6_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pedir Opinión de Rentabilidad a IA")
                }
            }
        }

        SectionCard(title = "Perfil del VAN vs. Tasa de Descuento", onHelpClick = onHelp) {
            LineChartView(
                labels = result.profileRates,
                seriesA = result.profileVans,
                labelA = "VAN ($)"
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun U7IndustrialScreen(
    input: U7Input,
    result: U7Result,
    onUpdate: (U7Input.() -> U7Input) -> Unit,
    onPreset: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionCard(
            title = "Datos del Proyecto Industrial",
            onPresetClick = onPreset,
            onHelpClick = onHelp
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("Activo Fijo ($)", input.capex, { onUpdate { copy(capex = it) } }, Modifier.weight(1f))
                RentixNumberField("Capital Trabajo ($)", input.wc, { onUpdate { copy(wc = it) } }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("Salvamento ($)", input.salvage, { onUpdate { copy(salvage = it) } }, Modifier.weight(1f))
                RentixNumberField("Horizonte (años)", input.years, { onUpdate { copy(years = it) } }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("Ingresos/Año ($)", input.rev, { onUpdate { copy(rev = it) } }, Modifier.weight(1f))
                RentixNumberField("Costos Op. ($)", input.opex, { onUpdate { copy(opex = it) } }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RentixNumberField("Impuesto (%)", input.taxPct, { onUpdate { copy(taxPct = it) } }, Modifier.weight(1f))
                RentixNumberField("Deuda (%)", input.debtPct, { onUpdate { copy(debtPct = it) } }, Modifier.weight(1f))
                RentixNumberField("Kd (%)", input.kdPct, { onUpdate { copy(kdPct = it) } }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("TMAR / Ke (%)", input.tmarPct, { onUpdate { copy(tmarPct = it) } }, Modifier.weight(1f))
                RentixDropdown(
                    label = "Depreciación",
                    selectedLabel = input.deprMethod.label,
                    options = DeprMethod.entries.map { it to it.label },
                    onSelect = { m -> onUpdate { copy(deprMethod = m) } },
                    modifier = Modifier.weight(1.2f)
                )
            }
        }

        SectionCard(title = "Proyecto Puro vs. Inversionista", onHelpClick = onHelp) {
            KpiGrid(
                metrics = listOf(
                    KpiMetric("VAN Puro", Formatters.money(result.vanPuro), if (result.vanPuro >= 0) KpiTone.POSITIVE else KpiTone.NEGATIVE),
                    KpiMetric("VAN Inversionista", Formatters.money(result.vanInversionista), if (result.vanInversionista >= 0) KpiTone.ACCENT else KpiTone.NEGATIVE),
                    KpiMetric("TIR Puro", if (result.tirPuroPct.isNaN()) "N/A" else Formatters.pct(result.tirPuroPct), KpiTone.NEUTRAL),
                    KpiMetric("TIR Inversionista", if (result.tirInversionistaPct.isNaN()) "N/A" else Formatters.pct(result.tirInversionistaPct), KpiTone.NEUTRAL)
                ),
                columns = 2
            )

            BarChartView(
                labels = result.yearLabels,
                values = result.fnePuro,
                secondaryValues = result.fneInversionista,
                primaryLabel = "FNE Puro",
                secondaryLabel = "FNE Inversionista",
                primaryColor = Emerald500,
                secondaryColor = Indigo600
            )
        }

        SectionCard(title = "Detalle Anual de Flujos", onHelpClick = onHelp) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Año", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.7f))
                Text("Depr.", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                Text("FNE Puro", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
                Text("FNE Inv.", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
            }
            HorizontalDivider()
            result.yearLabels.forEachIndexed { idx, lbl ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                    Text(lbl, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, modifier = Modifier.weight(0.7f))
                    Text(Formatters.number(result.depreciation[idx], 0), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    Text(Formatters.number(result.fnePuro[idx], 0), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = Emerald700, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
                    Text(Formatters.number(result.fneInversionista[idx], 0), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = Indigo700, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
