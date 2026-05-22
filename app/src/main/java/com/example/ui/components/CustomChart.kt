package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ProductionRow
import kotlin.math.E
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@Composable
fun MathOptimizationChart(
    sum: Double,
    optimalIntegerN: Int,
    selectedN: Int?,
    modifier: Modifier = Modifier
) {
    if (sum <= 0.0) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("Enter a positive sum to visualize", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return;
    }

    val textMeasurer = rememberTextMeasurer()
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    val peakLineColor = MaterialTheme.colorScheme.tertiary
    val optimalPointColor = Color(0xFF4CAF50) // Neon Green
    val selectedPointColor = MaterialTheme.colorScheme.secondary
    val labelColor = MaterialTheme.colorScheme.onSurface
    val surfaceColor = MaterialTheme.colorScheme.surface

    // Continuous function limits: x ranges from 1 to xMax
    val theoreticalN = sum / E
    val xMax = max(theoreticalN * 2.2, 10.0)
    val xMin = 1.0

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Product Curve: P(n) = (S/n)ⁿ",
            style = MaterialTheme.styleOf(fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            val width = size.width
            val height = size.height

            // Calculate ratios rather than absolute products to prevent overflow/dynamic range issues
            // Ratio = (S/x)^x / e^(S/e)
            val maxTheoreticalProduct = E.pow(sum / E)

            fun getRatio(x: Double): Double {
                if (x <= 0) return 0.0
                val prod = (sum / x).pow(x)
                return prod / maxTheoreticalProduct
            }

            // Map x (from xMin to xMax) to canvas pixel coordinate X
            fun mapX(x: Double): Float {
                val fraction = (x - xMin) / (xMax - xMin)
                return (fraction * width).toFloat()
            }

            // Map Ratio y (0.0 to 1.0) to canvas pixel coordinate Y (0 is top, height is bottom)
            fun mapY(ratio: Double): Float {
                val clampedRatio = min(max(ratio, 0.0), 1.0)
                return (height - clampedRatio * height).toFloat()
            }

            // Draw Y Grid lines (horizontal)
            for (i in 0..4) {
                val r = i / 4.0
                val py = mapY(r)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, py),
                    end = Offset(width, py),
                    strokeWidth = 1f
                )
            }

            // Draw X Grid lines & X-axis Labels
            val xStep = max(1.0, (xMax / 6.0).toInt().toDouble())
            var xVal = 1.0
            while (xVal <= xMax) {
                val px = mapX(xVal)
                drawLine(
                    color = gridColor,
                    start = Offset(px, 0f),
                    end = Offset(px, height),
                    strokeWidth = 1f
                )

                // Label
                val labelText = xVal.toInt().toString()
                val textLayoutResult = textMeasurer.measure(
                    text = labelText,
                    style = TextStyle(fontSize = 10.sp, color = labelColor.copy(alpha = 0.6f))
                )
                drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(px - textLayoutResult.size.width / 2, height + 4f)
                )

                xVal += xStep
            }

            // Plot the continuous ratio curve
            val points = mutableListOf<Offset>()
            val steps = 100
            for (i in 0..steps) {
                val x = xMin + (xMax - xMin) * (i.toDouble() / steps)
                val ratio = getRatio(x)
                points.add(Offset(mapX(x), mapY(ratio)))
            }

            // Draw Curve
            val path = Path().apply {
                if (points.isNotEmpty()) {
                    moveTo(points[0].x, points[0].y)
                    for (k in 1 until points.size) {
                        lineTo(points[k].x, points[k].y)
                    }
                }
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )

            // Draw Theoretical Continuous Peak Guide
            val theoreticalPeakX = mapX(theoreticalN)
            drawLine(
                color = peakLineColor,
                start = Offset(theoreticalPeakX, 0f),
                end = Offset(theoreticalPeakX, height),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )

            // Highlight continuous peak coordinates description
            val labelTextContin = "Continuous Peak: n ≈ ${String.format("%.2f", theoreticalN)}"
            val textLayoutContin = textMeasurer.measure(
                text = labelTextContin,
                style = TextStyle(fontSize = 10.sp, color = peakLineColor)
            )
            // Decide which side of the line to draw the text to avoid clipping
            val tx = if (theoreticalPeakX > width * 0.6f) {
                theoreticalPeakX - textLayoutContin.size.width - 10f
            } else {
                theoreticalPeakX + 10f
            }
            drawText(
                textLayoutResult = textLayoutContin,
                topLeft = Offset(tx, 10f)
            )

            // Draw Optimal Discrete Point
            val optX = optimalIntegerN.toDouble()
            val optRatio = getRatio(optX)
            val optPx = mapX(optX)
            val optPy = mapY(optRatio)

            drawCircle(
                color = optimalPointColor,
                radius = 12f,
                center = Offset(optPx, optPy)
            )
            drawCircle(
                color = surfaceColor,
                radius = 6f,
                center = Offset(optPx, optPy)
            )

            // Label the discrete best
            val labelTextBest = "Max Integer N ($optimalIntegerN)"
            val textLayoutBest = textMeasurer.measure(
                text = labelTextBest,
                style = TextStyle(fontSize = 10.sp, color = optimalPointColor)
            )
            drawText(
                textLayoutResult = textLayoutBest,
                topLeft = Offset(optPx - textLayoutBest.size.width / 2, optPy - textLayoutBest.size.height - 10f)
            )

            // Draw Selected / Custom Fixed N Point (if exists & different from optimal discrete)
            if (selectedN != null && selectedN != optimalIntegerN && selectedN.toDouble() <= xMax) {
                val selX = selectedN.toDouble()
                val selRatio = getRatio(selX)
                val selPx = mapX(selX)
                val selPy = mapY(selRatio)

                drawCircle(
                    color = selectedPointColor,
                    radius = 10f,
                    center = Offset(selPx, selPy)
                )
                drawCircle(
                    color = surfaceColor,
                    radius = 4f,
                    center = Offset(selPx, selPy)
                )

                val labelTextSel = "N = $selectedN"
                val textLayoutSel = textMeasurer.measure(
                    text = labelTextSel,
                    style = TextStyle(fontSize = 10.sp, color = selectedPointColor)
                )
                drawText(
                    textLayoutResult = textLayoutSel,
                    topLeft = Offset(selPx - textLayoutSel.size.width / 2, selPy + 8f)
                )
            }
        }

        // Color legend indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(lineColor, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Theoretical Curve", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(optimalPointColor, RoundedCornerShape(5.dp))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Optimal Partition", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(peakLineColor, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Peak Limit (S/e)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun EconomicsProductionChart(
    productionData: List<ProductionRow>,
    modifier: Modifier = Modifier
) {
    if (productionData.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("No product data to plot", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val textMeasurer = rememberTextMeasurer()

    // Colors
    val tpColor = Color(0xFF4CAF50) // Green for TP
    val apColor = Color(0xFFFFC107) // Amber for AP
    val mpColor = Color(0xFFE91E63) // Pink/Red for MP

    val s1Shade = Color(0xFF4CAF50).copy(alpha = 0.08f) // Stage 1 (green tint)
    val s2Shade = Color(0xFF2196F3).copy(alpha = 0.08f) // Stage 2 (blue tint)
    val s3Shade = Color(0xFFE91E63).copy(alpha = 0.08f) // Stage 3 (red/rose tint)

    val labelColor = MaterialTheme.colorScheme.onSurface
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Total, Average, & Marginal Product Curves",
            style = MaterialTheme.styleOf(fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            val width = size.width
            val height = size.height

            // Calculate Ranges
            val xMin = 0
            val xMax = productionData.maxOf { it.labor }

            val maxTp = productionData.maxOf { it.totalProduct }
            val minMp = productionData.minOf { it.marginalProduct }
            val maxApOrMp = max(productionData.maxOf { it.averageProduct }, productionData.maxOf { it.marginalProduct })

            // The Y scale must cover from minMp (if negative) to maxTp.
            // But TP is typically much bigger than AP and MP. Often plotted on secondary axis,
            // or we scale AP/MP up, or we plot them together.
            // Let's plot TP with its own scale or use a comfortable scale that displays both nicely.
            // To make it incredibly descriptive, we can scale TP independently from AP/MP,
            // or scale AP/MP by 4x to overlay them nicely, OR plot them with a normalized Y.
            // Standard economics charts scale TP on the Left Y axis, and AP/MP on the Right Y axis.
            // Since they share the same Canvas, we can scale AP/MP up by a multiplier of:
            val apMpMultiplier = if (maxApOrMp > 0) (maxTp * 0.7) / maxApOrMp else 1.0

            val yMax = maxTp * 1.1
            val yMin = if (minMp < 0.0) minMp * apMpMultiplier * 1.2 else 0.0

            fun mapX(x: Int): Float {
                if (xMax == 0) return 0f
                return (x.toFloat() / xMax) * width
            }

            fun mapY(y: Double): Float {
                val yRange = yMax - yMin
                if (yRange == 0.0) return height / 2f
                val fraction = (y - yMin) / yRange
                return (height - fraction * height).toFloat()
            }

            // 1. Draw Background Shading for Production Stages
            // Find transitions: Stage 1 ends where AP is max. Stage 2 ends where TP is max.
            val stage1Rows = productionData.filter { it.stage == "Stage 1" }
            val stage2Rows = productionData.filter { it.stage == "Stage 2" }
            
            val s1EndX = if (stage1Rows.isNotEmpty()) mapX(stage1Rows.maxOf { it.labor }) else 0f
            val s2EndX = if (stage2Rows.isNotEmpty()) mapX(stage2Rows.maxOf { it.labor }) else s1EndX

            // Stage 1 Shading
            if (s1EndX > 0) {
                drawRect(
                    color = s1Shade,
                    topLeft = Offset(0f, 0f),
                    size = Size(s1EndX, height)
                )
            }
            // Stage 2 Shading
            if (s2EndX > s1EndX) {
                drawRect(
                    color = s2Shade,
                    topLeft = Offset(s1EndX, 0f),
                    size = Size(s2EndX - s1EndX, height)
                )
            }
            // Stage 3 Shading
            if (width > s2EndX) {
                drawRect(
                    color = s3Shade,
                    topLeft = Offset(s2EndX, 0f),
                    size = Size(width - s2EndX, height)
                )
            }

            // Draw horizontal zero line
            val yZero = mapY(0.0)
            drawLine(
                color = labelColor.copy(alpha = 0.5f),
                start = Offset(0f, yZero),
                end = Offset(width, yZero),
                strokeWidth = 2f
            )

            // Draw stage boundary dashed lines
            if (s1EndX > 0) {
                drawLine(
                    color = labelColor.copy(alpha = 0.25f),
                    start = Offset(s1EndX, 0f),
                    end = Offset(s1EndX, height),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                )
                // Stage 1 Title
                val info1 = textMeasurer.measure("Stage I", TextStyle(fontSize = 11.sp, color = labelColor.copy(alpha = 0.4f)))
                drawText(info1, topLeft = Offset(max(0f, s1EndX / 2 - info1.size.width / 2), 10f))
            }
            if (s2EndX > s1EndX) {
                drawLine(
                    color = labelColor.copy(alpha = 0.25f),
                    start = Offset(s2EndX, 0f),
                    end = Offset(s2EndX, height),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                )
                // Stage 2 Title
                val info2 = textMeasurer.measure("Stage II", TextStyle(fontSize = 11.sp, color = labelColor.copy(alpha = 0.4f)))
                drawText(info2, topLeft = Offset(s1EndX + (s2EndX - s1EndX) / 2 - info2.size.width / 2, 10f))
            }
            if (width > s2EndX) {
                // Stage 3 Title
                val info3 = textMeasurer.measure("Stage III", TextStyle(fontSize = 11.sp, color = labelColor.copy(alpha = 0.4f)))
                drawText(info3, topLeft = Offset(s2EndX + (width - s2EndX) / 2 - info3.size.width / 2, 10f))
            }

            // Draw X-axis tick labels
            for (row in productionData) {
                val px = mapX(row.labor)
                drawLine(
                    color = gridColor,
                    start = Offset(px, 0f),
                    end = Offset(px, height),
                    strokeWidth = 1f
                )

                if (row.labor % 2 == 0 || row.labor == xMax) {
                    val labelText = row.labor.toString()
                    val textLayoutResult = textMeasurer.measure(
                        text = labelText,
                        style = TextStyle(fontSize = 10.sp, color = labelColor.copy(alpha = 0.6f))
                    )
                    drawText(
                        textLayoutResult = textLayoutResult,
                        topLeft = Offset(px - textLayoutResult.size.width / 2, height + 4f)
                    )
                }
            }

            // Plot curves paths
            val tpPath = Path()
            val apPath = Path()
            val mpPath = Path()

            productionData.forEachIndexed { i, row ->
                val px = mapX(row.labor)
                val pyTp = mapY(row.totalProduct)
                val pyAp = mapY(row.averageProduct * apMpMultiplier)
                val pyMp = mapY(row.marginalProduct * apMpMultiplier)

                if (i == 0) {
                    tpPath.moveTo(px, pyTp)
                    apPath.moveTo(px, pyAp)
                    mpPath.moveTo(px, pyMp)
                } else {
                    tpPath.lineTo(px, pyTp)
                    apPath.lineTo(px, pyAp)
                    mpPath.lineTo(px, pyMp)
                }
            }

            // Draw Paths
            drawPath(path = tpPath, color = tpColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
            drawPath(path = apPath, color = apColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
            drawPath(path = mpPath, color = mpColor, style = Stroke(width = 4f, cap = StrokeCap.Round))

            // Highlight crucial intersecting points
            // 1. Intersection of AP and MP (where Stage 1 transition is defined)
            val transitionRow = productionData.find { it.labor == stage1Rows.maxByOrNull { r -> r.labor }?.labor }
            if (transitionRow != null) {
                val tx = mapX(transitionRow.labor)
                val ty = mapY(transitionRow.averageProduct * apMpMultiplier)
                drawCircle(color = apColor, radius = 6f, center = Offset(tx, ty))
                drawCircle(color = mpColor, radius = 3f, center = Offset(tx, ty))
            }

            // 2. MP = 0 point (boundary of Stage 2 and Stage 3)
            val mpZeroRow = productionData.find { it.labor == stage2Rows.maxByOrNull { r -> r.labor }?.labor }
            if (mpZeroRow != null) {
                val zx = mapX(mpZeroRow.labor)
                val zy = mapY(0.0)
                drawCircle(color = mpColor, radius = 6f, center = Offset(zx, zy))
            }
        }

        // Legends
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp, 3.dp).background(tpColor))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Total Product (TP)", fontSize = 11.sp, color = labelColor)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp, 3.dp).background(apColor))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Average Product (AP) × scaled", fontSize = 11.sp, color = labelColor)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp, 3.dp).background(mpColor))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Marginal Product (MP) × scaled", fontSize = 11.sp, color = labelColor)
            }
        }
    }
}

// Utility extension for getting theme styled colors directly
private fun MaterialTheme.styleOf(fontSize: androidx.compose.ui.unit.TextUnit, color: Color) = TextStyle(
    fontSize = fontSize,
    color = color
)
