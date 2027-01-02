package com.minevra.physics.experiments.part1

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
import kotlin.random.Random

// 26. Photoelectric Effect
class ElectronDot(var x: Float, var y: Float, var vx: Float)
class PhotoelectricState(var t: Double = 0.0, val electrons: MutableList<ElectronDot> = mutableListOf())

val photoelectricEffectSpec = object : ExperimentSpec<PhotoelectricState> {
    override val controls = listOf(
        ControlDef.Slider("lambda", "Dalga Boyu (λ)", 180.0, 650.0, 10.0, "nm"),
        ControlDef.Slider("phi", "İş Fonksiyonu (φ)", 1.5, 5.0, 0.1, "eV"),
        ControlDef.Slider("intensity", "Işık Şiddeti", 1.0, 10.0, 1.0, "")
    )
    override val defaultParams = mapOf("lambda" to 320.0, "phi" to 2.3, "intensity" to 6.0)
    override val formulas = listOf(
        FormulaItem("Einstein Denklemi", "K_max = h·f - φ = hc/λ - φ"),
        FormulaItem("Kesme Potansiyeli", "V_s = K_max / e")
    )
    override val theoryTr = "Foton enerjisi metalin iş fonksiyonunu aşarsa elektronlar kopar. Kopan elektronların maksimum kinetik enerjisi sadece frekansa bağlıdır."
    override val theoryEn = "Electrons are emitted only when photon energy hc/λ exceeds work function φ; K_max depends solely on frequency."

    override fun initState(params: ParamsMap) = PhotoelectricState()

    override fun step(state: PhotoelectricState, params: ParamsMap, dt: Double) {
        val lam = params.num("lambda", 320.0)
        val phi = params.num("phi", 2.3)
        val inten = params.num("intensity", 6.0)
        val ke = 1240.0 / lam - phi
        state.t += dt
        if (ke > 0 && state.electrons.size < inten * 3 && Random.nextDouble() < dt * inten * 2.5) {
            state.electrons.add(ElectronDot(0.24f, 0.30f + Random.nextFloat() * 0.40f, (0.18 + sqrt(ke) * 0.25).toFloat()))
        }
        val it = state.electrons.iterator()
        while (it.hasNext()) {
            val e = it.next()
            e.x += e.vx * dt.toFloat()
            if (e.x > 0.83f) it.remove()
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: PhotoelectricState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val lam = params.num("lambda", 320.0)
        val col = if (lam < 380.0) pal.secondary else wavelengthToColor(lam)

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.86f)
            scope.drawRoundRect(SceneMaterials.glassTint(pal.isDark), Offset(w * 0.14f, h * 0.16f), Size(w * 0.78f, h * 0.66f), CornerRadius(26f * d, 26f * d))
            scope.drawRoundRect(SceneMaterials.glassBorder(pal.isDark), Offset(w * 0.14f, h * 0.16f), Size(w * 0.78f, h * 0.66f), CornerRadius(26f * d, 26f * d), style = Stroke(2.4f * d))
            scope.drawRoundRect(SceneMaterials.copperFill(pal.isDark), Offset(w * 0.20f, h * 0.24f), Size(10f * d, h * 0.50f), CornerRadius(2.5f * d, 2.5f * d))
            scope.drawRoundRect(SceneMaterials.steelFill(pal.isDark), Offset(w * 0.83f, h * 0.24f), Size(10f * d, h * 0.50f), CornerRadius(2.5f * d, 2.5f * d))
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(4f * d, h * 0.36f), Size(24f * d, h * 0.26f), CornerRadius(4f * d, 4f * d))
        } else {
            scope.drawGrid(pal)
            scope.drawRect(pal.axis, Offset(w * 0.20f, h * 0.22f), Size(8f * d, h * 0.54f))
            scope.drawRect(pal.axis, Offset(w * 0.84f, h * 0.22f), Size(8f * d, h * 0.54f))
        }
        scope.drawCanvasTag("KATOT", w * 0.22f, h * 0.84f, pal.muted, pal, Paint.Align.CENTER)
        scope.drawCanvasTag("ANOT", w * 0.85f, h * 0.84f, pal.muted, pal, Paint.Align.CENTER)

        for (k in 0..3) {
            val py = h * (0.30f + k * 0.13f)
            val path = Path()
            for (i in 0..24) {
                val u = i / 24f
                val x = w * 0.08f + u * w * 0.12f
                val y = py + sin(u * 18f - state.t.toFloat() * 8f) * 4.5f * d
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            scope.drawPath(path, col, style = Stroke(2f * d))
        }

        state.electrons.forEach { e ->
            if (pal.illustrated) scope.drawShadedBall(Offset(e.x * w, e.y * h), 5f * d, pal.primary, alreadyScaled = true)
            else scope.drawCircle(pal.primary, 4.5f * d, Offset(e.x * w, e.y * h))
        }
    }

    override fun getReadouts(state: PhotoelectricState, params: ParamsMap): List<ReadoutItem> {
        val ef = 1240.0 / params.num("lambda", 320.0)
        val phi = params.num("phi", 2.3)
        val ke = (ef - phi).coerceAtLeast(0.0)
        return listOf(
            ReadoutItem("E_foton", fmt(ef, 2), "eV", 2),
            ReadoutItem("K_max", fmt(ke, 2), "eV", 1),
            ReadoutItem("Durum", if (ef > phi) "Emisyon" else "Eşik Altı", "", 3)
        )
    }
}

