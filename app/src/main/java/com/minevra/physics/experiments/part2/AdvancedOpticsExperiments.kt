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

// 57. Fourier Synthesizer & FFT (Split Rotating Epicycles + Oscilloscope Waveform)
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
    override fun step(state: FourierState, params: ParamsMap, dt: Double) { state.phase += dt * 1.25 }

    override fun render(scope: DrawScope, w: Float, h: Float, state: FourierState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val kind = params.str("wave", "square")
        val terms = params.num("terms", 5.0).toInt()
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "FOURIER EPICYCLES & WAVE") else scope.drawGrid(pal)

        val cy = h * 0.52f
        val amp = h * 0.25f

        val waveStartX: Float
        val waveEndX = w - 16f * d

        if (pal.illustrated) {
            // Left mechanical rotating epicycle phasor assembly tracing the waveform!
            val epiCx = w * 0.23f
            waveStartX = w * 0.44f
            var px = epiCx
            var py = cy
            val drawTerms = terms.coerceAtMost(8)
            for (k in 1..drawTerms) {
                val (freq, coeff) = when (kind) {
                    "square" -> { val m = 2 * k - 1; m to (4.0 / (PI * m)) }
                    "saw" -> k to ((2.0 / (PI * k)) * (if (k % 2 == 1) 1.0 else -1.0))
                    else -> { val m = 2 * k - 1; m to ((8.0 / (PI * PI * m * m)) * (if (k % 2 == 1) 1.0 else -1.0)) }
                }
                val r = (abs(coeff) * amp * 0.68).toFloat()
                val angle = freq * state.phase + (if (coeff < 0) PI else 0.0)
                val nx = px + (cos(angle) * r).toFloat()
                val ny = py - (sin(angle) * r).toFloat()
                scope.drawCircle(pal.secondary.copy(alpha = 0.34f), r, Offset(px, py), style = Stroke(1.2f * d))
                scope.drawLine(SceneMaterials.brassFill(pal.isDark), Offset(px, py), Offset(nx, ny), 1.8f * d)
                scope.drawCircle(pal.amber, 2.2f * d, Offset(px, py))
                px = nx; py = ny
            }
            scope.drawShadedBall(Offset(px, py), 4.5f * d, pal.primary, alreadyScaled = true)
            // Compute exact y at x = state.phase for connecting horizontal dashed link
            var y0 = 0.0
            for (k in 1..terms) {
                y0 += when (kind) {
                    "square" -> { val m = 2 * k - 1; (4.0 / (PI * m)) * sin(m * state.phase) }
                    "saw" -> (2.0 / (PI * k)) * (if (k % 2 == 1) 1.0 else -1.0) * sin(k * state.phase)
                    else -> { val m = 2 * k - 1; (8.0 / (PI * PI * m * m)) * (if (k % 2 == 1) 1.0 else -1.0) * sin(m * state.phase) }
                }
            }
            val startPy = cy - (y0 * amp).toFloat()
            scope.drawDashedLine(Offset(px, py), Offset(waveStartX, startPy), pal.amber.copy(alpha = 0.8f), 1.3f * d, 5f * d, 4f * d, alreadyScaled = true)
            scope.drawCircle(pal.primary, 3.8f * d, Offset(waveStartX, startPy))
        } else {
            waveStartX = 24f * d
        }

        // Waveform axes & synthesis curve
        scope.drawLine(pal.axis, Offset(waveStartX, cy), Offset(waveEndX, cy), 1.5f * d)
        scope.drawLine(pal.axis, Offset(waveStartX, cy - amp * 1.3f), Offset(waveStartX, cy + amp * 1.3f), 1.5f * d)

        val path = Path(); val targetPath = Path()
        val n = 160
        val waveW = (waveEndX - waveStartX).coerceAtLeast(40f * d)
        for (i in 0..n) {
            val x = state.phase - (i.toDouble() / n) * 4 * PI
            var y = 0.0
            for (k in 1..terms) {
                y += when (kind) {
                    "square" -> { val m = 2 * k - 1; (4.0 / (PI * m)) * sin(m * x) }
                    "saw" -> (2.0 / (PI * k)) * (if (k % 2 == 1) 1.0 else -1.0) * sin(k * x)
                    else -> { val m = 2 * k - 1; (8.0 / (PI * PI * m * m)) * (if (k % 2 == 1) 1.0 else -1.0) * sin(m * x) }
                }
            }
            val ideal = when (kind) {
                "square" -> if (sin(x) >= 0) 1.0 else -1.0
                "saw" -> { val ph = ((x + PI) % (2 * PI) + 2 * PI) % (2 * PI) - PI; ph / PI }
                else -> (2.0 / PI) * asin(sin(x))
            }
            val sx = waveStartX + (i.toFloat() / n) * waveW
            val sy = cy - (y * amp).toFloat()
            val syT = cy - (ideal * amp).toFloat()
            if (i == 0) { path.moveTo(sx, sy); targetPath.moveTo(sx, syT) }
            else { path.lineTo(sx, sy); targetPath.lineTo(sx, syT) }
        }
        scope.drawPath(targetPath, pal.muted.copy(alpha = 0.42f), style = Stroke(1.3f * d))
        scope.drawPath(path, pal.primary, style = Stroke(2.4f * d))

        val labelTr = when (kind) { "square" -> "Kare"; "saw" -> "Testere"; else -> "Üçgen" }
        scope.drawCanvasTag("N = $terms ($labelTr)", waveEndX, 20f * d, pal.primary, pal, Paint.Align.RIGHT)
    }

    override fun getReadouts(state: FourierState, params: ParamsMap) = listOf(
        ReadoutItem("Harmonik", "N = ${params.num("terms", 5.0).toInt()}", "", 1),
        ReadoutItem("Biçim", params.str("wave", "square"), "", 2)
    )
}

