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

// 1. Projectile Motion
class ProjectileState(
    var t: Double = 0.0,
    var x: Double = 0.0,
    var y: Double = 0.0,
    var vx: Double = 0.0,
    var vy: Double = 0.0,
    var maxH: Double = 0.0,
    var landed: Boolean = false,
    var sampleAcc: Double = 0.0,
    val trail: MutableList<Pair<Double, Double>> = mutableListOf()
)

val projectileMotionSpec = object : ExperimentSpec<ProjectileState> {
    override val controls = listOf(
        ControlDef.Slider("v0", "İlk Hız (v₀)", 5.0, 50.0, 1.0, "m/s"),
        ControlDef.Slider("angle", "Açı (θ)", 5.0, 85.0, 1.0, "°"),
        ControlDef.Slider("g", "Yerçekimi (g)", 1.6, 20.0, 0.2, "m/s²"),
        ControlDef.Slider("drag", "Hava Direnci (k)", 0.0, 0.2, 0.01, "1/s")
    )
    override val defaultParams = mapOf("v0" to 28.0, "angle" to 45.0, "g" to 9.8, "drag" to 0.02)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Konum", "x(t) = v₀ cos(θ)·t,  y(t) = v₀ sin(θ)·t - ½gt²"),
        FormulaItem("Menzil (k=0)", "R = v₀² sin(2θ) / g"),
        FormulaItem("Tepe Yüksekliği", "H = v₀² sin²(θ) / (2g)")
    )
    override val theoryTr = "Eğik atışta yatay ve düşey hareket bağımsızdır. Hava direnci eklendiğinde yörünge asimetrikleşir ve menzil kısalır."
    override val theoryEn = "Horizontal and vertical motions are independent without drag. Air resistance introduces velocity-dependent deceleration and shortens range."

    override fun initState(params: ParamsMap): ProjectileState {
        val v0 = params.num("v0", 28.0)
        val rad = Math.toRadians(params.num("angle", 45.0))
        return ProjectileState(vx = v0 * cos(rad), vy = v0 * sin(rad)).apply {
            trail.add(0.0 to 0.0)
        }
    }

    override fun step(state: ProjectileState, params: ParamsMap, dt: Double) {
        if (state.landed) return
        val g = params.num("g", 9.8)
        val k = params.num("drag", 0.02)
        val sub = 4
        val h = dt / sub
        repeat(sub) {
            if (state.landed) return@repeat
            val ax = -k * state.vx
            val ay = -g - k * state.vy
            state.vx += ax * h
            state.vy += ay * h
            state.x += state.vx * h
            state.y += state.vy * h
            state.t += h
            if (state.y > state.maxH) state.maxH = state.y
            if (state.y <= 0.0 && state.t > 0.05) {
                state.y = 0.0
                state.landed = true
            }
        }
        state.sampleAcc += dt
        if (state.sampleAcc >= 0.03 || state.landed) {
            state.sampleAcc = 0.0
            if (state.trail.size < 2000) state.trail.add(state.x to state.y)
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: ProjectileState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val groundY = h - 38f * d
        val startX = 36f * d
        val v0 = params.num("v0", 28.0)
        val deg = params.num("angle", 45.0)
        val rad = Math.toRadians(deg)
        val g = params.num("g", 9.8).coerceAtLeast(1.0)
        val idealRange = (v0 * v0 * sin(2 * rad) / g).coerceAtLeast(10.0)
        val idealPeak = (v0 * v0 * sin(rad).pow(2) / (2 * g)).coerceAtLeast(6.0)
        val estRange = max(idealRange, state.x).coerceAtLeast(20.0)
        val estPeak = max(idealPeak, state.maxH).coerceAtLeast(12.0)

        val rightPad = if (pal.illustrated) 56f * d else 24f * d
        val scaleX = (w - startX - rightPad) / (estRange * 1.06)
        val scaleY = (groundY - 30f * d) / (estPeak * 1.18)
        val scale = min(scaleX, scaleY).toFloat().coerceIn(0.6f, 28f * d)

        if (pal.illustrated) {
            scope.drawOutdoorBackdrop(pal, groundY)
            // Target flag at ideal range + house landmark on right
            val flagX = (startX + (idealRange * scale).toFloat()).coerceIn(startX + 48f * d, w - 58f * d)
            scope.drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(flagX, groundY), Offset(flagX, groundY - 26f * d), 2f * d)
            val flag = Path().apply {
                moveTo(flagX, groundY - 26f * d)
                lineTo(flagX + 14f * d, groundY - 21f * d)
                lineTo(flagX, groundY - 16f * d)
                close()
            }
            scope.drawPath(flag, pal.amber)
            scope.drawHouseWithTrees(w - 34f * d, groundY, pal, 0.85f)

            // Distance markers along ground
            for (k in 1..3) {
                val dist = idealRange * k / 3.0
                val tx = startX + (dist * scale).toFloat()
                if (tx < w - 52f * d) {
                    scope.drawLine(pal.muted.copy(alpha = 0.6f), Offset(tx, groundY), Offset(tx, groundY + 6f * d), 1.3f * d)
                    scope.drawLabel("${fmt(dist, 0)}m", tx, groundY + 18f * d, pal.muted, 9.5f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
                }
            }
        } else {
            scope.drawGrid(pal)
            scope.drawSchematicAxes(pal, startX, groundY, w - 14f * d, 18f * d, "x (m)", "y (m)")
            // Numeric ticks along X & Y axes
            for (k in 1..4) {
                val xm = estRange * k / 4.0
                val tx = startX + (xm * scale).toFloat()
                if (tx < w - 26f * d) {
                    scope.drawLine(pal.axis, Offset(tx, groundY - 3f * d), Offset(tx, groundY + 4f * d), 1.2f * d)
                    scope.drawLabel("${fmt(xm, 0)}", tx, groundY + 15f * d, pal.muted, 9.5f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
                }
                val ym = estPeak * k / 4.0
                val ty = groundY - (ym * scale).toFloat()
                if (ty > 24f * d) {
                    scope.drawLine(pal.axis, Offset(startX - 4f * d, ty), Offset(startX + 3f * d, ty), 1.2f * d)
                    scope.drawLabel("${fmt(ym, 0)}", startX - 7f * d, ty + 3.5f * d, pal.muted, 9.5f * d, Paint.Align.RIGHT, mono = true, alreadyScaled = true)
                }
            }
            // Launch angle arc
            scope.drawAngleArc(Offset(startX, groundY), 28f, -deg.toFloat(), deg.toFloat(), pal.amber, "${fmt(deg, 0)}°")
        }

        // Faint vacuum reference parabola
        val refPath = Path()
        for (i in 0..48) {
            val u = i / 48.0
            val rx = idealRange * u
            val ry = rx * tan(rad) - 0.5 * g * (rx / (v0 * cos(rad)).coerceAtLeast(0.1)).pow(2)
            if (ry >= 0.0) {
                val sx = startX + (rx * scale).toFloat()
                val sy = groundY - (ry * scale).toFloat()
                if (i == 0) refPath.moveTo(sx, sy) else refPath.lineTo(sx, sy)
            }
        }
        scope.drawPath(refPath, pal.muted.copy(alpha = 0.35f), style = Stroke(1.3f * d))

        // Live trajectory curve
        if (state.trail.size > 1) {
            val path = Path()
            state.trail.forEachIndexed { i, (px, py) ->
                val sx = startX + (px * scale).toFloat()
                val sy = groundY - (py * scale).toFloat()
                if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
            }
            scope.drawPath(path, pal.primary, style = Stroke(2.6f * d, cap = StrokeCap.Round))
        }

        if (pal.illustrated) {
            scope.drawCannon(Offset(startX, groundY - 12f * d), deg, pal)
        }

        val bx = startX + (state.x * scale).toFloat()
        val by = groundY - (state.y * scale).toFloat()

        // Schematic projection drop-lines & component vectors
        if (!pal.illustrated && state.y > 0.2) {
            scope.drawDashedLine(Offset(bx, by), Offset(bx, groundY), pal.muted.copy(alpha = 0.6f), 1.1f * d, 5f * d, 4f * d, alreadyScaled = true)
            scope.drawDashedLine(Offset(bx, by), Offset(startX, by), pal.muted.copy(alpha = 0.6f), 1.1f * d, 5f * d, 4f * d, alreadyScaled = true)
        }

        if (pal.illustrated) {
            scope.drawShadedBall(Offset(bx, by), 7f * d, SceneMaterials.steelHighlight(pal.isDark), alreadyScaled = true)
            scope.drawCircle(pal.primary, 7f * d, Offset(bx, by), style = Stroke(1.6f * d))
        } else {
            scope.drawCircle(pal.primary, 6.5f * d, Offset(bx, by))
            scope.drawCircle(pal.bg, 2.5f * d, Offset(bx, by))
        }

        if (!state.landed) {
            val vNorm = hypot(state.vx, state.vy).coerceAtLeast(1.0)
            val arrowLen = 34f * d
            val vxPx = (state.vx / vNorm * arrowLen).toFloat()
            val vyPx = -(state.vy / vNorm * arrowLen).toFloat()
            if (!pal.illustrated) {
                scope.drawArrow(Offset(bx, by), Offset(bx + vxPx, by), pal.primary.copy(alpha = 0.7f), 1.5f * d, 5.5f * d, alreadyScaled = true)
                scope.drawArrow(Offset(bx, by), Offset(bx, by + vyPx), pal.amber.copy(alpha = 0.8f), 1.5f * d, 5.5f * d, alreadyScaled = true)
            }
            scope.drawArrow(Offset(bx, by), Offset(bx + vxPx, by + vyPx), pal.secondary, 2.2f * d, 7.5f * d, alreadyScaled = true)
        }
    }

    override fun getReadouts(state: ProjectileState, params: ParamsMap): List<ReadoutItem> {
        val speed = hypot(state.vx, state.vy)
        return listOf(
            ReadoutItem("x", fmt(state.x, 1), "m", 1),
            ReadoutItem("y", fmt(state.y, 1), "m", 2),
            ReadoutItem("v", fmt(speed, 1), "m/s", 0),
            ReadoutItem("Hmax", fmt(state.maxH, 1), "m", 3),
            ReadoutItem("t", fmt(state.t, 2), "s", 0)
        )
    }

    override fun getCharts(state: ProjectileState, params: ParamsMap) = listOf(
        ChartConfig("Yörünge y(x)", "x (m)", "y (m)", listOf(
            ChartSeries("y(x)", 0, state.trail.map { ChartPoint(it.first, it.second) })
        ))
    )
}

// 2. Inclined Plane
class InclinedState(var s: Double = 0.0, var v: Double = 0.0, var t: Double = 0.0, val hist: MutableList<Pair<Double, Double>> = mutableListOf())

val inclinedPlaneSpec = object : ExperimentSpec<InclinedState> {
    override val controls = listOf(
        ControlDef.Slider("angle", "Eğim Açısı (θ)", 5.0, 60.0, 1.0, "°"),
        ControlDef.Slider("mass", "Kütle (m)", 1.0, 20.0, 0.5, "kg"),
        ControlDef.Slider("mu", "Sürtünme (μ)", 0.0, 0.8, 0.02, "")
    )
    override val defaultParams = mapOf("angle" to 30.0, "mass" to 5.0, "mu" to 0.2)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Net İvme", "a = g(sin θ - μ cos θ)"),
        FormulaItem("Normal Kuvvet", "N = m·g·cos θ")
    )
    override val theoryTr = "Eğik düzlemdeki bloğun aşağı yönlü ağırlık bileşeni sürtünme kuvvetini aşarsa blok sabit ivmeyle kayar."
    override val theoryEn = "A block accelerates down the incline when the gravitational component mg sin θ exceeds friction μmg cos θ."

    override fun initState(params: ParamsMap) = InclinedState()

    private fun accel(params: ParamsMap): Double {
        val rad = Math.toRadians(params.num("angle", 30.0))
        val mu = params.num("mu", 0.2)
        val a = 9.81 * (sin(rad) - mu * cos(rad))
        return if (a > 0) a else 0.0
    }

    override fun step(state: InclinedState, params: ParamsMap, dt: Double) {
        val a = accel(params)
        if (state.s < 10.0) {
            state.v += a * dt
            state.s += state.v * dt
            state.t += dt
            if (state.hist.size < 1500) state.hist.add(state.t to state.v)
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: InclinedState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val deg = params.num("angle", 30.0)
        val rad = Math.toRadians(deg)
        val x0 = w * 0.14f
        val y0 = h * 0.82f
        val clampedLen = min(w * 0.72f / cos(rad).toFloat().coerceAtLeast(0.45f), min(w * 0.76f, (y0 - 28f * d) / sin(rad).toFloat().coerceAtLeast(0.15f)))
        val topX = x0
        val topY = y0 - (clampedLen * sin(rad)).toFloat()
        val botX = x0 + (clampedLen * cos(rad)).toFloat()

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, y0)
        } else {
            scope.drawGrid(pal)
        }

        val tri = Path().apply { moveTo(x0, y0); lineTo(botX, y0); lineTo(topX, topY); close() }
        if (pal.illustrated) {
            scope.drawPath(tri, SceneMaterials.steelDark(pal.isDark))
            scope.drawLine(SceneMaterials.woodFill(pal.isDark), Offset(topX, topY), Offset(botX, y0), 4.5f * d)
            scope.drawPath(tri, SceneMaterials.steelHighlight(pal.isDark).copy(alpha = 0.55f), style = Stroke(1.6f * d))
        } else {
            scope.drawPath(tri, pal.surface)
            scope.drawPath(tri, pal.axis, style = Stroke(2f * d))
            // Right angle box at (x0, y0)
            scope.drawRect(pal.axis, Offset(x0, y0 - 12f * d), Size(12f * d, 12f * d), style = Stroke(1.3f * d))
        }
        // Angle arc at base corner
        scope.drawAngleArc(Offset(botX, y0), 26f, 180f, deg.toFloat(), pal.amber, "${fmt(deg, 0)}°")

        val frac = (state.s / 10.0).coerceIn(0.0, 0.88).toFloat()
        val bx = topX + (botX - topX) * frac
        val by = topY + (y0 - topY) * frac
        val nx = sin(rad).toFloat()
        val ny = -cos(rad).toFloat()
        val tx = cos(rad).toFloat()
        val ty = sin(rad).toFloat()
        val crateH = 28f * d
        val crateW = 38f * d
        val cx = bx + nx * (crateH * 0.5f + 2f * d)
        val cy = by + ny * (crateH * 0.5f + 2f * d)

        if (pal.illustrated) {
            scope.drawWoodenCrate(Offset(cx, cy), crateW, crateH, deg.toFloat(), pal, "${fmt(params.num("mass", 5.0), 0)}kg", alreadyScaled = true)
        } else {
            scope.rotate(deg.toFloat(), Offset(cx, cy)) {
                drawRoundRect(pal.primary.copy(alpha = 0.22f), Offset(cx - crateW / 2f, cy - crateH / 2f), Size(crateW, crateH), CornerRadius(3f * d, 3f * d))
                drawRoundRect(pal.primary, Offset(cx - crateW / 2f, cy - crateH / 2f), Size(crateW, crateH), CornerRadius(3f * d, 3f * d), style = Stroke(2f * d))
            }
            scope.drawCircle(pal.text, 3f * d, Offset(cx, cy))
        }

        // Crisp Free-Body Diagram force vectors (density-scaled!)
        val fLen = 42f * d
        val mgEnd = Offset(cx, cy + fLen)
        val nEnd = Offset(cx + nx * fLen * cos(rad).toFloat(), cy + ny * fLen * cos(rad).toFloat())
        val fEnd = Offset(cx - tx * (fLen * params.num("mu", 0.2).toFloat() * 1.1f).coerceAtLeast(12f * d), cy - ty * (fLen * params.num("mu", 0.2).toFloat() * 1.1f).coerceAtLeast(12f * d))
        scope.drawArrow(Offset(cx, cy), mgEnd, pal.amber, 2.2f * d, 7f * d, alreadyScaled = true)
        scope.drawArrow(Offset(cx, cy), nEnd, pal.secondary, 2.2f * d, 7f * d, alreadyScaled = true)
        if (params.num("mu", 0.2) > 0.01) {
            scope.drawArrow(Offset(cx, cy), fEnd, pal.red, 2f * d, 6.5f * d, alreadyScaled = true)
            scope.drawCanvasTag("fs", fEnd.x - 6f * d, fEnd.y - 6f * d, pal.red, pal, Paint.Align.RIGHT)
        }
        scope.drawCanvasTag("mg", mgEnd.x + 8f * d, mgEnd.y, pal.amber, pal)
        scope.drawCanvasTag("N", nEnd.x + 8f * d, nEnd.y, pal.secondary, pal)
    }

    override fun getReadouts(state: InclinedState, params: ParamsMap): List<ReadoutItem> {
        val m = params.num("mass", 5.0)
        val rad = Math.toRadians(params.num("angle", 30.0))
        val a = accel(params)
        return listOf(
            ReadoutItem("a", fmt(a, 2), "m/s²", 1),
            ReadoutItem("v", fmt(state.v, 2), "m/s", 2),
            ReadoutItem("N", fmt(m * 9.81 * cos(rad), 1), "N", 0),
            ReadoutItem("s", fmt(state.s, 2), "m", 0)
        )
    }

    override fun getCharts(state: InclinedState, params: ParamsMap) = listOf(
        ChartConfig("Hız-Zaman v(t)", "t (s)", "v (m/s)", listOf(
            ChartSeries("v(t)", 0, state.hist.map { ChartPoint(it.first, it.second) })
        ))
    )
}

