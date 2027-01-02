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
import kotlin.random.Random

// 45. 1D Time-Dependent Schrödinger Solver (Quantum Barrier Chamber)
class SchrodingerState(var t: Double = 0.0)

val schrodinger1DSpec = object : ExperimentSpec<SchrodingerState> {
    override val controls = listOf(
        ControlDef.Slider("v0", "Bariyer Yüksekliği (V₀)", 0.0, 10.0, 0.5, "eV"),
        ControlDef.Slider("k0", "Momentum (k₀)", 2.0, 8.0, 0.2, "")
    )
    override val defaultParams = mapOf("v0" to 5.0, "k0" to 4.5)
    override val formulas = listOf(
        FormulaItem("Schrödinger Denklemi", "iℏ ∂ψ/∂t = -(ℏ²/2m) ∂²ψ/∂x² + V(x)ψ"),
        FormulaItem("Tünelleme", "T ≈ exp(-2a √(2m(V₀ - E))/ℏ)")
    )
    override val theoryTr = "Kuantum dalga paketi potansiyel bariyerine çarptığında enerjisi V₀'dan küçük olsa bile sonlu bir olasılıkla bariyerden tüneller."
    override val theoryEn = "A quantum wave packet partially tunnels through a potential barrier even when E < V₀."

    override fun initState(params: ParamsMap) = SchrodingerState()
    override fun step(state: SchrodingerState, params: ParamsMap, dt: Double) {
        state.t += dt
        if (state.t > 5.0) state.t = 0.0
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: SchrodingerState, params: ParamsMap, pal: CanvasPalette) {
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "QUANTUM TUNNELING") else scope.drawGrid(pal)
        val v0 = params.num("v0", 5.0)
        val k0 = params.num("k0", 4.5)
        val e = 0.35 * k0 * k0
        val trans = if (e >= v0) 0.85 else exp(-0.9 * sqrt((v0 - e).coerceAtLeast(0.0))).coerceIn(0.04, 0.85)
        val refl = 1.0 - trans
        val baseY = h * 0.78f

        val bx = w * 0.46f; val bw = w * 0.08f
        val bh = (v0 / 10.0 * h * 0.52).toFloat()
        if (pal.illustrated) {
            scope.drawRoundRect(pal.secondary.copy(alpha = 0.28f), Offset(bx, baseY - bh), Size(bw, bh), CornerRadius(4f, 4f))
            scope.drawRoundRect(pal.secondary, Offset(bx, baseY - bh), Size(bw, bh), CornerRadius(4f, 4f), style = Stroke(2.2f))
            scope.drawLabel("V₀", bx + bw / 2f, baseY - bh - 8f, pal.secondary, 19f, Paint.Align.CENTER)
        } else {
            scope.drawRect(pal.secondary.copy(alpha = 0.25f), Offset(bx, baseY - bh), Size(bw, bh))
            scope.drawRect(pal.secondary, Offset(bx, baseY - bh), Size(bw, bh), style = Stroke(2f))
        }

        val xCenter = 0.15 + state.t * 0.18
        val hit = xCenter > 0.48
        val path = Path(); val fill = Path()
        val n = 120
        for (i in 0..n) {
            val u = i.toDouble() / n
            val prob = if (!hit) {
                exp(-((u - xCenter) / 0.07).pow(2))
            } else {
                val dtHit = xCenter - 0.48
                val xR = 0.48 - dtHit
                val xT = 0.52 + dtHit
                refl * exp(-((u - xR) / 0.08).pow(2)) + trans * exp(-((u - xT) / 0.08).pow(2))
            }
            val sx = (u * w).toFloat()
            val sy = baseY - (prob * h * 0.52).toFloat()
            if (i == 0) {
                path.moveTo(sx, sy); fill.moveTo(sx, baseY); fill.lineTo(sx, sy)
            } else {
                path.lineTo(sx, sy); fill.lineTo(sx, sy)
            }
        }
        fill.lineTo(w, baseY); fill.close()
        scope.drawLine(pal.axis, Offset(14f, baseY), Offset(w - 14f, baseY), 1.5f)
        if (pal.illustrated) scope.drawPath(fill, pal.primary.copy(alpha = 0.22f))
        scope.drawPath(path, pal.primary, style = Stroke(2.8f))
    }

    override fun getReadouts(state: SchrodingerState, params: ParamsMap): List<ReadoutItem> {
        val v0 = params.num("v0", 5.0); val k0 = params.num("k0", 4.5)
        val e = 0.35 * k0 * k0
        val tProb = if (e >= v0) 0.85 else exp(-0.9 * sqrt((v0 - e).coerceAtLeast(0.0))).coerceIn(0.04, 0.85)
        return listOf(
            ReadoutItem("E", fmt(e, 2), "eV", 1),
            ReadoutItem("Tünelleme T", "${fmt(tProb * 100, 1)}%", "", 2),
            ReadoutItem("Yansıma R", "${fmt((1 - tProb) * 100, 1)}%", "", 3)
        )
    }
}

