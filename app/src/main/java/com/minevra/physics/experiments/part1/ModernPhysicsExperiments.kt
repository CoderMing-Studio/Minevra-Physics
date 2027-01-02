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

// 26. Photoelectric Effect (Glass Vacuum Phototube)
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
            if (e.x > 0.84f) it.remove()
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: PhotoelectricState, params: ParamsMap, pal: CanvasPalette) {
        val lam = params.num("lambda", 320.0)
        val col = if (lam < 380.0) pal.secondary else wavelengthToColor(lam)

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.86f)
            // Glass vacuum phototube envelope
            scope.drawRoundRect(SceneMaterials.glassTint(pal.isDark), Offset(w * 0.14f, h * 0.16f), Size(w * 0.78f, h * 0.66f), CornerRadius(32f, 32f))
            scope.drawRoundRect(SceneMaterials.glassBorder(pal.isDark), Offset(w * 0.14f, h * 0.16f), Size(w * 0.78f, h * 0.66f), CornerRadius(32f, 32f), style = Stroke(3f))
            // Copper metallic cathode & steel collector anode
            scope.drawRoundRect(SceneMaterials.copperFill(pal.isDark), Offset(w * 0.20f, h * 0.24f), Size(14f, h * 0.50f), CornerRadius(3f, 3f))
            scope.drawRoundRect(SceneMaterials.steelFill(pal.isDark), Offset(w * 0.84f, h * 0.24f), Size(14f, h * 0.50f), CornerRadius(3f, 3f))
            // Lamp housing on far left
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(6f, h * 0.36f), Size(28f, h * 0.26f), CornerRadius(5f, 5f))
            scope.drawLabel("KATOT", w * 0.22f, h * 0.80f, pal.muted, 17f, Paint.Align.CENTER)
            scope.drawLabel("ANOT", w * 0.85f, h * 0.80f, pal.muted, 17f, Paint.Align.CENTER)
        } else {
            scope.drawGrid(pal)
            scope.drawRect(pal.axis, Offset(w * 0.20f, h * 0.20f), Size(14f, h * 0.60f))
            scope.drawRect(pal.axis, Offset(w * 0.86f, h * 0.20f), Size(14f, h * 0.60f))
        }

        for (k in 0..3) {
            val py = h * (0.30f + k * 0.13f)
            val path = Path()
            for (i in 0..24) {
                val u = i / 24f
                val x = w * 0.08f + u * w * 0.12f
                val y = py + sin(u * 18f - state.t.toFloat() * 8f) * 6f
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            scope.drawPath(path, col, style = Stroke(2.2f))
        }

        state.electrons.forEach { e ->
            if (pal.illustrated) scope.drawShadedBall(Offset(e.x * w, e.y * h), 6f, pal.primary)
            else scope.drawCircle(pal.primary, 5.5f, Offset(e.x * w, e.y * h))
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

// 27. Rutherford Scattering (Gold Foil Chamber)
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
        val cx = w * 0.56f; val cy = h / 2f
        val sc = min(w, h) * 0.18f

        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "GOLD FOIL CHAMBER")
            // Circular phosphor detector screen around nucleus
            scope.drawCircle(SceneMaterials.brassFill(pal.isDark).copy(alpha = 0.28f), min(w, h) * 0.42f, Offset(cx, cy), style = Stroke(4f))
            // Lead collimator block on left
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(14f, cy - 36f), Size(24f, 72f), CornerRadius(4f, 4f))
            // Nucleus cluster
            scope.drawShadedBall(Offset(cx, cy), 12f, SceneMaterials.brassFill(pal.isDark))
            scope.drawCircle(Color(0xFFDC4A3E), 4f, Offset(cx - 4f, cy - 3f))
            scope.drawCircle(Color(0xFFDC4A3E), 4f, Offset(cx + 4f, cy + 3f))
        } else {
            scope.drawGrid(pal)
            scope.drawCircle(pal.amber, 10f, Offset(cx, cy))
        }

        state.particles.forEach { p ->
            if (p.trail.size > 1) {
                val path = Path()
                p.trail.forEachIndexed { idx, (tx, ty) ->
                    val sx = cx + (tx * sc).toFloat()
                    val sy = cy - (ty * sc).toFloat()
                    if (idx == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
                }
                scope.drawPath(path, pal.primary.copy(alpha = 0.72f), style = Stroke(1.8f))
            }
            val px = cx + (p.x * sc).toFloat(); val py = cy - (p.y * sc).toFloat()
            if (pal.illustrated) scope.drawShadedBall(Offset(px, py), 5.5f, pal.secondary)
            else scope.drawCircle(pal.secondary, 4.5f, Offset(px, py))
        }
    }

    override fun getReadouts(state: RutherfordState, params: ParamsMap) = listOf(
        ReadoutItem("Z", fmt(params.num("z", 79.0), 0), "", 3),
        ReadoutItem("E_α", fmt(params.num("energy", 5.0), 1), "MeV", 1)
    )
}

