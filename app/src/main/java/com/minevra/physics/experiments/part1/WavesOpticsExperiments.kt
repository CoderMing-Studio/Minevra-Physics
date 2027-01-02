package com.minevra.physics.experiments.part1

import android.graphics.Paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.minevra.physics.model.*
import com.minevra.physics.ui.*
import kotlin.math.*

// 14. Double & Single Slit Wave Interference
class SlitState(var t: Double = 0.0)

val waveInterferenceSpec = object : ExperimentSpec<SlitState> {
    override val controls = listOf(
        ControlDef.Slider("lambda", "Dalga Boyu (λ)", 380.0, 720.0, 10.0, "nm"),
        ControlDef.Slider("d", "Yarık Aralığı (d)", 1.0, 8.0, 0.2, "μm"),
        ControlDef.Toggle("doubleSlit", "Çift Yarık")
    )
    override val defaultParams = mapOf("lambda" to 530.0, "d" to 3.0, "doubleSlit" to true)
    override val formulas = listOf(
        FormulaItem("Çift Yarık", "I(θ) = I₀ cos²(π d sin θ / λ) · sinc²(π a sin θ / λ)"),
        FormulaItem("Saçak Aralığı", "Δy = λ L / d")
    )
    override val theoryTr = "İki yarıktan geçen tutarlı ışık dalgaları yol farkına göre yapıcı ve yıkıcı girişim saçakları oluşturur."
    override val theoryEn = "Coherent waves from slits superpose constructively or destructively depending on path difference d sin θ."

    override fun initState(params: ParamsMap) = SlitState()
    override fun step(state: SlitState, params: ParamsMap, dt: Double) { state.t += dt }

    override fun render(scope: DrawScope, w: Float, h: Float, state: SlitState, params: ParamsMap, pal: CanvasPalette) {
        val dp = scope.dpPx
        val lam = params.num("lambda", 530.0) / 1000.0
        val dVal = params.num("d", 3.0)
        val dbl = params.bool("doubleSlit", true)
        val col = wavelengthToColor(params.num("lambda", 530.0))
        val slitX = w * 0.28f
        val cy = h / 2f
        val sep = if (dbl) (dVal * 4.5f * dp).toFloat() else 0f
        val gap = 4.5f * dp

        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "OPTICAL BENCH · SLIT")
            // Laser housing on left
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(12f * dp, cy - 11f * dp), Size(32f * dp, 22f * dp), CornerRadius(4f * dp, 4f * dp))
            scope.drawRect(SceneMaterials.brassFill(pal.isDark), Offset(42f * dp, cy - 5.5f * dp), Size(6f * dp, 11f * dp))
            scope.drawRect(col.copy(alpha = 0.24f), Offset(48f * dp, cy - (sep + 10f * dp)), Size((slitX - 48f * dp).coerceAtLeast(6f * dp), (sep + 10f * dp) * 2f))
        } else {
            scope.drawGrid(pal)
            scope.drawDashedLine(Offset(14f * dp, cy), Offset(w - 14f * dp, cy), pal.muted.copy(alpha = 0.45f), 1.1f * dp, 5f * dp, 4f * dp, alreadyScaled = true)
        }

        // Slit barrier with cut-out openings in both modes
        val barCol = if (pal.illustrated) SceneMaterials.steelFill(pal.isDark) else pal.axis
        val barW = 5f * dp
        val padY = 14f * dp
        if (dbl) {
            scope.drawRect(barCol, Offset(slitX - barW / 2f, padY), Size(barW, (cy - sep - gap - padY).coerceAtLeast(0f)))
            scope.drawRect(barCol, Offset(slitX - barW / 2f, cy - sep + gap), Size(barW, (2f * sep - 2f * gap).coerceAtLeast(0f)))
            scope.drawRect(barCol, Offset(slitX - barW / 2f, cy + sep + gap), Size(barW, (h - padY - (cy + sep + gap)).coerceAtLeast(0f)))
        } else {
            scope.drawRect(barCol, Offset(slitX - barW / 2f, padY), Size(barW, (cy - gap - padY).coerceAtLeast(0f)))
            scope.drawRect(barCol, Offset(slitX - barW / 2f, cy + gap), Size(barW, (h - padY - (cy + gap)).coerceAtLeast(0f)))
        }

        val maxR = (w * 0.56f)
        for (k in 0..7) {
            val r = (((k / 8.0 + state.t * 0.28) % 1.0) * maxR).toFloat()
            val alpha = (1f - r / maxR).coerceIn(0.10f, 0.55f)
            if (dbl) {
                scope.drawCircle(col.copy(alpha = alpha), r, Offset(slitX, cy - sep), style = Stroke(1.5f * dp))
                scope.drawCircle(col.copy(alpha = alpha), r, Offset(slitX, cy + sep), style = Stroke(1.5f * dp))
            } else {
                scope.drawCircle(col.copy(alpha = alpha), r, Offset(slitX, cy), style = Stroke(1.5f * dp))
            }
        }

        val screenX = w * 0.84f
        val screenW = 18f * dp
        if (pal.illustrated) {
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(screenX - 2f * dp, padY), Size(screenW + 4f * dp, h - 2 * padY), CornerRadius(3f * dp, 3f * dp))
        }
        val path = Path()
        val n = 120
        for (i in 0..n) {
            val u = (i.toDouble() / n) * 2.0 - 1.0
            val sinTh = u * 0.45
            val beta = PI * 0.8 * sinTh / lam
            val sinc = if (abs(beta) < 1e-4) 1.0 else sin(beta) / beta
            val alpha = PI * dVal * sinTh / lam
            val intensity = (sinc * sinc) * (if (dbl) cos(alpha).pow(2) else 1.0)
            val sy = padY + (i.toFloat() / n) * (h - 2 * padY)
            scope.drawLine(col.copy(alpha = intensity.toFloat().coerceIn(0.03f, 1f)), Offset(screenX, sy), Offset(screenX + screenW, sy), 2.5f * dp)
            val px = screenX - 6f * dp - (intensity * 54f * dp).toFloat()
            if (i == 0) path.moveTo(px, sy) else path.lineTo(px, sy)
        }
        scope.drawPath(path, pal.primary, style = Stroke(2.2f * dp))
        scope.drawCanvasTag("I(θ)", screenX - 10f * dp, 24f * dp, pal.primary, pal, Paint.Align.RIGHT)
    }

    override fun getReadouts(state: SlitState, params: ParamsMap): List<ReadoutItem> {
        val lam = params.num("lambda", 530.0)
        val d = params.num("d", 3.0)
        val firstDeg = Math.toDegrees(asin((lam / (d * 1000.0)).coerceIn(0.0, 0.99)))
        return listOf(
            ReadoutItem("λ", fmt(lam, 0), "nm", 1),
            ReadoutItem("d", fmt(d, 1), "μm", 2),
            ReadoutItem("θ₁", fmt(firstDeg, 1), "°", 3)
        )
    }
}

