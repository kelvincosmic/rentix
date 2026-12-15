package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.finance.Formatters
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Rose600
import kotlin.math.max
import kotlin.math.min

@Composable
fun ChartLegendRow(items: List<Pair<String, Color>>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (label, color) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LineChartView(
    labels: List<String>,
    seriesA: List<Double>,
    seriesB: List<Double> = emptyList(),
    labelA: String,
    labelB: String = "",
    colorA: Color = Emerald500,
    colorB: Color = Indigo600,
    modifier: Modifier = Modifier
) {
    if (seriesA.isEmpty()) return
    val allVals = seriesA + seriesB
    val rawMin = allVals.minOrNull() ?: 0.0
    val rawMax = allVals.maxOrNull() ?: 1.0
    val minVal = min(rawMin, 0.0)
    val maxVal = max(rawMax, if (rawMax == minVal) minVal + 1.0 else rawMax)
    val range = (maxVal - minVal).takeIf { it > 1e-9 } ?: 1.0

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val legend = buildList {
            add(labelA to colorA)
            if (seriesB.isNotEmpty() && labelB.isNotBlank()) add(labelB to colorB)
        }
        ChartLegendRow(legend)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(vertical = 8.dp)) {
                val w = size.width
                val h = size.height
                val gridColor = Color(0xFFE2E8F0)

                // Horizontal grid lines & zero line
                for (step in 0..3) {
                    val y = h * (step / 3f)
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
                }
                if (minVal < 0 && maxVal > 0) {
                    val zeroY = (h - ((0.0 - minVal) / range) * h).toFloat()
                    drawLine(Color(0xFF94A3B8), Offset(0f, zeroY), Offset(w, zeroY), strokeWidth = 1.5.dp.toPx())
                }

                fun pointsFor(data: List<Double>): List<Offset> {
                    if (data.size == 1) {
                        val y = (h - ((data[0] - minVal) / range) * h).toFloat()
                        return listOf(Offset(w / 2f, y))
                    }
                    return data.mapIndexed { idx, v ->
                        val x = (idx.toFloat() / (data.size - 1)) * w
                        val y = (h - ((v - minVal) / range) * h).toFloat()
                        Offset(x, y)
                    }
                }

                val ptsA = pointsFor(seriesA)
                if (ptsA.size >= 2) {
                    val fillPath = Path().apply {
                        moveTo(ptsA.first().x, h)
                        ptsA.forEach { lineTo(it.x, it.y) }
                        lineTo(ptsA.last().x, h)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(colorA.copy(alpha = 0.25f), colorA.copy(alpha = 0.02f))
                        )
                    )
                    val linePath = Path().apply {
                        moveTo(ptsA.first().x, ptsA.first().y)
                        ptsA.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = linePath,
                        color = colorA,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                ptsA.forEach { pt ->
                    drawCircle(colorA, radius = 3.5.dp.toPx(), center = pt)
                }

                if (seriesB.isNotEmpty()) {
                    val ptsB = pointsFor(seriesB)
                    if (ptsB.size >= 2) {
                        val linePathB = Path().apply {
                            moveTo(ptsB.first().x, ptsB.first().y)
                            ptsB.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = linePathB,
                            color = colorB,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
        }

        if (labels.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(labels.first(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (labels.size > 2) {
                    Text(labels[labels.size / 2], style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(labels.last(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Mín: ${Formatters.money(rawMin)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Máx: ${Formatters.money(rawMax)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun BarChartView(
    labels: List<String>,
    values: List<Double>,
    secondaryValues: List<Double> = emptyList(),
    primaryLabel: String,
    secondaryLabel: String = "",
    primaryColor: Color = Emerald500,
    secondaryColor: Color = Indigo600,
    stacked: Boolean = false,
    useSemanticSignColors: Boolean = false,
    formatAsMoney: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (values.isEmpty()) return

    val combinedTotals = if (stacked && secondaryValues.isNotEmpty()) {
        values.indices.map { i -> values[i] + secondaryValues.getOrElse(i) { 0.0 } }
    } else {
        values + secondaryValues
    }
    val rawMin = combinedTotals.minOrNull() ?: 0.0
    val rawMax = combinedTotals.maxOrNull() ?: 1.0
    val minVal = min(rawMin, 0.0)
    val maxVal = max(rawMax, if (rawMax == minVal) minVal + 1.0 else rawMax)
    val range = (maxVal - minVal).takeIf { it > 1e-9 } ?: 1.0

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val legend = buildList {
            add(primaryLabel to primaryColor)
            if (secondaryValues.isNotEmpty() && secondaryLabel.isNotBlank()) add(secondaryLabel to secondaryColor)
        }
        ChartLegendRow(legend)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .padding(vertical = 8.dp)
        ) {
            val w = size.width
            val h = size.height
            val zeroY = (h - ((0.0 - minVal) / range) * h).toFloat()
            drawLine(Color(0xFF94A3B8), Offset(0f, zeroY), Offset(w, zeroY), strokeWidth = 1.2.dp.toPx())

            val count = values.size
            val slotW = w / count.coerceAtLeast(1)

            for (i in 0 until count) {
                val v1 = values[i]
                if (stacked && secondaryValues.isNotEmpty()) {
                    val v2 = secondaryValues.getOrElse(i) { 0.0 }
                    val barW = (slotW * 0.64f).coerceAtLeast(4f)
                    val left = i * slotW + (slotW - barW) / 2f
                    val h1 = ((v1 / range) * h).toFloat().coerceAtLeast(0f)
                    val h2 = ((v2 / range) * h).toFloat().coerceAtLeast(0f)
                    drawRect(
                        color = primaryColor,
                        topLeft = Offset(left, zeroY - h1),
                        size = Size(barW, h1)
                    )
                    drawRect(
                        color = secondaryColor,
                        topLeft = Offset(left, zeroY - h1 - h2),
                        size = Size(barW, h2)
                    )
                } else if (secondaryValues.isNotEmpty()) {
                    val v2 = secondaryValues.getOrElse(i) { 0.0 }
                    val barW = (slotW * 0.34f).coerceAtLeast(3f)
                    val left1 = i * slotW + slotW * 0.14f
                    val left2 = left1 + barW + 2.dp.toPx()

                    fun drawSignedBar(left: Float, valNum: Double, col: Color) {
                        val yVal = (h - ((valNum - minVal) / range) * h).toFloat()
                        val top = min(zeroY, yVal)
                        val barH = kotlin.math.abs(zeroY - yVal).coerceAtLeast(2f)
                        drawRect(color = col, topLeft = Offset(left, top), size = Size(barW, barH))
                    }
                    drawSignedBar(left1, v1, primaryColor)
                    drawSignedBar(left2, v2, secondaryColor)
                } else {
                    val barW = (slotW * 0.6f).coerceAtLeast(4f)
                    val left = i * slotW + (slotW - barW) / 2f
                    val yVal = (h - ((v1 - minVal) / range) * h).toFloat()
                    val top = min(zeroY, yVal)
                    val barH = kotlin.math.abs(zeroY - yVal).coerceAtLeast(2f)
                    val barColor = if (useSemanticSignColors) {
                        if (v1 >= 0) Emerald500 else Rose600
                    } else {
                        primaryColor
                    }
                    drawRect(color = barColor, topLeft = Offset(left, top), size = Size(barW, barH))
                }
            }
        }

        if (labels.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(labels.first(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                if (labels.size > 2) {
                    Text(labels[labels.size / 2], style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                Text(labels.last(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
        val minTxt = if (formatAsMoney) Formatters.money(rawMin) else Formatters.number(rawMin, 0)
        val maxTxt = if (formatAsMoney) Formatters.money(rawMax) else Formatters.number(rawMax, 0)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Mín: $minTxt", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Máx: $maxTxt", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ComboFlowChartView(
    labels: List<String>,
    barFlows: List<Double>,
    lineCumulative: List<Double>,
    modifier: Modifier = Modifier
) {
    if (barFlows.isEmpty() || lineCumulative.isEmpty()) return
    val all = barFlows + lineCumulative
    val rawMin = all.minOrNull() ?: 0.0
    val rawMax = all.maxOrNull() ?: 1.0
    val minVal = min(rawMin, 0.0)
    val maxVal = max(rawMax, if (rawMax == minVal) minVal + 1.0 else rawMax)
    val range = (maxVal - minVal).takeIf { it > 1e-9 } ?: 1.0

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChartLegendRow(
            listOf(
                "Flujo Anual ($)" to Emerald500,
                "Flujo Acumulado ($)" to Indigo600
            )
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(vertical = 8.dp)
        ) {
            val w = size.width
            val h = size.height
            val zeroY = (h - ((0.0 - minVal) / range) * h).toFloat()
            drawLine(Color(0xFF94A3B8), Offset(0f, zeroY), Offset(w, zeroY), strokeWidth = 1.2.dp.toPx())

            val count = barFlows.size
            val slotW = w / count.coerceAtLeast(1)
            val barW = (slotW * 0.52f).coerceAtLeast(4f)

            val linePoints = mutableListOf<Offset>()
            for (i in 0 until count) {
                val barV = barFlows[i]
                val yBar = (h - ((barV - minVal) / range) * h).toFloat()
                val top = min(zeroY, yBar)
                val barH = kotlin.math.abs(zeroY - yBar).coerceAtLeast(2f)
                val left = i * slotW + (slotW - barW) / 2f
                drawRect(
                    color = if (barV >= 0) Emerald500.copy(alpha = 0.85f) else Rose600.copy(alpha = 0.85f),
                    topLeft = Offset(left, top),
                    size = Size(barW, barH)
                )

                val cumV = lineCumulative.getOrElse(i) { 0.0 }
                val yCum = (h - ((cumV - minVal) / range) * h).toFloat()
                linePoints.add(Offset(i * slotW + slotW / 2f, yCum))
            }

            if (linePoints.size >= 2) {
                val path = Path().apply {
                    moveTo(linePoints.first().x, linePoints.first().y)
                    linePoints.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path = path,
                    color = Indigo600,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            linePoints.forEach { pt ->
                drawCircle(color = Indigo600, radius = 4.dp.toPx(), center = pt)
            }
        }

        if (labels.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(labels.first(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (labels.size > 2) {
                    Text(labels[labels.size / 2], style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(labels.last(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
