package com.minevra.physics.experiments.part2

import android.graphics.Paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.minevra.physics.model.*
import com.minevra.physics.ui.*
import kotlin.math.*

// 68. 2D Wind Tunnel (Aerodynamic Duct + Intake Louvers + Steel Cylinder + Kármán Vortices)
class WindTunnelState(var t: Double = 0.0)

val lbmWindTunnelSpec = object : ExperimentSpec<WindTunnelState> {
    override val controls = listOf(
        ControlDef.Slider("u0", "Akış Hızı (U₀)", 0.5, 4.0, 0.2, "m/s"),
        ControlDef.Slider("re", "Reynolds (Re)", 20.0, 200.0, 10.0, "")
    )
    override val defaultParams = mapOf("u0" to 2.0, "re" to 120.0)
    override val formulas = listOf(
        FormulaItem("Reynolds Sayısı", "Re = ρ U₀ D / μ"),
        FormulaItem("Strouhal", "St = f·D / U₀ ≈ 0.20")
    )
    override val theoryTr = "Silindir etrafındaki akış kritik Reynolds sayısını (Re > 47) aştığında arkada periyodik von Kármán girdap sokağı oluşur."
    override val theoryEn = "Above Re ≈ 47, flow past a cylinder sheds alternating vortices forming a von Kármán vortex street."

    override fun initState(params: ParamsMap) = WindTunnelState()
    override fun step(state: WindTunnelState, params: ParamsMap, dt: Double) { state.t += dt }

    override fun render(scope: DrawScope, w: Float, h: Float, state: WindTunnelState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val u0 = params.num("u0", 2.0)
        val re = params.num("re", 120.0)
        val cylX = w * 0.30f; val cylY = h * 0.52f; val rad = min(w, h) * 0.11f
        val wakeAmp = ((re - 40.0) / 160.0).coerceIn(0.0, 1.0) * (16.0 * d)
        val topWallY = 28f * d; val botWallY = h - 22f * d

        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "AERODYNAMIC WIND TUNNEL")
            // Top & bottom metallic wind-tunnel duct walls + intake honeycomb louver vanes
            scope.drawRect(SceneMaterials.steelDark(pal.isDark), Offset(10f * d, topWallY), Size(w - 20f * d, 6f * d))
            scope.drawRect(SceneMaterials.steelDark(pal.isDark), Offset(10f * d, botWallY), Size(w - 20f * d, 6f * d))
            scope.drawRect(SceneMaterials.steelFill(pal.isDark).copy(alpha = 0.45f), Offset(10f * d, topWallY + 6f * d), Size(10f * d, botWallY - topWallY - 6f * d))
            for (lv in 0..7) {
                val ly = topWallY + 10f * d + lv * ((botWallY - topWallY - 14f * d) / 7f)
                scope.drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(10f * d, ly), Offset(20f * d, ly), 1.2f * d)
            }
        } else {
            scope.drawGrid(pal)
            scope.drawLine(pal.axis, Offset(8f * d, topWallY), Offset(w - 8f * d, topWallY), 1.6f * d)
            scope.drawLine(pal.axis, Offset(8f * d, botWallY), Offset(w - 8f * d, botWallY), 1.6f * d)
        }

        // Alternating Kármán vortex eddies shed behind cylinder when Re > 47
        if (re >= 47.0) {
            val spacing = (w - cylX - rad) / 4.2f
            val drift = (((state.t * u0 * 24.0 * d) % spacing) + spacing) % spacing
            for (k in 0..4) {
                val vx = cylX + rad * 1.4f + k * spacing * 0.72f + (drift * 0.72).toFloat()
                if (vx < w - 16f * d) {
                    val sign = if (k % 2 == 0) -1f else 1f
                    val vy = cylY + sign * rad * 0.72f
                    val col = if (k % 2 == 0) pal.secondary else pal.amber
                    val vr = rad * 0.46f
                    scope.drawCircle(col.copy(alpha = 0.16f), vr, Offset(vx, vy))
                    scope.drawArc(col.copy(alpha = 0.75f), 0f, 260f * sign, false, Offset(vx - vr, vy - vr), Size(vr * 2, vr * 2), style = Stroke(1.6f * d))
                }
            }
        }

        val startX = if (pal.illustrated) 22f * d else 10f * d
        val spanX = w - startX - 10f * d
        for (lane in -4..4) {
            val yBase = cylY + lane * ((botWallY - topWallY - 18f * d) / 9.2f)
            val path = Path()
            val n = 76
            for (i in 0..n) {
                val x = startX + (i.toFloat() / n) * spanX
                val dx = x - cylX; val dy = yBase - cylY
                val r2 = (dx * dx + dy * dy).coerceAtLeast(rad * rad * 1.1f)
                val deflect = (rad * rad / r2) * dy * 0.85f
                val wake = if (dx > rad) {
                    val decay = exp(-abs(dy) / (rad * 2.2f))
                    (wakeAmp * decay * sin((dx / (14f * d)) - state.t * u0 * 3.6 + lane * 0.4)).toFloat()
                } else 0f
                val py = (yBase + deflect + wake).coerceIn(topWallY + 8f * d, botWallY - 4f * d)
                if (i == 0) path.moveTo(x, py) else path.lineTo(x, py)
            }
            scope.drawPath(path, pal.primary.copy(alpha = 0.80f), style = Stroke(1.8f * d))
        }

        // Intake velocity arrow U₀
        scope.drawArrow(Offset(startX + 4f * d, cylY), Offset(startX + 26f * d, cylY), pal.amber, 2f * d, 6.5f * d, alreadyScaled = true)

        if (pal.illustrated) {
            scope.drawShadedBall(Offset(cylX, cylY), rad, SceneMaterials.steelFill(pal.isDark), alreadyScaled = true)
            scope.drawCircle(pal.secondary, rad, Offset(cylX, cylY), style = Stroke(2.0f * d))
        } else {
            scope.drawCircle(pal.surface, rad, Offset(cylX, cylY))
            scope.drawCircle(pal.secondary, rad, Offset(cylX, cylY), style = Stroke(2.2f * d))
        }

        scope.drawCanvasTag("Re=${fmt(re, 0)} | ${if (re < 47) "Laminer" else "Kármán Girdabı"}", w - 12f * d, 20f * d, if (re < 47) pal.primary else pal.amber, pal, Paint.Align.RIGHT)
    }

    override fun getReadouts(state: WindTunnelState, params: ParamsMap): List<ReadoutItem> {
        val re = params.num("re", 120.0)
        return listOf(
            ReadoutItem("Re", fmt(re, 0), "", 1),
            ReadoutItem("Rejim", if (re < 47) "Laminer" else "Kármán Girdabı", "", 2)
        )
    }
}

