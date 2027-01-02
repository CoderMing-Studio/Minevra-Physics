package com.minevra.physics.experiments.part2

import android.graphics.Paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.minevra.physics.model.*
import com.minevra.physics.ui.*
import kotlin.math.*
import kotlin.random.Random

// 64. Minkowski Spacetime Diagram (Shaded Causal Light Cones)
class MinkowskiState(var dummy: Int = 0)

val minkowskiSpacetimeSpec = object : ExperimentSpec<MinkowskiState> {
    override val controls = listOf(
        ControlDef.Slider("beta", "Gözlemci Hızı (β = v/c)", -0.85, 0.85, 0.05, "c")
    )
    override val defaultParams = mapOf("beta" to 0.5)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Lorentz Dönüşümü", "x' = γ(x - βct),   ct' = γ(ct - βx)"),
        FormulaItem("Uzay-Zaman Aralığı", "s² = c²t² - x² (değişmez)")
    )
    override val theoryTr = "Lorentz dönüşümü hareketli gözlemcinin x' ve ct' eksenlerini ışık konisine doğru simetrik olarak büker."
    override val theoryEn = "Lorentz boosts scissor the moving observer's x' and ct' axes symmetrically toward the 45° light cone."

    override fun initState(params: ParamsMap) = MinkowskiState()
    override fun step(state: MinkowskiState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: MinkowskiState, params: ParamsMap, pal: CanvasPalette) {
        val cx = w / 2f; val cy = h / 2f; val r = min(w, h) * 0.42f
        val beta = params.num("beta", 0.5)

        if (pal.illustrated) {
            scope.drawSpaceBackdrop(pal)
            // Shaded Future & Past light cones
            val future = Path().apply { moveTo(cx, cy); lineTo(cx - r, cy - r); lineTo(cx + r, cy - r); close() }
            val past = Path().apply { moveTo(cx, cy); lineTo(cx - r, cy + r); lineTo(cx + r, cy + r); close() }
            scope.drawPath(future, pal.amber.copy(alpha = 0.14f))
            scope.drawPath(past, pal.amber.copy(alpha = 0.09f))
            scope.drawLabel("GELECEK", cx, cy - r * 0.65f, pal.amber.copy(alpha = 0.8f), 17f, Paint.Align.CENTER)
            scope.drawLabel("GEÇMİŞ", cx, cy + r * 0.72f, pal.muted.copy(alpha = 0.75f), 17f, Paint.Align.CENTER)
        } else {
            scope.drawGrid(pal)
        }

        scope.drawAxes(pal, cx, cy)
        scope.drawDashedLine(Offset(cx - r, cy - r), Offset(cx + r, cy + r), pal.amber, 2f)
        scope.drawDashedLine(Offset(cx - r, cy + r), Offset(cx + r, cy - r), pal.amber, 2f)

        scope.drawArrow(Offset(cx, cy), Offset(cx + (beta * r).toFloat(), cy - r), pal.primary, 3f)
        scope.drawArrow(Offset(cx, cy), Offset(cx + r, cy - (beta * r).toFloat()), pal.secondary, 3f)
        scope.drawLabel("ct'", cx + (beta * r).toFloat() + 8f, cy - r + 14f, pal.primary, 22f)
        scope.drawLabel("x'", cx + r - 18f, cy - (beta * r).toFloat() - 10f, pal.secondary, 22f)
    }

    override fun getReadouts(state: MinkowskiState, params: ParamsMap): List<ReadoutItem> {
        val b = params.num("beta", 0.5)
        val g = 1.0 / sqrt((1.0 - b * b).coerceAtLeast(0.01))
        return listOf(
            ReadoutItem("β", fmt(b, 2), "c", 1),
            ReadoutItem("γ", fmt(g, 3), "", 2)
        )
    }
}

// 65. Schwarzschild Black Hole & Gravitational Lensing (Deep Space + Accretion Ring)
class LensingState(var dummy: Int = 0)