// 46. Uncertainty Principle & Wave Packet
class UncertaintyState(var dummy: Int = 0)

val uncertaintyFourierSpec = object : ExperimentSpec<UncertaintyState> {
    override val controls = listOf(
        ControlDef.Slider("sigma", "Konum Genişliği (Δx)", 0.15, 1.5, 0.05, "")
    )
    override val defaultParams = mapOf("sigma" to 0.5)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Heisenberg İlkesi", "Δx · Δp ≥ ℏ / 2")
    )
    override val theoryTr = "Konum uzayında dalga paketini ne kadar sıkıştırırsanız, momentum uzayındaki Fourier dönüşümü o kadar genişler."
    override val theoryEn = "Narrowing the Gaussian wave packet in position space Δx necessarily broadens its momentum distribution Δp."

    override fun initState(params: ParamsMap) = UncertaintyState()
    override fun step(state: UncertaintyState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: UncertaintyState, params: ParamsMap, pal: CanvasPalette) {
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "FOURIER DUAL ANALYZER") else scope.drawGrid(pal)
        val sx = params.num("sigma", 0.5)
        val sp = 0.5 / sx
        val topBase = h * 0.46f; val botBase = h * 0.86f
        val p1 = Path(); val p2 = Path(); val f1 = Path(); val f2 = Path()
        val n = 100
        for (i in 0..n) {
            val u = (i.toDouble() / n) * 6.0 - 3.0
            val y1 = exp(-(u * u) / (2 * sx * sx))
            val y2 = exp(-(u * u) / (2 * sp * sp))
            val px = 24f + (i.toFloat() / n) * (w - 48f)
            val sy1 = topBase - (y1 * h * 0.28).toFloat()
            val sy2 = botBase - (y2 * h * 0.28).toFloat()
            if (i == 0) {
                p1.moveTo(px, sy1); p2.moveTo(px, sy2)
                f1.moveTo(px, topBase); f1.lineTo(px, sy1)
                f2.moveTo(px, botBase); f2.lineTo(px, sy2)
            } else {
                p1.lineTo(px, sy1); p2.lineTo(px, sy2)
                f1.lineTo(px, sy1); f2.lineTo(px, sy2)
            }
        }
        f1.lineTo(w - 24f, topBase); f1.close()
        f2.lineTo(w - 24f, botBase); f2.close()
        scope.drawLine(pal.axis, Offset(24f, topBase), Offset(w - 24f, topBase), 1.5f)
        scope.drawLine(pal.axis, Offset(24f, botBase), Offset(w - 24f, botBase), 1.5f)
        if (pal.illustrated) {
            scope.drawPath(f1, pal.primary.copy(alpha = 0.22f))
            scope.drawPath(f2, pal.secondary.copy(alpha = 0.22f))
        }
        scope.drawPath(p1, pal.primary, style = Stroke(2.8f))
        scope.drawPath(p2, pal.secondary, style = Stroke(2.8f))
        scope.drawLabel("|ψ(x)|²", 30f, 52f, pal.primary, 21f)
        scope.drawLabel("|φ(p)|²", 30f, h * 0.58f, pal.secondary, 21f)
    }

    override fun getReadouts(state: UncertaintyState, params: ParamsMap): List<ReadoutItem> {
        val dx = params.num("sigma", 0.5)
        val dp = 0.5 / dx
        return listOf(
            ReadoutItem("Δx", fmt(dx, 2), "", 1),
            ReadoutItem("Δp", fmt(dp, 2), "ℏ", 2),
            ReadoutItem("Δx·Δp", "0.50", "ℏ", 3)
        )
    }
}