// 58. Michelson Interferometer (Brass Eyepiece Telescope Viewport)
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
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "INTERFEROMETER EYEPIECE") else scope.drawGrid(pal)
        val dl = params.num("dl", 400.0)
        val lam = params.num("lambda", 532.0)
        val col = wavelengthToColor(lam)
        val cx = w / 2f; val cy = h / 2f + 4f * d
        val maxR = (min(w, h) * 0.39f).coerceAtLeast(50f * d)

        if (pal.illustrated) scope.drawCircle(Color(0xFF0A0A0D), maxR + 5f * d, Offset(cx, cy))
        val rings = 52
        for (i in rings downTo 1) {
            val frac = i.toDouble() / rings
            val r = maxR * frac.toFloat()
            // DPI-independent optical phase across eyepiece radius
            val phase = (4 * PI * dl / lam) + 28.0 * frac * frac
            val inten = cos(phase / 2.0).pow(2).toFloat()
            scope.drawCircle(col.copy(alpha = inten.coerceIn(0.05f, 0.94f)), r, Offset(cx, cy))
        }
        if (pal.illustrated) {
            // Optical crosshair & knurled metallic brass eyepiece rim
            scope.drawLine(pal.muted.copy(alpha = 0.55f), Offset(cx - maxR, cy), Offset(cx + maxR, cy), 1.0f * d)
            scope.drawLine(pal.muted.copy(alpha = 0.55f), Offset(cx, cy - maxR), Offset(cx, cy + maxR), 1.0f * d)
            scope.drawCircle(SceneMaterials.brassFill(pal.isDark), maxR + 4.5f * d, Offset(cx, cy), style = Stroke(6.5f * d))
            scope.drawCircle(SceneMaterials.steelDark(pal.isDark), maxR + 8f * d, Offset(cx, cy), style = Stroke(1.8f * d))
        } else {
            scope.drawCircle(pal.axis, maxR, Offset(cx, cy), style = Stroke(1.8f * d))
            scope.drawDashedLine(Offset(cx - maxR, cy), Offset(cx + maxR, cy), pal.muted, 1f * d, 5f * d, 4f * d, alreadyScaled = true)
            scope.drawDashedLine(Offset(cx, cy - maxR), Offset(cx, cy + maxR), pal.muted, 1f * d, 5f * d, 4f * d, alreadyScaled = true)
        }
        scope.drawCanvasTag("λ=${fmt(lam, 0)}nm | ΔL=${fmt(dl, 0)}nm", w - 12f * d, 20f * d, col, pal, Paint.Align.RIGHT)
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

// 59. Chladni Plates & 2D Membranes (Steel Acoustic Plate + Golden Sand)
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
        val d = scope.dpPx
        if (pal.illustrated) scope.drawLabBenchBackdrop(pal, h * 0.92f) else scope.drawGrid(pal)
        val m = params.num("m", 3.0)
        val n = params.num("n", 5.0)
        val pad = if (pal.illustrated) 26f * d else 20f * d
        val side = (min(w, h) - pad * 2f).coerceAtLeast(80f * d)
        val ox = (w - side) / 2f; val oy = (h - side) / 2f

        if (pal.illustrated) {
            // Brushed dark steel acoustic plate surface
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(ox - 2f * d, oy - 2f * d), Size(side + 4f * d, side + 4f * d), CornerRadius(4f * d, 4f * d))
        }
        val grid = 40
        val cw = side / grid
        for (j in 0 until grid) {
            for (i in 0 until grid) {
                val u = (i + 0.5) / grid; val v = (j + 0.5) / grid
                val z = cos(n * PI * u) * cos(m * PI * v) - cos(m * PI * u) * cos(n * PI * v)
                val nodal = exp(-(z * z) * 14.0).toFloat()
                val sandCol = if (pal.illustrated) Color(0xFFEBD69E) else pal.primary
                scope.drawRect(sandCol.copy(alpha = nodal.coerceIn(0.03f, 0.95f)), Offset(ox + i * cw, oy + j * cw), Size(cw + 0.8f, cw + 0.8f))
            }
        }
        if (pal.illustrated) {
            scope.drawRect(SceneMaterials.brassFill(pal.isDark), Offset(ox, oy), Size(side, side), style = Stroke(3.2f * d))
            // Central brass mounting bolt
            scope.drawShadedBall(Offset(ox + side / 2f, oy + side / 2f), 5.5f * d, SceneMaterials.brassFill(pal.isDark), alreadyScaled = true)
        } else {
            scope.drawRect(pal.axis, Offset(ox, oy), Size(side, side), style = Stroke(1.8f * d))
        }
        scope.drawCanvasTag("Mod (${m.toInt()}, ${n.toInt()})", ox + side, oy - 10f * d, pal.amber, pal, Paint.Align.RIGHT)
    }

    override fun getReadouts(state: ChladniState, params: ParamsMap) = listOf(
        ReadoutItem("Mod (m, n)", "(${params.num("m", 3.0).toInt()}, ${params.num("n", 5.0).toInt()})", "", 1)
    )
}