// 15. Doppler Effect & Mach Cone (Steam Train Diorama + Crisp Wavefront Schematic)
class DopplerWave(val x: Double, val y: Double, var r: Double)
class DopplerState(var sx: Double = 0.2, var timer: Double = 0.0, var t: Double = 0.0, val waves: MutableList<DopplerWave> = mutableListOf())

val dopplerEffectSpec = object : ExperimentSpec<DopplerState> {
    override val controls = listOf(
        ControlDef.Slider("mach", "Kaynak Hızı (Mach)", 0.0, 1.8, 0.05, "M")
    )
    override val defaultParams = mapOf("mach" to 0.65)
    override val formulas = listOf(
        FormulaItem("Doppler Frekansı", "f' = f₀ · c / (c ∓ v_s)"),
        FormulaItem("Mach Açısı (M > 1)", "sin α = 1 / M")
    )
    override val theoryTr = "Hareketli kaynak önündeki dalga cephelerini sıkıştırır; ses hızını aştığında (M > 1) şok dalgası Mach konisi oluşur."
    override val theoryEn = "A moving source compresses wavefronts ahead of it; supersonic motion (M > 1) forms a Mach shock cone."

    override fun initState(params: ParamsMap) = DopplerState()

    override fun step(state: DopplerState, params: ParamsMap, dt: Double) {
        val c = 0.28
        val vs = params.num("mach", 0.65) * c
        state.sx += vs * dt
        state.t += dt
        if (state.sx > 0.90) { state.sx = 0.14; state.waves.clear() }
        state.timer += dt
        if (state.timer >= 0.16) {
            state.timer = 0.0
            state.waves.add(DopplerWave(state.sx, 0.66, 0.0))
            if (state.waves.size > 24) state.waves.removeAt(0)
        }
        state.waves.forEach { it.r += c * dt }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: DopplerState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val scale = min(w, h)
        val trackY = h * 0.74f
        val trainX = (state.sx * w).toFloat()
        val mach = params.num("mach", 0.65)

        if (pal.illustrated) {
            scope.drawOutdoorBackdrop(pal, trackY)
            // Railway track & sleepers
            scope.drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(0f, trackY - 1f * d), Offset(w, trackY - 1f * d), 2f * d)
            var rx = 6f * d
            while (rx < w) {
                scope.drawRect(SceneMaterials.woodStroke(pal.isDark), Offset(rx, trackY), Size(5f * d, 3.5f * d))
                rx += 14f * d
            }
            scope.drawHouseWithTrees(w * 0.86f, trackY, pal, 0.92f)
            // Shaded acoustic wavefront rings (reference-style warm amber bands)
            state.waves.forEach { wv ->
                val alpha = (1f - (wv.r / 0.85).toFloat()).coerceIn(0.08f, 0.78f)
                val rPx = (wv.r * scale).toFloat()
                scope.drawCircle(
                    pal.amber.copy(alpha = alpha * 0.68f),
                    rPx,
                    Offset((wv.x * w).toFloat(), trackY - 13f * d),
                    style = Stroke(2.4f * d)
                )
            }
            scope.drawLocomotive(Offset(trainX, trackY - 10f * d), pal, state.t * 1.4, 0.95f)
            scope.drawCanvasTag(if (mach > 1.0) "SÜPERSONİK M=${fmt(mach, 2)}" else "M = ${fmt(mach, 2)}", 14f * d, 22f * d, if (mach > 1.0) pal.amber else pal.primary, pal)
        } else {
            scope.drawGrid(pal)
            scope.drawDashedLine(Offset(14f * d, h * 0.5f), Offset(w - 14f * d, h * 0.5f), pal.muted.copy(alpha = 0.45f), 1.2f * d, 5f * d, 4f * d, alreadyScaled = true)
            state.waves.forEach { wv ->
                val alpha = (1f - (wv.r / 0.85).toFloat()).coerceIn(0.12f, 0.85f)
                scope.drawCircle(pal.secondary.copy(alpha = alpha), (wv.r * scale).toFloat(), Offset((wv.x * w).toFloat(), h * 0.5f), style = Stroke(1.8f * d))
            }
            // Mach shock cone tangent lines when M > 1
            if (mach > 1.02) {
                val sinA = 1.0 / mach
                val coneAng = asin(sinA)
                val len = min(w, h) * 0.55f
                scope.drawDashedLine(Offset(trainX, h * 0.5f), Offset(trainX - (cos(coneAng) * len).toFloat(), h * 0.5f - (sin(coneAng) * len).toFloat()), pal.amber, 1.8f * d, 6f * d, 4f * d, alreadyScaled = true)
                scope.drawDashedLine(Offset(trainX, h * 0.5f), Offset(trainX - (cos(coneAng) * len).toFloat(), h * 0.5f + (sin(coneAng) * len).toFloat()), pal.amber, 1.8f * d, 6f * d, 4f * d, alreadyScaled = true)
            }
            scope.drawCircle(pal.primary, 7f * d, Offset(trainX, h * 0.5f))
            scope.drawArrow(Offset(trainX, h * 0.5f), Offset(trainX + (26f * d * mach.toFloat().coerceAtLeast(0.3f)), h * 0.5f), pal.primary, 2f * d, 6.5f * d, alreadyScaled = true)
        }
    }

    override fun getReadouts(state: DopplerState, params: ParamsMap): List<ReadoutItem> {
        val m = params.num("mach", 0.65)
        val fFront = if (m < 0.99) 1.0 / (1.0 - m) else Double.NaN
        val fBack = 1.0 / (1.0 + m)
        return listOf(
            ReadoutItem("Mach", fmt(m, 2), "", 1),
            ReadoutItem("f_ön/f₀", fmt(fFront, 2), "", 2),
            ReadoutItem("f_arka/f₀", fmt(fBack, 2), "", 0)
        )
    }
}

