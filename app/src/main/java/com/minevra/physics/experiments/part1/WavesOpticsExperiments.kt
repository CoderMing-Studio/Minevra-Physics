package com.minevra.physics.experiments.part1

import android.graphics.Paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
        val lam = params.num("lambda", 530.0) / 1000.0
        val d = params.num("d", 3.0)
        val dbl = params.bool("doubleSlit", true)
        val col = wavelengthToColor(params.num("lambda", 530.0))
        val slitX = w * 0.28f
        val cy = h / 2f
        val sep = if (dbl) (d * 8f).toFloat() else 0f

        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "OPTICAL BENCH · SLIT")
            // Laser housing on left firing coherent beam to slit barrier
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(16f, cy - 14f), Size(44f, 28f), CornerRadius(5f, 5f))
            scope.drawRect(SceneMaterials.brassFill(pal.isDark), Offset(56f, cy - 7f), Size(8f, 14f))
            scope.drawRect(col.copy(alpha = 0.22f), Offset(64f, cy - (sep + 14f)), Size((slitX - 64f).coerceAtLeast(8f), (sep + 14f) * 2f))
            // Metallic slit barrier with actual openings cut out
            val gap = 6f
            if (dbl) {
                scope.drawRect(SceneMaterials.steelFill(pal.isDark), Offset(slitX - 4f, 18f), Size(8f, (cy - sep - gap - 18f).coerceAtLeast(0f)))
                scope.drawRect(SceneMaterials.steelFill(pal.isDark), Offset(slitX - 4f, cy - sep + gap), Size(8f, (2f * sep - 2f * gap).coerceAtLeast(0f)))
                scope.drawRect(SceneMaterials.steelFill(pal.isDark), Offset(slitX - 4f, cy + sep + gap), Size(8f, (h - 18f - (cy + sep + gap)).coerceAtLeast(0f)))
            } else {
                scope.drawRect(SceneMaterials.steelFill(pal.isDark), Offset(slitX - 4f, 18f), Size(8f, (cy - gap - 18f).coerceAtLeast(0f)))
                scope.drawRect(SceneMaterials.steelFill(pal.isDark), Offset(slitX - 4f, cy + gap), Size(8f, (h - 18f - (cy + gap)).coerceAtLeast(0f)))
            }
        } else {
            scope.drawGrid(pal)
            scope.drawLine(pal.axis, Offset(slitX, 16f), Offset(slitX, h - 16f), 4f)
        }

        for (k in 0..7) {
            val r = (((k * 28.0 + state.t * 50.0) % 220.0)).toFloat()
            if (dbl) {
                scope.drawCircle(col.copy(alpha = 0.28f), r, Offset(slitX, cy - sep), style = Stroke(1.6f))
                scope.drawCircle(col.copy(alpha = 0.28f), r, Offset(slitX, cy + sep), style = Stroke(1.6f))
            } else {
                scope.drawCircle(col.copy(alpha = 0.32f), r, Offset(slitX, cy), style = Stroke(1.6f))
            }
        }

        val screenX = w * 0.84f
        if (pal.illustrated) {
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(screenX - 2f, 18f), Size(30f, h - 36f), CornerRadius(4f, 4f))
        }
        val path = Path()
        val n = 120
        for (i in 0..n) {
            val u = (i.toDouble() / n) * 2.0 - 1.0
            val sinTh = u * 0.45
            val beta = PI * 0.8 * sinTh / lam
            val sinc = if (abs(beta) < 1e-4) 1.0 else sin(beta) / beta
            val alpha = PI * d * sinTh / lam
            val intensity = (sinc * sinc) * (if (dbl) cos(alpha).pow(2) else 1.0)
            val sy = 20f + (i.toFloat() / n) * (h - 40f)
            scope.drawLine(col.copy(alpha = intensity.toFloat().coerceIn(0f, 1f)), Offset(screenX, sy), Offset(screenX + 24f, sy), 3f)
            val px = screenX - 10f - (intensity * 90f).toFloat()
            if (i == 0) path.moveTo(px, sy) else path.lineTo(px, sy)
        }
        scope.drawPath(path, pal.primary, style = Stroke(2.2f))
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