// 47. Hydrogen Orbitals (3D Quantum Cloud)
class OrbitalState(var yaw: Double = 0.5, var pitch: Double = 0.3, val pts: MutableList<Pair<Vec3, Boolean>> = mutableListOf())

val hydrogenOrbitalsSpec = object : ExperimentSpec<OrbitalState> {
    override val controls = listOf(
        ControlDef.Select("orbital", "Orbital", listOf("1s" to "1s", "2p" to "2p_z", "3d" to "3d_z²", "3dxz" to "3d_xz"))
    )
    override val defaultParams = mapOf("orbital" to "2p")
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Dalga Fonksiyonu", "ψ_nlm(r,θ,φ) = R_nl(r) · Y_l^m(θ,φ)")
    )
    override val theoryTr = "Hidrojen atomunun kuantum orbitalleri elektronun bulunma olasılık yoğunluğunu |ψ|² verir. 3D döndürmek için sürükleyin."
    override val theoryEn = "Hydrogen orbitals represent electron probability clouds |ψ_nlm|² colored by wavefunction phase. Drag to rotate in 3D."

    override fun initState(params: ParamsMap): OrbitalState {
        val orb = params.str("orbital", "2p")
        val st = OrbitalState()
        val rng = Random(7)
        var tries = 0
        while (st.pts.size < 420 && tries < 25000) {
            tries++
            val x = rng.nextDouble(-2.0, 2.0)
            val y = rng.nextDouble(-2.0, 2.0)
            val z = rng.nextDouble(-2.0, 2.0)
            val r = sqrt(x * x + y * y + z * z).coerceAtLeast(0.01)
            val cosT = y / r
            val psi = when (orb) {
                "1s" -> exp(-r * 1.4)
                "2p" -> r * exp(-r * 1.1) * cosT
                "3d" -> r * r * exp(-r * 0.9) * (3 * cosT * cosT - 1.0) * 0.5
                else -> r * r * exp(-r * 0.9) * (x * y) / (r * r)
            }
            if (rng.nextDouble() < (psi * psi * 6.0).coerceAtMost(1.0)) {
                st.pts.add(Vec3(x, y, z) to (psi >= 0))
            }
        }
        return st
    }

    override fun step(state: OrbitalState, params: ParamsMap, dt: Double) { state.yaw += dt * 0.35 }
    override fun onDrag(dx: Float, dy: Float, x: Float, y: Float, w: Float, h: Float, state: OrbitalState, params: ParamsMap) {
        state.yaw += dx * 0.008; state.pitch = (state.pitch + dy * 0.008).coerceIn(-1.2, 1.2)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: OrbitalState, params: ParamsMap, pal: CanvasPalette) {
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.24f
        if (pal.illustrated) {
            scope.drawSpaceBackdrop(pal)
            // 3D reference axes
            val o = project3D(Vec3(0.0, 0.0, 0.0), state.yaw, state.pitch, cx, cy, sc)
            listOf(Vec3(1.8, 0.0, 0.0), Vec3(0.0, 1.8, 0.0), Vec3(0.0, 0.0, 1.8)).forEach { v ->
                val p = project3D(v, state.yaw, state.pitch, cx, cy, sc)
                scope.drawLine(pal.muted.copy(alpha = 0.28f), Offset(o.x, o.y), Offset(p.x, p.y), 1.3f)
            }
            scope.drawShadedBall(Offset(o.x, o.y), 7f, Color(0xFFDC4A3E))
        } else {
            scope.drawGrid(pal)
        }
        state.pts.forEach { (v, pos) ->
            val p = project3D(v, state.yaw, state.pitch, cx, cy, sc)
            scope.drawCircle(if (pos) pal.primary.copy(alpha = 0.72f) else pal.secondary.copy(alpha = 0.72f), 3.3f, Offset(p.x, p.y))
        }
    }

    override fun getReadouts(state: OrbitalState, params: ParamsMap): List<ReadoutItem> {
        val o = params.str("orbital", "2p")
        val nlm = when (o) { "1s" -> "(1, 0, 0)"; "2p" -> "(2, 1, 0)"; "3d" -> "(3, 2, 0)"; else -> "(3, 2, ±1)" }
        return listOf(
            ReadoutItem("Orbital", o, "", 1),
            ReadoutItem("(n, l, m)", nlm, "", 2)
        )
    }
}

