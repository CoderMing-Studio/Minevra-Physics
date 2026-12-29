package com.minevra.physics.experiments.part2

import android.graphics.Paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.minevra.physics.model.*
import com.minevra.physics.ui.*
import kotlin.math.*

// 31. Brachistochrone Problem
class BrachState(var t: Double = 0.0)

val brachistochroneSpec = object : ExperimentSpec<BrachState> {
    override val controls = listOf(
        ControlDef.Slider("g", "Yerçekimi (g)", 2.0, 20.0, 0.5, "m/s²")
    )
    override val defaultParams = mapOf("g" to 9.81)
    override val formulas = listOf(
        FormulaItem("Sikloid", "x(θ) = R(θ - sin θ),  y(θ) = R(1 - cos θ)"),
        FormulaItem("İniş Süresi", "T_sikloid = π √(R / g)")
    )
    override val theoryTr = "İki nokta arasında yerçekimi altında en kısa sürede iniş sağlayan eğri doğru değil, bir sikloiddir (Euler-Lagrange çözümü)."
    override val theoryEn = "The curve of fastest descent under gravity is a cycloid, beating both straight line and steeper parabola."

    override fun initState(params: ParamsMap) = BrachState()
    override fun step(state: BrachState, params: ParamsMap, dt: Double) {
        state.t += dt
        if (state.t > 3.2) state.t = 0.0
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: BrachState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val x0 = 40f; val y0 = 44f
        val x1 = w - 40f; val y1 = h - 44f
        val dx = x1 - x0; val dy = y1 - y0
        val g = params.num("g", 9.81)
        val speedScale = sqrt(g / 9.81)

        // Straight line
        scope.drawLine(pal.muted, Offset(x0, y0), Offset(x1, y1), 2f)

        // Cycloid path (theta 0..pi)
        val cycPath = Path()
        val n = 60
        for (i in 0..n) {
            val th = PI * i / n
            val u = (th - sin(th)) / PI
            val v = (1.0 - cos(th)) / 2.0
            val px = x0 + (u * dx).toFloat()
            val py = y0 + (v * dy).toFloat()
            if (i == 0) cycPath.moveTo(px, py) else cycPath.lineTo(px, py)
        }
        scope.drawPath(cycPath, pal.primary, style = Stroke(2.8f))

        // Parabola
        val parPath = Path()
        for (i in 0..n) {
            val u = i.toDouble() / n
            val v = 1.0 - (1.0 - u) * (1.0 - u)
            val px = x0 + (u * dx).toFloat()
            val py = y0 + (v * dy).toFloat()
            if (i == 0) parPath.moveTo(px, py) else parPath.lineTo(px, py)
        }
        scope.drawPath(parPath, pal.secondary, style = Stroke(2.2f))

        // Beads
        val tCyc = (state.t * speedScale / 1.45).coerceIn(0.0, 1.0)
        val th = tCyc * PI
        scope.drawCircle(pal.primary, 8f, Offset(x0 + ((th - sin(th)) / PI * dx).toFloat(), y0 + ((1 - cos(th)) / 2 * dy).toFloat()))

        val tPar = (state.t * speedScale / 1.68).coerceIn(0.0, 1.0)
        scope.drawCircle(pal.secondary, 7f, Offset(x0 + (tPar * dx).toFloat(), y0 + ((1 - (1 - tPar).pow(2)) * dy).toFloat()))

        val tLin = (state.t * speedScale / 2.05).coerceIn(0.0, 1.0)
        val uLin = tLin * tLin
        scope.drawCircle(pal.amber, 7f, Offset(x0 + (uLin * dx).toFloat(), y0 + (uLin * dy).toFloat()))
    }

    override fun getReadouts(state: BrachState, params: ParamsMap): List<ReadoutItem> {
        val f = sqrt(9.81 / params.num("g", 9.81))
        return listOf(
            ReadoutItem("Sikloid", fmt(1.45 * f, 2), "s", 1),
            ReadoutItem("Parabol", fmt(1.68 * f, 2), "s", 2),
            ReadoutItem("Doğru", fmt(2.05 * f, 2), "s", 3)
        )
    }
}