// 16. Standing Waves (Acoustic Sonometer Box + Nodal Schematic)
class StandingWaveState(var t: Double = 0.0)

val standingWavesSpec = object : ExperimentSpec<StandingWaveState> {
    override val controls = listOf(
        ControlDef.Slider("n", "Harmonik (n)", 1.0, 8.0, 1.0, ""),
        ControlDef.Slider("amp", "Genlik (A)", 0.2, 1.0, 0.05, ""),
        ControlDef.Slider("freq", "Frekans", 0.5, 4.0, 0.1, "Hz")
    )
    override val defaultParams = mapOf("n" to 3.0, "amp" to 0.75, "freq" to 1.5)
    override val formulas = listOf(
        FormulaItem("Duran Dalga", "y(x,t) = 2A sin(nπx/L) cos(ωt)"),
        FormulaItem("Dalga Boyu", "λ_n = 2L / n")
    )
    override val theoryTr = "İki ucu sabit telde zıt yönlü dalgaların girişimi sabit düğüm noktaları ve karınlar oluşturur."
    override val theoryEn = "Superposition of counter-propagating waves on a fixed string forms stationary nodes and antinodes."

    override fun initState(params: ParamsMap) = StandingWaveState()
    override fun step(state: StandingWaveState, params: ParamsMap, dt: Double) { state.t += dt }

    override fun render(scope: DrawScope, w: Float, h: Float, state: StandingWaveState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val n = params.num("n", 3.0).toInt()
        val amp = params.num("amp", 0.75) * (h * 0.26)
        val f = params.num("freq", 1.5)
        val cy = h * 0.46f
        val x0 = 26f * d; val x1 = w - 26f * d; val len = x1 - x0

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.86f)
            val boxTop = h * 0.68f
            scope.drawRoundRect(SceneMaterials.woodFill(pal.isDark), Offset(x0 - 12f * d, boxTop), Size(len + 24f * d, h * 0.18f), CornerRadius(5f * d, 5f * d))
            scope.drawRoundRect(SceneMaterials.woodStroke(pal.isDark), Offset(x0 - 12f * d, boxTop), Size(len + 24f * d, h * 0.18f), CornerRadius(5f * d, 5f * d), style = Stroke(1.8f * d))
            scope.drawCircle(SceneMaterials.woodStroke(pal.isDark), 13f * d, Offset(w / 2f, boxTop + h * 0.09f))
            scope.drawRect(SceneMaterials.brassFill(pal.isDark), Offset(x0 - 3.5f * d, cy - 6f * d), Size(7f * d, boxTop - cy + 6f * d))
            scope.drawRect(SceneMaterials.brassFill(pal.isDark), Offset(x1 - 3.5f * d, cy - 6f * d), Size(7f * d, boxTop - cy + 6f * d))
            scope.drawCircle(SceneMaterials.brassDark(pal.isDark), 6f * d, Offset(x0, cy))
            scope.drawCircle(SceneMaterials.brassDark(pal.isDark), 6f * d, Offset(x1, cy))
        } else {
            scope.drawGrid(pal)
            scope.drawLine(pal.axis, Offset(x0, cy - 38f * d), Offset(x0, cy + 38f * d), 2.5f * d)
            scope.drawLine(pal.axis, Offset(x1, cy - 38f * d), Offset(x1, cy + 38f * d), 2.5f * d)
            scope.drawCanvasTag("λ = 2L / $n", w / 2f, h - 18f * d, pal.muted, pal, Paint.Align.CENTER)
        }

        scope.drawDashedLine(Offset(x0, cy), Offset(x1, cy), pal.axis.copy(alpha = 0.55f), 1.2f * d, 5f * d, 4f * d, alreadyScaled = true)
        val envTop = Path(); val envBot = Path(); val wavePath = Path()
        val steps = 120
        val cosT = cos(2 * PI * f * state.t)
        for (i in 0..steps) {
            val u = i.toDouble() / steps
            val x = x0 + (u * len).toFloat()
            val s = sin(n * PI * u)
            val y = cy - (amp * s * cosT).toFloat()
            val ye1 = cy - (amp * abs(s)).toFloat()
            val ye2 = cy + (amp * abs(s)).toFloat()
            if (i == 0) { wavePath.moveTo(x, y); envTop.moveTo(x, ye1); envBot.moveTo(x, ye2) }
            else { wavePath.lineTo(x, y); envTop.lineTo(x, ye1); envBot.lineTo(x, ye2) }
        }
        scope.drawPath(envTop, pal.muted.copy(alpha = 0.35f), style = Stroke(1.3f * d))
        scope.drawPath(envBot, pal.muted.copy(alpha = 0.35f), style = Stroke(1.3f * d))
        scope.drawPath(wavePath, pal.primary, style = Stroke(2.6f * d, cap = StrokeCap.Round))
        for (k in 0..n) {
            val nx = x0 + (k.toFloat() / n) * len
            scope.drawCircle(pal.secondary, 4.8f * d, Offset(nx, cy))
        }
    }

    override fun getReadouts(state: StandingWaveState, params: ParamsMap): List<ReadoutItem> {
        val n = params.num("n", 3.0).toInt()
        return listOf(
            ReadoutItem("Harmonik", "n = $n", "", 1),
            ReadoutItem("Düğüm", "${n + 1}", "", 2),
            ReadoutItem("Karın", "$n", "", 3)
        )
    }
}

