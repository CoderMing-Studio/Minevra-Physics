package com.minevra.physics.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.minevra.physics.model.CanvasPalette
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Density-normalized scale factor: 1f on mdpi, ~2.75–3.0f on modern Android phones */
val DrawScope.dpPx: Float get() = density.coerceIn(1f, 4f)

/** Crisp dual-weight engineering schematic grid (minor + major lines + outer technical frame) */
fun DrawScope.drawGrid(pal: CanvasPalette, step: Float = 20f) {
    val d = dpPx
    drawRect(color = pal.bg, size = size)
    val minorStep = (step * d).coerceAtLeast(24f)
    val minorCol = pal.grid.copy(alpha = if (pal.isDark) 0.55f else 0.70f)
    val majorCol = pal.grid.copy(alpha = if (pal.isDark) 1.0f else 1.0f)

    var i = 1
    var x = minorStep
    while (x < size.width) {
        val major = i % 4 == 0
        drawLine(
            color = if (major) majorCol else minorCol,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = if (major) 1.2f * d * 0.55f else 0.8f * d * 0.5f
        )
        x += minorStep
        i++
    }
    var j = 1
    var y = minorStep
    while (y < size.height) {
        val major = j % 4 == 0
        drawLine(
            color = if (major) majorCol else minorCol,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = if (major) 1.2f * d * 0.55f else 0.8f * d * 0.5f
        )
        y += minorStep
        j++
    }
}

fun DrawScope.drawAxes(pal: CanvasPalette, originX: Float, originY: Float) {
    val w = (1.4f * dpPx).coerceAtLeast(2f)
    drawLine(pal.axis, Offset(0f, originY), Offset(size.width, originY), strokeWidth = w)
    drawLine(pal.axis, Offset(originX, 0f), Offset(originX, size.height), strokeWidth = w)
}

/** Crisp schematic coordinate axes with arrowheads, tick marks, and axis labels */
fun DrawScope.drawSchematicAxes(
    pal: CanvasPalette,
    originX: Float,
    originY: Float,
    xMax: Float = size.width - 14f * dpPx,
    yTop: Float = 16f * dpPx,
    xLabel: String = "x",
    yLabel: String = "y"
) {
    val d = dpPx
    drawArrow(Offset(originX, originY), Offset(xMax, originY), pal.axis, strokeWidth = 1.7f * d, headSize = 7f * d, alreadyScaled = true)
    drawArrow(Offset(originX, originY), Offset(originX, yTop), pal.axis, strokeWidth = 1.7f * d, headSize = 7f * d, alreadyScaled = true)
    drawLabel(xLabel, xMax - 2f * d, originY + 14f * d, pal.muted, 11f * d, Paint.Align.RIGHT, mono = true, alreadyScaled = true)
    drawLabel(yLabel, originX + 8f * d, yTop + 10f * d, pal.muted, 11f * d, Paint.Align.LEFT, mono = true, alreadyScaled = true)
}