val schwarzschildLensingSpec = object : ExperimentSpec<LensingState> {
    override val controls = listOf(
        ControlDef.Slider("rs", "Schwarzschild Yarıçapı (r_s)", 0.3, 1.4, 0.05, ""),
        ControlDef.Slider("bMin", "Min Çarpışma Parametresi", 1.5, 4.0, 0.1, "")
    )
    override val defaultParams = mapOf("rs" to 0.7, "bMin" to 2.0)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Sapma Açısı", "Δφ ≈ 2 r_s / b = 4GM / (c² b)"),
        FormulaItem("Foton Küresi", "r_ph = 1.5 r_s")
    )
    override val theoryTr = "Kara deliğin büktüğü uzay-zamandan geçen ışık ışınları merceklenir; foton küresinden (1.5 r_s) daha yakın gelenler yutulur."
    override val theoryEn = "Spacetime curvature bends light rays passing a black hole; rays inside the photon sphere 1.5 r_s are captured."

    override fun initState(params: ParamsMap) = LensingState()
    override fun step(state: LensingState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: LensingState, params: ParamsMap, pal: CanvasPalette) {
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.14f
        val rs = params.num("rs", 0.7)

        if (pal.illustrated) {
            scope.drawSpaceBackdrop(pal)
            // Warm accretion / photon ring halo around event horizon
            scope.drawCircle(pal.amber.copy(alpha = 0.20f), (1.75 * rs * sc).toFloat(), Offset(cx, cy))
            scope.drawCircle(pal.amber.copy(alpha = 0.70f), (1.5 * rs * sc).toFloat(), Offset(cx, cy), style = Stroke(2.4f))
            scope.drawCircle(Color.Black, (rs * sc).toFloat(), Offset(cx, cy))
            scope.drawCircle(pal.amber, (rs * sc).toFloat(), Offset(cx, cy), style = Stroke(2f))
        } else {
            scope.drawGrid(pal)
            scope.drawCircle(pal.amber.copy(alpha = 0.55f), (1.5 * rs * sc).toFloat(), Offset(cx, cy), style = Stroke(2f))
            scope.drawCircle(pal.bg, (rs * sc).toFloat(), Offset(cx, cy))
            scope.drawCircle(pal.secondary, (rs * sc).toFloat(), Offset(cx, cy), style = Stroke(2.5f))
        }

        for (k in -4..4) {
            if (k == 0) continue
            val b = k * 0.65 * (params.num("bMin", 2.0) / 2.0)
            var x = -3.4; var y = b; var vx = 1.0; var vy = 0.0
            val path = Path()
            path.moveTo(cx + (x * sc).toFloat(), cy - (y * sc).toFloat())
            for (s in 0..110) {
                val r = hypot(x, y)
                if (r < rs * 1.05) break
                val accel = -1.5 * rs / (r * r * r)
                vx += accel * x * 0.06; vy += accel * y * 0.06
                val norm = hypot(vx, vy)
                vx /= norm; vy /= norm
                x += vx * 0.08; y += vy * 0.08
                path.lineTo(cx + (x * sc).toFloat(), cy - (y * sc).toFloat())
                if (abs(x) > 4.0 || abs(y) > 3.2) break
            }
            scope.drawPath(path, if (pal.illustrated) Color(0xFFF5D469).copy(alpha = 0.85f) else pal.primary.copy(alpha = 0.85f), style = Stroke(2f))
        }
    }

    override fun getReadouts(state: LensingState, params: ParamsMap): List<ReadoutItem> {
        val rs = params.num("rs", 0.7); val b = params.num("bMin", 2.0)
        return listOf(
            ReadoutItem("r_s", fmt(rs, 2), "", 2),
            ReadoutItem("r_foton", fmt(1.5 * rs, 2), "", 3),
            ReadoutItem("Δφ", fmt(Math.toDegrees(2 * rs / b), 1), "°", 1)
        )
    }
}

// 66. FLRW Cosmology (Deep Space Cosmic Scale Expansion)
class FlrwState(var dummy: Int = 0)