// 28. Bohr Atom & Spectrum (Atom + Optical Emission Line Bar)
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
        val ni = params.num("ni", 3.0).toInt()
        val nf = params.num("nf", 2.0).toInt()
        val dE = abs(13.6 * (1.0 / (nf * nf) - 1.0 / (ni * ni)))
        val lam = if (dE > 1e-4) 1240.0 / dE else 0.0
        val photonCol = if (lam in 380.0..750.0) wavelengthToColor(lam) else pal.secondary

        val cx = w / 2f; val cy = if (pal.illustrated) h * 0.44f else h / 2f
        val maxR = min(w, h) * (if (pal.illustrated) 0.36f else 0.42f)

        if (pal.illustrated) {
            scope.drawSpaceBackdrop(pal)
            // Emission spectrometer bar at bottom
            val barL = 28f; val barW = w - 56f; val barY = h - 34f
            scope.drawRoundRect(Color(0xFF0A0A0C), Offset(barL, barY), Size(barW, 20f), CornerRadius(4f, 4f))
            scope.drawRoundRect(pal.axis.copy(alpha = 0.5f), Offset(barL, barY), Size(barW, 20f), CornerRadius(4f, 4f), style = Stroke(1.2f))
            // Faint Balmer reference lines + highlighted active transition line
            listOf(656.3, 486.1, 434.0, 410.2).forEach { bLam ->
                val bx = barL + (((bLam - 380.0) / 370.0) * barW).toFloat().coerceIn(4f, barW - 4f)
                scope.drawLine(wavelengthToColor(bLam).copy(alpha = 0.35f), Offset(bx, barY + 2f), Offset(bx, barY + 18f), 2f)
            }
            if (lam in 380.0..750.0) {
                val px = barL + (((lam - 380.0) / 370.0) * barW).toFloat().coerceIn(4f, barW - 4f)
                scope.drawLine(photonCol, Offset(px, barY + 1f), Offset(px, barY + 19f), 4.5f)
            }
        } else {
            scope.drawGrid(pal)
        }

        for (n in 1..6) {
            val r = maxR * (n / 6f)
            val col = when (n) {
                ni -> pal.primary
                nf -> photonCol
                else -> pal.axis.copy(alpha = 0.45f)
            }
            scope.drawCircle(col, r, Offset(cx, cy), style = Stroke(if (n == ni || n == nf) 2.5f else 1.2f))
        }
        if (pal.illustrated) {
            scope.drawShadedBall(Offset(cx, cy), 9f, Color(0xFFDC4A3E))
        } else {
            scope.drawCircle(pal.amber, 7f, Offset(cx, cy))
        }
        val rE = maxR * (ni / 6f)
        val ex = cx + (cos(state.angle / ni) * rE).toFloat()
        val ey = cy + (sin(state.angle / ni) * rE).toFloat()
        if (pal.illustrated) scope.drawShadedBall(Offset(ex, ey), 7f, pal.primary)
        else scope.drawCircle(pal.primary, 6.5f, Offset(ex, ey))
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