// 32. Restricted Three-Body & Lagrange Points
class ThreeBodyState(
    var x: Double = 0.5, var y: Double = 0.86,
    var vx: Double = 0.02, var vy: Double = -0.02,
    val trail: MutableList<Pair<Double, Double>> = mutableListOf()
)

val threeBodyLagrangeSpec = object : ExperimentSpec<ThreeBodyState> {
    override val controls = listOf(
        ControlDef.Slider("mu", "Kütle Oranı (μ)", 0.01, 0.25, 0.01, ""),
        ControlDef.Select("point", "Başlangıç", listOf("L4" to "L4 (Üçgen)", "L1" to "L1 (İç)", "orbit" to "Halo"))
    )
    override val defaultParams = mapOf("mu" to 0.04, "point" to "L4")
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Etkin Potansiyel", "U_eff = -½(x² + y²) - (1-μ)/r₁ - μ/r₂"),
        FormulaItem("Lagrange Noktaları", "L1–L3 kararsız, L4–L5 (μ < 0.0385) kararlı")
    )
    override val theoryTr = "Dönen referans sisteminde iki büyük kütle etrafında 5 denge (Lagrange) noktası bulunur; L4 ve L5 küçük kütle oranlarında kararlıdır."
    override val theoryEn = "In the rotating frame of two massive bodies, five Lagrange equilibrium points arise; L4 and L5 are stable for μ < 0.0385."

    override fun initState(params: ParamsMap): ThreeBodyState {
        val mu = params.num("mu", 0.04)
        return when (params.str("point", "L4")) {
            "L1" -> ThreeBodyState(0.72 - mu, 0.02, 0.0, 0.05)
            "orbit" -> ThreeBodyState(0.45, 0.0, 0.0, 0.9)
            else -> ThreeBodyState(0.5 - mu + 0.03, sqrt(3.0) / 2.0, 0.0, 0.0)
        }
    }

    override fun step(state: ThreeBodyState, params: ParamsMap, dt: Double) {
        val mu = params.num("mu", 0.04)
        val sub = 8; val h = dt / sub
        repeat(sub) {
            val r1 = hypot(state.x + mu, state.y).coerceAtLeast(0.08)
            val r2 = hypot(state.x - (1.0 - mu), state.y).coerceAtLeast(0.08)
            val ax = 2.0 * state.vy + state.x - (1.0 - mu) * (state.x + mu) / r1.pow(3) - mu * (state.x - 1.0 + mu) / r2.pow(3)
            val ay = -2.0 * state.vx + state.y - (1.0 - mu) * state.y / r1.pow(3) - mu * state.y / r2.pow(3)
            state.vx += ax * h; state.vy += ay * h
            state.x += state.vx * h; state.y += state.vy * h
        }
        state.trail.add(state.x to state.y)
        if (state.trail.size > 380) state.trail.removeAt(0)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: ThreeBodyState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.34f
        val mu = params.num("mu", 0.04)

        // Primary & Secondary bodies
        scope.drawCircle(pal.amber, 13f, Offset(cx - (mu * sc).toFloat(), cy))
        scope.drawCircle(pal.secondary, 8f, Offset(cx + ((1.0 - mu) * sc).toFloat(), cy))
        // L4 & L5 markers
        val lx = cx + ((0.5 - mu) * sc).toFloat()
        val ly = (sqrt(3.0) / 2.0 * sc).toFloat()
        scope.drawCircle(pal.muted, 4f, Offset(lx, cy - ly), style = Stroke(1.5f))
        scope.drawCircle(pal.muted, 4f, Offset(lx, cy + ly), style = Stroke(1.5f))
        scope.drawLabel("L4", lx + 8f, cy - ly, pal.muted, 20f)
        scope.drawLabel("L5", lx + 8f, cy + ly, pal.muted, 20f)

        if (state.trail.size > 1) {
            val path = Path()
            state.trail.forEachIndexed { i, (tx, ty) ->
                val sx = cx + (tx * sc).toFloat(); val sy = cy - (ty * sc).toFloat()
                if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
            }
            scope.drawPath(path, pal.primary.copy(alpha = 0.7f), style = Stroke(2f))
        }
        scope.drawCircle(pal.primary, 6f, Offset(cx + (state.x * sc).toFloat(), cy - (state.y * sc).toFloat()))
    }

    override fun getReadouts(state: ThreeBodyState, params: ParamsMap) = listOf(
        ReadoutItem("x", fmt(state.x, 3), "", 1),
        ReadoutItem("y", fmt(state.y, 3), "", 2),
        ReadoutItem("μ", fmt(params.num("mu", 0.04), 3), "", 3)
    )
}