// 3. Atwood Machine
class AtwoodState(var y: Double = 0.0, var v: Double = 0.0, var t: Double = 0.0, val hist: MutableList<Pair<Double, Double>> = mutableListOf())

val atwoodMachineSpec = object : ExperimentSpec<AtwoodState> {
    override val controls = listOf(
        ControlDef.Slider("m1", "Kütle m₁", 1.0, 20.0, 0.5, "kg"),
        ControlDef.Slider("m2", "Kütle m₂", 1.0, 20.0, 0.5, "kg"),
        ControlDef.Slider("mp", "Makara Kütlesi", 0.0, 10.0, 0.5, "kg")
    )
    override val defaultParams = mapOf("m1" to 4.0, "m2" to 7.0, "mp" to 1.0)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("İvme", "a = (m₂ - m₁)g / (m₁ + m₂ + ½m_p)"),
        FormulaItem("İp Gerilmesi", "T₁ = m₁(g + a),  T₂ = m₂(g - a)")
    )
    override val theoryTr = "Atwood makarasında iki kütle arasındaki fark sistemi ivmelendirir; makaranın atalet momenti ivmeyi azaltır."
    override val theoryEn = "Mass difference drives acceleration while pulley rotational inertia ½m_p R² reduces the net acceleration."

    override fun initState(params: ParamsMap) = AtwoodState()

    private fun accel(params: ParamsMap): Double {
        val m1 = params.num("m1", 4.0)
        val m2 = params.num("m2", 7.0)
        val mp = params.num("mp", 1.0)
        return (m2 - m1) * 9.81 / (m1 + m2 + 0.5 * mp)
    }

    override fun step(state: AtwoodState, params: ParamsMap, dt: Double) {
        val a = accel(params)
        if (abs(state.y) < 1.8) {
            state.v += a * dt
            state.y += state.v * dt
            state.t += dt
            if (state.hist.size < 1500) state.hist.add(state.t to state.v)
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: AtwoodState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val cx = w / 2f
        val py = 54f * d
        val r = 28f * d
        val maxShift = (h * 0.22f)
        val shift = ((state.y / 1.8) * maxShift).toFloat().coerceIn(-maxShift, maxShift)
        val leftY = h * 0.50f - shift
        val rightY = h * 0.50f + shift
        val m1 = params.num("m1", 4.0)
        val m2 = params.num("m2", 7.0)

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.90f)
            scope.drawRect(SceneMaterials.steelDark(pal.isDark), Offset(cx - 75f * d, 0f), Size(150f * d, 10f * d))
            scope.drawLine(SceneMaterials.woodHighlight(pal.isDark), Offset(cx - r, py), Offset(cx - r, leftY), 2.5f * d)
            scope.drawLine(SceneMaterials.woodHighlight(pal.isDark), Offset(cx + r, py), Offset(cx + r, rightY), 2.5f * d)
            scope.drawPulleyWheel(Offset(cx, py), r, state.y * 2.2, pal, alreadyScaled = true)

            fun drawWeight(wx: Float, wy: Float, mass: Double, accent: Color, tag: String) {
                val mw = (32f + mass.toFloat() * 0.9f).coerceAtMost(50f) * d
                val mh = (28f + mass.toFloat() * 0.65f).coerceAtMost(42f) * d
                scope.drawCircle(SceneMaterials.brassFill(pal.isDark), 4.5f * d, Offset(wx, wy), style = Stroke(2f * d))
                scope.drawRoundRect(SceneMaterials.steelDark(pal.isDark), Offset(wx - mw / 2f, wy + 3.5f * d), Size(mw, mh), CornerRadius(4.5f * d, 4.5f * d))
                scope.drawRect(accent, Offset(wx - mw / 2f + 2f * d, wy + 8f * d), Size(mw - 4f * d, 4.5f * d))
                scope.drawRoundRect(SceneMaterials.steelHighlight(pal.isDark).copy(alpha = 0.6f), Offset(wx - mw / 2f, wy + 3.5f * d), Size(mw, mh), CornerRadius(4.5f * d, 4.5f * d), style = Stroke(1.5f * d))
                scope.drawLabel("$tag ${fmt(mass, 0)}kg", wx, wy + mh * 0.72f, Color.White, 10.5f * d, Paint.Align.CENTER, alreadyScaled = true)
            }
            drawWeight(cx - r, leftY, m1, pal.primary, "m₁")
            drawWeight(cx + r, rightY, m2, pal.secondary, "m₂")
        } else {
            scope.drawGrid(pal)
            scope.drawLine(pal.axis, Offset(cx, 0f), Offset(cx, py), 2.5f * d)
            scope.drawLine(pal.text, Offset(cx - r, py), Offset(cx - r, leftY), 2f * d)
            scope.drawLine(pal.text, Offset(cx + r, py), Offset(cx + r, rightY), 2f * d)
            scope.drawCircle(pal.surface, r, Offset(cx, py))
            scope.drawCircle(pal.axis, r, Offset(cx, py), style = Stroke(2.2f * d))
            scope.drawCircle(pal.primary, 4f * d, Offset(cx, py))
            // Outlined technical mass blocks
            val bw = 38f * d; val bh = 32f * d
            scope.drawRoundRect(pal.primary.copy(alpha = 0.20f), Offset(cx - r - bw / 2f, leftY), Size(bw, bh), CornerRadius(4f * d, 4f * d))
            scope.drawRoundRect(pal.primary, Offset(cx - r - bw / 2f, leftY), Size(bw, bh), CornerRadius(4f * d, 4f * d), style = Stroke(2f * d))
            scope.drawRoundRect(pal.secondary.copy(alpha = 0.20f), Offset(cx + r - bw / 2f, rightY), Size(bw, bh), CornerRadius(4f * d, 4f * d))
            scope.drawRoundRect(pal.secondary, Offset(cx + r - bw / 2f, rightY), Size(bw, bh), CornerRadius(4f * d, 4f * d), style = Stroke(2f * d))
            scope.drawLabel("m₁", cx - r, leftY + bh * 0.62f, pal.primary, 11.5f * d, Paint.Align.CENTER, alreadyScaled = true)
            scope.drawLabel("m₂", cx + r, rightY + bh * 0.62f, pal.secondary, 11.5f * d, Paint.Align.CENTER, alreadyScaled = true)
            // Tension & gravity force arrows
            scope.drawArrow(Offset(cx - r - bw * 0.72f, leftY + bh * 0.4f), Offset(cx - r - bw * 0.72f, leftY - 22f * d), pal.amber, 1.8f * d, 6f * d, alreadyScaled = true)
            scope.drawArrow(Offset(cx + r + bw * 0.72f, rightY + bh * 0.4f), Offset(cx + r + bw * 0.72f, rightY - 22f * d), pal.amber, 1.8f * d, 6f * d, alreadyScaled = true)
            scope.drawCanvasTag("T₁", cx - r - bw * 0.8f, leftY - 24f * d, pal.amber, pal, Paint.Align.RIGHT)
            scope.drawCanvasTag("T₂", cx + r + bw * 0.8f, rightY - 24f * d, pal.amber, pal, Paint.Align.LEFT)
        }
    }

    override fun getReadouts(state: AtwoodState, params: ParamsMap): List<ReadoutItem> {
        val m1 = params.num("m1", 4.0)
        val m2 = params.num("m2", 7.0)
        val a = accel(params)
        return listOf(
            ReadoutItem("a", fmt(a, 2), "m/s²", 1),
            ReadoutItem("T₁", fmt(m1 * (9.81 + a), 1), "N", 2),
            ReadoutItem("T₂", fmt(m2 * (9.81 - a), 1), "N", 3),
            ReadoutItem("v", fmt(state.v, 2), "m/s", 0)
        )
    }

    override fun getCharts(state: AtwoodState, params: ParamsMap) = listOf(
        ChartConfig("Hız v(t)", "t (s)", "v (m/s)", listOf(
            ChartSeries("v", 0, state.hist.map { ChartPoint(it.first, it.second) })
        ))
    )
}