/** Crisp geometric angle arc with degree label */
fun DrawScope.drawAngleArc(
    center: Offset,
    radiusDp: Float,
    startAngleDeg: Float,
    sweepAngleDeg: Float,
    color: Color,
    label: String = ""
) {
    val d = dpPx
    val r = radiusDp * d
    drawArc(
        color = color.copy(alpha = 0.20f),
        startAngle = startAngleDeg,
        sweepAngle = sweepAngleDeg,
        useCenter = true,
        topLeft = Offset(center.x - r, center.y - r),
        size = Size(r * 2f, r * 2f)
    )
    drawArc(
        color = color,
        startAngle = startAngleDeg,
        sweepAngle = sweepAngleDeg,
        useCenter = false,
        topLeft = Offset(center.x - r, center.y - r),
        size = Size(r * 2f, r * 2f),
        style = Stroke(1.5f * d)
    )
    if (label.isNotEmpty()) {
        val midRad = Math.toRadians((startAngleDeg + sweepAngleDeg * 0.5f).toDouble())
        val lx = center.x + (cos(midRad) * (r + 12f * d)).toFloat()
        val ly = center.y + (sin(midRad) * (r + 12f * d)).toFloat() + 4f * d
        drawLabel(label, lx, ly, color, 10.5f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
    }
}

/** Clean translucent technical badge pill behind text labels so labels are always sharp */
fun DrawScope.drawCanvasTag(
    text: String,
    x: Float,
    y: Float,
    textColor: Color,
    pal: CanvasPalette,
    align: Paint.Align = Paint.Align.LEFT
) {
    val d = dpPx
    val clean = sanitizeCanvasText(text)
    val fontSize = 10.5f * d
    val padX = 6f * d
    val padY = 3.5f * d
    val approxW = clean.length * fontSize * 0.58f + padX * 2f
    val boxH = fontSize + padY * 2f
    val left = when (align) {
        Paint.Align.CENTER -> x - approxW / 2f
        Paint.Align.RIGHT -> x - approxW
        else -> x
    }.coerceIn(4f * d, (size.width - approxW - 4f * d).coerceAtLeast(4f * d))
    val top = (y - boxH * 0.72f).coerceIn(4f * d, (size.height - boxH - 4f * d).coerceAtLeast(4f * d))

    drawRoundRect(
        color = pal.surface.copy(alpha = 0.88f),
        topLeft = Offset(left, top),
        size = Size(approxW, boxH),
        cornerRadius = CornerRadius(5f * d, 5f * d)
    )
    drawRoundRect(
        color = textColor.copy(alpha = 0.45f),
        topLeft = Offset(left, top),
        size = Size(approxW, boxH),
        cornerRadius = CornerRadius(5f * d, 5f * d),
        style = Stroke(1f * d)
    )
    drawLabel(clean, left + approxW / 2f, top + boxH - padY - 1.5f * d, textColor, fontSize, Paint.Align.CENTER, mono = true, alreadyScaled = true)
}

fun DrawScope.drawArrow(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float = 2.5f,
    headSize: Float = 10f,
    alreadyScaled: Boolean = false
) {
    val scale = if (alreadyScaled) 1f else (dpPx / 1.35f).coerceAtLeast(1f)
    val sw = strokeWidth * scale
    val hs = headSize * scale
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = sqrt(dx * dx + dy * dy)
    if (len < 2f) return
    drawLine(color, start, end, strokeWidth = sw, cap = StrokeCap.Round)
    val ang = atan2(dy, dx)
    val a1 = ang + 2.58f
    val a2 = ang - 2.58f
    val p = Path().apply {
        moveTo(end.x, end.y)
        lineTo(end.x + cos(a1) * hs, end.y + sin(a1) * hs)
        lineTo(end.x + cos(a2) * hs, end.y + sin(a2) * hs)
        close()
    }
    drawPath(p, color)
}

fun DrawScope.drawDashedLine(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float = 1.5f,
    dash: Float = 8f,
    gap: Float = 6f,
    alreadyScaled: Boolean = false
) {
    val scale = if (alreadyScaled) 1f else (dpPx / 1.35f).coerceAtLeast(1f)
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth * scale,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash * scale, gap * scale), 0f)
    )
}

fun DrawScope.drawSpring(
    start: Offset,
    end: Offset,
    coils: Int,
    amplitude: Float,
    color: Color,
    strokeWidth: Float = 2.2f,
    alreadyScaled: Boolean = false
) {
    val scale = if (alreadyScaled) 1f else (dpPx / 1.35f).coerceAtLeast(1f)
    val sw = strokeWidth * scale
    val amp = amplitude * scale
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    val nx = -uy
    val ny = ux
    val lead = (len * 0.12f).coerceAtMost(14f * dpPx)
    val body = (len - 2f * lead).coerceAtLeast(4f)
    val path = Path().apply {
        moveTo(start.x, start.y)
        lineTo(start.x + ux * lead, start.y + uy * lead)
        val steps = coils * 2
        for (i in 1..steps) {
            val t = i.toFloat() / steps
            val side = if (i % 2 == 1) 1f else -1f
            val px = start.x + ux * (lead + body * t) + nx * amp * side
            val py = start.y + uy * (lead + body * t) + ny * amp * side
            lineTo(px, py)
        }
        lineTo(end.x, end.y)
    }
    drawPath(path, color, style = Stroke(width = sw, cap = StrokeCap.Round))
}