// 33. Chaos: Lorenz Attractor (3D Interactive)
class LorenzState(
    var x: Double = 1.0, var y: Double = 1.0, var z: Double = 1.0,
    var yaw: Double = 0.5, var pitch: Double = 0.25,
    val trail: MutableList<Vec3> = mutableListOf()
)

val chaosDuffingLorenzSpec = object : ExperimentSpec<LorenzState> {
    override val controls = listOf(
        ControlDef.Slider("rho", "Rayleigh (ρ)", 10.0, 40.0, 1.0, ""),
        ControlDef.Slider("sigma", "Prandtl (σ)", 5.0, 18.0, 0.5, ""),
        ControlDef.Slider("beta", "Geometri (β)", 1.0, 5.0, 0.2, "")
    )
    override val defaultParams = mapOf("rho" to 28.0, "sigma" to 10.0, "beta" to 2.66)
    override val formulas = listOf(
        FormulaItem("Lorenz Sistemi", "x' = σ(y - x),  y' = x(ρ - z) - y,  z' = xy - βz")
    )
    override val theoryTr = "Lorenz çekicisi atmosferik konveksiyondan türeyen kaotik bir tuhaf çekicidir; yörüngeler asla kesişmez. 3D döndürmek için sürükleyin."
    override val theoryEn = "The Lorenz system exhibits a strange chaotic attractor for ρ = 28, σ = 10, β = 8/3. Drag to rotate in 3D."

    override fun initState(params: ParamsMap) = LorenzState()
    override fun onDrag(dx: Float, dy: Float, x: Float, y: Float, w: Float, h: Float, state: LorenzState, params: ParamsMap) {
        state.yaw += dx * 0.008
        state.pitch = (state.pitch + dy * 0.008).coerceIn(-1.2, 1.2)
    }

    override fun step(state: LorenzState, params: ParamsMap, dt: Double) {
        val sigma = params.num("sigma", 10.0)
        val rho = params.num("rho", 28.0)
        val beta = params.num("beta", 2.66)
        val sub = 10; val h = (dt * 0.65) / sub
        repeat(sub) {
            val dx = sigma * (state.y - state.x)
            val dy = state.x * (rho - state.z) - state.y
            val dz = state.x * state.y - beta * state.z
            state.x += dx * h; state.y += dy * h; state.z += dz * h
        }
        state.trail.add(Vec3(state.x * 0.08, (state.z - 25.0) * 0.08, state.y * 0.08))
        if (state.trail.size > 520) state.trail.removeAt(0)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: LorenzState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.24f
        if (state.trail.size > 1) {
            val path = Path()
            state.trail.forEachIndexed { i, v ->
                val p = project3D(v, state.yaw, state.pitch, cx, cy, sc)
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            scope.drawPath(path, pal.primary, style = Stroke(2f))
            val last = project3D(state.trail.last(), state.yaw, state.pitch, cx, cy, sc)
            scope.drawCircle(pal.secondary, 6f, Offset(last.x, last.y))
        }
    }

    override fun getReadouts(state: LorenzState, params: ParamsMap) = listOf(
        ReadoutItem("x", fmt(state.x, 1), "", 1),
        ReadoutItem("y", fmt(state.y, 1), "", 2),
        ReadoutItem("z", fmt(state.z, 1), "", 3)
    )
}

// 34. Coupled Oscillators & Normal Modes
class CoupledState(
    var x1: Double = 1.0, var v1: Double = 0.0,
    var x2: Double = 0.0, var v2: Double = 0.0,
    var t: Double = 0.0,
    val h1: MutableList<Pair<Double, Double>> = mutableListOf(),
    val h2: MutableList<Pair<Double, Double>> = mutableListOf()
)

val coupledOscillatorsSpec = object : ExperimentSpec<CoupledState> {
    override val controls = listOf(
        ControlDef.Slider("k", "Ana Yay (k)", 5.0, 30.0, 1.0, "N/m"),
        ControlDef.Slider("kc", "Bağlaşım (k_c)", 0.5, 15.0, 0.5, "N/m"),
        ControlDef.Select("mode", "Başlangıç Modu", listOf("beat" to "Vuru (Beat)", "sym" to "Simetrik", "anti" to "Antisimetrik"))
    )
    override val defaultParams = mapOf("k" to 16.0, "kc" to 3.0, "mode" to "beat")
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Normal Modlar", "ω₁ = √(k/m),   ω₂ = √((k + 2k_c)/m)")
    )
    override val theoryTr = "Zayıf bağlı iki osilatörde enerji periyodik olarak bir kütleden diğerine aktarılır (vuru / beat olayı)."
    override val theoryEn = "Weakly coupled oscillators exchange energy periodically via beating between symmetric and antisymmetric normal modes."

    override fun initState(params: ParamsMap) = when (params.str("mode", "beat")) {
        "sym" -> CoupledState(x1 = 1.0, x2 = 1.0)
        "anti" -> CoupledState(x1 = 1.0, x2 = -1.0)
        else -> CoupledState(x1 = 1.0, x2 = 0.0)
    }

    override fun step(state: CoupledState, params: ParamsMap, dt: Double) {
        val k = params.num("k", 16.0)
        val kc = params.num("kc", 3.0)
        val sub = 6; val h = dt / sub
        repeat(sub) {
            val a1 = -k * state.x1 - kc * (state.x1 - state.x2)
            val a2 = -k * state.x2 - kc * (state.x2 - state.x1)
            state.v1 += a1 * h; state.v2 += a2 * h
            state.x1 += state.v1 * h; state.x2 += state.v2 * h
            state.t += h
        }
        state.h1.add(state.t to state.x1); state.h2.add(state.t to state.x2)
        if (state.h1.size > 200) { state.h1.removeAt(0); state.h2.removeAt(0) }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: CoupledState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val cy = h / 2f
        val xL = 24f; val xR = w - 24f
        val b1 = w * 0.34f + (state.x1 * 48f).toFloat()
        val b2 = w * 0.66f + (state.x2 * 48f).toFloat()

        scope.drawLine(pal.axis, Offset(xL, cy - 48f), Offset(xL, cy + 48f), 4f)
        scope.drawLine(pal.axis, Offset(xR, cy - 48f), Offset(xR, cy + 48f), 4f)
        scope.drawSpring(Offset(xL, cy), Offset(b1 - 20f, cy), 8, 12f, pal.muted, 2f)
        scope.drawSpring(Offset(b1 + 20f, cy), Offset(b2 - 20f, cy), 8, 10f, pal.amber, 2f)
        scope.drawSpring(Offset(b2 + 20f, cy), Offset(xR, cy), 8, 12f, pal.muted, 2f)
        scope.drawRect(pal.primary, Offset(b1 - 20f, cy - 20f), androidx.compose.ui.geometry.Size(40f, 40f))
        scope.drawRect(pal.secondary, Offset(b2 - 20f, cy - 20f), androidx.compose.ui.geometry.Size(40f, 40f))
    }

    override fun getReadouts(state: CoupledState, params: ParamsMap): List<ReadoutItem> {
        val k = params.num("k", 16.0); val kc = params.num("kc", 3.0)
        return listOf(
            ReadoutItem("x₁", fmt(state.x1, 2), "m", 1),
            ReadoutItem("x₂", fmt(state.x2, 2), "m", 2),
            ReadoutItem("ω₁ / ω₂", "${fmt(sqrt(k), 1)} / ${fmt(sqrt(k + 2 * kc), 1)}", "", 3)
        )
    }

    override fun getCharts(state: CoupledState, params: ParamsMap) = listOf(
        ChartConfig("Salınımlar", "t (s)", "x", listOf(
            ChartSeries("x₁", 0, state.h1.map { ChartPoint(it.first, it.second) }),
            ChartSeries("x₂", 1, state.h2.map { ChartPoint(it.first, it.second) })
        ))
    )
}