// 4. Collisions & Momentum
class CollisionState(
    var x1: Double = -3.0, var x2: Double = 3.0,
    var v1: Double = 4.0, var v2: Double = -2.0,
    var collided: Boolean = false,
    var flash: Double = 0.0
)

val collisionsMomentumSpec = object : ExperimentSpec<CollisionState> {
    override val controls = listOf(
        ControlDef.Slider("m1", "Kütle m₁", 1.0, 15.0, 0.5, "kg"),
        ControlDef.Slider("m2", "Kütle m₂", 1.0, 15.0, 0.5, "kg"),
        ControlDef.Slider("v1", "İlk Hız v₁", 0.0, 10.0, 0.5, "m/s"),
        ControlDef.Slider("v2", "İlk Hız v₂", -10.0, 0.0, 0.5, "m/s"),
        ControlDef.Slider("e", "Esneklik (e)", 0.0, 1.0, 0.05, "")
    )
    override val defaultParams = mapOf("m1" to 4.0, "m2" to 6.0, "v1" to 5.0, "v2" to -3.0, "e" to 1.0)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Momentum Korunumu", "m₁v₁ + m₂v₂ = m₁v₁' + m₂v₂'"),
        FormulaItem("Esneklik Katsayısı", "e = -(v₂' - v₁') / (v₂ - v₁)")
    )
    override val theoryTr = "Dış kuvvet yoksa toplam momentum her çarpışmada korunur. e = 1 tam esnek çarpışmada kinetik enerji de korunur."
    override val theoryEn = "Total momentum is conserved in all isolated collisions; kinetic energy is conserved only when restitution e = 1."

    override fun initState(params: ParamsMap) = CollisionState(
        x1 = -3.5, x2 = 3.5, v1 = params.num("v1", 5.0), v2 = params.num("v2", -3.0)
    )

    override fun step(state: CollisionState, params: ParamsMap, dt: Double) {
        val m1 = params.num("m1", 4.0)
        val m2 = params.num("m2", 6.0)
        val e = params.num("e", 1.0)
        state.x1 += state.v1 * dt
        state.x2 += state.v2 * dt
        if (state.flash > 0) state.flash = (state.flash - dt * 3.0).coerceAtLeast(0.0)
        val rSum = 1.4
        if (state.x2 - state.x1 <= rSum && state.v1 > state.v2) {
            val u1 = state.v1
            val u2 = state.v2
            state.v1 = (m1 * u1 + m2 * u2 + m2 * e * (u2 - u1)) / (m1 + m2)
            state.v2 = (m1 * u1 + m2 * u2 + m1 * e * (u1 - u2)) / (m1 + m2)
            state.collided = true
            state.flash = 1.0
        }
        if (state.x1 < -6.8) { state.x1 = -6.8; state.v1 = abs(state.v1) }
        if (state.x2 > 6.8) { state.x2 = 6.8; state.v2 = -abs(state.v2) }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: CollisionState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val trackY = h * 0.68f
        val scale = (w - 56f * d) / 15f
        val cx = w / 2f
        val p1 = cx + (state.x1 * scale).toFloat()
        val p2 = cx + (state.x2 * scale).toFloat()
        val r1 = (14f + params.num("m1", 4.0).toFloat() * 0.8f).coerceAtMost(26f) * d
        val r2 = (14f + params.num("m2", 6.0).toFloat() * 0.8f).coerceAtMost(26f) * d

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, trackY + 12f * d)
            scope.drawRoundRect(SceneMaterials.steelFill(pal.isDark), Offset(14f * d, trackY), Size(w - 28f * d, 12f * d), CornerRadius(3.5f * d, 3.5f * d))
            scope.drawRect(SceneMaterials.steelDark(pal.isDark), Offset(12f * d, trackY - 22f * d), Size(6f * d, 32f * d))
            scope.drawRect(SceneMaterials.steelDark(pal.isDark), Offset(w - 18f * d, trackY - 22f * d), Size(6f * d, 32f * d))
            for (k in 0..14) {
                val tx = 24f * d + k * (w - 48f * d) / 14f
                scope.drawLine(pal.bg.copy(alpha = 0.55f), Offset(tx, trackY + 2f * d), Offset(tx, trackY + 8f * d), 1.1f * d)
            }
            scope.drawShadedBall(Offset(p1, trackY - r1), r1, pal.primary, alreadyScaled = true)
            scope.drawShadedBall(Offset(p2, trackY - r2), r2, pal.secondary, alreadyScaled = true)
            scope.drawLabel("${fmt(params.num("m1", 4.0), 0)}kg", p1, trackY - r1 + 4f * d, Color.White, 10f * d, Paint.Align.CENTER, alreadyScaled = true)
            scope.drawLabel("${fmt(params.num("m2", 6.0), 0)}kg", p2, trackY - r2 + 4f * d, Color.White, 10f * d, Paint.Align.CENTER, alreadyScaled = true)
            if (state.flash > 0.05) {
                val mx = (p1 + p2) / 2f
                scope.drawCircle(pal.amber.copy(alpha = state.flash.toFloat()), (10f + (1f - state.flash.toFloat()) * 20f) * d, Offset(mx, trackY - min(r1, r2)), style = Stroke(2.2f * d))
            }
        } else {
            scope.drawGrid(pal)
            scope.drawLine(pal.axis, Offset(16f * d, trackY), Offset(w - 16f * d, trackY), 2f * d)
            for (xTick in -6..6 step 2) {
                val tx = cx + xTick * scale
                scope.drawLine(pal.axis, Offset(tx, trackY - 3f * d), Offset(tx, trackY + 4f * d), 1.2f * d)
                scope.drawLabel("${xTick}m", tx, trackY + 15f * d, pal.muted, 9.5f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
            }
            scope.drawCircle(pal.primary.copy(alpha = 0.22f), r1, Offset(p1, trackY - r1))
            scope.drawCircle(pal.primary, r1, Offset(p1, trackY - r1), style = Stroke(2.2f * d))
            scope.drawCircle(pal.secondary.copy(alpha = 0.22f), r2, Offset(p2, trackY - r2))
            scope.drawCircle(pal.secondary, r2, Offset(p2, trackY - r2), style = Stroke(2.2f * d))
            scope.drawLabel("m₁", p1, trackY - r1 + 4f * d, pal.primary, 11f * d, Paint.Align.CENTER, alreadyScaled = true)
            scope.drawLabel("m₂", p2, trackY - r2 + 4f * d, pal.secondary, 11f * d, Paint.Align.CENTER, alreadyScaled = true)
        }
        val arrowY = trackY - max(r1, r2) * 2f - 18f * d
        scope.drawArrow(Offset(p1, arrowY), Offset(p1 + (state.v1 * 6.5f * d).toFloat(), arrowY), pal.primary, 2.2f * d, 7f * d, alreadyScaled = true)
        scope.drawArrow(Offset(p2, arrowY), Offset(p2 + (state.v2 * 6.5f * d).toFloat(), arrowY), pal.secondary, 2.2f * d, 7f * d, alreadyScaled = true)
        scope.drawCanvasTag("v₁=${fmt(state.v1, 1)}", p1, arrowY - 14f * d, pal.primary, pal, Paint.Align.CENTER)
        scope.drawCanvasTag("v₂=${fmt(state.v2, 1)}", p2, arrowY - 14f * d, pal.secondary, pal, Paint.Align.CENTER)
    }

    override fun getReadouts(state: CollisionState, params: ParamsMap): List<ReadoutItem> {
        val m1 = params.num("m1", 4.0); val m2 = params.num("m2", 6.0)
        val p = m1 * state.v1 + m2 * state.v2
        val ke = 0.5 * m1 * state.v1 * state.v1 + 0.5 * m2 * state.v2 * state.v2
        return listOf(
            ReadoutItem("v₁", fmt(state.v1, 2), "m/s", 1),
            ReadoutItem("v₂", fmt(state.v2, 2), "m/s", 2),
            ReadoutItem("p", fmt(p, 1), "kg·m/s", 0),
            ReadoutItem("Ek", fmt(ke, 1), "J", 3)
        )
    }
}