// 17. Geometric Optics (Candle + Glass Lens on Optical Rail)
class OpticsState(var dummy: Int = 0)

val geometricOpticsSpec = object : ExperimentSpec<OpticsState> {
    override val controls = listOf(
        ControlDef.Slider("f", "Odak Uzaklığı (f)", -120.0, 120.0, 5.0, "mm"),
        ControlDef.Slider("do", "Cisim Uzaklığı (d_o)", 40.0, 260.0, 5.0, "mm"),
        ControlDef.Slider("ho", "Cisim Boyu (h_o)", 20.0, 80.0, 5.0, "mm")
    )
    override val defaultParams = mapOf("f" to 70.0, "do" to 150.0, "ho" to 50.0)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("İnce Mercek", "1/f = 1/d_o + 1/d_i"),
        FormulaItem("Büyütme", "m = -d_i / d_o = h_i / h_o")
    )
    override val theoryTr = "Pozitif f ince kenarlı (yakınsak), negatif f kalın kenarlı (ıraksak) merceği temsil eder. Asal ışınlar görüntüyü oluşturur."
    override val theoryEn = "Thin lens equation relates object distance, image distance, and focal length; positive f is converging, negative is diverging."

    override fun initState(params: ParamsMap) = OpticsState()
    override fun step(state: OpticsState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: OpticsState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val cx = w / 2f; val cy = h * 0.50f
        val f = params.num("f", 70.0).let { if (abs(it) < 10.0) 10.0 else it }
        val doVal = params.num("do", 150.0)
        val ho = params.num("ho", 50.0)
        val di = 1.0 / (1.0 / f - 1.0 / doVal)
        val hi = -ho * (di / doVal)
        val sc = w / 560f

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.86f)
            scope.drawRoundRect(SceneMaterials.steelFill(pal.isDark), Offset(16f * d, h * 0.82f), Size(w - 32f * d, 8f * d), CornerRadius(3f * d, 3f * d))
            scope.drawRect(SceneMaterials.steelDark(pal.isDark), Offset(cx - 3.5f * d, h * 0.78f), Size(7f * d, h * 0.06f))
            scope.drawDashedLine(Offset(0f, cy), Offset(w, cy), pal.axis.copy(alpha = 0.5f), 1.2f * d, 5f * d, 4f * d, alreadyScaled = true)
            scope.drawGlassLens(cx, 20f * d, h * 0.78f, converging = f > 0, pal = pal)
        } else {
            scope.drawGrid(pal)
            scope.drawLine(pal.axis, Offset(0f, cy), Offset(w, cy), 1.6f * d)
            // Classic schematic double-arrow lens symbol
            val lTop = 20f * d; val lBot = h - 20f * d
            scope.drawLine(pal.secondary, Offset(cx, lTop), Offset(cx, lBot), 2.5f * d)
            val sgn = if (f > 0) 1f else -1f
            scope.drawLine(pal.secondary, Offset(cx, lTop), Offset(cx - 8f * d, lTop + 9f * d * sgn), 2.2f * d)
            scope.drawLine(pal.secondary, Offset(cx, lTop), Offset(cx + 8f * d, lTop + 9f * d * sgn), 2.2f * d)
            scope.drawLine(pal.secondary, Offset(cx, lBot), Offset(cx - 8f * d, lBot - 9f * d * sgn), 2.2f * d)
            scope.drawLine(pal.secondary, Offset(cx, lBot), Offset(cx + 8f * d, lBot - 9f * d * sgn), 2.2f * d)
        }

        // Focal points F & F'
        val fPx = (abs(f) * sc).toFloat()
        scope.drawCircle(pal.amber, 4.5f * d, Offset(cx + fPx, cy))
        scope.drawCircle(pal.amber, 4.5f * d, Offset(cx - fPx, cy))
        scope.drawLabel("F", cx + fPx, cy + 16f * d, pal.amber, 10.5f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
        scope.drawLabel("F'", cx - fPx, cy + 16f * d, pal.amber, 10.5f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)

        val objX = cx - (doVal * sc).toFloat()
        val objY = cy - (ho * sc).toFloat()
        val imgX = (cx + (di * sc).toFloat()).coerceIn(14f * d, w - 14f * d)
        val imgY = (cy - (hi * sc).toFloat()).coerceIn(16f * d, h - 16f * d)

        if (abs(di) < 2000) {
            scope.drawLine(pal.amber.copy(alpha = 0.85f), Offset(objX, objY), Offset(cx, objY), 1.8f * d)
            scope.drawLine(pal.amber.copy(alpha = 0.85f), Offset(cx, objY), Offset(imgX, imgY), 1.8f * d)
            scope.drawLine(pal.primary.copy(alpha = 0.65f), Offset(objX, objY), Offset(imgX, imgY), 1.8f * d)
        }

        if (pal.illustrated) {
            scope.drawCandle(objX, cy, (ho * sc).toFloat(), pal, pal.primary)
            if (abs(di) < 2000) {
                scope.drawCandle(imgX, cy, (hi * sc).toFloat().coerceIn(-h * 0.38f, h * 0.38f), pal, pal.secondary.copy(alpha = if (di > 0) 0.92f else 0.52f))
            }
        } else {
            scope.drawArrow(Offset(objX, cy), Offset(objX, objY), pal.primary, 2.5f * d, 7.5f * d, alreadyScaled = true)
            scope.drawCanvasTag("Cisim", objX, objY - 12f * d, pal.primary, pal, Paint.Align.CENTER)
            if (abs(di) < 2000) {
                scope.drawArrow(Offset(imgX, cy), Offset(imgX, imgY), pal.secondary, 2.5f * d, 7.5f * d, alreadyScaled = true)
                scope.drawCanvasTag("Görüntü", imgX, imgY + (if (hi < 0) 14f else -12f) * d, pal.secondary, pal, Paint.Align.CENTER)
            }
        }
    }

    override fun getReadouts(state: OpticsState, params: ParamsMap): List<ReadoutItem> {
        val f = params.num("f", 70.0).let { if (abs(it) < 10.0) 10.0 else it }
        val doVal = params.num("do", 150.0)
        val di = 1.0 / (1.0 / f - 1.0 / doVal)
        val m = -di / doVal
        return listOf(
            ReadoutItem("d_i", fmt(di, 1), "mm", 1),
            ReadoutItem("Büyütme", fmt(m, 2), "×", 2),
            ReadoutItem("Tür", if (di > 0) "Gerçek" else "Sanal", "", 3)
        )
    }
}