// 69. Numerical Integrator Comparison (Split Physical Mass-Spring Tracks + Phase-Space Orbits)
class IntegratorState(
    var xE: Double = 1.0, var vE: Double = 0.0,
    var xS: Double = 1.0, var vS: Double = 0.0,
    var xR: Double = 1.0, var vR: Double = 0.0,
    var t: Double = 0.0,
    val hE: MutableList<Pair<Double, Double>> = mutableListOf(),
    val hS: MutableList<Pair<Double, Double>> = mutableListOf(),
    val hR: MutableList<Pair<Double, Double>> = mutableListOf()
)

val numericalIntegratorsSpec = object : ExperimentSpec<IntegratorState> {
    override val controls = listOf(
        ControlDef.Slider("stepH", "Zaman Adımı (Δt)", 0.05, 0.35, 0.02, "s")
    )
    override val defaultParams = mapOf("stepH" to 0.16)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Harmonik Test", "x'' = -x,   E = ½(x² + v²) = 0.500 (tam)")
    )
    override val theoryTr = "Açık Euler yönteminde enerji yapay olarak büyür; Symplectic Euler ve RK4 uzun sürede enerjiyi çok daha iyi korur."
    override val theoryEn = "Explicit Euler drifts in energy exponentially, while Symplectic Euler and RK4 preserve orbital energy."

    override fun initState(params: ParamsMap) = IntegratorState()

    override fun step(state: IntegratorState, params: ParamsMap, dt: Double) {
        val h = params.num("stepH", 0.16)
        val nxE = state.xE + state.vE * h
        val nvE = state.vE - state.xE * h
        state.xE = nxE.coerceIn(-4.0, 4.0); state.vE = nvE.coerceIn(-4.0, 4.0)

        state.vS -= state.xS * h
        state.xS += state.vS * h

        val k1x = state.vR; val k1v = -state.xR
        val k2x = state.vR + 0.5 * h * k1v; val k2v = -(state.xR + 0.5 * h * k1x)
        val k3x = state.vR + 0.5 * h * k2v; val k3v = -(state.xR + 0.5 * h * k2x)
        val k4x = state.vR + h * k3v; val k4v = -(state.xR + h * k3x)
        state.xR += (h / 6.0) * (k1x + 2 * k2x + 2 * k3x + k4x)
        state.vR += (h / 6.0) * (k1v + 2 * k2v + 2 * k3v + k4v)

        state.t += h
        state.hE.add(state.xE to state.vE)
        state.hS.add(state.xS to state.vS)
        state.hR.add(state.xR to state.vR)
        if (state.hE.size > 160) { state.hE.removeAt(0); state.hS.removeAt(0); state.hR.removeAt(0) }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: IntegratorState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "SPRING OSCILLATORS & PHASE SPACE") else scope.drawGrid(pal)

        val phaseCx: Float
        val phaseCy: Float
        val sc: Float

        if (pal.illustrated) {
            // Left Split Diorama: 3 physical horizontal mass-spring oscillators (RK4, Symplectic, Euler)
            val wallX = 18f * d
            val trackW = w * 0.42f
            val eqX = wallX + trackW * 0.54f
            val ampPx = trackW * 0.24f

            scope.drawRect(SceneMaterials.steelDark(pal.isDark), Offset(wallX - 6f * d, 30f * d), Size(6f * d, h - 54f * d))
            scope.drawDashedLine(Offset(eqX, 30f * d), Offset(eqX, h - 24f * d), pal.muted.copy(alpha = 0.45f), 1.1f * d, 4f * d, 4f * d, alreadyScaled = true)

            val rows = listOf(
                Triple("RK4", state.xR, pal.primary),
                Triple("Symp", state.xS, pal.secondary),
                Triple("Euler", state.xE, pal.red)
            )
            rows.forEachIndexed { idx, (name, xVal, col) ->
                val ry = h * (0.28f + idx * 0.24f)
                val bx = (eqX + (xVal * ampPx).toFloat()).coerceIn(wallX + 12f * d, wallX + trackW)
                scope.drawSpring(Offset(wallX, ry), Offset(bx - 7f * d, ry), 7, 5f * d, SceneMaterials.steelHighlight(pal.isDark), 1.6f * d, alreadyScaled = true)
                scope.drawShadedBall(Offset(bx, ry), 7.5f * d, col, alreadyScaled = true)
                scope.drawLabel(name, wallX + 4f * d, ry - 12f * d, col, 9.5f * d, mono = true, alreadyScaled = true)
            }

            // Right side: Phase-space (x, v) portrait
            phaseCx = w * 0.74f
            phaseCy = h * 0.52f
            sc = min(w * 0.22f, h * 0.26f)
        } else {
            phaseCx = w * 0.5f
            phaseCy = h * 0.5f
            sc = min(w, h) * 0.23f
        }

        // Phase-space axes & exact unit energy circle (E = 0.500)
        scope.drawLine(pal.axis.copy(alpha = 0.65f), Offset(phaseCx - sc * 1.45f, phaseCy), Offset(phaseCx + sc * 1.45f, phaseCy), 1.2f * d)
        scope.drawLine(pal.axis.copy(alpha = 0.65f), Offset(phaseCx, phaseCy - sc * 1.45f), Offset(phaseCx, phaseCy + sc * 1.45f), 1.2f * d)
        scope.drawCircle(pal.muted.copy(alpha = 0.50f), sc, Offset(phaseCx, phaseCy), style = Stroke(1.3f * d))
        scope.drawLabel("x", phaseCx + sc * 1.38f, phaseCy + 11f * d, pal.muted, 9.5f * d, Paint.Align.RIGHT, mono = true, alreadyScaled = true)
        scope.drawLabel("v", phaseCx + 5f * d, phaseCy - sc * 1.35f + 8f * d, pal.muted, 9.5f * d, mono = true, alreadyScaled = true)

        fun drawTrail(list: List<Pair<Double, Double>>, col: Color) {
            if (list.size < 2) return
            val path = Path()
            list.forEachIndexed { i, (x, v) ->
                val px = (phaseCx + (x * sc).toFloat()).coerceIn(8f * d, w - 8f * d)
                val py = (phaseCy - (v * sc).toFloat()).coerceIn(18f * d, h - 14f * d)
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            scope.drawPath(path, col, style = Stroke(2.0f * d))
            val last = list.last()
            val pos = Offset(
                (phaseCx + (last.first * sc).toFloat()).coerceIn(8f * d, w - 8f * d),
                (phaseCy - (last.second * sc).toFloat()).coerceIn(18f * d, h - 14f * d)
            )
            if (pal.illustrated) scope.drawShadedBall(pos, 4.5f * d, col, alreadyScaled = true)
            else scope.drawCircle(col, 4f * d, pos)
        }
        drawTrail(state.hE, pal.red)
        drawTrail(state.hS, pal.secondary)
        drawTrail(state.hR, pal.primary)

        scope.drawCanvasTag("RK4", 12f * d, h - 16f * d, pal.primary, pal)
        scope.drawCanvasTag("Symplectic", 56f * d, h - 16f * d, pal.secondary, pal)
        scope.drawCanvasTag("Euler", 142f * d, h - 16f * d, pal.red, pal)
    }

    override fun getReadouts(state: IntegratorState, params: ParamsMap) = listOf(
        ReadoutItem("E_RK4", fmt(0.5 * (state.xR * state.xR + state.vR * state.vR), 4), "", 1),
        ReadoutItem("E_Symp", fmt(0.5 * (state.xS * state.xS + state.vS * state.vS), 3), "", 2),
        ReadoutItem("E_Euler", fmt(0.5 * (state.xE * state.xE + state.vE * state.vE), 2), "", 4)
    )
}