// 48. Stern-Gerlach Experiment (Silver Oven + Inhomogeneous Magnet + Glass Screen)
class SgAtom(var x: Float, var y: Float, val up: Boolean)
class SternGerlachState(var upCount: Int = 0, var downCount: Int = 0, val atoms: MutableList<SgAtom> = mutableListOf(), var timer: Double = 0.0)

val sternGerlachSpec = object : ExperimentSpec<SternGerlachState> {
    override val controls = listOf(
        ControlDef.Slider("angle", "Mıknatıs Açısı (θ)", 0.0, 180.0, 5.0, "°")
    )
    override val defaultParams = mapOf("angle" to 60.0)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Ölçüm Olasılığı", "P(↑) = cos²(θ/2),   P(↓) = sin²(θ/2)")
    )
    override val theoryTr = "Homojen olmayan manyetik alandan geçen spin-1/2 atomları sürekli bir dağılım yerine yalnızca iki kesikli (+ℏ/2 ve -ℏ/2) demete ayrılır."
    override val theoryEn = "Spin-1/2 atoms split into exactly two discrete beams (±ℏ/2) with probabilities cos²(θ/2) and sin²(θ/2)."

    override fun initState(params: ParamsMap) = SternGerlachState()

    override fun step(state: SternGerlachState, params: ParamsMap, dt: Double) {
        val pUp = cos(Math.toRadians(params.num("angle", 60.0)) / 2.0).pow(2)
        state.timer += dt
        if (state.timer > 0.08) {
            state.timer = 0.0
            val up = Random.nextDouble() < pUp
            state.atoms.add(SgAtom(0.16f, 0.5f, up))
        }
        val it = state.atoms.iterator()
        while (it.hasNext()) {
            val a = it.next()
            a.x += (0.55 * dt).toFloat()
            if (a.x > 0.38f) {
                a.y += ((if (a.up) -0.35 else 0.35) * dt).toFloat()
            }
            if (a.x >= 0.85f) {
                if (a.up) state.upCount++ else state.downCount++
                it.remove()
            }
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: SternGerlachState, params: ParamsMap, pal: CanvasPalette) {
        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.86f)
            // Heated silver atom oven on left
            scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(16f, h * 0.38f), Size(w * 0.14f, h * 0.24f), CornerRadius(6f, 6f))
            scope.drawRect(pal.amber.copy(alpha = 0.6f), Offset(16f + w * 0.14f - 5f, h * 0.46f), Size(5f, h * 0.08f))
            scope.drawLabel("Ag", 16f + w * 0.07f, h * 0.53f, Color.White, 20f, Paint.Align.CENTER)
            // Wedge-shaped N pole (top) & flat S pole (bottom) magnet
            val nPole = Path().apply {
                moveTo(w * 0.36f, h * 0.18f); lineTo(w * 0.58f, h * 0.18f)
                lineTo(w * 0.58f, h * 0.34f); lineTo(w * 0.47f, h * 0.44f); lineTo(w * 0.36f, h * 0.34f); close()
            }
            scope.drawPath(nPole, Color(0xFFDC4A3E))
            scope.drawLabel("N", w * 0.47f, h * 0.31f, Color.White, 20f, Paint.Align.CENTER)
            scope.drawRoundRect(pal.primary, Offset(w * 0.36f, h * 0.60f), Size(w * 0.22f, h * 0.18f), CornerRadius(4f, 4f))
            scope.drawLabel("S", w * 0.47f, h * 0.72f, pal.bg, 20f, Paint.Align.CENTER)
            // Glass detector plate with accumulated silver spots
            scope.drawRoundRect(SceneMaterials.glassTint(pal.isDark), Offset(w * 0.84f, h * 0.14f), Size(14f, h * 0.70f), CornerRadius(3f, 3f))
            scope.drawRoundRect(SceneMaterials.glassBorder(pal.isDark), Offset(w * 0.84f, h * 0.14f), Size(14f, h * 0.70f), CornerRadius(3f, 3f), style = Stroke(1.8f))
            if (state.upCount > 0) scope.drawCircle(pal.primary, (4f + min(8f, state.upCount * 0.18f)), Offset(w * 0.86f, h * 0.24f))
            if (state.downCount > 0) scope.drawCircle(pal.secondary, (4f + min(8f, state.downCount * 0.18f)), Offset(w * 0.86f, h * 0.76f))
        } else {
            scope.drawGrid(pal)
            scope.drawRect(pal.surface, Offset(w * 0.36f, h * 0.25f), Size(w * 0.22f, h * 0.50f))
            scope.drawRect(pal.axis, Offset(w * 0.36f, h * 0.25f), Size(w * 0.22f, h * 0.50f), style = Stroke(2f))
            scope.drawLabel("SG", w * 0.47f, h * 0.52f, pal.muted, 26f, Paint.Align.CENTER)
            scope.drawLine(pal.axis, Offset(w * 0.86f, h * 0.14f), Offset(w * 0.86f, h * 0.86f), 4f)
        }
        state.atoms.forEach { a ->
            if (pal.illustrated) scope.drawShadedBall(Offset(a.x * w, a.y * h), 5f, if (a.up) pal.primary else pal.secondary)
            else scope.drawCircle(if (a.up) pal.primary else pal.secondary, 4.5f, Offset(a.x * w, a.y * h))
        }
    }

    override fun getReadouts(state: SternGerlachState, params: ParamsMap): List<ReadoutItem> {
        val tot = (state.upCount + state.downCount).coerceAtLeast(1)
        return listOf(
            ReadoutItem("↑ (+ℏ/2)", "${state.upCount} (${fmt(state.upCount * 100.0 / tot, 0)}%)", "", 1),
            ReadoutItem("↓ (-ℏ/2)", "${state.downCount} (${fmt(state.downCount * 100.0 / tot, 0)}%)", "", 2)
        )
    }
}