// 27. Rutherford Scattering
class AlphaParticle(var x: Double, var y: Double, var vx: Double, var vy: Double, val trail: MutableList<Pair<Double, Double>> = mutableListOf())
class RutherfordState(val particles: MutableList<AlphaParticle> = mutableListOf(), var timer: Double = 0.0)

val rutherfordScatteringSpec = object : ExperimentSpec<RutherfordState> {
    override val controls = listOf(
        ControlDef.Slider("z", "Çekirdek Yükü (Z)", 10.0, 90.0, 5.0, ""),
        ControlDef.Slider("energy", "Alfa Enerjisi", 2.0, 12.0, 0.5, "MeV")
    )
    override val defaultParams = mapOf("z" to 79.0, "energy" to 5.0)
    override val formulas = listOf(
        FormulaItem("Saçılma Açısı", "tan(θ/2) = Z·e² / (4πε₀·b·E)")
    )
    override val theoryTr = "Alfa parçacıklarının çoğu çekirdekten hafif sapar; çok küçük çarpışma parametresi b ile gelenler geri saçılır."
    override val theoryEn = "Most alpha particles pass with small deflections, while head-on trajectories backscatter off the tiny positive nucleus."

    override fun initState(params: ParamsMap) = RutherfordState()

    override fun step(state: RutherfordState, params: ParamsMap, dt: Double) {
        val z = params.num("z", 79.0)
        val en = params.num("energy", 5.0)
        val v0 = sqrt(en) * 1.1
        state.timer += dt
        if (state.timer > 0.25 && state.particles.size < 16) {
            state.timer = 0.0
            val b = (Random.nextDouble() * 2.0 - 1.0) * 1.4
            state.particles.add(AlphaParticle(-3.0, b, v0, 0.0))
        }
        val k = z * 0.025
        val sub = 6; val h = dt / sub
        val it = state.particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            repeat(sub) {
                val r2 = (p.x * p.x + p.y * p.y).coerceAtLeast(0.03)
                val r3 = r2 * sqrt(r2)
                p.vx += (k * p.x / r3) * h
                p.vy += (k * p.y / r3) * h
                p.x += p.vx * h
                p.y += p.vy * h
            }
            p.trail.add(p.x to p.y)
            if (p.trail.size > 90) p.trail.removeAt(0)
            if (abs(p.x) > 3.5 || abs(p.y) > 2.5) it.remove()
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: RutherfordState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val cx = w * 0.56f; val cy = h / 2f
        val sc = min(w, h) * 0.18f

        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "GOLD FOIL CHAMBER")
            scope.drawCircle(SceneMaterials.brassFill(pal.isDark).copy(alpha = 0.30f), min(w, h) * 0.42f, Offset(cx, cy), style = Stroke(3.2f * d))
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(10f * d, cy - 28f * d), Size(18f * d, 56f * d), CornerRadius(3.5f * d, 3.5f * d))
            scope.drawShadedBall(Offset(cx, cy), 10f * d, SceneMaterials.brassFill(pal.isDark), alreadyScaled = true)
            scope.drawCircle(Color(0xFFDC4A3E), 3.2f * d, Offset(cx - 3.5f * d, cy - 2.5f * d))
            scope.drawCircle(Color(0xFFDC4A3E), 3.2f * d, Offset(cx + 3.5f * d, cy + 2.5f * d))
        } else {
            scope.drawGrid(pal)
            scope.drawAxes(pal, cx, cy)
            scope.drawCircle(pal.amber, 8f * d, Offset(cx, cy))
            scope.drawCanvasTag("+Ze", cx + 12f * d, cy - 12f * d, pal.amber, pal)
        }

        state.particles.forEach { p ->
            if (p.trail.size > 1) {
                val path = Path()
                p.trail.forEachIndexed { idx, (tx, ty) ->
                    val sx = cx + (tx * sc).toFloat()
                    val sy = cy - (ty * sc).toFloat()
                    if (idx == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
                }
                scope.drawPath(path, pal.primary.copy(alpha = 0.78f), style = Stroke(1.7f * d))
            }
            val px = cx + (p.x * sc).toFloat(); val py = cy - (p.y * sc).toFloat()
            if (pal.illustrated) scope.drawShadedBall(Offset(px, py), 4.8f * d, pal.secondary, alreadyScaled = true)
            else scope.drawCircle(pal.secondary, 4f * d, Offset(px, py))
        }
    }

    override fun getReadouts(state: RutherfordState, params: ParamsMap) = listOf(
        ReadoutItem("Z", fmt(params.num("z", 79.0), 0), "", 3),
        ReadoutItem("E_α", fmt(params.num("energy", 5.0), 1), "MeV", 1)
    )
}