val flrwCosmologySpec = object : ExperimentSpec<FlrwState> {
    override val controls = listOf(
        ControlDef.Slider("omM", "Madde (Ω_m)", 0.0, 1.5, 0.05, ""),
        ControlDef.Slider("omL", "Karanlık Enerji (Ω_Λ)", 0.0, 1.5, 0.05, "")
    )
    override val defaultParams = mapOf("omM" to 0.3, "omL" to 0.7)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Friedmann Denklemi", "H² / H₀² = Ω_m a⁻³ + Ω_k a⁻² + Ω_Λ")
    )
    override val theoryTr = "Evrenin ölçek faktörü a(t), madde yoğunluğu Ω_m ve karanlık enerji Ω_Λ arasındaki rekabete göre ivmelenerek genişler veya çöker."
    override val theoryEn = "Cosmic scale factor a(t) evolves under Friedmann's equation, balancing matter deceleration Ω_m against dark energy Ω_Λ."

    override fun initState(params: ParamsMap) = FlrwState()
    override fun step(state: FlrwState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: FlrwState, params: ParamsMap, pal: CanvasPalette) {
        if (pal.illustrated) scope.drawSpaceBackdrop(pal) else scope.drawGrid(pal)
        val omM = params.num("omM", 0.3)
        val omL = params.num("omL", 0.7)
        val omK = 1.0 - omM - omL
        val padL = 40f; val padB = h - 36f; val pw = w - 64f; val ph = h - 68f

        scope.drawLine(pal.axis, Offset(padL, 26f), Offset(padL, padB), 1.5f)
        scope.drawLine(pal.axis, Offset(padL, padB), Offset(padL + pw, padB), 1.5f)

        var a = 1.0; val ptsFwd = mutableListOf(0.0 to 1.0)
        val dt = 0.04
        for (i in 1..45) {
            val h2 = omM / (a * a * a).coerceAtLeast(1e-4) + omK / (a * a).coerceAtLeast(1e-4) + omL
            if (h2 <= 0) break
            a += a * sqrt(h2) * dt
            if (a > 3.5) break
            ptsFwd.add(i * dt to a)
        }
        a = 1.0; val ptsBack = mutableListOf<Pair<Double, Double>>()
        for (i in 1..45) {
            val h2 = omM / (a * a * a).coerceAtLeast(1e-4) + omK / (a * a).coerceAtLeast(1e-4) + omL
            if (h2 <= 0 || a <= 0.03) break
            a -= a * sqrt(h2) * dt
            ptsBack.add(-i * dt to a.coerceAtLeast(0.0))
        }
        val allPts = ptsBack.reversed() + ptsFwd
        val path = Path(); val fill = Path()
        allPts.forEachIndexed { idx, (t, av) ->
            val sx = padL + (((t + 1.8) / 3.6) * pw).toFloat().coerceIn(0f, pw)
            val sy = padB - ((av / 3.2) * ph).toFloat().coerceIn(0f, ph)
            if (idx == 0) { path.moveTo(sx, sy); fill.moveTo(sx, padB); fill.lineTo(sx, sy) }
            else { path.lineTo(sx, sy); fill.lineTo(sx, sy) }
        }
        if (allPts.isNotEmpty()) {
            val lastX = padL + (((allPts.last().first + 1.8) / 3.6) * pw).toFloat().coerceIn(0f, pw)
            fill.lineTo(lastX, padB); fill.close()
            if (pal.illustrated) scope.drawPath(fill, pal.primary.copy(alpha = 0.16f))
        }
        scope.drawPath(path, pal.primary, style = Stroke(2.8f))
        val nowX = padL + pw * 0.5f; val nowY = padB - (1.0 / 3.2 * ph).toFloat()
        if (pal.illustrated) scope.drawShadedBall(Offset(nowX, nowY), 8f, pal.secondary) else scope.drawCircle(pal.secondary, 7f, Offset(nowX, nowY))
        scope.drawLabel("Bugün (a=1)", nowX + 10f, nowY - 8f, pal.secondary, 20f)
    }

    override fun getReadouts(state: FlrwState, params: ParamsMap): List<ReadoutItem> {
        val m = params.num("omM", 0.3); val l = params.num("omL", 0.7)
        val q0 = 0.5 * m - l
        return listOf(
            ReadoutItem("Ω_k", fmt(1.0 - m - l, 2), "", 2),
            ReadoutItem("q₀", fmt(q0, 2), "", 1),
            ReadoutItem("Kader", if (q0 < 0) "İvmelenen" else "Yavaşlayan", "", 3)
        )
    }
}