fun DrawScope.drawLabel(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    textSizePx: Float = 24f,
    align: Paint.Align = Paint.Align.LEFT,
    mono: Boolean = false,
    alreadyScaled: Boolean = false
) {
    val finalSize = if (alreadyScaled) textSizePx else (textSizePx * (dpPx / 1.75f).coerceIn(1f, 1.85f))
    drawIntoCanvas { canvas ->
        val paint = Paint().apply {
            isAntiAlias = true
            this.color = color.toArgb()
            this.textSize = finalSize
            this.textAlign = align
            this.typeface = if (mono) Typeface.MONOSPACE else Typeface.SANS_SERIF
        }
        canvas.nativeCanvas.drawText(sanitizeCanvasText(text), x, y, paint)
    }
}

data class Vec3(val x: Double, val y: Double, val z: Double)

data class ProjectedPoint(val x: Float, val y: Float, val depth: Double)

fun project3D(
    p: Vec3,
    yaw: Double,
    pitch: Double,
    cx: Float,
    cy: Float,
    scale: Float,
    fov: Double = 6.0
): ProjectedPoint {
    val cyaw = cos(yaw)
    val syaw = sin(yaw)
    val cpitch = cos(pitch)
    val spitch = sin(pitch)

    val x1 = p.x * cyaw - p.z * syaw
    val z1 = p.x * syaw + p.z * cyaw
    val y2 = p.y * cpitch - z1 * spitch
    val z2 = p.y * spitch + z1 * cpitch

    val denom = (fov + z2).coerceAtLeast(1.2)
    val persp = fov / denom
    return ProjectedPoint(
        x = cx + (x1 * persp * scale).toFloat(),
        y = cy - (y2 * persp * scale).toFloat(),
        depth = z2
    )
}

fun wavelengthToColor(nm: Double): Color {
    val w = nm.coerceIn(380.0, 750.0)
    val r: Double
    val g: Double
    val b: Double
    when {
        w < 440 -> { r = -(w - 440) / 60.0; g = 0.0; b = 1.0 }
        w < 490 -> { r = 0.0; g = (w - 440) / 50.0; b = 1.0 }
        w < 510 -> { r = 0.0; g = 1.0; b = -(w - 510) / 20.0 }
        w < 580 -> { r = (w - 510) / 70.0; g = 1.0; b = 0.0 }
        w < 645 -> { r = 1.0; g = -(w - 645) / 65.0; b = 0.0 }
        else -> { r = 1.0; g = 0.0; b = 0.0 }
    }
    return Color(r.toFloat().coerceIn(0f, 1f), g.toFloat().coerceIn(0f, 1f), b.toFloat().coerceIn(0f, 1f))
}

fun heatColor(t: Double): Color {
    val c = t.coerceIn(0.0, 1.0)
    return when {
        c < 0.33 -> {
            val u = (c / 0.33).toFloat()
            Color(0.18f + 0.48f * u, 0.08f + 0.12f * u, 0.38f + 0.45f * u)
        }
        c < 0.66 -> {
            val u = ((c - 0.33) / 0.33).toFloat()
            Color(0.66f - 0.45f * u, 0.20f + 0.58f * u, 0.83f - 0.45f * u)
        }
        else -> {
            val u = ((c - 0.66) / 0.34).toFloat()
            Color(0.21f + 0.75f * u, 0.78f + 0.18f * u, 0.38f - 0.25f * u)
        }
    }
}