// 28. Bohr Atom & Spectrum
class BohrState(var angle: Double = 0.0)

val bohrAtomSpectrumSpec = object : ExperimentSpec<BohrState> {
    override val controls = listOf(
        ControlDef.Slider("ni", "Üst Yörünge (n_i)", 2.0, 6.0, 1.0, ""),
        ControlDef.Slider("nf", "Alt Yörünge (n_f)", 1.0, 5.0, 1.0, "")
    )
    override val defaultParams = mapOf("ni" to 3.0, "nf" to 2.0)
    override val formulas = listOf(
        FormulaItem("Enerji Seviyeleri", "E_n = -13.6 / n² eV"),
        FormulaItem("Foton Enerjisi", "ΔE = 13.6 (1/n_f² - 1/n_i²) eV")
    )
    override val theoryTr = "Bohr modelinde elektron yalnızca kesikli enerji yörüngelerinde bulunur; geçişlerde belirli dalga boyunda foton yayılır."
    override val theoryEn = "Electrons occupy quantized orbits E_n = -13.6/n² eV; transitions emit discrete spectral lines."

    override fun initState(params: ParamsMap) = BohrState()
    override fun step(state: BohrState, params: ParamsMap, dt: Double) { state.angle += dt * 2.2 }

    override fun render(scope: DrawScope, w: Float, h: Float, state: BohrState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val ni = params.num("ni", 3.0).toInt()
        val nf = params.num("nf", 2.0).toInt()
        val dE = abs(13.6 * (1.0 / (nf * nf) - 1.0 / (ni * ni)))
        val lam = if (dE > 1e-4) 1240.0 / dE else 0.0
        val photonCol = if (lam in 380.0..750.0) wavelengthToColor(lam) else pal.secondary

        val cx = w / 2f; val cy = h * 0.43f
        val maxR = min(w, h) * 0.35f

        if (pal.illustrated) scope.drawSpaceBackdrop(pal) else scope.drawGrid(pal)

        // Emission spectrometer bar at bottom (both modes!)
        val barL = 20f * d; val barW = w - 40f * d; val barY = h - 26f * d; val barH = 16f * d
        scope.drawRoundRect(Color(0xFF0A0A0C), Offset(barL, barY), Size(barW, barH), CornerRadius(3.5f * d, 3.5f * d))
        scope.drawRoundRect(pal.axis.copy(alpha = 0.55f), Offset(barL, barY), Size(barW, barH), CornerRadius(3.5f * d, 3.5f * d), style = Stroke(1.2f * d))
        listOf(656.3, 486.1, 434.0, 410.2).forEach { bLam ->
            val bx = barL + (((bLam - 380.0) / 370.0) * barW).toFloat().coerceIn(3f * d, barW - 3f * d)
            scope.drawLine(wavelengthToColor(bLam).copy(alpha = 0.38f), Offset(bx, barY + 2f * d), Offset(bx, barY + barH - 2f * d), 1.6f * d)
        }
        if (lam in 380.0..750.0) {
            val px = barL + (((lam - 380.0) / 370.0) * barW).toFloat().coerceIn(3f * d, barW - 3f * d)
            scope.drawLine(photonCol, Offset(px, barY + 1f * d), Offset(px, barY + barH - 1f * d), 3.8f * d)
        }

        for (n in 1..6) {
            val r = maxR * (n / 6f)
            val col = when (n) {
                ni -> pal.primary
                nf -> photonCol
                else -> pal.axis.copy(alpha = 0.45f)
            }
            scope.drawCircle(col, r, Offset(cx, cy), style = Stroke((if (n == ni || n == nf) 2.2f else 1.1f) * d))
        }
        if (pal.illustrated) {
            scope.drawShadedBall(Offset(cx, cy), 8f * d, Color(0xFFDC4A3E), alreadyScaled = true)
        } else {
            scope.drawCircle(pal.amber, 6.5f * d, Offset(cx, cy))
        }
        val rE = maxR * (ni / 6f)
        val ex = cx + (cos(state.angle / ni) * rE).toFloat()
        val ey = cy + (sin(state.angle / ni) * rE).toFloat()
        if (pal.illustrated) scope.drawShadedBall(Offset(ex, ey), 6f * d, pal.primary, alreadyScaled = true)
        else scope.drawCircle(pal.primary, 5.5f * d, Offset(ex, ey))
    }

    override fun getReadouts(state: BohrState, params: ParamsMap): List<ReadoutItem> {
        val ni = params.num("ni", 3.0).toInt()
        val nf = params.num("nf", 2.0).toInt()
        val dE = abs(13.6 * (1.0 / (nf * nf) - 1.0 / (ni * ni)))
        val lam = if (dE > 1e-4) 1240.0 / dE else Double.NaN
        return listOf(
            ReadoutItem("ΔE", fmt(dE, 2), "eV", 1),
            ReadoutItem("λ", fmt(lam, 1), "nm", 2),
            ReadoutItem("Seri", when (min(ni, nf)) { 1 -> "Lyman"; 2 -> "Balmer"; 3 -> "Paschen"; else -> "Brackett" }, "", 3)
        )
    }
}

