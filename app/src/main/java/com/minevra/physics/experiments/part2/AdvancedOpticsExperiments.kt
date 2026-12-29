package com.minevra.physics.experiments.part2

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.minevra.physics.model.*
import com.minevra.physics.ui.*
import kotlin.math.*

// 57. Fourier Synthesizer & FFT
class FourierState(var phase: Double = 0.0)

val fourierFftLabSpec = object : ExperimentSpec<FourierState> {
    override val controls = listOf(
        ControlDef.Select("wave", "Dalga Biçimi", listOf("square" to "Kare", "saw" to "Testere", "tri" to "Üçgen")),
        ControlDef.Slider("terms", "Harmonik Sayısı (N)", 1.0, 15.0, 1.0, "")
    )
    override val defaultParams = mapOf("wave" to "square", "terms" to 5.0)
    override val formulas = listOf(
        FormulaItem("Fourier Serisi", "f(x) = Σ [a_n cos(nx) + b_n sin(nx)]")
    )
    override val theoryTr = "Her periyodik sinyal harmonik sinüs ve kosinüs dalgalarının toplamı olarak sentezlenebilir; süreksizliklerde Gibbs olayı görülür."
    override val theoryEn = "Any periodic waveform can be synthesized from harmonic sinusoids; jump discontinuities display Gibbs ringing."

    override fun initState(params: ParamsMap) = FourierState()
    override fun step(state: FourierState, params: ParamsMap, dt: Double) { state.phase += dt * 1.2 }

    override fun render(scope: DrawScope, w: Float, h: Float, state: FourierState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val kind = params.str("wave", "square")
        val terms = params.num("terms", 5.0).toInt()
        val cy = h / 2f; val amp = h * 0.30f
        scope.drawLine(pal.axis, Offset(24f, cy), Offset(w - 24f, cy), 1.5f)

        val path = Path()
        val n = 160
        for (i in 0..n) {
            val x = (i.toDouble() / n) * 4 * PI + state.phase
            var y = 0.0
            for (k in 1..terms) {
                y += when (kind) {
                    "square" -> { val m = 2 * k - 1; (4.0 / (PI * m)) * sin(m * x) }
                    "saw" -> (2.0 / (PI * k)) * (if (k % 2 == 1) 1.0 else -1.0) * sin(k * x)
                    else -> { val m = 2 * k - 1; (8.0 / (PI * PI * m * m)) * (if (k % 2 == 1) 1.0 else -1.0) * sin(m * x) }
                }
            }
            val px = 24f + (i.toFloat() / n) * (w - 48f)
            val py = cy - (y * amp).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        scope.drawPath(path, pal.primary, style = Stroke(2.8f))
    }

    override fun getReadouts(state: FourierState, params: ParamsMap) = listOf(
        ReadoutItem("Harmonik", "N = ${params.num("terms", 5.0).toInt()}", "", 1),
        ReadoutItem("Biçim", params.str("wave", "square"), "", 2)
    )
}

// 58. Michelson Interferometer
class InterfState(var t: Double = 0.0)

val interferometerLabSpec = object : ExperimentSpec<InterfState> {
    override val controls = listOf(
        ControlDef.Slider("dl", "Ayna Kayması (ΔL)", 0.0, 2000.0, 20.0, "nm"),
        ControlDef.Slider("lambda", "Dalga Boyu (λ)", 400.0, 700.0, 10.0, "nm")
    )
    override val defaultParams = mapOf("dl" to 400.0, "lambda" to 532.0)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Faz Farkı", "Δφ = 4π ΔL / λ,   I = I₀ cos²(Δφ/2)")
    )
    override val theoryTr = "Michelson interferometresinde ayna λ/2 kadar kaydırıldığında dairesel girişim saçakları bir tam halka kayar."
    override val theoryEn = "Moving one mirror by λ/2 shifts the circular interference fringes by one full order."

    override fun initState(params: ParamsMap) = InterfState()
    override fun step(state: InterfState, params: ParamsMap, dt: Double) { state.t += dt }

    override fun render(scope: DrawScope, w: Float, h: Float, state: InterfState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val dl = params.num("dl", 400.0)
        val lam = params.num("lambda", 532.0)
        val col = wavelengthToColor(lam)
        val cx = w / 2f; val cy = h / 2f; val maxR = min(w, h) * 0.42f
        val rings = 48
        for (i in rings downTo 1) {
            val r = maxR * (i.toFloat() / rings)
            val phase = (4 * PI * dl / lam) + 0.0022 * r * r
            val inten = cos(phase / 2.0).pow(2).toFloat()
            scope.drawCircle(col.copy(alpha = inten.coerceIn(0.05f, 0.95f)), r, Offset(cx, cy))
        }
    }

    override fun getReadouts(state: InterfState, params: ParamsMap): List<ReadoutItem> {
        val dl = params.num("dl", 400.0); val lam = params.num("lambda", 532.0)
        val fringes = 2.0 * dl / lam
        return listOf(
            ReadoutItem("Saçak Kayması", fmt(fringes, 2), "", 1),
            ReadoutItem("λ", fmt(lam, 0), "nm", 2)
        )
    }
}