// 67. N-Body Gravity Simulator (Deep Space Star Cluster)
class Body(var x: Double, var y: Double, var vx: Double, var vy: Double, val m: Double)
class NBodyState(val bodies: MutableList<Body> = mutableListOf())

val nBodyGravitySpec = object : ExperimentSpec<NBodyState> {
    override val controls = listOf(
        ControlDef.Slider("count", "Cisim Sayısı (N)", 6.0, 28.0, 2.0, ""),
        ControlDef.Slider("g", "Çekim Sabiti (G)", 0.2, 2.0, 0.1, "")
    )
    override val defaultParams = mapOf("count" to 14.0, "g" to 0.8)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("N-Cisim", "a_i = Σ_{j≠i} G·m_j (r_j - r_i) / (|r_j - r_i|² + ε²)^(3/2)")
    )
    override val theoryTr = "Karşılıklı kütleçekimi altında N cisim kümeleşir, yörüngeler kurar ve kaotik sapan etkileşimleri sergiler."
    override val theoryEn = "Mutually gravitating bodies form clusters, orbits, and chaotic slingshot encounters."

    override fun initState(params: ParamsMap): NBodyState {
        val n = params.num("count", 14.0).toInt()
        val st = NBodyState()
        st.bodies.add(Body(0.0, 0.0, 0.0, 0.0, 6.0))
        val rng = Random(9)
        for (i in 1 until n) {
            val a = rng.nextDouble() * 2 * PI
            val r = 0.7 + rng.nextDouble() * 1.4
            val v = sqrt(params.num("g", 0.8) * 6.0 / r) * 0.9
            st.bodies.add(Body(cos(a) * r, sin(a) * r, -sin(a) * v, cos(a) * v, 0.4 + rng.nextDouble() * 0.6))
        }
        return st
    }

    override fun step(state: NBodyState, params: ParamsMap, dt: Double) {
        val g = params.num("g", 0.8)
        val n = state.bodies.size
        val ax = DoubleArray(n); val ay = DoubleArray(n)
        for (i in 0 until n) {
            for (j in i + 1 until n) {
                val dx = state.bodies[j].x - state.bodies[i].x
                val dy = state.bodies[j].y - state.bodies[i].y
                val r2 = dx * dx + dy * dy + 0.08
                val inv = g / (r2 * sqrt(r2))
                ax[i] += dx * inv * state.bodies[j].m; ay[i] += dy * inv * state.bodies[j].m
                ax[j] -= dx * inv * state.bodies[i].m; ay[j] -= dy * inv * state.bodies[i].m
            }
        }
        for (i in 0 until n) {
            val b = state.bodies[i]
            b.vx += ax[i] * dt; b.vy += ay[i] * dt
            b.x += b.vx * dt; b.y += b.vy * dt
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: NBodyState, params: ParamsMap, pal: CanvasPalette) {
        if (pal.illustrated) scope.drawSpaceBackdrop(pal) else scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.16f
        state.bodies.forEachIndexed { idx, b ->
            val sx = cx + (b.x * sc).toFloat(); val sy = cy - (b.y * sc).toFloat()
            val rad = if (idx == 0) 12f else (4.5f + b.m.toFloat() * 3f)
            if (pal.illustrated) {
                if (idx == 0) scope.drawStarCorona(Offset(sx, sy), rad)
                else scope.drawShadedBall(Offset(sx, sy), rad, if (idx % 2 == 0) pal.primary else pal.secondary)
            } else {
                scope.drawCircle(if (idx == 0) pal.amber else pal.primary, rad, Offset(sx, sy))
            }
        }
    }

    override fun getReadouts(state: NBodyState, params: ParamsMap) = listOf(
        ReadoutItem("Cisim N", "${state.bodies.size}", "", 1),
        ReadoutItem("G", fmt(params.num("g", 0.8), 1), "", 2)
    )
}
