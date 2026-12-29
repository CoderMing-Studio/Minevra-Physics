package com.minevra.physics.ui

import android.graphics.Paint
import android.graphics.Typeface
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

fun DrawScope.drawGrid(pal: CanvasPalette, step: Float = 44f) {
    drawRect(color = pal.bg, size = size)
    var x = step
    while (x < size.width) {
        drawLine(pal.grid, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += step
    }
    var y = step
    while (y < size.height) {
        drawLine(pal.grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
}

fun DrawScope.drawAxes(pal: CanvasPalette, originX: Float, originY: Float) {
    drawLine(pal.axis, Offset(0f, originY), Offset(size.width, originY), strokeWidth = 1.5f)
    drawLine(pal.axis, Offset(originX, 0f), Offset(originX, size.height), strokeWidth = 1.5f)
}

fun DrawScope.drawArrow(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float = 2.5f,
    headSize: Float = 10f
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = sqrt(dx * dx + dy * dy)
    if (len < 2f) return
    drawLine(color, start, end, strokeWidth = strokeWidth, cap = StrokeCap.Round)
    val ang = atan2(dy, dx)
    val a1 = ang + 2.55f
    val a2 = ang - 2.55f
    val p = Path().apply {
        moveTo(end.x, end.y)
        lineTo(end.x + cos(a1) * headSize, end.y + sin(a1) * headSize)
        lineTo(end.x + cos(a2) * headSize, end.y + sin(a2) * headSize)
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
    gap: Float = 6f
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, gap), 0f)
    )
}

fun DrawScope.drawSpring(
    start: Offset,
    end: Offset,
    coils: Int,
    amplitude: Float,
    color: Color,
    strokeWidth: Float = 2.2f
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    val nx = -uy
    val ny = ux
    val lead = (len * 0.12f).coerceAtMost(18f)
    val body = (len - 2f * lead).coerceAtLeast(4f)
    val path = Path().apply {
        moveTo(start.x, start.y)
        lineTo(start.x + ux * lead, start.y + uy * lead)
        val steps = coils * 2
        for (i in 1..steps) {
            val t = i.toFloat() / steps
            val side = if (i % 2 == 1) 1f else -1f
            val px = start.x + ux * (lead + body * t) + nx * amplitude * side
            val py = start.y + uy * (lead + body * t) + ny * amplitude * side
            lineTo(px, py)
        }
        lineTo(end.x, end.y)
    }
    drawPath(path, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
}

fun DrawScope.drawLabel(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    textSizePx: Float = 28f,
    align: Paint.Align = Paint.Align.LEFT,
    mono: Boolean = false
) {
    drawIntoCanvas { canvas ->
        val paint = Paint().apply {
            isAntiAlias = true
            this.color = color.toArgb()
            this.textSize = textSizePx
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
            Color(0.18f + 0.48f * u, 0.08f + 0.12f * u, 0.38f + 0.45f * u) // deep purple
        }
        c < 0.66 -> {
            val u = ((c - 0.33) / 0.33).toFloat()
            Color(0.66f - 0.45f * u, 0.20f + 0.58f * u, 0.83f - 0.45f * u) // purple -> emerald
        }
        else -> {
            val u = ((c - 0.66) / 0.34).toFloat()
            Color(0.21f + 0.75f * u, 0.78f + 0.18f * u, 0.38f - 0.25f * u) // emerald -> warm yellow
        }
    }
}