// 18. Snell's Law & Total Internal Reflection (Laser Pointer + Refraction Tank)
class SnellState(var dummy: Int = 0)

val snellTotalReflectionSpec = object : ExperimentSpec<SnellState> {
    override val controls = listOf(
        ControlDef.Slider("theta1", "Geliş Açısı (θ₁)", 0.0, 85.0, 1.0, "°"),
        ControlDef.Slider("n1", "Ortam 1 (n₁)", 1.0, 2.4, 0.05, ""),
        ControlDef.Slider("n2", "Ortam 2 (n₂)", 1.0, 2.4, 0.05, "")
    )
    override val defaultParams = mapOf("theta1" to 42.0, "n1" to 1.5, "n2" to 1.0)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Snell Yasası", "n₁ sin θ₁ = n₂ sin θ₂"),
        FormulaItem("Kritik Açı", "θ_c = arcsin(n₂ / n₁)  (n₁ > n₂)")
    )
    override val theoryTr = "Işık çok yoğun ortamdan az yoğun ortama geçerken geliş açısı kritik açıyı aşarsa tam iç yansıma gerçekleşir."
    override val theoryEn = "Light refracts according to Snell's law; when n₁ > n₂ and θ₁ exceeds the critical angle, total internal reflection occurs."

    override fun initState(params: ParamsMap) = SnellState()
    override fun step(state: SnellState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: SnellState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val cx = w / 2f; val cy = h / 2f
        val n1 = params.num("n1", 1.5); val n2 = params.num("n2", 1.0)
        val deg1 = params.num("theta1", 42.0)
        val th1 = Math.toRadians(deg1)
        val sin2 = (n1 / n2) * sin(th1)
        val tir = sin2 > 1.0

        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "REFRACTION TANK")
            val a1 = ((n1 - 1.0) * 0.25).toFloat().coerceIn(0f, 0.38f)
            val a2 = ((n2 - 1.0) * 0.25).toFloat().coerceIn(0f, 0.38f)
            scope.drawRect(SceneMaterials.waterTop(pal.isDark).copy(alpha = a1), Offset(8f * d, 8f * d), Size(w - 16f * d, cy - 8f * d))
            scope.drawRect(SceneMaterials.waterBot(pal.isDark).copy(alpha = a2), Offset(8f * d, cy), Size(w - 16f * d, h - cy - 8f * d))
            scope.drawLine(SceneMaterials.glassBorder(pal.isDark), Offset(8f * d, cy), Offset(w - 8f * d, cy), 2.2f * d)
            scope.drawCircle(pal.muted.copy(alpha = 0.28f), min(w, h) * 0.32f, Offset(cx, cy), style = Stroke(1.3f * d))
        } else {
            scope.drawGrid(pal)
            scope.drawRect(pal.secondary.copy(alpha = 0.12f), Offset(0f, cy), Size(w, h - cy))
            scope.drawLine(pal.axis, Offset(0f, cy), Offset(w, cy), 2f * d)
        }
        scope.drawCanvasTag("n₁ = ${fmt(n1, 2)}", 18f * d, cy - 16f * d, pal.muted, pal)
        scope.drawCanvasTag("n₂ = ${fmt(n2, 2)}", 18f * d, cy + 18f * d, pal.muted, pal)

        scope.drawDashedLine(Offset(cx, 14f * d), Offset(cx, h - 14f * d), pal.muted, 1.3f * d, 5f * d, 4f * d, alreadyScaled = true)

        val len = min(w, h) * 0.40f
        val ix = cx - (sin(th1) * len).toFloat()
        val iy = cy - (cos(th1) * len).toFloat()
        scope.drawArrow(Offset(ix, iy), Offset(cx, cy), pal.primary, 2.5f * d, 8f * d, alreadyScaled = true)
        scope.drawAngleArc(Offset(cx, cy), 24f, -90f - deg1.toFloat(), deg1.toFloat(), pal.primary, "${fmt(deg1, 0)}°")

        if (pal.illustrated) {
            scope.rotate((90.0 - deg1).toFloat(), Offset(ix, iy)) {
                drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(ix - 16f * d, iy - 6f * d), Size(20f * d, 12f * d), CornerRadius(3f * d, 3f * d))
                drawRect(SceneMaterials.brassFill(pal.isDark), Offset(ix + 2f * d, iy - 3.5f * d), Size(4.5f * d, 7f * d))
            }
        }

        val rx = cx + (sin(th1) * len).toFloat()
        val ry = cy - (cos(th1) * len).toFloat()
        scope.drawArrow(Offset(cx, cy), Offset(rx, ry), if (tir) pal.primary else pal.primary.copy(alpha = 0.45f), (if (tir) 2.5f else 1.8f) * d, 7.5f * d, alreadyScaled = true)

        if (!tir) {
            val th2 = asin(sin2)
            val deg2 = Math.toDegrees(th2)
            val tx = cx + (sin(th2) * len).toFloat()
            val ty = cy + (cos(th2) * len).toFloat()
            scope.drawArrow(Offset(cx, cy), Offset(tx, ty), pal.secondary, 2.5f * d, 8f * d, alreadyScaled = true)
            scope.drawAngleArc(Offset(cx, cy), 24f, 90f - deg2.toFloat(), deg2.toFloat(), pal.secondary, "${fmt(deg2, 0)}°")
        } else {
            scope.drawCanvasTag("TAM İÇ YANSIMA (TIR)", cx, cy + 34f * d, pal.amber, pal, Paint.Align.CENTER)
        }
    }

    override fun getReadouts(state: SnellState, params: ParamsMap): List<ReadoutItem> {
        val n1 = params.num("n1", 1.5); val n2 = params.num("n2", 1.0)
        val th1 = params.num("theta1", 42.0)
        val sin2 = (n1 / n2) * sin(Math.toRadians(th1))
        val th2 = if (sin2 <= 1.0) fmt(Math.toDegrees(asin(sin2)), 1) else "TIR"
        val tc = if (n1 > n2) fmt(Math.toDegrees(asin(n2 / n1)), 1) else "—"
        return listOf(
            ReadoutItem("θ₁", fmt(th1, 1), "°", 1),
            ReadoutItem("θ₂", th2, if (sin2 <= 1.0) "°" else "", 2),
            ReadoutItem("θ_c", tc, if (n1 > n2) "°" else "", 3)
        )
    }
}