// 5. Simple & Chaotic Double Pendulum
class PendulumState(
    var th1: Double = 1.6, var w1: Double = 0.0,
    var th2: Double = 2.0, var w2: Double = 0.0,
    var t: Double = 0.0,
    val trail: MutableList<Pair<Float, Float>> = mutableListOf(),
    val phase: MutableList<Pair<Double, Double>> = mutableListOf()
)

val pendulumLabSpec = object : ExperimentSpec<PendulumState> {
    override val controls = listOf(
        ControlDef.Toggle("double", "Çift Sarkaç (Kaotik)"),
        ControlDef.Slider("l1", "Uzunluk L₁", 0.5, 2.0, 0.1, "m"),
        ControlDef.Slider("angle", "Başlangıç Açısı", 10.0, 165.0, 5.0, "°"),
        ControlDef.Slider("damp", "Sönümleme", 0.0, 0.4, 0.02, "")
    )
    override val defaultParams = mapOf("double" to true, "l1" to 1.2, "angle" to 115.0, "damp" to 0.0)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Basit Sarkaç", "θ'' + (g/L) sin θ = 0,   T ≈ 2π√(L/g)"),
        FormulaItem("Çift Sarkaç", "Lagrange denklemleri — başlangıç koşullarına aşırı duyarlı kaos")
    )
    override val theoryTr = "Basit sarkaç küçük açılarda harmonik salınım yapar. İkinci kol eklendiğinde sistem deterministik kaosa geçer."
    override val theoryEn = "A simple pendulum oscillates periodically, whereas adding a second bob produces deterministic chaos."

    override fun initState(params: ParamsMap): PendulumState {
        val rad = Math.toRadians(params.num("angle", 115.0))
        return PendulumState(th1 = rad, th2 = rad * 0.85)
    }

    override fun step(state: PendulumState, params: ParamsMap, dt: Double) {
        val g = 9.81
        val l1 = params.num("l1", 1.2)
        val l2 = l1 * 0.85
        val damp = params.num("damp", 0.0)
        val isDouble = params.bool("double", true)
        val sub = 6
        val h = dt / sub
        repeat(sub) {
            if (!isDouble) {
                val a1 = -(g / l1) * sin(state.th1) - damp * state.w1
                state.w1 += a1 * h
                state.th1 += state.w1 * h
            } else {
                val m1 = 1.0; val m2 = 1.0
                val d = state.th1 - state.th2
                val den1 = (2 * m1 + m2 - m2 * cos(2 * d))
                val num1 = -g * (2 * m1 + m2) * sin(state.th1) - m2 * g * sin(state.th1 - 2 * state.th2) -
                    2 * sin(d) * m2 * (state.w2 * state.w2 * l2 + state.w1 * state.w1 * l1 * cos(d))
                val num2 = 2 * sin(d) * (state.w1 * state.w1 * l1 * (m1 + m2) + g * (m1 + m2) * cos(state.th1) +
                    state.w2 * state.w2 * l2 * m2 * cos(d))
                val a1 = num1 / (l1 * den1) - damp * state.w1
                val a2 = num2 / (l2 * den1) - damp * state.w2
                state.w1 += a1 * h; state.w2 += a2 * h
                state.th1 += state.w1 * h; state.th2 += state.w2 * h
            }
            state.t += h
        }
        val x1 = (l1 * sin(state.th1)).toFloat()
        val y1 = (l1 * cos(state.th1)).toFloat()
        val tx = if (isDouble) x1 + (l2 * sin(state.th2)).toFloat() else x1
        val ty = if (isDouble) y1 + (l2 * cos(state.th2)).toFloat() else y1
        state.trail.add(tx to ty)
        if (state.trail.size > 260) state.trail.removeAt(0)
        state.phase.add(state.th1 to state.w1)
        if (state.phase.size > 240) state.phase.removeAt(0)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: PendulumState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val cx = w / 2f
        val cy = h * 0.34f
        val scale = min(w, h) * 0.17f
        val l1 = params.num("l1", 1.2)
        val l2 = l1 * 0.85
        val isDouble = params.bool("double", true)

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.90f)
            scope.drawLine(SceneMaterials.steelFill(pal.isDark), Offset(cx, cy), Offset(cx, cy - 28f * d), 3.5f * d)
            scope.drawRoundRect(SceneMaterials.woodFill(pal.isDark), Offset(cx - 48f * d, cy - 35f * d), Size(96f * d, 10f * d), CornerRadius(3.5f * d, 3.5f * d))
            scope.drawArc(
                color = pal.muted.copy(alpha = 0.4f),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - 34f * d, cy - 34f * d),
                size = Size(68f * d, 68f * d),
                style = Stroke(1.3f * d)
            )
            scope.drawDashedLine(Offset(cx, cy), Offset(cx, cy + 56f * d), pal.muted.copy(alpha = 0.35f), 1.2f * d, 5f * d, 4f * d, alreadyScaled = true)
        } else {
            scope.drawGrid(pal)
            scope.drawDashedLine(Offset(cx, cy), Offset(cx, cy + (l1 * scale).toFloat()), pal.muted.copy(alpha = 0.5f), 1.2f * d, 5f * d, 4f * d, alreadyScaled = true)
            scope.drawLine(pal.axis, Offset(cx - 34f * d, cy), Offset(cx + 34f * d, cy), 2.5f * d)
            val th1Deg = Math.toDegrees(state.th1).toFloat().coerceIn(-160f, 160f)
            scope.drawAngleArc(Offset(cx, cy), 24f, 90f, -th1Deg, pal.amber, "${fmt(abs(th1Deg.toDouble()), 0)}°")
        }

        if (state.trail.size > 1) {
            val path = Path()
            state.trail.forEachIndexed { i, (tx, ty) ->
                val sx = cx + tx * scale
                val sy = cy + ty * scale
                if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
            }
            scope.drawPath(path, pal.secondary.copy(alpha = 0.72f), style = Stroke(2f * d))
        }

        val x1 = cx + (l1 * sin(state.th1) * scale).toFloat()
        val y1 = cy + (l1 * cos(state.th1) * scale).toFloat()
        scope.drawLine(if (pal.illustrated) SceneMaterials.steelHighlight(pal.isDark) else pal.text, Offset(cx, cy), Offset(x1, y1), 2.4f * d)

        if (isDouble) {
            val x2 = x1 + (l2 * sin(state.th2) * scale).toFloat()
            val y2 = y1 + (l2 * cos(state.th2) * scale).toFloat()
            scope.drawLine(if (pal.illustrated) SceneMaterials.steelHighlight(pal.isDark) else pal.text, Offset(x1, y1), Offset(x2, y2), 2.4f * d)
            if (pal.illustrated) {
                scope.drawShadedBall(Offset(x2, y2), 10f * d, pal.secondary, alreadyScaled = true)
            } else {
                scope.drawCircle(pal.secondary.copy(alpha = 0.25f), 9f * d, Offset(x2, y2))
                scope.drawCircle(pal.secondary, 9f * d, Offset(x2, y2), style = Stroke(2.2f * d))
            }
        }
        if (pal.illustrated) {
            scope.drawShadedBall(Offset(x1, y1), 10f * d, SceneMaterials.brassFill(pal.isDark), alreadyScaled = true)
            scope.drawCircle(SceneMaterials.brassFill(pal.isDark), 5f * d, Offset(cx, cy))
        } else {
            scope.drawCircle(pal.axis, 4.5f * d, Offset(cx, cy))
            scope.drawCircle(pal.primary.copy(alpha = 0.25f), 9f * d, Offset(x1, y1))
            scope.drawCircle(pal.primary, 9f * d, Offset(x1, y1), style = Stroke(2.2f * d))
        }
    }

    override fun getReadouts(state: PendulumState, params: ParamsMap): List<ReadoutItem> {
        val l1 = params.num("l1", 1.2)
        val period = 2 * PI * sqrt(l1 / 9.81)
        return listOf(
            ReadoutItem("θ₁", fmt(Math.toDegrees(state.th1), 1), "°", 1),
            ReadoutItem("ω₁", fmt(state.w1, 2), "rad/s", 2),
            ReadoutItem("T₀", fmt(period, 2), "s", 0)
        )
    }

    override fun getCharts(state: PendulumState, params: ParamsMap) = listOf(
        ChartConfig("Faz Uzayı (θ₁, ω₁)", "θ₁ (rad)", "ω₁ (rad/s)", listOf(
            ChartSeries("Faz", 1, state.phase.map { ChartPoint(it.first, it.second) })
        ))
    )
}