// 35. Coriolis Force & Foucault Pendulum
class FoucaultState(var x: Double = 1.0, var y: Double = 0.0, var vx: Double = 0.0, var vy: Double = 0.0, val trail: MutableList<Pair<Double, Double>> = mutableListOf())

val coriolisFoucaultSpec = object : ExperimentSpec<FoucaultState> {
    override val controls = listOf(
        ControlDef.Slider("lat", "Enlem (φ)", -90.0, 90.0, 5.0, "°"),
        ControlDef.Slider("omega", "Dönme Hızı (Ω)", 0.05, 0.8, 0.05, "")
    )
    override val defaultParams = mapOf("lat" to 45.0, "omega" to 0.3)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Foucault Presesyonu", "Ω_p = -Ω · sin(φ)")
    )
    override val theoryTr = "Dünya'nın dönüşünden kaynaklanan Coriolis kuvveti Foucault sarkacının salınım düzlemini enleme bağlı olarak döndürür."
    override val theoryEn = "The Coriolis force precesses the swing plane of a Foucault pendulum at rate -Ω sin(φ)."

    override fun initState(params: ParamsMap) = FoucaultState()

    override fun step(state: FoucaultState, params: ParamsMap, dt: Double) {
        val w0 = 3.2
        val om = params.num("omega", 0.3) * sin(Math.toRadians(params.num("lat", 45.0)))
        val sub = 6; val h = dt / sub
        repeat(sub) {
            val ax = -w0 * w0 * state.x + 2.0 * om * state.vy
            val ay = -w0 * w0 * state.y - 2.0 * om * state.vx
            state.vx += ax * h; state.vy += ay * h
            state.x += state.vx * h; state.y += state.vy * h
        }
        state.trail.add(state.x to state.y)
        if (state.trail.size > 480) state.trail.removeAt(0)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: FoucaultState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val r = min(w, h) * 0.40f
        scope.drawCircle(pal.axis, r, Offset(cx, cy), style = Stroke(1.5f))
        if (state.trail.size > 1) {
            val path = Path()
            state.trail.forEachIndexed { i, (tx, ty) ->
                val sx = cx + (tx * r * 0.9f).toFloat(); val sy = cy - (ty * r * 0.9f).toFloat()
                if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
            }
            scope.drawPath(path, pal.primary.copy(alpha = 0.75f), style = Stroke(1.8f))
        }
        scope.drawCircle(pal.secondary, 8f, Offset(cx + (state.x * r * 0.9f).toFloat(), cy - (state.y * r * 0.9f).toFloat()))
    }

    override fun getReadouts(state: FoucaultState, params: ParamsMap): List<ReadoutItem> {
        val lat = params.num("lat", 45.0)
        val precessDegHr = 15.0 * sin(Math.toRadians(lat))
        return listOf(
            ReadoutItem("Enlem φ", fmt(lat, 0), "°", 1),
            ReadoutItem("Presesyon", fmt(precessDegHr, 1), "°/saat", 2)
        )
    }
}