// 19. Polarization & Malus Law (3D Interactive Polarizing Disc)
class PolarizationState(var phase: Double = 0.0, var yaw: Double = 0.55, var pitch: Double = 0.25)

val polarizationMalusSpec = object : ExperimentSpec<PolarizationState> {
    override val controls = listOf(
        ControlDef.Slider("angle", "Analizör Açısı (θ)", 0.0, 180.0, 2.0, "°"),
        ControlDef.Slider("i0", "Giriş Şiddeti (I₀)", 1.0, 10.0, 0.5, "W/m²")
    )
    override val defaultParams = mapOf("angle" to 45.0, "i0" to 10.0)
    override val formulas = listOf(
        FormulaItem("Malus Yasası", "I = I₀ cos² θ")
    )
    override val theoryTr = "Doğrusal polarize ışık, polarizasyon ekseniyle θ açısı yapan bir analizörden geçerken şiddeti cos²θ oranında azalır."
    override val theoryEn = "Linearly polarized light passing through an analyzer at angle θ transmits intensity I = I₀ cos²θ. Drag to rotate 3D view."

    override fun initState(params: ParamsMap) = PolarizationState()
    override fun step(state: PolarizationState, params: ParamsMap, dt: Double) { state.phase += dt * 4.0 }
    override fun onDrag(dx: Float, dy: Float, x: Float, y: Float, w: Float, h: Float, state: PolarizationState, params: ParamsMap) {
        state.yaw += dx * 0.008
        state.pitch = (state.pitch + dy * 0.008).coerceIn(-1.1, 1.1)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: PolarizationState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "3D POLARIZER") else scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.24f
        val th = Math.toRadians(params.num("angle", 45.0))
        val cosT = cos(th)

        val a0 = project3D(Vec3(0.0, 0.0, -2.2), state.yaw, state.pitch, cx, cy, sc)
        val a1 = project3D(Vec3(0.0, 0.0, 2.2), state.yaw, state.pitch, cx, cy, sc)
        scope.drawArrow(Offset(a0.x, a0.y), Offset(a1.x, a1.y), pal.axis, 1.8f * d, 6.5f * d, alreadyScaled = true)

        val discPath = Path()
        for (i in 0..32) {
            val a = i * 2 * PI / 32
            val p = project3D(Vec3(cos(a) * 0.85, sin(a) * 0.85, 0.0), state.yaw, state.pitch, cx, cy, sc)
            if (i == 0) discPath.moveTo(p.x, p.y) else discPath.lineTo(p.x, p.y)
        }
        discPath.close()
        if (pal.illustrated) scope.drawPath(discPath, SceneMaterials.glassTint(pal.isDark))
        for (k in -3..3) {
            val off = k * 0.20
            val halfL = sqrt((0.80 * 0.80 - off * off).coerceAtLeast(0.01))
            val sx = sin(th); val sy = cos(th)
            val nx = cos(th); val ny = -sin(th)
            val pA = project3D(Vec3(nx * off - sx * halfL, ny * off - sy * halfL, 0.0), state.yaw, state.pitch, cx, cy, sc)
            val pB = project3D(Vec3(nx * off + sx * halfL, ny * off + sy * halfL, 0.0), state.yaw, state.pitch, cx, cy, sc)
            scope.drawLine(pal.secondary.copy(alpha = 0.55f), Offset(pA.x, pA.y), Offset(pB.x, pB.y), 1.3f * d)
        }
        scope.drawPath(discPath, pal.secondary, style = Stroke(2.4f * d))

        val path1 = Path(); val path2 = Path()
        for (i in 0..40) {
            val z = -2.1 + 2.1 * i / 40.0
            val e = 0.72 * sin(4.5 * z - state.phase)
            val p = project3D(Vec3(0.0, e, z), state.yaw, state.pitch, cx, cy, sc)
            val p0 = project3D(Vec3(0.0, 0.0, z), state.yaw, state.pitch, cx, cy, sc)
            if (i % 4 == 0) scope.drawLine(pal.primary.copy(alpha = 0.4f), Offset(p0.x, p0.y), Offset(p.x, p.y), 1.3f * d)
            if (i == 0) path1.moveTo(p.x, p.y) else path1.lineTo(p.x, p.y)
        }
        for (i in 0..40) {
            val z = 2.1 * i / 40.0
            val e = 0.72 * cosT * sin(4.5 * z - state.phase)
            val p = project3D(Vec3(e * sin(th), e * cos(th), z), state.yaw, state.pitch, cx, cy, sc)
            val p0 = project3D(Vec3(0.0, 0.0, z), state.yaw, state.pitch, cx, cy, sc)
            if (i % 4 == 0) scope.drawLine(pal.secondary.copy(alpha = 0.4f), Offset(p0.x, p0.y), Offset(p.x, p.y), 1.3f * d)
            if (i == 0) path2.moveTo(p.x, p.y) else path2.lineTo(p.x, p.y)
        }
        scope.drawPath(path1, pal.primary, style = Stroke(2.4f * d))
        scope.drawPath(path2, pal.secondary, style = Stroke(2.4f * d))
    }

    override fun getReadouts(state: PolarizationState, params: ParamsMap): List<ReadoutItem> {
        val th = params.num("angle", 45.0)
        val i0 = params.num("i0", 10.0)
        val iOut = i0 * cos(Math.toRadians(th)).pow(2)
        return listOf(
            ReadoutItem("I", fmt(iOut, 2), "W/m²", 1),
            ReadoutItem("Geçiş", "${fmt(cos(Math.toRadians(th)).pow(2) * 100, 1)}%", "", 2),
            ReadoutItem("θ", fmt(th, 0), "°", 0)
        )
    }
}