// 49. Bloch Sphere & Single Qubit Gates (3D)
class BlochState(var yaw: Double = 0.6, var pitch: Double = 0.35)

val blochSphereQubitSpec = object : ExperimentSpec<BlochState> {
    override val controls = listOf(
        ControlDef.Slider("theta", "Polar Açı (θ)", 0.0, 180.0, 2.0, "°"),
        ControlDef.Slider("phi", "Faz Açısı (φ)", 0.0, 360.0, 5.0, "°")
    )
    override val defaultParams = mapOf("theta" to 60.0, "phi" to 45.0)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Kübit Durumu", "|ψ⟩ = cos(θ/2)|0⟩ + e^(iφ) sin(θ/2)|1⟩")
    )
    override val theoryTr = "Tek bir kübitin saf kuantum durumu Bloch küresi yüzeyindeki birim vektörle gösterilir. 3D döndürmek için sürükleyin."
    override val theoryEn = "Any pure single-qubit state maps to a point on the unit Bloch sphere. Drag to rotate in 3D."

    override fun initState(params: ParamsMap) = BlochState()
    override fun step(state: BlochState, params: ParamsMap, dt: Double) {}
    override fun onDrag(dx: Float, dy: Float, x: Float, y: Float, w: Float, h: Float, state: BlochState, params: ParamsMap) {
        state.yaw += dx * 0.008; state.pitch = (state.pitch + dy * 0.008).coerceIn(-1.2, 1.2)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: BlochState, params: ParamsMap, pal: CanvasPalette) {
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.34f
        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "BLOCH SPHERE · QUBIT")
            scope.drawCircle(SceneMaterials.glassTint(pal.isDark), sc * 0.96f, Offset(cx, cy))
            scope.drawCircle(SceneMaterials.glassBorder(pal.isDark), sc * 0.96f, Offset(cx, cy), style = Stroke(1.8f))
        } else {
            scope.drawGrid(pal)
        }

        val eq = Path(); val mer = Path()
        for (i in 0..48) {
            val a = i * 2 * PI / 48
            val pE = project3D(Vec3(cos(a), 0.0, sin(a)), state.yaw, state.pitch, cx, cy, sc)
            val pM = project3D(Vec3(cos(a), sin(a), 0.0), state.yaw, state.pitch, cx, cy, sc)
            if (i == 0) { eq.moveTo(pE.x, pE.y); mer.moveTo(pM.x, pM.y) }
            else { eq.lineTo(pE.x, pE.y); mer.lineTo(pM.x, pM.y) }
        }
        scope.drawPath(eq, pal.axis.copy(alpha = 0.6f), style = Stroke(1.5f))
        scope.drawPath(mer, pal.axis.copy(alpha = 0.6f), style = Stroke(1.5f))

        val nPole = project3D(Vec3(0.0, 1.15, 0.0), state.yaw, state.pitch, cx, cy, sc)
        val sPole = project3D(Vec3(0.0, -1.15, 0.0), state.yaw, state.pitch, cx, cy, sc)
        scope.drawLabel("|0>", nPole.x, nPole.y, pal.muted, 21f, Paint.Align.CENTER)
        scope.drawLabel("|1>", sPole.x, sPole.y + 12f, pal.muted, 21f, Paint.Align.CENTER)

        val th = Math.toRadians(params.num("theta", 60.0))
        val ph = Math.toRadians(params.num("phi", 45.0))
        val v = Vec3(sin(th) * cos(ph), cos(th), sin(th) * sin(ph))
        val o = project3D(Vec3(0.0, 0.0, 0.0), state.yaw, state.pitch, cx, cy, sc)
        val tip = project3D(v, state.yaw, state.pitch, cx, cy, sc)
        scope.drawArrow(Offset(o.x, o.y), Offset(tip.x, tip.y), pal.primary, 3.5f, 12f)
        if (pal.illustrated) scope.drawShadedBall(Offset(tip.x, tip.y), 7.5f, pal.secondary) else scope.drawCircle(pal.secondary, 6f, Offset(tip.x, tip.y))
    }

    override fun getReadouts(state: BlochState, params: ParamsMap): List<ReadoutItem> {
        val th = Math.toRadians(params.num("theta", 60.0))
        val p0 = cos(th / 2.0).pow(2)
        return listOf(
            ReadoutItem("P(|0⟩)", "${fmt(p0 * 100, 1)}%", "", 1),
            ReadoutItem("P(|1⟩)", "${fmt((1 - p0) * 100, 1)}%", "", 2),
            ReadoutItem("⟨Z⟩", fmt(cos(th), 2), "", 3)
        )
    }
}