// 6. Spring-Mass SHM
class SpringState(var x: Double = 1.5, var v: Double = 0.0, var t: Double = 0.0, val hist: MutableList<Pair<Double, Double>> = mutableListOf())

val springMassShmSpec = object : ExperimentSpec<SpringState> {
    override val controls = listOf(
        ControlDef.Slider("k", "Yay Sabiti (k)", 5.0, 60.0, 1.0, "N/m"),
        ControlDef.Slider("m", "Kütle (m)", 0.5, 10.0, 0.5, "kg"),
        ControlDef.Slider("c", "Sönümleme (c)", 0.0, 3.0, 0.1, "N·s/m"),
        ControlDef.Slider("f0", "Zorlama (F₀)", 0.0, 15.0, 0.5, "N")
    )
    override val defaultParams = mapOf("k" to 20.0, "m" to 2.0, "c" to 0.2, "f0" to 0.0)
    override val formulas = listOf(
        FormulaItem("Hareket Denklemi", "m·x'' + c·x' + k·x = F₀ cos(ωt)"),
        FormulaItem("Doğal Frekans", "ω₀ = √(k/m),   T = 2π√(m/k)")
    )
    override val theoryTr = "Hooke yasasına göre geri çağırıcı kuvvet uzamayla orantılıdır. Sönümleme enerjiyi azaltır, dış zorlama rezonans oluşturabilir."
    override val theoryEn = "Hooke's law yields harmonic oscillations with natural frequency ω₀ = √(k/m), modified by viscous damping and periodic driving."

    override fun initState(params: ParamsMap) = SpringState()

    override fun step(state: SpringState, params: ParamsMap, dt: Double) {
        val k = params.num("k", 20.0)
        val m = params.num("m", 2.0)
        val c = params.num("c", 0.2)
        val f0 = params.num("f0", 0.0)
        val w0 = sqrt(k / m)
        val sub = 4
        val h = dt / sub
        repeat(sub) {
            val a = (-k * state.x - c * state.v + f0 * cos(w0 * state.t)) / m
            state.v += a * h
            state.x += state.v * h
            state.t += h
        }
        state.hist.add(state.t to state.x)
        if (state.hist.size > 220) state.hist.removeAt(0)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: SpringState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val cy = h * 0.56f
        val wallX = 28f * d
        val eqX = w * 0.54f
        val boxHalf = 22f * d
        val pxPerM = (w * 0.22f)
        val bx = (eqX + state.x * pxPerM).toFloat().coerceIn(wallX + 46f * d, w - 34f * d)

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, cy + boxHalf + 6f * d)
            scope.drawRect(SceneMaterials.steelDark(pal.isDark), Offset(8f * d, cy - 52f * d), Size(20f * d, 80f * d))
            for (k in 0..6) {
                scope.drawLine(SceneMaterials.steelHighlight(pal.isDark).copy(alpha = 0.45f), Offset(11f * d, cy - 46f * d + k * 11f * d), Offset(25f * d, cy - 38f * d + k * 11f * d), 1.3f * d)
            }
            scope.drawDashedLine(Offset(eqX, cy - 48f * d), Offset(eqX, cy + boxHalf + 6f * d), pal.muted, 1.2f * d, 5f * d, 4f * d, alreadyScaled = true)
            scope.drawSpring(Offset(wallX, cy), Offset(bx - boxHalf, cy), 12, 12f * d, SceneMaterials.steelHighlight(pal.isDark), 2.3f * d, alreadyScaled = true)
            scope.drawWoodenCrate(Offset(bx, cy), boxHalf * 2f, boxHalf * 1.8f, 0f, pal, "${fmt(params.num("m", 2.0), 1)}kg", alreadyScaled = true)
            scope.drawCircle(SceneMaterials.brassFill(pal.isDark), 4.5f * d, Offset(bx - 12f * d, cy + boxHalf + 1.5f * d))
            scope.drawCircle(SceneMaterials.brassFill(pal.isDark), 4.5f * d, Offset(bx + 12f * d, cy + boxHalf + 1.5f * d))
        } else {
            scope.drawGrid(pal)
            scope.drawLine(pal.axis, Offset(wallX, cy - 46f * d), Offset(wallX, cy + 46f * d), 3f * d)
            for (k in -3..3) {
                scope.drawLine(pal.axis, Offset(wallX - 9f * d, cy + k * 12f * d + 6f * d), Offset(wallX, cy + k * 12f * d), 1.3f * d)
            }
            scope.drawLine(pal.axis, Offset(wallX, cy + boxHalf + 6f * d), Offset(w - 16f * d, cy + boxHalf + 6f * d), 1.5f * d)
            scope.drawDashedLine(Offset(eqX, cy - 52f * d), Offset(eqX, cy + boxHalf + 16f * d), pal.muted, 1.3f * d, 5f * d, 4f * d, alreadyScaled = true)
            scope.drawSpring(Offset(wallX, cy), Offset(bx - boxHalf, cy), 12, 11f * d, pal.secondary, 2f * d, alreadyScaled = true)
            scope.drawRoundRect(pal.primary.copy(alpha = 0.22f), Offset(bx - boxHalf, cy - boxHalf), Size(boxHalf * 2f, boxHalf * 2f), CornerRadius(4f * d, 4f * d))
            scope.drawRoundRect(pal.primary, Offset(bx - boxHalf, cy - boxHalf), Size(boxHalf * 2f, boxHalf * 2f), CornerRadius(4f * d, 4f * d), style = Stroke(2.2f * d))
            scope.drawLabel("m", bx, cy + 4f * d, pal.primary, 12f * d, Paint.Align.CENTER, alreadyScaled = true)
        }
        // Restoring force arrow F = -kx
        val fPx = (-state.x * 26f * d).toFloat().coerceIn(-56f * d, 56f * d)
        if (abs(fPx) > 6f * d) {
            scope.drawArrow(Offset(bx, cy - boxHalf - 12f * d), Offset(bx + fPx, cy - boxHalf - 12f * d), pal.amber, 2f * d, 6.5f * d, alreadyScaled = true)
            scope.drawCanvasTag("F = -kx", bx + fPx * 0.5f, cy - boxHalf - 26f * d, pal.amber, pal, Paint.Align.CENTER)
        }
        scope.drawCanvasTag("x = 0", eqX, cy + boxHalf + 24f * d, pal.muted, pal, Paint.Align.CENTER)
    }

    override fun getReadouts(state: SpringState, params: ParamsMap): List<ReadoutItem> {
        val k = params.num("k", 20.0); val m = params.num("m", 2.0)
        val ke = 0.5 * m * state.v * state.v
        val pe = 0.5 * k * state.x * state.x
        return listOf(
            ReadoutItem("x", fmt(state.x, 2), "m", 1),
            ReadoutItem("v", fmt(state.v, 2), "m/s", 2),
            ReadoutItem("Ek", fmt(ke, 1), "J", 3),
            ReadoutItem("Ep", fmt(pe, 1), "J", 0)
        )
    }

    override fun getCharts(state: SpringState, params: ParamsMap) = listOf(
        ChartConfig("Konum x(t)", "t (s)", "x (m)", listOf(
            ChartSeries("x(t)", 0, state.hist.map { ChartPoint(it.first, it.second) })
        ))
    )
}