// 29. Special Relativity (Light Clock)
class RelativityState(var t: Double = 0.0)

val specialRelativityClockSpec = object : ExperimentSpec<RelativityState> {
    override val controls = listOf(
        ControlDef.Slider("beta", "Hız (v / c)", 0.0, 0.96, 0.02, "c")
    )
    override val defaultParams = mapOf("beta" to 0.75)
    override val formulas = listOf(
        FormulaItem("Lorentz Faktörü", "γ = 1 / √(1 - v²/c²)"),
        FormulaItem("Zaman Genişlemesi", "Δt = γ · Δt₀")
    )
    override val theoryTr = "Işık hızı tüm gözlemciler için sabittir; hareketli ışık saatinde foton daha uzun diyagonal yol aldığı için zaman yavaşlar."
    override val theoryEn = "Constancy of c forces the photon in a moving light clock to travel a longer diagonal path, dilating time by γ."

    override fun initState(params: ParamsMap) = RelativityState()
    override fun step(state: RelativityState, params: ParamsMap, dt: Double) { state.t += dt }

    override fun render(scope: DrawScope, w: Float, h: Float, state: RelativityState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        if (pal.illustrated) scope.drawSpaceBackdrop(pal) else scope.drawGrid(pal)
        val beta = params.num("beta", 0.75)
        val gamma = 1.0 / sqrt((1.0 - beta * beta).coerceAtLeast(0.01))
        val topY = h * 0.24f; val botY = h * 0.74f

        val lx = w * 0.20f
        if (pal.illustrated) {
            scope.drawRoundRect(SceneMaterials.glassTint(pal.isDark), Offset(lx - 24f * d, topY - 5f * d), Size(48f * d, botY - topY + 10f * d), CornerRadius(6f * d, 6f * d))
            scope.drawRoundRect(SceneMaterials.glassBorder(pal.isDark), Offset(lx - 24f * d, topY - 5f * d), Size(48f * d, botY - topY + 10f * d), CornerRadius(6f * d, 6f * d), style = Stroke(1.4f * d))
        }
        scope.drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(lx - 20f * d, topY), Offset(lx + 20f * d, topY), 3.5f * d)
        scope.drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(lx - 20f * d, botY), Offset(lx + 20f * d, botY), 3.5f * d)
        val ph0 = (state.t * 1.4) % 2.0
        val y0 = if (ph0 < 1.0) botY - (botY - topY) * ph0.toFloat() else topY + (botY - topY) * (ph0 - 1.0).toFloat()
        scope.drawCircle(pal.primary, 6.5f * d, Offset(lx, y0))
        scope.drawCanvasTag("DURGUN", lx, botY + 20f * d, pal.primary, pal, Paint.Align.CENTER)

        val rxBase = w * 0.46f
        val span = w * 0.40f
        val ph1 = ((state.t * 1.4) / gamma) % 2.0
        val mx = rxBase + (ph1 / 2.0 * span).toFloat()
        val y1 = if (ph1 < 1.0) botY - (botY - topY) * ph1.toFloat() else topY + (botY - topY) * (ph1 - 1.0).toFloat()
        scope.drawDashedLine(Offset(rxBase, botY), Offset(rxBase + span * 0.5f, topY), pal.secondary.copy(alpha = 0.65f), 1.6f * d, 5f * d, 4f * d, alreadyScaled = true)
        scope.drawDashedLine(Offset(rxBase + span * 0.5f, topY), Offset(rxBase + span, botY), pal.secondary.copy(alpha = 0.65f), 1.6f * d, 5f * d, 4f * d, alreadyScaled = true)
        if (pal.illustrated) {
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark).copy(alpha = 0.55f), Offset(mx - 24f * d, topY - 8f * d), Size(48f * d, botY - topY + 16f * d), CornerRadius(8f * d, 8f * d))
            scope.drawRoundRect(SceneMaterials.brassFill(pal.isDark).copy(alpha = 0.8f), Offset(mx - 24f * d, topY - 8f * d), Size(48f * d, botY - topY + 16f * d), CornerRadius(8f * d, 8f * d), style = Stroke(1.6f * d))
            if (beta > 0.05) {
                val plume = Path().apply {
                    moveTo(mx - 24f * d, (topY + botY) / 2f - 7f * d)
                    lineTo(mx - 24f * d - (beta * 22f * d).toFloat(), (topY + botY) / 2f)
                    lineTo(mx - 24f * d, (topY + botY) / 2f + 7f * d)
                    close()
                }
                scope.drawPath(plume, pal.amber.copy(alpha = 0.8f))
            }
        }
        scope.drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(mx - 18f * d, topY), Offset(mx + 18f * d, topY), 3.5f * d)
        scope.drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(mx - 18f * d, botY), Offset(mx + 18f * d, botY), 3.5f * d)
        scope.drawCircle(pal.secondary, 6.5f * d, Offset(mx, y1))
        scope.drawCanvasTag("v = ${fmt(beta, 2)}c", rxBase + span * 0.5f, botY + 20f * d, pal.secondary, pal, Paint.Align.CENTER)
    }

    override fun getReadouts(state: RelativityState, params: ParamsMap): List<ReadoutItem> {
        val b = params.num("beta", 0.75)
        val g = 1.0 / sqrt((1.0 - b * b).coerceAtLeast(0.01))
        return listOf(
            ReadoutItem("γ", fmt(g, 3), "", 1),
            ReadoutItem("L/L₀", fmt(1.0 / g, 3), "", 2),
            ReadoutItem("v/c", fmt(b, 2), "", 0)
        )
    }
}