// 50. Quantum Harmonic Oscillator
class QhoState(var t: Double = 0.0)

val quantumHarmonicSpec = object : ExperimentSpec<QhoState> {
    override val controls = listOf(
        ControlDef.Slider("n", "Kuantum Sayısı (n)", 0.0, 5.0, 1.0, "")
    )
    override val defaultParams = mapOf("n" to 2.0)
    override val formulas = listOf(
        FormulaItem("Enerji Seviyeleri", "E_n = (n + ½) ℏω")
    )
    override val theoryTr = "Kuantum harmonik osilatörde enerji seviyeleri eşit aralıklıdır ve taban durumu bile sıfır-nokta enerjisine (½ℏω) sahiptir."
    override val theoryEn = "Quantum harmonic oscillator eigenstates have evenly spaced energies E_n = (n + ½)ℏω with Hermite-Gaussian wavefunctions."

    override fun initState(params: ParamsMap) = QhoState()
    override fun step(state: QhoState, params: ParamsMap, dt: Double) { state.t += dt }

    private fun hermite(n: Int, x: Double): Double = when (n) {
        0 -> 1.0
        1 -> 2.0 * x
        2 -> 4.0 * x * x - 2.0
        3 -> 8.0 * x.pow(3) - 12.0 * x
        4 -> 16.0 * x.pow(4) - 48.0 * x * x + 12.0
        else -> 32.0 * x.pow(5) - 160.0 * x.pow(3) + 120.0 * x
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: QhoState, params: ParamsMap, pal: CanvasPalette) {
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "HARMONIC POTENTIAL WELL") else scope.drawGrid(pal)
        val n = params.num("n", 2.0).toInt()
        val padL = 32f; val pw = w - 64f; val baseY = h * 0.85f

        val pot = Path()
        for (i in 0..80) {
            val x = -3.5 + 7.0 * i / 80.0
            val sx = padL + (i / 80f) * pw
            val sy = baseY - (0.5 * x * x / 6.5 * h * 0.72).toFloat()
            if (i == 0) pot.moveTo(sx, sy) else pot.lineTo(sx, sy)
        }
        scope.drawPath(pot, pal.axis, style = Stroke(2.2f))

        if (pal.illustrated) {
            // Energy ladder rungs for all n=0..5
            for (lv in 0..5) {
                val ly = baseY - ((lv + 0.5) / 6.5 * h * 0.72).toFloat()
                scope.drawLine(pal.muted.copy(alpha = if (lv == n) 0.7f else 0.22f), Offset(padL + pw * 0.15f, ly), Offset(padL + pw * 0.85f, ly), 1.4f)
            }
        }

        val energyY = baseY - ((n + 0.5) / 6.5 * h * 0.72).toFloat()
        scope.drawDashedLine(Offset(padL, energyY), Offset(padL + pw, energyY), pal.muted)

        val psiPath = Path(); val probPath = Path(); val probFill = Path()
        val norm = sqrt(2.0.pow(n) * (1..max(1, n)).fold(1.0) { acc, k -> acc * k })
        val phase = cos((n + 0.5) * state.t * 2.5)
        for (i in 0..100) {
            val x = -3.5 + 7.0 * i / 100.0
            val psi = hermite(n, x) * exp(-0.5 * x * x) / norm
            val sx = padL + (i / 100f) * pw
            val syPsi = energyY - (psi * phase * 64.0).toFloat()
            val syProb = energyY - (psi * psi * 72.0).toFloat()
            if (i == 0) {
                psiPath.moveTo(sx, syPsi); probPath.moveTo(sx, syProb)
                probFill.moveTo(sx, energyY); probFill.lineTo(sx, syProb)
            } else {
                psiPath.lineTo(sx, syPsi); probPath.lineTo(sx, syProb); probFill.lineTo(sx, syProb)
            }
        }
        probFill.lineTo(padL + pw, energyY); probFill.close()
        if (pal.illustrated) scope.drawPath(probFill, pal.secondary.copy(alpha = 0.22f))
        scope.drawPath(probPath, pal.secondary, style = Stroke(2f))
        scope.drawPath(psiPath, pal.primary, style = Stroke(2.6f))
    }

    override fun getReadouts(state: QhoState, params: ParamsMap): List<ReadoutItem> {
        val n = params.num("n", 2.0).toInt()
        return listOf(
            ReadoutItem("n", "$n", "", 1),
            ReadoutItem("E_n", "${fmt(n + 0.5, 1)} ℏω", "", 2),
            ReadoutItem("Düğüm", "$n", "", 3)
        )
    }
}

