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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import com.example.finance.AnexoInput
import com.example.finance.AnexoResult
import com.example.finance.FactorType
import com.example.finance.Formatters
import com.example.finance.KpiMetric
import com.example.finance.KpiTone
import com.example.finance.U10Input
import com.example.finance.U10Result
import com.example.finance.U8Input
import com.example.finance.U8Result
import com.example.finance.U9Input
import com.example.finance.U9Result
import com.example.ui.components.BarChartView
import com.example.ui.components.KpiGrid
import com.example.ui.components.RentixDropdown
import com.example.ui.components.RentixNumberField
import com.example.ui.components.RentixTextField
import com.example.ui.components.SectionCard
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Indigo700
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose700

@Composable
fun U8ReplaceBcScreen(
    input: U8Input,
    result: U8Result,
    onUpdate: (U8Input.() -> U8Input) -> Unit,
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
            title = "8.1 Reemplazo: Defensor vs. Retador",
            onPresetClick = onPreset,
            onHelpClick = onHelp
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RentixNumberField("TMAR (%)", input.tmar, { onUpdate { copy(tmar = it) } }, Modifier.weight(1f))
                RentixNumberField("VM Defensor", input.defMv, { onUpdate { copy(defMv = it) } }, Modifier.weight(1f))
                RentixNumberField("CAO Def.", input.defCao, { onUpdate { copy(defCao = it) } }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RentixNumberField("Vida Def.", input.defLife, { onUpdate { copy(defLife = it) } }, Modifier.weight(1f))
                RentixNumberField("Costo Ret.", input.retP, { onUpdate { copy(retP = it) } }, Modifier.weight(1f))
                RentixNumberField("CAO Ret.", input.retCao, { onUpdate { copy(retCao = it) } }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("Salvamento Ret. ($)", input.retS, { onUpdate { copy(retS = it) } }, Modifier.weight(1f))
                RentixNumberField("Vida Ret. (años)", input.retN, { onUpdate { copy(retN = it) } }, Modifier.weight(1f))
            }
            KpiGrid(
                metrics = listOf(
                    KpiMetric("CAUE Defensor", "${Formatters.money(result.caueDefensor)}/a", KpiTone.WARNING),
                    KpiMetric("CAUE Retador", "${Formatters.money(result.caueRetador)}/a", KpiTone.POSITIVE)
                ),
                columns = 2
            )
            Text(
                text = "Decisión: ${result.replaceWinner} (ahorro anual ${Formatters.money(result.annualSavings)}).",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Emerald700
            )
        }

        SectionCard(title = "8.2 Razón Beneficio / Costo (B/C)", onHelpClick = onHelp) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("Inversión ($)", input.bcInv, { onUpdate { copy(bcInv = it) } }, Modifier.weight(1f))
                RentixNumberField("Beneficios/Año", input.bcBen, { onUpdate { copy(bcBen = it) } }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RentixNumberField("O&M/Año", input.bcOm, { onUpdate { copy(bcOm = it) } }, Modifier.weight(1f))
                RentixNumberField("Tasa (%)", input.bcI, { onUpdate { copy(bcI = it) } }, Modifier.weight(1f))
                RentixNumberField("Años (n)", input.bcN, { onUpdate { copy(bcN = it) } }, Modifier.weight(1f))
            }
            KpiGrid(
                metrics = listOf(
                    KpiMetric("B/C Convencional", Formatters.number(result.bcConv, 2), if (result.bcViable) KpiTone.POSITIVE else KpiTone.NEGATIVE),
                    KpiMetric("B/C Modificado", Formatters.number(result.bcMod, 2), KpiTone.ACCENT)
                ),
                columns = 2
            )
            Text(
                text = if (result.bcViable) "Proyecto viable (B/C ≥ 1.00)." else "Proyecto no viable (B/C < 1.00).",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = if (result.bcViable) Emerald700 else Rose700
            )
        }

        SectionCard(title = "Comparativa Visual CAUE y B/C", onHelpClick = onHelp) {
            BarChartView(
                labels = listOf("CAUE Def.", "CAUE Ret.", "VP Ben.", "Inv+O&M"),
                values = listOf(result.caueDefensor, result.caueRetador, result.vpBenefits, (input.bcInv.toDoubleOrNull() ?: 0.0) + result.vpOm),
                primaryLabel = "Monto ($)",
                primaryColor = Indigo600
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun U9AlternativesScreen(
    input: U9Input,
    result: U9Result,
    onUpdate: (U9Input.() -> U9Input) -> Unit,
    onAddAlt: () -> Unit,
    onRemoveAlt: (Int) -> Unit,
    onUpdateAlt: (Int, String, Double, Double) -> Unit,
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
            title = "Evaluación de Múltiples Alternativas",
            onPresetClick = onPreset,
            onHelpClick = onHelp
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RentixNumberField("TMAR (%)", input.tmar, { onUpdate { copy(tmar = it) } }, Modifier.weight(1f))
                RentixNumberField("Horizonte (a)", input.n, { onUpdate { copy(n = it) } }, Modifier.weight(1f))
                RentixNumberField("Presupuesto ($)", input.budget, { onUpdate { copy(budget = it) } }, Modifier.weight(1.2f))
            }

            result.alternatives.forEach { enriched ->
                val item = enriched.item
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RentixTextField(
                            label = "Alternativa",
                            value = item.name,
                            onValueChange = { newName -> onUpdateAlt(item.id, newName, item.inv, item.fne) },
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onRemoveAlt(item.id) },
                            enabled = input.alts.size > 2
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar alternativa", tint = Rose700)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RentixNumberField(
                            label = "Inversión ($)",
                            value = item.inv.toInt().toString(),
                            onValueChange = { v -> onUpdateAlt(item.id, item.name, v.toDoubleOrNull() ?: 0.0, item.fne) },
                            modifier = Modifier.weight(1f)
                        )
                        RentixNumberField(
                            label = "FNE/Año ($)",
                            value = item.fne.toInt().toString(),
                            onValueChange = { v -> onUpdateAlt(item.id, item.name, item.inv, v.toDoubleOrNull() ?: 0.0) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "VAN: ${Formatters.money(enriched.van)}  |  TIR: ${if (enriched.tirPct.isNaN()) "N/A" else Formatters.pct(enriched.tirPct)}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (enriched.van >= 0) Emerald700 else Rose700
                    )
                }
            }

            OutlinedButton(
                onClick = onAddAlt,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" Agregar Alternativa")
            }
        }

        SectionCard(title = "Mutuamente Excluyentes: Incremental", onHelpClick = onHelp) {
            result.incrementalSteps.forEach { step ->
                val (bg, border, fg) = if (step.accepted) Triple(Emerald50, Emerald100, Emerald700) else Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.onSurfaceVariant)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text("${step.challengerName} vs ${step.defenderName}", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "ΔInv: ${Formatters.money(step.deltaInv)} | ΔVAN: ${Formatters.money(step.deltaVan)} | ΔTIR: ${if (step.deltaTirPct.isNaN()) "N/A" else Formatters.pct(step.deltaTirPct)}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp
                    )
                    Text(
                        text = if (step.accepted) "→ Acepta incremento" else "→ Conserva campeona",
                        style = MaterialTheme.typography.labelSmall,
                        color = fg
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Navy900)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Seleccionada: ${result.bestExclusiveName} (VAN: ${Formatters.money(result.bestExclusiveVan)})",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
            }
        }

        SectionCard(title = "Independientes bajo Presupuesto", onHelpClick = onHelp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Indigo50)
                    .border(1.dp, Indigo100, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Cartera Óptima", style = MaterialTheme.typography.labelSmall, color = Indigo700)
                Text(result.budgetCombo.label, style = MaterialTheme.typography.titleSmall, color = Color(0xFF1E1B4B))
                Text(
                    text = "Inversión: ${Formatters.money(result.budgetCombo.totalInv)} | VAN Total: ${Formatters.money(result.budgetCombo.totalVan)}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun U10RiskScreen(
    input: U10Input,
    result: U10Result,
    onUpdate: (U10Input.() -> U10Input) -> Unit,
    onRerunMonteCarlo: () -> Unit,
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
            title = "Sensibilidad, PERT y Monte Carlo",
            onPresetClick = onPreset,
            onHelpClick = onHelp
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RentixNumberField("Inversión ($)", input.inv, { onUpdate { copy(inv = it) } }, Modifier.weight(1f))
                RentixNumberField("TMAR (%)", input.tmar, { onUpdate { copy(tmar = it) } }, Modifier.weight(1f))
                RentixNumberField("Años (n)", input.n, { onUpdate { copy(n = it) } }, Modifier.weight(1f))
            }
            Text("3 Estimaciones FNE Anual (PERT / Triangular):", style = MaterialTheme.typography.labelSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RentixNumberField("Pesimista (a)", input.pess, { onUpdate { copy(pess = it) } }, Modifier.weight(1f))
                RentixNumberField("Probable (m)", input.most, { onUpdate { copy(most = it) } }, Modifier.weight(1f))
                RentixNumberField("Optimista (b)", input.opt, { onUpdate { copy(opt = it) } }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("Sensibilidad (±%)", input.sensPct, { onUpdate { copy(sensPct = it) } }, Modifier.weight(1f))
                RentixDropdown(
                    label = "Iteraciones MC",
                    selectedLabel = Formatters.number(input.iters.toDouble(), 0),
                    options = listOf(1000 to "1,000", 3000 to "3,000", 5000 to "5,000"),
                    onSelect = { iters -> onUpdate { copy(iters = iters) } },
                    modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = onRerunMonteCarlo,
                colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("run_monte_carlo_button")
            ) {
                Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" Ejecutar Simulación Monte Carlo")
            }
        }

        SectionCard(title = "Resultados de Riesgo y Probabilidad", onHelpClick = onHelp) {
            KpiGrid(
                metrics = listOf(
                    KpiMetric("FNE PERT", Formatters.money(result.pertMean), KpiTone.NEUTRAL),
                    KpiMetric("VAN Promedio MC", Formatters.money(result.mcMeanVan), KpiTone.ACCENT),
                    KpiMetric("Prob. VAN > 0", Formatters.pct(result.probProfitPct, 1), if (result.probProfitPct >= 50) KpiTone.POSITIVE else KpiTone.NEGATIVE),
                    KpiMetric("Desv. Est. PERT", Formatters.money(result.pertStd), KpiTone.NEUTRAL)
                ),
                columns = 2
            )
            Text(
                text = "Rango P10–P90 del VAN: ${Formatters.money(result.p10)} a ${Formatters.money(result.p90)} · VAN PERT: ${Formatters.money(result.vanPert)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SectionCard(title = "Sensibilidad del VAN", onHelpClick = onHelp) {
            BarChartView(
                labels = result.sensitivityLabels,
                values = result.sensitivityValues,
                primaryLabel = "VAN ($)",
                useSemanticSignColors = true
            )
        }

        SectionCard(title = "Histograma VAN (Monte Carlo)", onHelpClick = onHelp) {
            BarChartView(
                labels = result.histogramLabels,
                values = result.histogramCounts.map { it.toDouble() },
                primaryLabel = "Frecuencia de Escenarios",
                primaryColor = Indigo600,
                formatAsMoney = false
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun AnexoFactorsScreen(
    input: AnexoInput,
    result: AnexoResult,
    onUpdate: (AnexoInput.() -> AnexoInput) -> Unit,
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
        SectionCard(title = "Calculadora Puntual de Factor", onHelpClick = onHelp) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("Tasa i (%)", input.iPct, { onUpdate { copy(iPct = it) } }, Modifier.weight(1f))
                RentixNumberField("Períodos Máx (n)", input.nMax, { onUpdate { copy(nMax = it) } }, Modifier.weight(1f))
            }
            RentixDropdown(
                label = "Factor a Evaluar",
                selectedLabel = input.factorType.label,
                options = FactorType.entries.map { it to it.label },
                onSelect = { f -> onUpdate { copy(factorType = f) } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RentixNumberField("Período puntual n", input.nPoint, { onUpdate { copy(nPoint = it) } }, Modifier.weight(1f))
                RentixNumberField("Monto Base ($)", input.amount, { onUpdate { copy(amount = it) } }, Modifier.weight(1f))
            }
            KpiGrid(
                metrics = listOf(
                    KpiMetric("Factor ${input.factorType.code}", Formatters.number(result.selectedFactorValue, 4), KpiTone.ACCENT),
                    KpiMetric("Resultado Convertido", Formatters.money(result.convertedAmount), KpiTone.POSITIVE)
                ),
                columns = 2
            )
        }

        SectionCard(title = "Tabla de Factores (${input.iPct}%)", onHelpClick = onHelp) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("n", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.5f))
                Text("F/P", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                Text("P/F", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                Text("F/A", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                Text("P/A", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            }
            HorizontalDivider()
            result.rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                    Text("${row.n}", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.5f))
                    Text(Formatters.number(row.fp, 4), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    Text(Formatters.number(row.pf, 4), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    Text(Formatters.number(row.fa, 4), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    Text(Formatters.number(row.pa, 4), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
