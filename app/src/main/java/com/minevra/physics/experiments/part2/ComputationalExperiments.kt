package com.minevra.physics.experiments.part2

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.minevra.physics.model.*
import com.minevra.physics.ui.*
import kotlin.math.*

// 68. 2D Wind Tunnel (Vortex Shedding / Potential + Karman Wake)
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
        scope.drawGrid(pal)
        val u0 = params.num("u0", 2.0)
        val re = params.num("re", 120.0)
        val cylX = w * 0.28f; val cylY = h * 0.50f; val rad = min(w, h) * 0.11f
        val wakeAmp = ((re - 40.0) / 160.0).coerceIn(0.0, 1.0) * 26.0

        for (lane in -4..4) {
            val yBase = cylY + lane * (h * 0.085f)
            val path = Path()
            val n = 72
            for (i in 0..n) {
                val x = (i.toFloat() / n) * w
                val dx = x - cylX; val dy = yBase - cylY
                val r2 = (dx * dx + dy * dy).coerceAtLeast(rad * rad * 1.1f)
                val deflect = (rad * rad / r2) * dy * 0.85f
                val wake = if (dx > rad) {
                    val decay = exp(-abs(dy) / (rad * 2.2f))
                    (wakeAmp * decay * sin(dx * 0.032 - state.t * u0 * 3.8 + lane * 0.4)).toFloat()
                } else 0f
                val py = yBase + deflect + wake
                if (i == 0) path.moveTo(x, py) else path.lineTo(x, py)
            }
            scope.drawPath(path, pal.primary.copy(alpha = 0.72f), style = Stroke(2f))
        }
        scope.drawCircle(pal.surface, rad, Offset(cylX, cylY))
        scope.drawCircle(pal.secondary, rad, Offset(cylX, cylY), style = Stroke(3f))
    }

    override fun getReadouts(state: WindTunnelState, params: ParamsMap): List<ReadoutItem> {
        val re = params.num("re", 120.0)
        return listOf(
            ReadoutItem("Re", fmt(re, 0), "", 1),
            ReadoutItem("Rejim", if (re < 47) "Laminer" else "Kármán Girdabı", "", 2)
        )
    }
}

// 69. Numerical Integrator Comparison (Euler vs Symplectic vs RK4)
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
        // Explicit Euler
        val nxE = state.xE + state.vE * h
        val nvE = state.vE - state.xE * h
        state.xE = nxE.coerceIn(-4.0, 4.0); state.vE = nvE.coerceIn(-4.0, 4.0)

        // Symplectic Euler
        state.vS -= state.xS * h
        state.xS += state.vS * h

        // RK4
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
        scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.24f
        scope.drawCircle(pal.muted.copy(alpha = 0.4f), sc, Offset(cx, cy), style = Stroke(1.5f))

        fun drawTrail(list: List<Pair<Double, Double>>, col: androidx.compose.ui.graphics.Color) {
            if (list.size < 2) return
            val path = Path()
            list.forEachIndexed { i, (x, v) ->
                val px = cx + (x * sc).toFloat(); val py = cy - (v * sc).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            scope.drawPath(path, col, style = Stroke(2.2f))
        }
        drawTrail(state.hE, pal.red)
        drawTrail(state.hS, pal.secondary)
        drawTrail(state.hR, pal.primary)
        scope.drawLabel("RK4", 24f, 34f, pal.primary, 22f)
        scope.drawLabel("Symplectic", 82f, 34f, pal.secondary, 22f)
        scope.drawLabel("Euler", 200f, 34f, pal.red, 22f)
    }

    override fun getReadouts(state: IntegratorState, params: ParamsMap) = listOf(
        ReadoutItem("E_RK4", fmt(0.5 * (state.xR * state.xR + state.vR * state.vR), 4), "", 1),
        ReadoutItem("E_Symp", fmt(0.5 * (state.xS * state.xS + state.vS * state.vS), 3), "", 2),
        ReadoutItem("E_Euler", fmt(0.5 * (state.xE * state.xE + state.vE * state.vE), 2), "", 4)
    )
}

// 70. Vector Calculus (Divergence & Curl)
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
        scope.drawGrid(pal)
        val kind = params.str("field", "vortex")
        val cx = w / 2f; val cy = h / 2f
        val cols = 10; val rows = 7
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
                val len = (min(26.0, mag * 22.0)).toFloat()
                val ux = (fx / mag).toFloat(); val uy = (-fy / mag).toFloat()
                scope.drawArrow(
                    Offset(px - ux * len * 0.4f, py - uy * len * 0.4f),
                    Offset(px + ux * len * 0.6f, py + uy * len * 0.6f),
                    if (kind == "vortex") pal.secondary else pal.primary,
                    2f, 6f
                )
            }
        }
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