// 60. Dispersion (Phase vs Group Velocity in Optical Waveguide)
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
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "DISPERSIVE OPTICAL FIBER") else scope.drawGrid(pal)
        val vp = params.num("vp", 2.2); val vg = params.num("vg", 1.0)
        val cy = h * 0.52f; val amp = h * 0.28f
        val leftX = 16f * d; val rightX = w - 16f * d; val spanX = (rightX - leftX).coerceAtLeast(40f * d)

        if (pal.illustrated) {
            scope.drawRoundRect(SceneMaterials.glassTint(pal.isDark), Offset(leftX, cy - amp - 12f * d), Size(spanX, amp * 2 + 24f * d), CornerRadius(6f * d, 6f * d))
            scope.drawLine(SceneMaterials.glassBorder(pal.isDark), Offset(leftX, cy - amp - 12f * d), Offset(rightX, cy - amp - 12f * d), 2.2f * d)
            scope.drawLine(SceneMaterials.glassBorder(pal.isDark), Offset(leftX, cy + amp + 12f * d), Offset(rightX, cy + amp + 12f * d), 2.2f * d)
        } else {
            scope.drawLine(pal.axis, Offset(leftX, cy), Offset(rightX, cy), 1.4f * d)
        }

        val pWave = Path(); val pEnv = Path(); val pEnvBot = Path()
        val n = 180
        for (i in 0..n) {
            val x = (i.toDouble() / n) * 14.0
            val env = cos(0.45 * (x - vg * state.t))
            val y = env * sin(4.2 * (x - vp * state.t))
            val px = leftX + (i.toFloat() / n) * spanX
            if (i == 0) {
                pWave.moveTo(px, cy - (y * amp).toFloat())
                pEnv.moveTo(px, cy - (abs(env) * amp).toFloat())
                pEnvBot.moveTo(px, cy + (abs(env) * amp).toFloat())
            } else {
                pWave.lineTo(px, cy - (y * amp).toFloat())
                pEnv.lineTo(px, cy - (abs(env) * amp).toFloat())
                pEnvBot.lineTo(px, cy + (abs(env) * amp).toFloat())
            }
        }
        scope.drawPath(pEnv, pal.secondary.copy(alpha = 0.78f), style = Stroke(1.8f * d))
        scope.drawPath(pEnvBot, pal.secondary.copy(alpha = 0.45f), style = Stroke(1.4f * d))
        scope.drawPath(pWave, pal.primary, style = Stroke(2.4f * d))

        // Tracking dots for one group peak (v_g) and one phase crest (v_p)
        val gPos = (((vg * state.t) % 14.0) + 14.0) % 14.0
        val gx = leftX + (gPos / 14.0 * spanX).toFloat()
        if (pal.illustrated) scope.drawShadedBall(Offset(gx, cy - amp), 5.5f * d, pal.secondary, alreadyScaled = true)
        else scope.drawCircle(pal.secondary, 5f * d, Offset(gx, cy - amp))

        val pPos = (((vp * state.t + PI / 8.4) % 14.0) + 14.0) % 14.0
        val pxDot = leftX + (pPos / 14.0 * spanX).toFloat()
        val pYDot = cy - (cos(0.45 * (pPos - vg * state.t)) * amp).toFloat()
        if (pal.illustrated) scope.drawShadedBall(Offset(pxDot, pYDot), 4.8f * d, pal.amber, alreadyScaled = true)
        else scope.drawCircle(pal.amber, 4.5f * d, Offset(pxDot, pYDot))

        scope.drawCanvasTag("v_p=${fmt(vp, 1)} (Taşıyıcı)", leftX, h - 18f * d, pal.amber, pal)
        scope.drawCanvasTag("v_g=${fmt(vg, 1)} (Zarf)", rightX, h - 18f * d, pal.secondary, pal, Paint.Align.RIGHT)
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
