package com.minevra.physics.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.minevra.physics.model.CanvasPalette
import kotlin.math.*

@Composable
fun ExperimentThumbnail(
    experimentId: String,
    modifier: Modifier = Modifier
) {
    val pal = LocalAppColors.current.toCanvasPalette()
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Subtle technical background + light grid
        drawRect(pal.bg)
        val step = (min(w, h) / 4f).coerceAtLeast(18f)
        var gx = step
        while (gx < w) { drawLine(pal.grid, Offset(gx, 0f), Offset(gx, h), 0.8f); gx += step }
        var gy = step
        while (gy < h) { drawLine(pal.grid, Offset(0f, gy), Offset(w, gy), 0.8f); gy += step }

        drawThumbnailForId(experimentId, w, h, pal)
    }
}

private fun DrawScope.drawThumbnailForId(id: String, w: Float, h: Float, pal: CanvasPalette) {
    val cx = w / 2f
    val cy = h / 2f
    val m = min(w, h)
    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))

    when (id) {
        // ===== MECHANICS =====
        "projectile-motion" -> {
            drawLine(pal.axis, Offset(12f, h - 16f), Offset(w - 12f, h - 16f), 1.5f)
            val p = Path().apply {
                moveTo(18f, h - 16f)
                quadraticTo(w * 0.50f, 8f, w - 20f, h - 16f)
            }
            drawPath(p, pal.primary, style = Stroke(2.4f, cap = StrokeCap.Round))
            drawCircle(pal.primary, 5f, Offset(w * 0.64f, h * 0.34f))
            drawArrow(Offset(w * 0.64f, h * 0.34f), Offset(w * 0.82f, h * 0.44f), pal.secondary, 2f, 6f)
        }
        "inclined-plane" -> {
            val tri = Path().apply { moveTo(18f, h - 16f); lineTo(w - 18f, h - 16f); lineTo(18f, 22f); close() }
            drawPath(tri, pal.surface)
            drawPath(tri, pal.axis, style = Stroke(1.8f))
            drawRect(pal.primary, Offset(cx - 12f, cy - 12f), Size(24f, 18f))
            drawArrow(Offset(cx, cy), Offset(cx, cy + 26f), pal.amber, 2f, 5f)
            drawArrow(Offset(cx, cy), Offset(cx + 18f, cy - 18f), pal.secondary, 2f, 5f)
        }
        "atwood-machine" -> {
            drawCircle(pal.axis, 13f, Offset(cx, 24f), style = Stroke(2.2f))
            drawLine(pal.text, Offset(cx - 13f, 24f), Offset(cx - 13f, h * 0.52f), 1.8f)
            drawLine(pal.text, Offset(cx + 13f, 24f), Offset(cx + 13f, h * 0.68f), 1.8f)
            drawRect(pal.primary, Offset(cx - 24f, h * 0.52f), Size(22f, 20f))
            drawRect(pal.secondary, Offset(cx + 2f, h * 0.68f), Size(22f, 20f))
        }
        "collisions-momentum" -> {
            drawLine(pal.axis, Offset(12f, h - 18f), Offset(w - 12f, h - 18f), 1.5f)
            drawCircle(pal.primary, 13f, Offset(w * 0.34f, h - 31f))
            drawCircle(pal.secondary, 16f, Offset(w * 0.68f, h - 34f))
            drawArrow(Offset(w * 0.22f, 26f), Offset(w * 0.44f, 26f), pal.primary, 2f, 6f)
            drawArrow(Offset(w * 0.78f, 26f), Offset(w * 0.58f, 26f), pal.secondary, 2f, 6f)
        }
        "pendulum-lab" -> {
            val p1 = Offset(cx + 24f, h * 0.46f)
            val p2 = Offset(cx - 14f, h * 0.78f)
            val trail = Path().apply {
                moveTo(cx - 34f, h * 0.66f)
                cubicTo(cx - 20f, h * 0.90f, cx + 30f, h * 0.85f, p2.x, p2.y)
            }
            drawPath(trail, pal.secondary.copy(alpha = 0.6f), style = Stroke(1.8f))
            drawLine(pal.text, Offset(cx, 14f), p1, 2f)
            drawLine(pal.text, p1, p2, 2f)
            drawCircle(pal.primary, 6.5f, p1)
            drawCircle(pal.secondary, 6.5f, p2)
        }
        "spring-mass-shm" -> {
            drawLine(pal.axis, Offset(16f, 20f), Offset(16f, h - 20f), 3f)
            drawSpring(Offset(16f, cy), Offset(w * 0.62f, cy), 8, 10f, pal.secondary, 2f)
            drawRect(pal.primary, Offset(w * 0.62f, cy - 15f), Size(30f, 30f))
        }
        "rotational-motion" -> {
            listOf(0.28f to pal.primary, 0.52f to pal.secondary, 0.76f to pal.amber).forEachIndexed { i, (yf, col) ->
                val y = h * yf
                drawLine(pal.axis, Offset(16f, y + 9f), Offset(w - 16f, y + 9f), 1.4f)
                val x = w * (0.76f - i * 0.18f)
                drawCircle(col, 8f, Offset(x, y), style = if (i == 2) Stroke(2.5f) else Stroke(8f))
                drawCircle(col, 8f, Offset(x, y), style = Stroke(2f))
            }
        }
        "kepler-orbits" -> {
            drawOval(pal.primary.copy(alpha = 0.75f), Offset(18f, 16f), Size(w - 36f, h - 32f), style = Stroke(2f))
            drawCircle(pal.amber, 8f, Offset(w * 0.36f, cy))
            drawCircle(pal.secondary, 5.5f, Offset(w * 0.84f, cy - 12f))
        }

        // ===== FLUIDS & THERMO =====
        "bernoulli-venturi" -> {
            val top = Path().apply { moveTo(12f, 26f); cubicTo(cx - 16f, 26f, cx - 10f, cy - 12f, cx, cy - 12f); cubicTo(cx + 10f, cy - 12f, cx + 16f, 26f, w - 12f, 26f) }
            val bot = Path().apply { moveTo(12f, h - 22f); cubicTo(cx - 16f, h - 22f, cx - 10f, cy + 12f, cx, cy + 12f); cubicTo(cx + 10f, cy + 12f, cx + 16f, h - 22f, w - 12f, h - 22f) }
            drawPath(top, pal.axis, style = Stroke(2f))
            drawPath(bot, pal.axis, style = Stroke(2f))
            for (k in 0..4) drawCircle(pal.primary, 3f, Offset(24f + k * (w - 48f) / 4f, cy))
        }
        "archimedes-buoyancy" -> {
            drawRect(pal.secondary.copy(alpha = 0.18f), Offset(18f, cy), Size(w - 36f, h - cy - 12f))
            drawLine(pal.secondary, Offset(18f, cy), Offset(w - 18f, cy), 2f)
            drawRect(pal.primary, Offset(cx - 16f, cy - 12f), Size(32f, 28f))
            drawArrow(Offset(cx, cy), Offset(cx, cy - 28f), pal.secondary, 2f, 5f)
        }
        "ideal-gas-kinetic" -> {
            drawRect(pal.axis, Offset(18f, 16f), Size(w - 36f, h - 32f), style = Stroke(1.8f))
            drawLine(pal.secondary, Offset(w * 0.72f, 16f), Offset(w * 0.72f, h - 16f), 3f)
            listOf(0.28f to 0.35f, 0.42f to 0.68f, 0.56f to 0.32f, 0.35f to 0.52f, 0.60f to 0.64f, 0.48f to 0.45f).forEach { (fx, fy) ->
                drawCircle(pal.primary, 3.8f, Offset(w * fx, h * fy))
            }
        }
        "carnot-engine" -> {
            val loop = Path().apply {
                moveTo(w * 0.25f, h * 0.24f)
                quadraticTo(w * 0.48f, h * 0.34f, w * 0.64f, h * 0.40f)
                lineTo(w * 0.80f, h * 0.76f)
                quadraticTo(w * 0.52f, h * 0.70f, w * 0.36f, h * 0.64f)
                close()
            }
            drawPath(loop, pal.primary.copy(alpha = 0.16f))
            drawPath(loop, pal.primary, style = Stroke(2.2f))
        }
        "heat-blackbody" -> {
            val p = Path()
            for (i in 0..40) {
                val u = i / 40f
                val v = (u * 5f).pow(3) * exp(-u * 5f) * 0.72f
                val x = 16f + u * (w - 32f)
                val y = (h - 18f) - v * (h - 32f)
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            drawPath(p, pal.primary, style = Stroke(2.4f))
            drawLine(pal.amber, Offset(16f + 0.42f * (w - 32f), 14f), Offset(16f + 0.42f * (w - 32f), h - 18f), 1.5f, pathEffect = dash)
        }

        // ===== WAVES & OPTICS =====
        "wave-interference" -> {
            drawLine(pal.axis, Offset(w * 0.28f, 12f), Offset(w * 0.28f, h - 12f), 2.5f)
            for (r in 1..4) {
                drawCircle(pal.primary.copy(alpha = 0.35f), r * 12f, Offset(w * 0.28f, cy - 12f), style = Stroke(1.3f))
                drawCircle(pal.secondary.copy(alpha = 0.35f), r * 12f, Offset(w * 0.28f, cy + 12f), style = Stroke(1.3f))
            }
            val p = Path()
            for (i in 0..32) {
                val u = i / 32f
                val y = 14f + u * (h - 28f)
                val inten = cos((u - 0.5f) * 14f).pow(2)
                val x = w - 16f - inten * 26f
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            drawPath(p, pal.primary, style = Stroke(2f))
        }
        "doppler-effect" -> {
            for (k in 1..5) {
                drawCircle(pal.secondary.copy(alpha = 0.65f - k * 0.08f), k * 9f, Offset(w * 0.34f + k * 7f, cy), style = Stroke(1.6f))
            }
            drawCircle(pal.primary, 5f, Offset(w * 0.72f, cy))
        }
        "standing-waves" -> {
            val p = Path()
            for (i in 0..48) {
                val u = i / 48f
                val x = 14f + u * (w - 28f)
                val y = cy - sin(u * 3 * PI).toFloat() * (h * 0.32f)
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            drawLine(pal.axis, Offset(14f, cy), Offset(w - 14f, cy), 1.2f)
            drawPath(p, pal.primary, style = Stroke(2.4f))
            for (k in 0..3) drawCircle(pal.secondary, 3.5f, Offset(14f + k * (w - 28f) / 3f, cy))
        }
        "geometric-optics" -> {
            drawLine(pal.axis, Offset(12f, cy), Offset(w - 12f, cy), 1.2f)
            drawLine(pal.secondary, Offset(cx, 14f), Offset(cx, h - 14f), 2.8f)
            drawArrow(Offset(w * 0.22f, cy), Offset(w * 0.22f, cy - 26f), pal.primary, 2.2f, 5f)
            drawLine(pal.amber, Offset(w * 0.22f, cy - 26f), Offset(cx, cy - 26f), 1.5f)
            drawLine(pal.amber, Offset(cx, cy - 26f), Offset(w * 0.78f, cy + 22f), 1.5f)
            drawArrow(Offset(w * 0.78f, cy), Offset(w * 0.78f, cy + 22f), pal.secondary, 2.2f, 5f)
        }
        "snell-total-reflection" -> {
            drawRect(pal.secondary.copy(alpha = 0.14f), Offset(0f, cy), Size(w, h - cy))
            drawLine(pal.axis, Offset(0f, cy), Offset(w, cy), 1.5f)
            drawLine(pal.muted, Offset(cx, 10f), Offset(cx, h - 10f), 1.2f, pathEffect = dash)
            drawArrow(Offset(w * 0.22f, 16f), Offset(cx, cy), pal.primary, 2.2f, 5f)
            drawArrow(Offset(cx, cy), Offset(w * 0.72f, h - 14f), pal.secondary, 2.2f, 5f)
        }
        "polarization-malus" -> {
            drawLine(pal.axis, Offset(14f, cy), Offset(w - 14f, cy), 1.2f)
            drawOval(pal.secondary, Offset(cx - 10f, cy - 26f), Size(20f, 52f), style = Stroke(2f))
            drawSine(14f, cx, cy, 20f, 2f, pal.primary)
            drawSine(cx, w - 14f, cy, 10f, 2f, pal.secondary)
        }

        // ===== ELECTRICITY & MAGNETISM =====
        "coulomb-electric-field", "method-of-images" -> {
            drawCircle(pal.primary, 9f, Offset(w * 0.30f, cy))
            drawCircle(pal.secondary, 9f, Offset(w * 0.70f, cy))
            val p1 = Path().apply { moveTo(w * 0.36f, cy - 6f); quadraticTo(cx, 14f, w * 0.64f, cy - 6f) }
            val p2 = Path().apply { moveTo(w * 0.36f, cy + 6f); quadraticTo(cx, h - 14f, w * 0.64f, cy + 6f) }
            drawPath(p1, pal.muted, style = Stroke(1.6f))
            drawPath(p2, pal.muted, style = Stroke(1.6f))
        }
        "gauss-law-spheres" -> {
            drawCircle(pal.primary.copy(alpha = 0.20f), m * 0.22f, Offset(cx, cy))
            drawCircle(pal.primary, m * 0.22f, Offset(cx, cy), style = Stroke(2f))
            drawCircle(pal.secondary, m * 0.38f, Offset(cx, cy), style = Stroke(1.6f, pathEffect = dash))
        }
        "rlc-circuit-lab" -> {
            val p = Path()
            for (i in 0..56) {
                val u = i / 56f
                val x = 12f + u * (w - 24f)
                val y = cy - (exp(-u * 2.4f) * sin(u * 20f) * (h * 0.36f))
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            drawLine(pal.axis, Offset(12f, cy), Offset(w - 12f, cy), 1.2f)
            drawPath(p, pal.primary, style = Stroke(2.2f))
        }
        "lorentz-cyclotron", "biot-savart-mirror" -> {
            val p = Path()
            for (i in 0..64) {
                val u = i / 64f
                val x = 16f + u * (w - 32f)
                val y = cy + sin(u * 18f) * (h * 0.26f)
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            drawPath(p, pal.primary, style = Stroke(2.2f))
            drawCircle(pal.amber, 5f, Offset(w - 16f, cy))
        }
        "faraday-induction" -> {
            for (i in -2..2) drawOval(pal.secondary, Offset(cx + i * 7f - 6f, cy - 22f), Size(12f, 44f), style = Stroke(2f))
            drawRect(pal.red, Offset(18f, cy - 8f), Size(16f, 16f))
            drawRect(pal.primary, Offset(34f, cy - 8f), Size(16f, 16f))
        }
        "em-wave-propagation" -> {
            drawLine(pal.axis, Offset(12f, cy), Offset(w - 12f, cy), 1.2f)
            drawSine(12f, w - 12f, cy, h * 0.30f, 2f, pal.primary)
            drawSine(12f, w - 12f, cy, h * 0.16f, 2f, pal.secondary, phase = 0.7f)
        }

        // ===== MODERN PHYSICS =====
        "photoelectric-effect" -> {
            drawRect(pal.axis, Offset(w * 0.24f, 16f), Size(6f, h - 32f))
            drawRect(pal.axis, Offset(w * 0.80f, 16f), Size(6f, h - 32f))
            drawSine(10f, w * 0.24f, cy, 6f, 2f, pal.secondary)
            listOf(0.42f to 0.36f, 0.56f to 0.54f, 0.68f to 0.42f).forEach { (fx, fy) ->
                drawCircle(pal.primary, 4f, Offset(w * fx, h * fy))
            }
        }
        "rutherford-scattering" -> {
            drawCircle(pal.amber, 6f, Offset(cx + 8f, cy))
            listOf(-20f, -8f, 8f, 20f).forEach { dy ->
                val p = Path().apply { moveTo(12f, cy + dy); quadraticTo(cx, cy + dy * 1.1f, w - 12f, cy + dy * 2.1f) }
                drawPath(p, pal.primary.copy(alpha = 0.8f), style = Stroke(1.6f))
            }
        }
        "bohr-atom-spectrum" -> {
            for (k in 1..3) drawCircle(if (k == 2) pal.primary else pal.axis, m * (0.13f * k), Offset(cx, cy), style = Stroke(1.6f))
            drawCircle(pal.amber, 4.5f, Offset(cx, cy))
            drawCircle(pal.secondary, 4.5f, Offset(cx + m * 0.26f, cy))
        }
        "special-relativity-clock" -> {
            drawLine(pal.axis, Offset(18f, 18f), Offset(w - 18f, 18f), 2.5f)
            drawLine(pal.axis, Offset(18f, h - 18f), Offset(w - 18f, h - 18f), 2.5f)
            val zig = Path().apply { moveTo(24f, h - 18f); lineTo(cx, 18f); lineTo(w - 24f, h - 18f) }
            drawPath(zig, pal.primary, style = Stroke(2.2f))
            drawCircle(pal.secondary, 5f, Offset(cx, 18f))
        }
        "radioactive-decay" -> {
            val cols = 6; val rows = 4
            for (r in 0 until rows) for (c in 0 until cols) {
                val alive = (r + c) % 3 != 0
                drawCircle(if (alive) pal.primary else pal.surface, 4.5f, Offset(22f + c * (w - 44f) / (cols - 1), 20f + r * (h - 40f) / (rows - 1)))
            }
        }

        // ===== PART 2: ANALYTICAL =====
        "brachistochrone" -> {
            drawLine(pal.muted, Offset(18f, 18f), Offset(w - 18f, h - 18f), 1.5f)
            val cyc = Path().apply { moveTo(18f, 18f); quadraticTo(w * 0.28f, h - 6f, w - 18f, h - 18f) }
            drawPath(cyc, pal.primary, style = Stroke(2.4f))
            drawCircle(pal.secondary, 5f, Offset(w * 0.45f, h * 0.68f))
        }
        "three-body-lagrange" -> {
            drawCircle(pal.amber, 7f, Offset(w * 0.34f, cy))
            drawCircle(pal.secondary, 5f, Offset(w * 0.72f, cy))
            drawCircle(pal.primary, 4.5f, Offset(w * 0.54f, h * 0.24f))
            drawLine(pal.muted.copy(alpha = 0.5f), Offset(w * 0.34f, cy), Offset(w * 0.54f, h * 0.24f), 1.2f)
            drawLine(pal.muted.copy(alpha = 0.5f), Offset(w * 0.72f, cy), Offset(w * 0.54f, h * 0.24f), 1.2f)
        }
        "chaos-duffing-lorenz" -> {
            val l1 = Path().apply { addOval(androidx.compose.ui.geometry.Rect(cx - 34f, cy - 22f, cx + 4f, cy + 20f)) }
            val l2 = Path().apply { addOval(androidx.compose.ui.geometry.Rect(cx - 4f, cy - 20f, cx + 34f, cy + 22f)) }
            drawPath(l1, pal.primary, style = Stroke(2f))
            drawPath(l2, pal.secondary, style = Stroke(2f))
        }
        "coupled-oscillators" -> {
            drawSpring(Offset(12f, cy), Offset(w * 0.32f, cy), 4, 7f, pal.muted, 1.5f)
            drawRect(pal.primary, Offset(w * 0.32f, cy - 10f), Size(18f, 20f))
            drawSpring(Offset(w * 0.32f + 18f, cy), Offset(w * 0.62f, cy), 4, 6f, pal.amber, 1.5f)
            drawRect(pal.secondary, Offset(w * 0.62f, cy - 10f), Size(18f, 20f))
            drawSpring(Offset(w * 0.62f + 18f, cy), Offset(w - 12f, cy), 4, 7f, pal.muted, 1.5f)
        }
        "coriolis-foucault" -> {
            drawCircle(pal.axis, m * 0.38f, Offset(cx, cy), style = Stroke(1.3f))
            val p = Path()
            for (i in 0..72) {
                val a = i * 2 * PI / 72
                val r = m * 0.35f * cos(3 * a).toFloat()
                val x = cx + r * cos(a).toFloat(); val y = cy + r * sin(a).toFloat()
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            drawPath(p, pal.primary, style = Stroke(1.8f))
        }
        "dzhanibekov-effect" -> {
            drawLine(pal.secondary, Offset(cx - 24f, cy - 10f), Offset(cx + 24f, cy + 10f), 4.5f, cap = StrokeCap.Round)
            drawLine(pal.primary, Offset(cx, cy), Offset(cx + 12f, cy - 26f), 4.5f, cap = StrokeCap.Round)
            drawCircle(pal.amber, 5f, Offset(cx + 12f, cy - 26f))
        }
        "central-forces-veff" -> {
            val p = Path().apply {
                moveTo(22f, 14f)
                cubicTo(30f, h - 8f, w * 0.48f, h - 14f, w - 14f, cy)
            }
            drawLine(pal.axis, Offset(14f, cy), Offset(w - 14f, cy), 1.2f)
            drawPath(p, pal.primary, style = Stroke(2.2f))
            drawCircle(pal.amber, 4.5f, Offset(w * 0.42f, h * 0.68f))
        }

        // ===== PART 2: ELECTRODYNAMICS =====
        "laplace-poisson-2d", "waveguides-modes", "chladni-membranes" -> {
            val g = 6
            val cw = (w - 28f) / g; val ch = (h - 24f) / g
            for (r in 0 until g) for (c in 0 until g) {
                val v = sin((c + 0.5) * PI / g) * sin((r + 0.5) * PI / g)
                val col = if (id == "waveguides-modes" && (r + c) % 2 == 0) pal.secondary.copy(alpha = 0.65f)
                else pal.primary.copy(alpha = v.toFloat().coerceIn(0.12f, 0.9f))
                drawRect(col, Offset(14f + c * cw, 12f + r * ch), Size(cw - 1f, ch - 1f))
            }
        }
        "exb-drift-plasma" -> {
            val p = Path()
            for (i in 0..60) {
                val u = i / 60f * 4 * PI
                val x = 14f + ((u - 0.7 * sin(u)) / (4 * PI) * (w - 28f)).toFloat()
                val y = cy - (0.7 * (1 - cos(u)) * h * 0.24f).toFloat() + 14f
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            drawPath(p, pal.primary, style = Stroke(2.2f))
        }
        "fresnel-brewster" -> {
            val p1 = Path().apply { moveTo(14f, h - 22f); quadraticTo(cx, h - 14f, w - 14f, 16f) }
            val p2 = Path().apply { moveTo(14f, h - 22f); quadraticTo(w * 0.62f, h - 12f, w - 14f, 16f) }
            drawPath(p1, pal.secondary, style = Stroke(2f))
            drawPath(p2, pal.primary, style = Stroke(2.2f))
            drawLine(pal.amber, Offset(w * 0.62f, 14f), Offset(w * 0.62f, h - 14f), 1.4f, pathEffect = dash)
        }
        "dipole-radiation" -> {
            for (k in 1..3) {
                val r = k * m * 0.13f
                drawOval(pal.primary.copy(alpha = 0.85f - k * 0.18f), Offset(cx - r * 1.4f, cy - r), Size(r * 2.8f, r * 2f), style = Stroke(1.8f))
            }
            drawCircle(pal.secondary, 4f, Offset(cx, cy - 6f))
            drawCircle(pal.primary, 4f, Offset(cx, cy + 6f))
        }

        // ===== PART 2: QUANTUM =====
        "schrodinger-1d" -> {
            drawRect(pal.secondary.copy(alpha = 0.25f), Offset(cx - 8f, 18f), Size(16f, h - 34f))
            val p = Path()
            for (i in 0..48) {
                val u = i / 48f
                val g1 = exp(-((u - 0.26f) / 0.10f).pow(2))
                val g2 = 0.45f * exp(-((u - 0.76f) / 0.10f).pow(2))
                val x = 10f + u * (w - 20f)
                val y = (h - 16f) - (g1 + g2) * (h * 0.62f)
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            drawPath(p, pal.primary, style = Stroke(2.2f))
        }
        "uncertainty-fourier" -> {
            val p1 = Path(); val p2 = Path()
            for (i in 0..40) {
                val u = (i / 40f) * 2f - 1f
                val x = 14f + (i / 40f) * (w - 28f)
                val y1 = h * 0.46f - exp(-(u * u) / 0.08f) * (h * 0.34f)
                val y2 = h * 0.88f - exp(-(u * u) / 0.45f) * (h * 0.30f)
                if (i == 0) { p1.moveTo(x, y1); p2.moveTo(x, y2) } else { p1.lineTo(x, y1); p2.lineTo(x, y2) }
            }
            drawPath(p1, pal.primary, style = Stroke(2.2f))
            drawPath(p2, pal.secondary, style = Stroke(2.2f))
        }
        "hydrogen-orbitals" -> {
            drawOval(pal.primary.copy(alpha = 0.35f), Offset(cx - 16f, 12f), Size(32f, h * 0.36f))
            drawOval(pal.secondary.copy(alpha = 0.35f), Offset(cx - 16f, cy + 4f), Size(32f, h * 0.36f))
            drawOval(pal.primary, Offset(cx - 16f, 12f), Size(32f, h * 0.36f), style = Stroke(1.8f))
            drawOval(pal.secondary, Offset(cx - 16f, cy + 4f), Size(32f, h * 0.36f), style = Stroke(1.8f))
        }
        "stern-gerlach" -> {
            drawRect(pal.surface, Offset(cx - 16f, cy - 18f), Size(32f, 36f))
            drawRect(pal.axis, Offset(cx - 16f, cy - 18f), Size(32f, 36f), style = Stroke(1.6f))
            drawLine(pal.muted, Offset(14f, cy), Offset(cx - 16f, cy), 2f)
            drawLine(pal.primary, Offset(cx + 16f, cy), Offset(w - 16f, 20f), 2f)
            drawLine(pal.secondary, Offset(cx + 16f, cy), Offset(w - 16f, h - 20f), 2f)
        }
        "bloch-sphere-qubit" -> {
            drawCircle(pal.axis, m * 0.36f, Offset(cx, cy), style = Stroke(1.6f))
            drawOval(pal.axis.copy(alpha = 0.6f), Offset(cx - m * 0.36f, cy - m * 0.13f), Size(m * 0.72f, m * 0.26f), style = Stroke(1.3f))
            drawArrow(Offset(cx, cy), Offset(cx + m * 0.22f, cy - m * 0.24f), pal.primary, 2.5f, 6f)
        }
        "quantum-harmonic" -> {
            val pot = Path().apply { moveTo(18f, 14f); quadraticTo(cx, h + 14f, w - 18f, 14f) }
            drawPath(pot, pal.axis, style = Stroke(1.8f))
            drawSine(28f, w - 28f, cy, 14f, 1.5f, pal.primary)
        }
        "bell-chsh" -> {
            drawLine(pal.red, Offset(14f, h * 0.38f), Offset(w - 14f, h * 0.38f), 1.5f, pathEffect = dash)
            val p = Path().apply { moveTo(14f, h - 18f); quadraticTo(w * 0.38f, 8f, w - 14f, h - 24f) }
            drawPath(p, pal.primary, style = Stroke(2.4f))
        }

        // ===== PART 2: STATISTICAL =====
        "ising-2d", "percolation-theory" -> {
            val g = 6; val cw = (w - 28f) / g; val ch = (h - 24f) / g
            for (r in 0 until g) for (c in 0 until g) {
                val on = ((r * 7 + c * 11) % 5) < 3
                drawRect(if (on) pal.primary else pal.surface, Offset(14f + c * cw, 12f + r * ch), Size(cw - 1.5f, ch - 1.5f))
            }
        }
        "lennard-jones-md", "random-walk-diffusion", "n-body-gravity" -> {
            drawCircle(pal.secondary.copy(alpha = 0.4f), m * 0.34f, Offset(cx, cy), style = Stroke(1.5f))
            listOf(-18f to -12f, 14f to -16f, -10f to 14f, 20f to 10f, 0f to 0f, -24f to 4f).forEach { (dx, dy) ->
                drawCircle(pal.primary, 4.5f, Offset(cx + dx, cy + dy))
            }
        }
        "quantum-statistics" -> {
            val p1 = Path().apply { moveTo(16f, 24f); lineTo(cx, 24f); lineTo(cx + 12f, h - 18f); lineTo(w - 16f, h - 18f) }
            val p2 = Path().apply { moveTo(cx - 10f, 14f); quadraticTo(cx + 6f, h - 22f, w - 16f, h - 18f) }
            drawPath(p1, pal.primary, style = Stroke(2.2f))
            drawPath(p2, pal.secondary, style = Stroke(2.2f))
        }

        // ===== PART 2: ADVANCED OPTICS & SOLID STATE =====
        "fourier-fft-lab" -> {
            val sq = Path().apply {
                moveTo(14f, cy); lineTo(14f, 22f); lineTo(cx, 22f); lineTo(cx, h - 22f); lineTo(w - 14f, h - 22f); lineTo(w - 14f, cy)
            }
            drawPath(sq, pal.primary, style = Stroke(2.2f))
        }
        "interferometer-lab" -> {
            for (k in 4 downTo 1) {
                drawCircle(if (k % 2 == 0) pal.primary else pal.bg, m * 0.10f * k, Offset(cx, cy))
                drawCircle(pal.primary, m * 0.10f * k, Offset(cx, cy), style = Stroke(1.4f))
            }
        }
        "dispersion-phase-group" -> {
            drawSine(12f, w - 12f, cy, h * 0.28f, 4f, pal.primary)
            val env = Path().apply { moveTo(12f, cy); quadraticTo(cx, 12f, w - 12f, cy) }
            drawPath(env, pal.secondary, style = Stroke(1.8f, pathEffect = dash))
        }
        "kronig-penney" -> {
            drawRect(pal.primary.copy(alpha = 0.16f), Offset(12f, cy - 14f), Size(w - 24f, 28f))
            drawSine(12f, w - 12f, cy, h * 0.34f, 2.5f, pal.secondary)
        }
        "bravais-brillouin" -> {
            val s = m * 0.34f
            drawRect(pal.axis, Offset(cx - s, cy - s * 0.8f), Size(s * 1.6f, s * 1.6f), style = Stroke(1.6f))
            drawRect(pal.axis, Offset(cx - s * 0.6f, cy - s * 0.4f), Size(s * 1.6f, s * 1.6f), style = Stroke(1.6f))
            drawCircle(pal.primary, 5f, Offset(cx - s, cy - s * 0.8f))
            drawCircle(pal.primary, 5f, Offset(cx + s, cy + s * 1.2f))
            drawCircle(pal.secondary, 6f, Offset(cx + s * 0.2f, cy + s * 0.2f))
        }
        "pn-junction" -> {
            drawRect(pal.primary.copy(alpha = 0.20f), Offset(14f, 20f), Size(w * 0.32f, h - 40f))
            drawRect(pal.amber.copy(alpha = 0.24f), Offset(14f + w * 0.32f, 20f), Size(w * 0.20f, h - 40f))
            drawRect(pal.secondary.copy(alpha = 0.20f), Offset(14f + w * 0.52f, 20f), Size(w - 28f - w * 0.52f, h - 40f))
            drawRect(pal.axis, Offset(14f, 20f), Size(w - 28f, h - 40f), style = Stroke(1.6f))
        }

        // ===== PART 2: RELATIVITY & COMPUTATIONAL =====
        "minkowski-spacetime" -> {
            drawLine(pal.axis, Offset(14f, cy), Offset(w - 14f, cy), 1.3f)
            drawLine(pal.axis, Offset(cx, 12f), Offset(cx, h - 12f), 1.3f)
            drawLine(pal.amber, Offset(cx - 32f, cy - 32f), Offset(cx + 32f, cy + 32f), 1.5f, pathEffect = dash)
            drawLine(pal.amber, Offset(cx - 32f, cy + 32f), Offset(cx + 32f, cy - 32f), 1.5f, pathEffect = dash)
            drawArrow(Offset(cx, cy), Offset(cx + 16f, cy - 32f), pal.primary, 2.2f, 5f)
            drawArrow(Offset(cx, cy), Offset(cx + 32f, cy - 16f), pal.secondary, 2.2f, 5f)
        }
        "schwarzschild-lensing" -> {
            drawCircle(pal.amber, m * 0.22f, Offset(cx, cy), style = Stroke(1.5f))
            drawCircle(pal.secondary, m * 0.14f, Offset(cx, cy), style = Stroke(2f))
            val r1 = Path().apply { moveTo(12f, 20f); quadraticTo(cx, 32f, w - 12f, 28f) }
            val r2 = Path().apply { moveTo(12f, h - 20f); quadraticTo(cx, h - 32f, w - 12f, h - 28f) }
            drawPath(r1, pal.primary, style = Stroke(2f))
            drawPath(r2, pal.primary, style = Stroke(2f))
        }
        "flrw-cosmology" -> {
            val p = Path().apply { moveTo(18f, h - 16f); cubicTo(w * 0.42f, h * 0.62f, w * 0.68f, h * 0.45f, w - 14f, 14f) }
            drawPath(p, pal.primary, style = Stroke(2.4f))
            drawCircle(pal.secondary, 5f, Offset(cx, h * 0.56f))
        }
        "lbm-wind-tunnel" -> {
            drawCircle(pal.secondary, 11f, Offset(w * 0.30f, cy), style = Stroke(2.4f))
            for (dy in listOf(-18f, 0f, 18f)) {
                drawSine(w * 0.40f, w - 12f, cy + dy, 6f, 2f, pal.primary)
            }
        }
        "numerical-integrators" -> {
            drawCircle(pal.primary, m * 0.26f, Offset(cx, cy), style = Stroke(2f))
            drawCircle(pal.red.copy(alpha = 0.7f), m * 0.38f, Offset(cx + 4f, cy - 3f), style = Stroke(1.6f))
        }
        "vector-calculus-viz" -> {
            for (k in 0..7) {
                val a = k * 2 * PI / 8
                val x = cx + (cos(a) * m * 0.26f).toFloat()
                val y = cy + (sin(a) * m * 0.26f).toFloat()
                val tx = -sin(a).toFloat() * 14f; val ty = cos(a).toFloat() * 14f
                drawArrow(Offset(x, y), Offset(x + tx, y + ty), pal.secondary, 1.8f, 5f)
            }
        }
        else -> {
            drawSine(14f, w - 14f, cy, h * 0.28f, 2f, pal.primary)
        }
    }
}

private fun DrawScope.drawSine(
    x0: Float,
    x1: Float,
    cy: Float,
    amp: Float,
    cycles: Float,
    color: Color,
    phase: Float = 0f
) {
    val p = Path()
    val n = 44
    for (i in 0..n) {
        val u = i.toFloat() / n
        val x = x0 + u * (x1 - x0)
        val y = cy - sin(u * cycles * 2 * PI + phase).toFloat() * amp
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    drawPath(p, color, style = Stroke(2.2f, cap = StrokeCap.Round))
}