// 15. Doppler Effect & Mach Cone (Steam Train Diorama!)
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
        if (state.sx > 0.92) { state.sx = 0.12; state.waves.clear() }
        state.timer += dt
        if (state.timer >= 0.16) {
            state.timer = 0.0
            state.waves.add(DopplerWave(state.sx, 0.66, 0.0))
            if (state.waves.size > 24) state.waves.removeAt(0)
        }
        state.waves.forEach { it.r += c * dt }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: DopplerState, params: ParamsMap, pal: CanvasPalette) {
        val scale = min(w, h)
        val trackY = h * 0.72f
        val trainX = (state.sx * w).toFloat()

        if (pal.illustrated) {
            scope.drawOutdoorBackdrop(pal, trackY)
            // Railway sleepers & rails
            scope.drawLine(SceneMaterials.steelFill(pal.isDark), Offset(0f, trackY - 1f), Offset(w, trackY - 1f), 2.5f)
            var rx = 8f
            while (rx < w) {
                scope.drawRect(SceneMaterials.woodStroke(pal.isDark), Offset(rx, trackY), Size(6f, 4f))
                rx += 18f
            }
            // Listener house on the right
            scope.drawHouseWithTrees(w * 0.87f, trackY, pal, 0.95f)
            // Acoustic wavefront arcs (banded translucent rings like reference screenshot)
            state.waves.forEach { wv ->
                val alpha = (1f - (wv.r / 0.85).toFloat()).coerceIn(0.08f, 0.75f)
                val rPx = (wv.r * scale).toFloat()
                scope.drawCircle(
                    pal.amber.copy(alpha = alpha * 0.65f),
                    rPx,
                    Offset((wv.x * w).toFloat(), trackY - 16f),
                    style = Stroke(3.2f)
                )
            }
            // Steam locomotive
            scope.drawLocomotive(Offset(trainX, trackY - 12f), pal, state.t * 1.4, 1.0f)
        } else {
            scope.drawGrid(pal)
            state.waves.forEach { wv ->
                val alpha = (1f - (wv.r / 0.85).toFloat()).coerceIn(0.1f, 0.85f)
                scope.drawCircle(pal.secondary.copy(alpha = alpha), (wv.r * scale).toFloat(), Offset((wv.x * w).toFloat(), h * 0.5f), style = Stroke(2f))
            }
            scope.drawCircle(pal.primary, 9f, Offset(trainX, h * 0.5f))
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

// 16. Standing Waves (Acoustic Sonometer / String Instrument)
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
        val n = params.num("n", 3.0).toInt()
        val amp = params.num("amp", 0.75) * (h * 0.28)
        val f = params.num("freq", 1.5)
        val cy = h * 0.48f
        val x0 = 36f; val x1 = w - 36f; val len = x1 - x0

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.84f)
            // Wooden acoustic sonometer resonance box underneath string
            val boxTop = h * 0.66f
            scope.drawRoundRect(SceneMaterials.woodFill(pal.isDark), Offset(x0 - 16f, boxTop), Size(len + 32f, h * 0.18f), CornerRadius(6f, 6f))
            scope.drawRoundRect(SceneMaterials.woodStroke(pal.isDark), Offset(x0 - 16f, boxTop), Size(len + 32f, h * 0.18f), CornerRadius(6f, 6f), style = Stroke(2f))
            // Sound hole in resonance box
            scope.drawCircle(SceneMaterials.woodStroke(pal.isDark), 16f, Offset(w / 2f, boxTop + h * 0.09f))
            // Left & right brass bridge posts
            scope.drawRect(SceneMaterials.brassFill(pal.isDark), Offset(x0 - 4f, cy - 8f), Size(8f, boxTop - cy + 8f))
            scope.drawRect(SceneMaterials.brassFill(pal.isDark), Offset(x1 - 4f, cy - 8f), Size(8f, boxTop - cy + 8f))
            scope.drawCircle(SceneMaterials.brassDark(pal.isDark), 7f, Offset(x0, cy))
            scope.drawCircle(SceneMaterials.brassDark(pal.isDark), 7f, Offset(x1, cy))
        } else {
            scope.drawGrid(pal)
        }

        scope.drawLine(pal.axis.copy(alpha = 0.5f), Offset(x0, cy), Offset(x1, cy), 1.5f)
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
        scope.drawPath(envTop, pal.muted.copy(alpha = 0.32f), style = Stroke(1.5f))
        scope.drawPath(envBot, pal.muted.copy(alpha = 0.32f), style = Stroke(1.5f))
        scope.drawPath(wavePath, pal.primary, style = Stroke(3.2f))
        for (k in 0..n) {
            val nx = x0 + (k.toFloat() / n) * len
            scope.drawCircle(pal.secondary, 6f, Offset(nx, cy))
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
        val cx = w / 2f; val cy = h * 0.50f
        val f = params.num("f", 70.0).let { if (abs(it) < 10.0) 10.0 else it }
        val doVal = params.num("do", 150.0)
        val ho = params.num("ho", 50.0)
        val di = 1.0 / (1.0 / f - 1.0 / doVal)
        val hi = -ho * (di / doVal)
        val sc = w / 560f

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.86f)
            // Optical rail bar along bottom
            scope.drawRoundRect(SceneMaterials.steelFill(pal.isDark), Offset(20f, h * 0.82f), Size(w - 40f, 10f), CornerRadius(3f, 3f))
            // Lens stand post
            scope.drawRect(SceneMaterials.steelDark(pal.isDark), Offset(cx - 4f, h * 0.78f), Size(8f, h * 0.06f))
            scope.drawLine(pal.axis.copy(alpha = 0.5f), Offset(0f, cy), Offset(w, cy), 1.5f)
            scope.drawGlassLens(cx, 28f, h * 0.78f, converging = f > 0, pal = pal)
        } else {
            scope.drawGrid(pal)
            scope.drawLine(pal.axis, Offset(0f, cy), Offset(w, cy), 1.5f)
            scope.drawLine(pal.secondary, Offset(cx, 28f), Offset(cx, h - 28f), 3.5f)
        }

        // Focal points
        scope.drawCircle(pal.amber, 5f, Offset(cx + (f * sc).toFloat(), cy))
        scope.drawCircle(pal.amber, 5f, Offset(cx - (f * sc).toFloat(), cy))
        scope.drawLabel("F", cx + (f * sc).toFloat(), cy + 20f, pal.amber, 19f, Paint.Align.CENTER)
        scope.drawLabel("F'", cx - (f * sc).toFloat(), cy + 20f, pal.amber, 19f, Paint.Align.CENTER)

        val objX = cx - (doVal * sc).toFloat()
        val objY = cy - (ho * sc).toFloat()
        val imgX = (cx + (di * sc).toFloat()).coerceIn(14f, w - 14f)
        val imgY = (cy - (hi * sc).toFloat()).coerceIn(18f, h - 18f)

        if (abs(di) < 2000) {
            scope.drawLine(pal.amber.copy(alpha = 0.75f), Offset(objX, objY), Offset(cx, objY), 2f)
            scope.drawLine(pal.amber.copy(alpha = 0.75f), Offset(cx, objY), Offset(imgX, imgY), 2f)
            scope.drawLine(pal.primary.copy(alpha = 0.55f), Offset(objX, objY), Offset(imgX, imgY), 2f)
        }

        if (pal.illustrated) {
            scope.drawCandle(objX, cy, (ho * sc).toFloat(), pal, pal.primary)
            if (abs(di) < 2000) {
                scope.drawCandle(imgX, cy, (hi * sc).toFloat().coerceIn(-h * 0.4f, h * 0.4f), pal, pal.secondary.copy(alpha = if (di > 0) 0.9f else 0.5f))
            }
        } else {
            scope.drawArrow(Offset(objX, cy), Offset(objX, objY), pal.primary, 3f)
            if (abs(di) < 2000) scope.drawArrow(Offset(imgX, cy), Offset(imgX, imgY), pal.secondary, 3f)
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

// 18. Snell's Law & Total Internal Reflection (Laser Pointer + Glass Slab)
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
        val cx = w / 2f; val cy = h / 2f
        val n1 = params.num("n1", 1.5); val n2 = params.num("n2", 1.0)
        val deg1 = params.num("theta1", 42.0)
        val th1 = Math.toRadians(deg1)
        val sin2 = (n1 / n2) * sin(th1)
        val tir = sin2 > 1.0

        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "REFRACTION TANK")
            // Top & bottom optical media shaded proportionally to refractive index
            val a1 = ((n1 - 1.0) * 0.25).toFloat().coerceIn(0f, 0.35f)
            val a2 = ((n2 - 1.0) * 0.25).toFloat().coerceIn(0f, 0.35f)
            scope.drawRect(SceneMaterials.waterTop(pal.isDark).copy(alpha = a1), Offset(12f, 12f), Size(w - 24f, cy - 12f))
            scope.drawRect(SceneMaterials.waterBot(pal.isDark).copy(alpha = a2), Offset(12f, cy), Size(w - 24f, h - cy - 12f))
            scope.drawLine(SceneMaterials.glassBorder(pal.isDark), Offset(12f, cy), Offset(w - 12f, cy), 2.5f)
            // Protractor circle around incidence point
            scope.drawCircle(pal.muted.copy(alpha = 0.25f), min(w, h) * 0.32f, Offset(cx, cy), style = Stroke(1.3f))
            scope.drawLabel("n₁ = ${fmt(n1, 2)}", 24f, cy - 14f, pal.muted, 20f, mono = true)
            scope.drawLabel("n₂ = ${fmt(n2, 2)}", 24f, cy + 28f, pal.muted, 20f, mono = true)
        } else {
            scope.drawGrid(pal)
            scope.drawRect(pal.secondary.copy(alpha = 0.12f), Offset(0f, cy), Size(w, h - cy))
            scope.drawLine(pal.axis, Offset(0f, cy), Offset(w, cy), 2f)
        }

        scope.drawDashedLine(Offset(cx, 16f), Offset(cx, h - 16f), pal.muted)

        val len = min(w, h) * 0.40f
        val ix = cx - (sin(th1) * len).toFloat()
        val iy = cy - (cos(th1) * len).toFloat()
        scope.drawArrow(Offset(ix, iy), Offset(cx, cy), pal.primary, 3.2f)

        if (pal.illustrated) {
            // Laser pointer housing at ray origin
            scope.rotate((90.0 - deg1).toFloat(), Offset(ix, iy)) {
                drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(ix - 18f, iy - 7f), Size(22f, 14f), CornerRadius(3f, 3f))
                drawRect(SceneMaterials.brassFill(pal.isDark), Offset(ix + 2f, iy - 4f), Size(5f, 8f))
            }
        }

        // Reflected ray
        val rx = cx + (sin(th1) * len).toFloat()
        val ry = cy - (cos(th1) * len).toFloat()
        scope.drawArrow(Offset(cx, cy), Offset(rx, ry), if (tir) pal.primary else pal.primary.copy(alpha = 0.4f), if (tir) 3.2f else 2f)

        if (!tir) {
            val th2 = asin(sin2)
            val tx = cx + (sin(th2) * len).toFloat()
            val ty = cy + (cos(th2) * len).toFloat()
            scope.drawArrow(Offset(cx, cy), Offset(tx, ty), pal.secondary, 3.2f)
        } else {
            scope.drawLabel("TAM YANSIMA (TIR)", cx, cy + 44f, pal.amber, 23f, Paint.Align.CENTER)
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
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "3D POLARIZER") else scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.24f
        val th = Math.toRadians(params.num("angle", 45.0))
        val cosT = cos(th)

        val a0 = project3D(Vec3(0.0, 0.0, -2.2), state.yaw, state.pitch, cx, cy, sc)
        val a1 = project3D(Vec3(0.0, 0.0, 2.2), state.yaw, state.pitch, cx, cy, sc)
        scope.drawLine(pal.axis, Offset(a0.x, a0.y), Offset(a1.x, a1.y), 2f)

        val discPath = Path()
        for (i in 0..32) {
            val a = i * 2 * PI / 32
            val p = project3D(Vec3(cos(a) * 0.85, sin(a) * 0.85, 0.0), state.yaw, state.pitch, cx, cy, sc)
            if (i == 0) discPath.moveTo(p.x, p.y) else discPath.lineTo(p.x, p.y)
        }
        discPath.close()
        if (pal.illustrated) {
            scope.drawPath(discPath, SceneMaterials.glassTint(pal.isDark))
            // Polarizer transmission grating lines rotated by theta
            for (k in -3..3) {
                val off = k * 0.20
                val halfL = sqrt((0.80 * 0.80 - off * off).coerceAtLeast(0.01))
                val sx = sin(th); val sy = cos(th)
                val nx = cos(th); val ny = -sin(th)
                val pA = project3D(Vec3(nx * off - sx * halfL, ny * off - sy * halfL, 0.0), state.yaw, state.pitch, cx, cy, sc)
                val pB = project3D(Vec3(nx * off + sx * halfL, ny * off + sy * halfL, 0.0), state.yaw, state.pitch, cx, cy, sc)
                scope.drawLine(pal.secondary.copy(alpha = 0.55f), Offset(pA.x, pA.y), Offset(pB.x, pB.y), 1.5f)
            }
        }
        scope.drawPath(discPath, pal.secondary, style = Stroke(3f))

        val path1 = Path(); val path2 = Path()
        for (i in 0..40) {
            val z = -2.1 + 2.1 * i / 40.0
            val e = 0.72 * sin(4.5 * z - state.phase)
            val p = project3D(Vec3(0.0, e, z), state.yaw, state.pitch, cx, cy, sc)
            val p0 = project3D(Vec3(0.0, 0.0, z), state.yaw, state.pitch, cx, cy, sc)
            if (pal.illustrated && i % 4 == 0) scope.drawLine(pal.primary.copy(alpha = 0.35f), Offset(p0.x, p0.y), Offset(p.x, p.y), 1.5f)
            if (i == 0) path1.moveTo(p.x, p.y) else path1.lineTo(p.x, p.y)
        }
        for (i in 0..40) {
            val z = 2.1 * i / 40.0
            val e = 0.72 * cosT * sin(4.5 * z - state.phase)
            val p = project3D(Vec3(e * sin(th), e * cos(th), z), state.yaw, state.pitch, cx, cy, sc)
            val p0 = project3D(Vec3(0.0, 0.0, z), state.yaw, state.pitch, cx, cy, sc)
            if (pal.illustrated && i % 4 == 0) scope.drawLine(pal.secondary.copy(alpha = 0.35f), Offset(p0.x, p0.y), Offset(p.x, p.y), 1.5f)
            if (i == 0) path2.moveTo(p.x, p.y) else path2.lineTo(p.x, p.y)
        }
        scope.drawPath(path1, pal.primary, style = Stroke(2.8f))
        scope.drawPath(path2, pal.secondary, style = Stroke(2.8f))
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