// 30. Radioactive Decay & Half-Life
class DecayState(
    var t: Double = 0.0,
    val alive: BooleanArray = BooleanArray(144) { true },
    val hist: MutableList<Pair<Double, Double>> = mutableListOf(0.0 to 144.0)
)

val radioactiveDecaySpec = object : ExperimentSpec<DecayState> {
    override val controls = listOf(
        ControlDef.Slider("halfLife", "Yarı Ömür (t₁/₂)", 1.0, 12.0, 0.5, "s")
    )
    override val defaultParams = mapOf("halfLife" to 4.0)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Üstel Bozunma", "N(t) = N₀ · e^(-λt),   λ = ln(2) / t₁/₂")
    )
    override val theoryTr = "Her çekirdeğin bozunması rastgeledir; ancak büyük topluluklarda kalan çekirdek sayısı her yarı ömürde yarıya iner."
    override val theoryEn = "Individual nuclei decay stochastically with constant probability λ dt, producing exponential ensemble decay."

    override fun initState(params: ParamsMap) = DecayState()

    override fun step(state: DecayState, params: ParamsMap, dt: Double) {
        val hl = params.num("halfLife", 4.0)
        val lam = ln(2.0) / hl
        val pDecay = 1.0 - exp(-lam * dt)
        var count = 0
        for (i in state.alive.indices) {
            if (state.alive[i]) {
                if (Random.nextDouble() < pDecay) state.alive[i] = false else count++
            }
        }
        state.t += dt
        if (state.hist.size < 1500) state.hist.add(state.t to count.toDouble())
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: DecayState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "ISOTOPE SAMPLE TRAY") else scope.drawGrid(pal)
        val cols = 12; val rows = 12
        val padT = if (pal.illustrated) 28f * d else 16f * d
        val padX = 20f * d
        val cellW = (w - 2 * padX) / cols
        val cellH = (h - padT - 16f * d) / rows
        val r = min(cellW, cellH) * 0.35f
        for (i in state.alive.indices) {
            val c = i % cols; val rw = i / cols
            val cx = padX + (c + 0.5f) * cellW
            val cy = padT + (rw + 0.5f) * cellH
            if (pal.illustrated) {
                if (state.alive[i]) {
                    scope.drawShadedBall(Offset(cx, cy), r, pal.primary, alreadyScaled = true)
                } else {
                    scope.drawShadedBall(Offset(cx, cy), r * 0.78f, SceneMaterials.steelDark(pal.isDark), alreadyScaled = true)
                }
            } else {
                scope.drawCircle(if (state.alive[i]) pal.primary else pal.surface, r, Offset(cx, cy))
                if (!state.alive[i]) scope.drawCircle(pal.axis.copy(alpha = 0.5f), r, Offset(cx, cy), style = Stroke(1.1f * d))
            }
        }
    }

    override fun getReadouts(state: DecayState, params: ParamsMap): List<ReadoutItem> {
        val rem = state.alive.count { it }
        val hl = params.num("halfLife", 4.0)
        val theo = 144.0 * 0.5.pow(state.t / hl)
        return listOf(
            ReadoutItem("Kalan N", "$rem", "/144", 1),
            ReadoutItem("Teorik", fmt(theo, 1), "", 2),
            ReadoutItem("t", fmt(state.t, 1), "s", 0)
        )
    }

    override fun getCharts(state: DecayState, params: ParamsMap) = listOf(
        ChartConfig("Bozunma Eğrisi N(t)", "t (s)", "N", listOf(
            ChartSeries("N(t)", 0, state.hist.map { ChartPoint(it.first, it.second) })
        ))
    )
}