// 7. Rotational Motion (Rolling Race)
class RotationState(var sSphere: Double = 0.0, var sDisk: Double = 0.0, var sRing: Double = 0.0, var t: Double = 0.0)

val rotationalMotionSpec = object : ExperimentSpec<RotationState> {
    override val controls = listOf(
        ControlDef.Slider("angle", "Eğim Açısı", 10.0, 45.0, 1.0, "°"),
        ControlDef.Slider("g", "Yerçekimi", 1.6, 15.0, 0.2, "m/s²")
    )
    override val defaultParams = mapOf("angle" to 25.0, "g" to 9.8)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Yuvarlanma İvmesi", "a = g sin θ / (1 + c),   I = c·mR²"),
        FormulaItem("Katsayılar", "Küre: c=2/5,  Disk: c=1/2,  Halka: c=1")
    )
    override val theoryTr = "Aynı kütleye ve yarıçapa sahip cisimlerden atalet momenti katsayısı en küçük olan dolu küre yarışı her zaman kazanır."
    override val theoryEn = "Rolling acceleration depends on the dimensionless inertia factor c = I/(mR²): solid sphere (0.4) beats disk (0.5) and ring (1.0)."

    override fun initState(params: ParamsMap) = RotationState()

    override fun step(state: RotationState, params: ParamsMap, dt: Double) {
        val g = params.num("g", 9.8)
        val sinA = sin(Math.toRadians(params.num("angle", 25.0)))
        if (state.sRing < 12.0) {
            state.t += dt
            val aS = g * sinA / 1.4
            val aD = g * sinA / 1.5
            val aR = g * sinA / 2.0
            state.sSphere = (0.5 * aS * state.t * state.t).coerceAtMost(12.0)
            state.sDisk = (0.5 * aD * state.t * state.t).coerceAtMost(12.0)
            state.sRing = (0.5 * aR * state.t * state.t).coerceAtMost(12.0)
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: RotationState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val finX = w - 26f * d
        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.92f)
            scope.drawDashedLine(Offset(finX, 16f * d), Offset(finX, h * 0.90f), pal.amber, 2f * d, 6f * d, 4f * d, alreadyScaled = true)
        } else {
            scope.drawGrid(pal)
            scope.drawDashedLine(Offset(finX, 14f * d), Offset(finX, h - 14f * d), pal.amber, 1.5f * d, 5f * d, 4f * d, alreadyScaled = true)
        }

        val lanes = listOf(
            Triple("Küre  I = 2/5 mR²", state.sSphere, pal.primary),
            Triple("Disk  I = 1/2 mR²", state.sDisk, SceneMaterials.brassFill(pal.isDark)),
            Triple("Halka  I = mR²", state.sRing, pal.secondary)
        )
        val r = 15f * d
        lanes.forEachIndexed { idx, (name, dist, col) ->
            val y = h * (0.25f + idx * 0.27f)
            if (pal.illustrated) {
                scope.drawRoundRect(SceneMaterials.woodFill(pal.isDark), Offset(20f * d, y + r), Size(w - 40f * d, 6f * d), CornerRadius(3f * d, 3f * d))
            } else {
                scope.drawLine(pal.axis, Offset(20f * d, y + r), Offset(w - 20f * d, y + r), 1.8f * d)
            }
            val x = 36f * d + ((dist / 12.0) * (finX - 52f * d)).toFloat()
            val angle = dist * 2.5
            if (pal.illustrated) {
                when (idx) {
                    0 -> scope.drawShadedBall(Offset(x, y), r, col, alreadyScaled = true)
                    1 -> {
                        scope.drawCircle(col, r, Offset(x, y))
                        scope.drawCircle(SceneMaterials.brassDark(pal.isDark), r, Offset(x, y), style = Stroke(2f * d))
                    }
                    else -> {
                        scope.drawCircle(col, r, Offset(x, y), style = Stroke(4.8f * d))
                    }
                }
                scope.drawLine(Color.White.copy(alpha = 0.9f), Offset(x, y), Offset(x + (cos(angle) * r * 0.85f).toFloat(), y + (sin(angle) * r * 0.85f).toFloat()), 2.2f * d)
            } else {
                scope.drawCircle(col.copy(alpha = if (idx == 2) 0f else 0.22f), r, Offset(x, y))
                scope.drawCircle(col, r, Offset(x, y), style = Stroke(if (idx == 2) 4f * d else 2.2f * d))
                scope.drawLine(col, Offset(x, y), Offset(x + (cos(angle) * r).toFloat(), y + (sin(angle) * r).toFloat()), 2f * d)
            }
            scope.drawLabel(name, 24f * d, y - r - 6f * d, pal.muted, 10.5f * d, mono = true, alreadyScaled = true)
        }
    }

    override fun getReadouts(state: RotationState, params: ParamsMap): List<ReadoutItem> {
        val g = params.num("g", 9.8)
        val s = sin(Math.toRadians(params.num("angle", 25.0)))
        return listOf(
            ReadoutItem("a Küre", fmt(g * s / 1.4, 2), "m/s²", 1),
            ReadoutItem("a Disk", fmt(g * s / 1.5, 2), "m/s²", 2),
            ReadoutItem("a Halka", fmt(g * s / 2.0, 2), "m/s²", 3)
        )
    }
}