// 36. Dzhanibekov Effect (Tennis Racket Theorem — 3D)
class DzhanibekovState(
    var wx: Double = 0.1, var wy: Double = 4.0, var wz: Double = 0.15,
    var yaw: Double = 0.5, var pitch: Double = 0.3,
    val histWy: MutableList<Pair<Double, Double>> = mutableListOf(),
    var t: Double = 0.0
)

val dzhanibekovEffectSpec = object : ExperimentSpec<DzhanibekovState> {
    override val controls = listOf(
        ControlDef.Slider("i1", "I₁ (Küçük)", 0.5, 2.0, 0.1, ""),
        ControlDef.Slider("i2", "I₂ (Orta)", 2.1, 4.5, 0.1, ""),
        ControlDef.Slider("i3", "I₃ (Büyük)", 4.6, 8.0, 0.1, "")
    )
    override val defaultParams = mapOf("i1" to 1.0, "i2" to 3.0, "i3" to 6.0)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Euler Denklemleri", "I₁ω₁' = (I₂ - I₃)ω₂ω₃  (döngüsel)")
    )
    override val theoryTr = "Üç farklı asal atalet momentine sahip katı cisim orta eksen (I₂) etrafında kararsızdır ve periyodik olarak 180° takla atar."
    override val theoryEn = "Rotation around the intermediate principal axis I₂ is unstable, causing periodic 180° flips (tennis racket theorem)."

    override fun initState(params: ParamsMap) = DzhanibekovState()
    override fun onDrag(dx: Float, dy: Float, x: Float, y: Float, w: Float, h: Float, state: DzhanibekovState, params: ParamsMap) {
        state.yaw += dx * 0.008; state.pitch = (state.pitch + dy * 0.008).coerceIn(-1.2, 1.2)
    }

    override fun step(state: DzhanibekovState, params: ParamsMap, dt: Double) {
        val i1 = params.num("i1", 1.0); val i2 = params.num("i2", 3.0); val i3 = params.num("i3", 6.0)
        val sub = 8; val h = dt / sub
        repeat(sub) {
            val dwx = ((i2 - i3) / i1) * state.wy * state.wz
            val dwy = ((i3 - i1) / i2) * state.wz * state.wx
            val dwz = ((i1 - i2) / i3) * state.wx * state.wy
            state.wx += dwx * h; state.wy += dwy * h; state.wz += dwz * h
            state.t += h
        }
        state.histWy.add(state.t to state.wy)
        if (state.histWy.size > 220) state.histWy.removeAt(0)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: DzhanibekovState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.25f
        val norm = sqrt(state.wx * state.wx + state.wy * state.wy + state.wz * state.wz).coerceAtLeast(0.01)
        val ux = state.wx / norm; val uy = state.wy / norm; val uz = state.wz / norm

        // Draw T-handle aligned with instantaneous angular velocity / flip state
        val o = project3D(Vec3(0.0, 0.0, 0.0), state.yaw, state.pitch, cx, cy, sc)
        val tip = project3D(Vec3(ux * 1.4, uy * 1.4, uz * 1.4), state.yaw, state.pitch, cx, cy, sc)
        val crossA = project3D(Vec3(-uy * 1.0, ux * 1.0, 0.0), state.yaw, state.pitch, cx, cy, sc)
        val crossB = project3D(Vec3(uy * 1.0, -ux * 1.0, 0.0), state.yaw, state.pitch, cx, cy, sc)

        scope.drawLine(pal.secondary, Offset(crossA.x, crossA.y), Offset(crossB.x, crossB.y), 7f)
        scope.drawLine(pal.primary, Offset(o.x, o.y), Offset(tip.x, tip.y), 7f)
        scope.drawCircle(pal.amber, 7f, Offset(tip.x, tip.y))
        scope.drawLabel("ω₂ = ${fmt(state.wy, 2)}", 24f, 34f, pal.primary, 24f, mono = true)
    }

    override fun getReadouts(state: DzhanibekovState, params: ParamsMap) = listOf(
        ReadoutItem("ω₁", fmt(state.wx, 2), "", 0),
        ReadoutItem("ω₂ (Orta)", fmt(state.wy, 2), "", 1),
        ReadoutItem("ω₃", fmt(state.wz, 2), "", 2)
    )

    override fun getCharts(state: DzhanibekovState, params: ParamsMap) = listOf(
        ChartConfig("Orta Eksen Taklası ω₂(t)", "t (s)", "ω₂", listOf(
            ChartSeries("ω₂", 0, state.histWy.map { ChartPoint(it.first, it.second) })
        ))
    )
}