// 70. Vector Calculus (Divergence & Curl Brass Rotor Table)
class VectorCalcState(var phase: Double = 0.0)

val vectorCalculusVizSpec = object : ExperimentSpec<VectorCalcState> {
    override val controls = listOf(
        ControlDef.Select("field", "Vektör Alanı", listOf("vortex" to "Girdap (Curl ≠ 0)", "source" to "Kaynak (Div > 0)", "saddle" to "Eyer (Div = 0)"))
    )
    override val defaultParams = mapOf("field" to "vortex")
    override val formulas = listOf(
        FormulaItem("Diverjans", "∇·F = ∂F_x/∂x + ∂F_y/∂y"),
        FormulaItem("Rotasyonel (Curl)", "(∇×F)_z = ∂F_y/∂x - ∂F_x/∂y")
    )
    override val theoryTr = "Diverjans bir noktadan dışarı akan akı yoğunluğunu, rotasyonel (curl) ise alanın yerel dönme şiddetini ölçer."
    override val theoryEn = "Divergence measures local outflow from a point, while curl measures local rotational circulation."

    override fun initState(params: ParamsMap) = VectorCalcState()
    override fun step(state: VectorCalcState, params: ParamsMap, dt: Double) { state.phase += dt }

    override fun render(scope: DrawScope, w: Float, h: Float, state: VectorCalcState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "VECTOR FIELD & ROTOR TABLE") else scope.drawGrid(pal)
        val kind = params.str("field", "vortex")
        val cx = w / 2f; val cy = h / 2f
        if (!pal.illustrated) scope.drawAxes(pal, cx, cy)

        val cols = 9; val rows = 7
        val maxLen = (min(w / cols, h / rows) * 0.62f).coerceAtLeast(10f * d)
        for (j in 1 until rows) {
            for (i in 1 until cols) {
                val px = w * i / cols; val py = h * j / rows
                val x = (px - cx) / (w * 0.45f)
                val y = -(py - cy) / (h * 0.45f)
                val (fx, fy) = when (kind) {
                    "source" -> x to y
                    "saddle" -> x to -y
                    else -> -y to x
                }
                val mag = hypot(fx.toDouble(), fy.toDouble()).coerceAtLeast(0.05)
                val len = (min(1.0, mag * 0.85) * maxLen).toFloat().coerceAtLeast(6f * d)
                val ux = (fx / mag).toFloat(); val uy = (-fy / mag).toFloat()
                scope.drawArrow(
                    Offset(px - ux * len * 0.4f, py - uy * len * 0.4f),
                    Offset(px + ux * len * 0.6f, py + uy * len * 0.6f),
                    if (kind == "vortex") pal.secondary else pal.primary,
                    1.8f * d, 5.5f * d, alreadyScaled = true
                )
            }
        }

        if (pal.illustrated) {
            if (kind == "source") {
                // Expanding outward flux ring showing positive divergence
                val pulse = ((state.phase * 0.65) % 1.0).toFloat()
                val rr = (12f + pulse * 36f) * d
                scope.drawCircle(pal.primary.copy(alpha = (1f - pulse) * 0.65f), rr, Offset(cx, cy), style = Stroke(2.2f * d))
            }
            // Spinning brass paddle-wheel curl probe at origin
            val spin = if (kind == "vortex") -state.phase * 2.4 else 0.0
            val wheelR = 16f * d
            scope.drawCircle(SceneMaterials.brassFill(pal.isDark).copy(alpha = 0.22f), wheelR, Offset(cx, cy))
            for (k in 0..3) {
                val a = spin + k * PI / 2
                scope.drawLine(
                    SceneMaterials.brassFill(pal.isDark),
                    Offset(cx, cy),
                    Offset(cx + (cos(a) * wheelR).toFloat(), cy + (sin(a) * wheelR).toFloat()),
                    2.8f * d
                )
            }
            scope.drawShadedBall(Offset(cx, cy), 6f * d, SceneMaterials.brassFill(pal.isDark), alreadyScaled = true)
        } else {
            // Schematic curl / flux probe circle at origin
            val probeR = 16f * d
            scope.drawCircle(pal.amber, probeR, Offset(cx, cy), style = Stroke(1.6f * d))
        }

        val (divStr, curlStr) = when (kind) {
            "source" -> "+2.0" to "0.0"
            "saddle" -> "0.0" to "0.0"
            else -> "0.0" to "+2.0"
        }
        scope.drawCanvasTag("div = $divStr | curl = $curlStr", w - 12f * d, 20f * d, pal.amber, pal, Paint.Align.RIGHT)
    }

    override fun getReadouts(state: VectorCalcState, params: ParamsMap): List<ReadoutItem> {
        val kind = params.str("field", "vortex")
        val (div, curl) = when (kind) {
            "source" -> "+2.0" to "0.0"
            "saddle" -> "0.0" to "0.0"
            else -> "0.0" to "+2.0"
        }
        return listOf(
            ReadoutItem("∇·F (Div)", div, "", 1),
            ReadoutItem("(∇×F)_z (Curl)", curl, "", 2)
        )
    }
}
