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

// 64. Minkowski Spacetime Diagram (Shaded Causal Light Cones & Lorentz Boost)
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
        val d = scope.dpPx
        val cx = w / 2f; val cy = h / 2f
        val r = (min(w, h) * 0.40f).coerceAtLeast(56f * d)
        val beta = params.num("beta", 0.5)
        val gamma = 1.0 / sqrt((1.0 - beta * beta).coerceAtLeast(0.01))

        if (pal.illustrated) {
            scope.drawSpaceBackdrop(pal)
            // Shaded Future & Past causal light cones
            val future = Path().apply { moveTo(cx, cy); lineTo(cx - r, cy - r); lineTo(cx + r, cy - r); close() }
            val past = Path().apply { moveTo(cx, cy); lineTo(cx - r, cy + r); lineTo(cx + r, cy + r); close() }
            scope.drawPath(future, pal.amber.copy(alpha = 0.16f))
            scope.drawPath(past, pal.amber.copy(alpha = 0.09f))
            scope.drawLabel("GELECEK", cx, cy - r * 0.72f, pal.amber.copy(alpha = 0.85f), 10f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
            scope.drawLabel("GEÇMİŞ", cx, cy + r * 0.78f, pal.muted.copy(alpha = 0.78f), 10f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
        } else {
            scope.drawGrid(pal)
        }

        // Rest-frame ct & x axes
        scope.drawArrow(Offset(cx - r * 1.05f, cy), Offset(cx + r * 1.05f, cy), pal.axis, 1.5f * d, 6f * d, alreadyScaled = true)
        scope.drawArrow(Offset(cx, cy + r * 1.05f), Offset(cx, cy - r * 1.05f), pal.axis, 1.5f * d, 6f * d, alreadyScaled = true)
        scope.drawLabel("x", cx + r * 1.05f - 2f * d, cy + 13f * d, pal.muted, 10f * d, Paint.Align.RIGHT, mono = true, alreadyScaled = true)
        scope.drawLabel("ct", cx + 6f * d, cy - r * 1.05f + 10f * d, pal.muted, 10f * d, mono = true, alreadyScaled = true)

        // Invariant proper-time hyperbola (c²t² - x² = const)
        val hyp = Path()
        for (i in -30..30) {
            val ux = i / 30.0 * 0.85
            val ut = sqrt(0.32 * 0.32 + ux * ux)
            val px = cx + (ux * r).toFloat(); val py = cy - (ut * r).toFloat()
            if (i == -30) hyp.moveTo(px, py) else hyp.lineTo(px, py)
        }
        scope.drawPath(hyp, pal.muted.copy(alpha = 0.45f), style = Stroke(1.3f * d))

        // 45° light cone boundaries
        scope.drawDashedLine(Offset(cx - r, cy - r), Offset(cx + r, cy + r), pal.amber, 1.6f * d, 6f * d, 4f * d, alreadyScaled = true)
        scope.drawDashedLine(Offset(cx - r, cy + r), Offset(cx + r, cy - r), pal.amber, 1.6f * d, 6f * d, 4f * d, alreadyScaled = true)

        // Boosted moving observer axes ct' and x'
        val ctEnd = Offset(cx + (beta * r).toFloat(), cy - r)
        val xEnd = Offset(cx + r, cy - (beta * r).toFloat())
        scope.drawArrow(Offset(cx, cy), ctEnd, pal.primary, 2.5f * d, 8f * d, alreadyScaled = true)
        scope.drawArrow(Offset(cx, cy), xEnd, pal.secondary, 2.5f * d, 8f * d, alreadyScaled = true)

        scope.drawLabel("ct'", ctEnd.x + 7f * d, ctEnd.y + 8f * d, pal.primary, 11.5f * d, mono = true, alreadyScaled = true)
        scope.drawLabel("x'", xEnd.x - 4f * d, xEnd.y - 8f * d, pal.secondary, 11.5f * d, Paint.Align.RIGHT, mono = true, alreadyScaled = true)
        scope.drawCanvasTag("β=${fmt(beta, 2)}c | γ=${fmt(gamma, 2)}", 12f * d, 20f * d, pal.primary, pal)
        scope.drawCanvasTag("Işık Konisi (c)", w - 12f * d, 20f * d, pal.amber, pal, Paint.Align.RIGHT)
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
        val d = scope.dpPx
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.14f
        val rs = params.num("rs", 0.7)
        val rsPx = (rs * sc).toFloat()
        val phPx = (1.5 * rs * sc).toFloat()

        if (pal.illustrated) {
            scope.drawSpaceBackdrop(pal)
            // Layered warm accretion disk / photon ring halo around event horizon
            scope.drawCircle(pal.amber.copy(alpha = 0.16f), (2.0 * rs * sc).toFloat(), Offset(cx, cy))
            scope.drawCircle(pal.amber.copy(alpha = 0.30f), phPx, Offset(cx, cy))
            scope.drawCircle(pal.amber.copy(alpha = 0.85f), phPx, Offset(cx, cy), style = Stroke(2.0f * d))
            scope.drawCircle(Color.Black, rsPx, Offset(cx, cy))
            scope.drawCircle(Color(0xFFF7D57E), rsPx, Offset(cx, cy), style = Stroke(1.8f * d))
        } else {
            scope.drawGrid(pal)
            scope.drawAxes(pal, cx, cy)
            scope.drawCircle(pal.amber.copy(alpha = 0.70f), phPx, Offset(cx, cy), style = Stroke(1.6f * d))
            scope.drawCircle(pal.bg, rsPx, Offset(cx, cy))
            scope.drawCircle(pal.secondary, rsPx, Offset(cx, cy), style = Stroke(2.2f * d))
        }

        val rayCol = if (pal.illustrated) Color(0xFFF6D776).copy(alpha = 0.88f) else pal.primary.copy(alpha = 0.88f)
        for (k in -4..4) {
            if (k == 0) continue
            val b = k * 0.65 * (params.num("bMin", 2.0) / 2.0)
            var x = -3.4; var y = b; var vx = 1.0; var vy = 0.0
            val path = Path()
            path.moveTo(cx + (x * sc).toFloat(), cy - (y * sc).toFloat())
            for (s in 0..115) {
                val r = hypot(x, y)
                if (r < rs * 1.04) break
                val accel = -1.5 * rs / (r * r * r)
                vx += accel * x * 0.06; vy += accel * y * 0.06
                val norm = hypot(vx, vy)
                vx /= norm; vy /= norm
                x += vx * 0.08; y += vy * 0.08
                path.lineTo(cx + (x * sc).toFloat(), cy - (y * sc).toFloat())
                if (abs(x) > 4.2 || abs(y) > 3.4) break
            }
            scope.drawPath(path, rayCol, style = Stroke(1.8f * d))
        }

        scope.drawCanvasTag("Olay Ufku r_s=${fmt(rs, 2)}", 12f * d, 20f * d, pal.secondary, pal)
        scope.drawCanvasTag("Foton Küresi 1.5 r_s", w - 12f * d, 20f * d, pal.amber, pal, Paint.Align.RIGHT)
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

// 66. FLRW Cosmology (Split Expanding Cosmic Spacetime Grid + Friedmann a(t) Curve)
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
        val d = scope.dpPx
        val omM = params.num("omM", 0.3)
        val omL = params.num("omL", 0.7)
        val omK = 1.0 - omM - omL
        val q0 = 0.5 * omM - omL

        if (pal.illustrated) {
            scope.drawSpaceBackdrop(pal)
            // Top Split Diorama: 3 snapshots of expanding cosmic spacetime fabric with receding galaxies!
            val boxTop = 14f * d
            val boxH = h * 0.33f
            val padX = 14f * d
            val gapX = 8f * d
            val boxW = (w - padX * 2f - gapX * 2f) / 3f

            val futureScale = if (q0 < -0.1) 1.38f else if (q0 > 0.25) 0.76f else 1.12f
            val stages = listOf(
                Triple("Erken Evren", 0.52f, pal.amber),
                Triple("Bugün (a=1)", 0.92f, pal.secondary),
                Triple(if (q0 < 0) "İvmelenen" else "Yavaşlayan", futureScale, pal.primary)
            )
            stages.forEachIndexed { idx, (label, scaleF, col) ->
                val bx = padX + idx * (boxW + gapX)
                scope.drawRoundRect(Color(0x55121218), Offset(bx, boxTop), Size(boxW, boxH), CornerRadius(6f * d, 6f * d))
                scope.drawRoundRect(col.copy(alpha = 0.45f), Offset(bx, boxTop), Size(boxW, boxH), CornerRadius(6f * d, 6f * d), style = Stroke(1.2f * d))
                val gCx = bx + boxW * 0.5f
                val gCy = boxTop + boxH * 0.56f
                val step = (boxW * 0.20f * scaleF).coerceIn(7f * d, boxW * 0.29f)
                // Expanding comoving grid lines
                for (k in -1..1) {
                    val off = k * step
                    scope.drawLine(col.copy(alpha = 0.28f), Offset(bx + 6f * d, gCy + off * 0.65f), Offset(bx + boxW - 6f * d, gCy + off * 0.65f), 1f * d)
                    scope.drawLine(col.copy(alpha = 0.28f), Offset(gCx + off, boxTop + 16f * d), Offset(gCx + off, boxTop + boxH - 6f * d), 1f * d)
                }
                // Galaxies riding the expanding grid nodes
                for (gx in -1..1) for (gy in -1..1) {
                    val px = gCx + gx * step
                    val py = gCy + gy * step * 0.65f
                    if (px > bx + 5f * d && px < bx + boxW - 5f * d && py > boxTop + 16f * d && py < boxTop + boxH - 5f * d) {
                        scope.drawCircle(col.copy(alpha = 0.30f), 4.2f * d, Offset(px, py))
                        scope.drawCircle(Color(0xFFF6F2E4), 2.0f * d, Offset(px, py))
                    }
                }
                scope.drawLabel(label, gCx, boxTop + 12f * d, col, 9f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
            }
        } else {
            scope.drawGrid(pal)
        }

        // Bottom (or full in schematic) Friedmann a(t) plot
        val padL = 32f * d
        val plotTop = if (pal.illustrated) h * 0.44f else 24f * d
        val padB = h - 24f * d
        val pw = (w - padL - 18f * d).coerceAtLeast(40f * d)
        val ph = (padB - plotTop).coerceAtLeast(40f * d)

        scope.drawSchematicAxes(pal, padL, padB, padL + pw, plotTop, xLabel = "Zaman t", yLabel = "a(t)")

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
        scope.drawPath(path, pal.primary, style = Stroke(2.5f * d))

        val nowX = padL + pw * 0.5f; val nowY = padB - (1.0 / 3.2 * ph).toFloat()
        scope.drawDashedLine(Offset(nowX, plotTop), Offset(nowX, padB), pal.muted.copy(alpha = 0.55f), 1.2f * d, 5f * d, 4f * d, alreadyScaled = true)
        if (pal.illustrated) scope.drawShadedBall(Offset(nowX, nowY), 5.5f * d, pal.secondary, alreadyScaled = true)
        else scope.drawCircle(pal.secondary, 5f * d, Offset(nowX, nowY))
        scope.drawCanvasTag("Bugün (a=1)", nowX + 8f * d, nowY - 12f * d, pal.secondary, pal)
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
        val d = scope.dpPx
        if (pal.illustrated) scope.drawSpaceBackdrop(pal) else scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.16f
        if (!pal.illustrated) scope.drawAxes(pal, cx, cy)

        state.bodies.forEachIndexed { idx, b ->
            val sx = cx + (b.x * sc).toFloat(); val sy = cy - (b.y * sc).toFloat()
            val rad = if (idx == 0) 9.5f * d else (3.6f + b.m.toFloat() * 2.2f) * d
            if (!pal.illustrated && idx > 0) {
                // Crisp velocity vectors in schematic mode
                val vxPx = (b.vx * 8f * d).toFloat().coerceIn(-24f * d, 24f * d)
                val vyPx = (-b.vy * 8f * d).toFloat().coerceIn(-24f * d, 24f * d)
                scope.drawArrow(Offset(sx, sy), Offset(sx + vxPx, sy + vyPx), pal.muted.copy(alpha = 0.7f), 1.2f * d, 4.5f * d, alreadyScaled = true)
            }
            if (pal.illustrated) {
                if (idx == 0) scope.drawStarCorona(Offset(sx, sy), rad, alreadyScaled = true)
                else scope.drawShadedBall(Offset(sx, sy), rad, if (idx % 2 == 0) pal.primary else pal.secondary, alreadyScaled = true)
            } else {
                val col = if (idx == 0) pal.amber else pal.primary
                scope.drawCircle(col.copy(alpha = 0.25f), rad, Offset(sx, sy))
                scope.drawCircle(col, rad, Offset(sx, sy), style = Stroke(1.6f * d))
            }
        }
        scope.drawCanvasTag("N = ${state.bodies.size} | G = ${fmt(params.num("g", 0.8), 1)}", 12f * d, 20f * d, pal.amber, pal)
    }

    override fun getReadouts(state: NBodyState, params: ParamsMap) = listOf(
        ReadoutItem("Cisim N", "${state.bodies.size}", "", 1),
        ReadoutItem("G", fmt(params.num("g", 0.8), 1), "", 2)
    )
}