// 37. Central Forces & Effective Potential Veff
class CentralForceState(var r: Double = 1.6, var vr: Double = 0.0, var phi: Double = 0.0)

val centralForcesVeffSpec = object : ExperimentSpec<CentralForceState> {
    override val controls = listOf(
        ControlDef.Slider("L", "Açısal Momentum (L)", 0.5, 2.5, 0.1, ""),
        ControlDef.Slider("E", "Toplam Enerji (E)", -0.8, 0.4, 0.05, "")
    )
    override val defaultParams = mapOf("L" to 1.2, "E" to -0.25)
    override val formulas = listOf(
        FormulaItem("Etkin Potansiyel", "V_eff(r) = -GMm/r + L²/(2mr²)")
    )
    override val theoryTr = "Merkezi kuvvet probleminde açısal momentum korunumu hareketi 1D etkin potansiyel kuyusuna indirger."
    override val theoryEn = "Angular momentum conservation reduces central-force motion to 1D motion in the effective potential V_eff(r)."

    override fun initState(params: ParamsMap) = CentralForceState()
    override fun step(state: CentralForceState, params: ParamsMap, dt: Double) {
        val L = params.num("L", 1.2)
        val rMin = L * L * 0.5
        val a = -1.0 / (state.r * state.r).coerceAtLeast(0.08) + (L * L) / (state.r.pow(3)).coerceAtLeast(0.05)
        state.vr += a * dt
        state.r = (state.r + state.vr * dt).coerceIn(rMin * 0.6, 5.0)
        state.phi += (L / (state.r * state.r).coerceAtLeast(0.1)) * dt
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: CentralForceState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val L = params.num("L", 1.2)
        val E = params.num("E", -0.25)
        val padL = 44f; val plotW = w - 68f; val cy = h * 0.48f; val scaleY = h * 0.30f

        scope.drawLine(pal.axis, Offset(padL, cy), Offset(padL + plotW, cy), 1.5f)
        val path = Path()
        val n = 100
        for (i in 0..n) {
            val r = 0.35 + 4.5 * i / n
            val v = -1.0 / r + 0.5 * L * L / (r * r)
            val sx = padL + (i.toFloat() / n) * plotW
            val sy = (cy - (v * scaleY).toFloat()).coerceIn(16f, h - 16f)
            if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
        }
        scope.drawPath(path, pal.primary, style = Stroke(2.8f))

        val ey = (cy - (E * scaleY).toFloat()).coerceIn(16f, h - 16f)
        scope.drawDashedLine(Offset(padL, ey), Offset(padL + plotW, ey), pal.secondary, 2f)
        val px = padL + (((state.r - 0.35) / 4.5) * plotW).toFloat().coerceIn(0f, plotW)
        val pv = -1.0 / state.r + 0.5 * L * L / (state.r * state.r)
        scope.drawCircle(pal.amber, 7f, Offset(px, (cy - (pv * scaleY).toFloat()).coerceIn(16f, h - 16f)))
    }

    override fun getReadouts(state: CentralForceState, params: ParamsMap): List<ReadoutItem> {
        val L = params.num("L", 1.2)
        val r0 = L * L
        return listOf(
            ReadoutItem("r", fmt(state.r, 2), "", 1),
            ReadoutItem("r_min (V)", fmt(r0, 2), "", 2),
            ReadoutItem("V_min", fmt(-0.5 / (L * L), 2), "", 3)
        )
    }
}