// 8. Kepler Orbits
class KeplerState(
    var x: Double = 2.0, var y: Double = 0.0,
    var vx: Double = 0.0, var vy: Double = 1.6,
    var t: Double = 0.0,
    val trail: MutableList<Pair<Double, Double>> = mutableListOf()
)

val keplerOrbitsSpec = object : ExperimentSpec<KeplerState> {
    override val controls = listOf(
        ControlDef.Slider("gm", "Yıldız Kütlesi (GM)", 2.0, 12.0, 0.5, ""),
        ControlDef.Slider("v0", "Başlangıç Hızı (v₀)", 0.8, 3.0, 0.05, "")
    )
    override val defaultParams = mapOf("gm" to 5.0, "v0" to 1.45)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Kütleçekim", "r'' = -(GM / r³) r"),
        FormulaItem("Kepler 3. Yasa", "T² = (4π² / GM) a³")
    )
    override val theoryTr = "Merkez yıldız etrafındaki gezegen, başlangıç hızına göre elips, parabol veya hiperbol yörünge çizer ve eşit zamanda eşit alan tarar."
    override val theoryEn = "Inverse-square gravity produces conic orbits whose eccentricity depends on total specific mechanical energy."

    override fun initState(params: ParamsMap) = KeplerState(
        x = 2.2, y = 0.0, vx = 0.0, vy = params.num("v0", 1.45)
    ).apply { trail.add(2.2 to 0.0) }

    override fun step(state: KeplerState, params: ParamsMap, dt: Double) {
        val gm = params.num("gm", 5.0)
        val sub = 8
        val h = dt / sub
        repeat(sub) {
            val r2 = (state.x * state.x + state.y * state.y).coerceAtLeast(0.08)
            val r3 = r2 * sqrt(r2)
            state.vx += (-gm * state.x / r3) * h
            state.vy += (-gm * state.y / r3) * h
            state.x += state.vx * h
            state.y += state.vy * h
            state.t += h
        }
        state.trail.add(state.x to state.y)
        if (state.trail.size > 400) state.trail.removeAt(0)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: KeplerState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val cx = w / 2f
        val cy = h / 2f
        val scale = min(w, h) * 0.14f

        if (pal.illustrated) {
            scope.drawSpaceBackdrop(pal)
            if (state.trail.size > 18) {
                val wedge = Path().apply {
                    moveTo(cx, cy)
                    for (i in state.trail.size - 18 until state.trail.size) {
                        val (tx, ty) = state.trail[i]
                        lineTo(cx + (tx * scale).toFloat(), cy - (ty * scale).toFloat())
                    }
                    close()
                }
                scope.drawPath(wedge, pal.primary.copy(alpha = 0.20f))
            }
        } else {
            scope.drawGrid(pal)
            scope.drawAxes(pal, cx, cy)
        }

        if (state.trail.size > 1) {
            val path = Path()
            state.trail.forEachIndexed { i, (px, py) ->
                val sx = cx + (px * scale).toFloat()
                val sy = cy - (py * scale).toFloat()
                if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
            }
            scope.drawPath(path, pal.primary.copy(alpha = 0.80f), style = Stroke(2.2f * d))
        }
        val px = cx + (state.x * scale).toFloat()
        val py = cy - (state.y * scale).toFloat()
        scope.drawDashedLine(Offset(cx, cy), Offset(px, py), pal.muted.copy(alpha = 0.55f), 1.3f * d, 5f * d, 4f * d, alreadyScaled = true)

        if (pal.illustrated) {
            scope.drawStarCorona(Offset(cx, cy), 14f * d, alreadyScaled = true)
            scope.drawShadedBall(Offset(px, py), 8.5f * d, pal.primary, alreadyScaled = true)
            scope.drawOval(pal.secondary.copy(alpha = 0.7f), Offset(px - 14f * d, py - 3.5f * d), Size(28f * d, 7f * d), style = Stroke(1.5f * d))
        } else {
            scope.drawCircle(pal.amber.copy(alpha = 0.25f), 11f * d, Offset(cx, cy))
            scope.drawCircle(pal.amber, 11f * d, Offset(cx, cy), style = Stroke(2f * d))
            scope.drawCircle(pal.primary, 6.5f * d, Offset(px, py))
            // Radial gravity vector toward star
            val dx = cx - px; val dy = cy - py
            val dist = hypot(dx, dy).coerceAtLeast(1f)
            scope.drawArrow(Offset(px, py), Offset(px + dx / dist * 26f * d, py + dy / dist * 26f * d), pal.amber, 1.8f * d, 6f * d, alreadyScaled = true)
        }
        scope.drawArrow(Offset(px, py), Offset(px + (state.vx * 16f * d).toFloat(), py - (state.vy * 16f * d).toFloat()), pal.secondary, 2f * d, 6.5f * d, alreadyScaled = true)
    }

    override fun getReadouts(state: KeplerState, params: ParamsMap): List<ReadoutItem> {
        val r = hypot(state.x, state.y)
        val v = hypot(state.vx, state.vy)
        val gm = params.num("gm", 5.0)
        val energy = 0.5 * v * v - gm / r.coerceAtLeast(0.1)
        return listOf(
            ReadoutItem("r", fmt(r, 2), "AU", 1),
            ReadoutItem("v", fmt(v, 2), "", 2),
            ReadoutItem("E/m", fmt(energy, 2), "", 3)
        )
    }
}