// 59. Chladni Plates & 2D Membranes
class ChladniState(var dummy: Int = 0)

val chladniMembranesSpec = object : ExperimentSpec<ChladniState> {
    override val controls = listOf(
        ControlDef.Slider("m", "Mod m", 1.0, 6.0, 1.0, ""),
        ControlDef.Slider("n", "Mod n", 1.0, 6.0, 1.0, "")
    )
    override val defaultParams = mapOf("m" to 3.0, "n" to 5.0)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Düğüm Çizgisi", "cos(nπx/L)cos(mπy/L) - cos(mπx/L)cos(nπy/L) = 0")
    )
    override val theoryTr = "Titreşen 2D metal plaka üzerindeki kum taneleri titreşim genliğinin sıfır olduğu düğüm çizgilerinde toplanarak Chladni desenleri oluşturur."
    override val theoryEn = "Sand grains collect along the zero-amplitude nodal curves of 2D standing acoustic modes on a vibrating plate."

    override fun initState(params: ParamsMap) = ChladniState()
    override fun step(state: ChladniState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: ChladniState, params: ParamsMap, pal: CanvasPalette) {
        val m = params.num("m", 3.0)
        val n = params.num("n", 5.0)
        val side = min(w, h) - 28f
        val ox = (w - side) / 2f; val oy = (h - side) / 2f
        val grid = 38
        val cw = side / grid
        for (j in 0 until grid) {
            for (i in 0 until grid) {
                val u = (i + 0.5) / grid; val v = (j + 0.5) / grid
                val z = cos(n * PI * u) * cos(m * PI * v) - cos(m * PI * u) * cos(n * PI * v)
                val nodal = exp(-(z * z) * 14.0).toFloat()
                scope.drawRect(pal.primary.copy(alpha = nodal.coerceIn(0.04f, 0.95f)), Offset(ox + i * cw, oy + j * cw), Size(cw + 0.5f, cw + 0.5f))
            }
        }
        scope.drawRect(pal.axis, Offset(ox, oy), Size(side, side), style = Stroke(2f))
    }

    override fun getReadouts(state: ChladniState, params: ParamsMap) = listOf(
        ReadoutItem("Mod (m, n)", "(${params.num("m", 3.0).toInt()}, ${params.num("n", 5.0).toInt()})", "", 1)
    )
}

// 60. Dispersion (Phase vs Group Velocity)
class DispersionState(var t: Double = 0.0)

val dispersionPhaseGroupSpec = object : ExperimentSpec<DispersionState> {
    override val controls = listOf(
        ControlDef.Slider("vp", "Faz Hızı (v_p)", 0.5, 4.0, 0.2, ""),
        ControlDef.Slider("vg", "Grup Hızı (v_g)", -2.0, 4.0, 0.2, "")
    )
    override val defaultParams = mapOf("vp" to 2.2, "vg" to 1.0)
    override val formulas = listOf(
        FormulaItem("Faz & Grup Hızı", "v_p = ω/k,   v_g = dω/dk")
    )
    override val theoryTr = "Dağılımlı (dispersive) ortamda taşıyıcı dalganın faz hızı v_p ile zarfın (enerjinin) grup hızı v_g birbirinden farklıdır."
    override val theoryEn = "In dispersive media, carrier phase velocity v_p = ω/k differs from envelope group velocity v_g = dω/dk."

    override fun initState(params: ParamsMap) = DispersionState()
    override fun step(state: DispersionState, params: ParamsMap, dt: Double) { state.t += dt }

    override fun render(scope: DrawScope, w: Float, h: Float, state: DispersionState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val vp = params.num("vp", 2.2); val vg = params.num("vg", 1.0)
        val cy = h / 2f; val amp = h * 0.32f
        val pWave = Path(); val pEnv = Path()
        val n = 160
        for (i in 0..n) {
            val x = (i.toDouble() / n) * 14.0
            val env = cos(0.45 * (x - vg * state.t))
            val y = env * sin(4.2 * (x - vp * state.t))
            val px = 20f + (i.toFloat() / n) * (w - 40f)
            if (i == 0) { pWave.moveTo(px, cy - (y * amp).toFloat()); pEnv.moveTo(px, cy - (abs(env) * amp).toFloat()) }
            else { pWave.lineTo(px, cy - (y * amp).toFloat()); pEnv.lineTo(px, cy - (abs(env) * amp).toFloat()) }
        }
        scope.drawPath(pEnv, pal.secondary.copy(alpha = 0.7f), style = Stroke(2f))
        scope.drawPath(pWave, pal.primary, style = Stroke(2.5f))
    }

    override fun getReadouts(state: DispersionState, params: ParamsMap): List<ReadoutItem> {
        val vp = params.num("vp", 2.2); val vg = params.num("vg", 1.0)
        return listOf(
            ReadoutItem("v_p", fmt(vp, 1), "", 1),
            ReadoutItem("v_g", fmt(vg, 1), "", 2),
            ReadoutItem("Rejim", if (vg < vp) "Normal" else "Anormal", "", 3)
        )
    }
}
