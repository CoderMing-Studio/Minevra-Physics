package com.minevra.physics.ui

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.physics.model.ChartConfig
import com.minevra.physics.model.fmt
import kotlin.math.abs

@Composable
fun LiveChartView(chart: ChartConfig, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    val pal = colors.toCanvasPalette()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = chart.title, color = colors.text, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                chart.series.forEach { s ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(pal.seriesColor(s.colorIndex))
                        )
                        Text(text = s.label, color = colors.textMuted, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            val allPts = chart.series.flatMap { it.points }
            if (allPts.isEmpty()) return@Canvas

            val padL = 44f
            val padR = 12f
            val padT = 10f
            val padB = 24f
            val plotW = (size.width - padL - padR).coerceAtLeast(10f)
            val plotH = (size.height - padT - padB).coerceAtLeast(10f)

            var minX = allPts.minOf { it.x }
            var maxX = allPts.maxOf { it.x }
            var minY = allPts.minOf { it.y }
            var maxY = allPts.maxOf { it.y }
            if (abs(maxX - minX) < 1e-9) { minX -= 1.0; maxX += 1.0 }
            if (abs(maxY - minY) < 1e-9) { minY -= 1.0; maxY += 1.0 }

            // Grid lines
            for (i in 0..3) {
                val fy = padT + plotH * i / 3f
                drawLine(pal.grid, Offset(padL, fy), Offset(padL + plotW, fy), strokeWidth = 1f)
                val yVal = maxY - (maxY - minY) * i / 3.0
                drawLabel(fmt(yVal, 1), padL - 6f, fy + 4f, pal.muted, 20f, Paint.Align.RIGHT, mono = true)
            }
            drawLine(pal.axis, Offset(padL, padT), Offset(padL, padT + plotH), strokeWidth = 1.5f)
            drawLine(pal.axis, Offset(padL, padT + plotH), Offset(padL + plotW, padT + plotH), strokeWidth = 1.5f)

            drawLabel(chart.xLabel, padL + plotW, padT + plotH + 20f, pal.muted, 20f, Paint.Align.RIGHT)

            if (chart.isBar) {
                val first = chart.series.firstOrNull() ?: return@Canvas
                val n = first.points.size.coerceAtLeast(1)
                val bw = (plotW / n) * 0.7f
                first.points.forEachIndexed { idx, pt ->
                    val bx = padL + (idx + 0.15f) * (plotW / n)
                    val normY = ((pt.y - minY) / (maxY - minY)).coerceIn(0.0, 1.0).toFloat()
                    val bh = normY * plotH
                    drawRect(
                        color = pal.seriesColor(first.colorIndex),
                        topLeft = Offset(bx, padT + plotH - bh),
                        size = Size(bw, bh)
                    )
                }
            } else {
                chart.series.forEach { s ->
                    if (s.points.size < 2) return@forEach
                    val path = Path()
                    s.points.forEachIndexed { idx, pt ->
                        val sx = padL + ((pt.x - minX) / (maxX - minX)).toFloat() * plotW
                        val sy = padT + plotH - ((pt.y - minY) / (maxY - minY)).toFloat() * plotH
                        if (idx == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
                    }
                    drawPath(
                        path = path,
                        color = pal.seriesColor(s.colorIndex),
                        style = Stroke(
                            width = 2.4f,
                            pathEffect = if (s.dashed) PathEffect.dashPathEffect(floatArrayOf(8f, 6f)) else null
                        )
                    )
                }
            }
        }
    }
}