// 29. Special Relativity (Light Clock in Spaceship)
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
        if (pal.illustrated) scope.drawSpaceBackdrop(pal) else scope.drawGrid(pal)
        val beta = params.num("beta", 0.75)
        val gamma = 1.0 / sqrt((1.0 - beta * beta).coerceAtLeast(0.01))
        val topY = h * 0.24f; val botY = h * 0.76f

        // Stationary clock frame on left
        val lx = w * 0.20f
        if (pal.illustrated) {
            scope.drawRoundRect(SceneMaterials.glassTint(pal.isDark), Offset(lx - 32f, topY - 6f), Size(64f, botY - topY + 12f), CornerRadius(8f, 8f))
            scope.drawRoundRect(SceneMaterials.glassBorder(pal.isDark), Offset(lx - 32f, topY - 6f), Size(64f, botY - topY + 12f), CornerRadius(8f, 8f), style = Stroke(1.5f))
            scope.drawLabel("DURGUN", lx, botY + 26f, pal.muted, 18f, Paint.Align.CENTER)
        }
        scope.drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(lx - 26f, topY), Offset(lx + 26f, topY), 4.5f)
        scope.drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(lx - 26f, botY), Offset(lx + 26f, botY), 4.5f)
        val ph0 = (state.t * 1.4) % 2.0
        val y0 = if (ph0 < 1.0) botY - (botY - topY) * ph0.toFloat() else topY + (botY - topY) * (ph0 - 1.0).toFloat()
        scope.drawCircle(pal.primary, 8f, Offset(lx, y0))

        // Moving spaceship clock on right
        val rxBase = w * 0.48f
        val span = w * 0.38f
        val ph1 = ((state.t * 1.4) / gamma) % 2.0
        val mx = rxBase + (ph1 / 2.0 * span).toFloat()
        val y1 = if (ph1 < 1.0) botY - (botY - topY) * ph1.toFloat() else topY + (botY - topY) * (ph1 - 1.0).toFloat()
        scope.drawDashedLine(Offset(rxBase, botY), Offset(rxBase + span * 0.5f, topY), pal.secondary.copy(alpha = 0.55f))
        scope.drawDashedLine(Offset(rxBase + span * 0.5f, topY), Offset(rxBase + span, botY), pal.secondary.copy(alpha = 0.55f))
        if (pal.illustrated) {
            // Rocket cabin shell around moving mirrors
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark).copy(alpha = 0.5f), Offset(mx - 32f, topY - 10f), Size(64f, botY - topY + 20f), CornerRadius(10f, 10f))
            scope.drawRoundRect(SceneMaterials.brassFill(pal.isDark).copy(alpha = 0.7f), Offset(mx - 32f, topY - 10f), Size(64f, botY - topY + 20f), CornerRadius(10f, 10f), style = Stroke(1.8f))
            // Thruster plume on left of ship when moving
            if (beta > 0.05) {
                val plume = Path().apply {
                    moveTo(mx - 32f, (topY + botY) / 2f - 8f)
                    lineTo(mx - 32f - (beta * 28f).toFloat(), (topY + botY) / 2f)
                    lineTo(mx - 32f, (topY + botY) / 2f + 8f)
                    close()
                }
                scope.drawPath(plume, pal.amber.copy(alpha = 0.75f))
            }
            scope.drawLabel("v = ${fmt(beta, 2)}c", rxBase + span * 0.5f, botY + 26f, pal.secondary, 18f, Paint.Align.CENTER, mono = true)
        }
        scope.drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(mx - 24f, topY), Offset(mx + 24f, topY), 4.5f)
        scope.drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(mx - 24f, botY), Offset(mx + 24f, botY), 4.5f)
        scope.drawCircle(pal.secondary, 8f, Offset(mx, y1))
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

// 30. Radioactive Decay & Half-Life (Isotope Tray)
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
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "ISOTOPE SAMPLE TRAY") else scope.drawGrid(pal)
        val cols = 12; val rows = 12
        val padT = if (pal.illustrated) 38f else 24f
        val cellW = (w - 64f) / cols
        val cellH = (h - padT - 24f) / rows
        val r = min(cellW, cellH) * 0.34f
        for (i in state.alive.indices) {
            val c = i % cols; val rw = i / cols
            val cx = 32f + (c + 0.5f) * cellW
            val cy = padT + (rw + 0.5f) * cellH
            if (pal.illustrated) {
                if (state.alive[i]) {
                    scope.drawShadedBall(Offset(cx, cy), r, pal.primary)
                } else {
                    scope.drawShadedBall(Offset(cx, cy), r * 0.8f, SceneMaterials.steelDark(pal.isDark))
                }
            } else {
                scope.drawCircle(if (state.alive[i]) pal.primary else pal.surface, r, Offset(cx, cy))
                if (!state.alive[i]) scope.drawCircle(pal.axis.copy(alpha = 0.4f), r, Offset(cx, cy), style = Stroke(1f))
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