// 51. Bell Inequality (CHSH Experiment)
class BellState(var dummy: Int = 0)

val bellChshSpec = object : ExperimentSpec<BellState> {
    override val controls = listOf(
        ControlDef.Slider("theta", "Dedektör Açısı (θ)", 0.0, 90.0, 1.0, "°")
    )
    override val defaultParams = mapOf("theta" to 22.5)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("CHSH Sınırı", "Klasik: |S| ≤ 2,   Kuantum Maks: 2√2 ≈ 2.828"),
        FormulaItem("Korelasyon", "S(θ) = |3 cos(2θ) - cos(6θ)|")
    )
    override val theoryTr = "Dolanık foton çiftleri θ = 22.5° civarında S = 2√2 ≈ 2.83 değerine ulaşarak yerel gizli değişkenlerin |S| ≤ 2 sınırını ihlal eder."
    override val theoryEn = "Entangled pairs reach S = 2√2 ≈ 2.828 at θ = 22.5°, violating the classical local-realism Bell bound |S| ≤ 2."

    override fun initState(params: ParamsMap) = BellState()
    override fun step(state: BellState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: BellState, params: ParamsMap, pal: CanvasPalette) {
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "CHSH BELL ANALYZER") else scope.drawGrid(pal)
        val padL = 44f; val padB = h - 38f; val pw = w - 68f; val ph = h - 78f
        val yBound = padB - (2.0 / 3.0 * ph).toFloat()

        if (pal.illustrated) {
            // Shaded quantum violation zone above S = 2
            scope.drawRect(pal.primary.copy(alpha = 0.12f), Offset(padL, 38f), Size(pw, (yBound - 38f).coerceAtLeast(0f)))
        }
        scope.drawDashedLine(Offset(padL, yBound), Offset(padL + pw, yBound), pal.red, 2f)
        scope.drawLabel("Klasik Sınır S = 2", padL + 8f, yBound - 8f, pal.red, 19f)

        val path = Path()
        for (i in 0..90) {
            val th = Math.toRadians(i.toDouble())
            val s = abs(3 * cos(2 * th) - cos(6 * th))
            val x = padL + (i / 90f) * pw
            val y = padB - ((s / 3.0) * ph).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        scope.drawPath(path, pal.primary, style = Stroke(2.8f))

        val curDeg = params.num("theta", 22.5)
        val curS = abs(3 * cos(2 * Math.toRadians(curDeg)) - cos(6 * Math.toRadians(curDeg)))
        val cx = padL + (curDeg / 90.0 * pw).toFloat()
        val cy = padB - ((curS / 3.0) * ph).toFloat()
        if (pal.illustrated) scope.drawShadedBall(Offset(cx, cy), 8.5f, pal.secondary) else scope.drawCircle(pal.secondary, 8f, Offset(cx, cy))
    }

    override fun getReadouts(state: BellState, params: ParamsMap): List<ReadoutItem> {
        val th = Math.toRadians(params.num("theta", 22.5))
        val s = abs(3 * cos(2 * th) - cos(6 * th))
        return listOf(
            ReadoutItem("S(θ)", fmt(s, 3), "", if (s > 2.0) 1 else 0),
            ReadoutItem("Durum", if (s > 2.0) "Bell İhlali!" else "Klasik Bölge", "", if (s > 2.0) 2 else 3)
        )
    }
}
