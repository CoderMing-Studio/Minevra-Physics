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

// 20. Coulomb & Electric Field
class CoulombState(var x1: Double = -0.25, var y1: Double = 0.0, var x2: Double = 0.25, var y2: Double = 0.0)

val coulombElectricFieldSpec = object : ExperimentSpec<CoulombState> {
    override val controls = listOf(
        ControlDef.Slider("q1", "Yük q₁", -5.0, 5.0, 0.5, "μC"),
        ControlDef.Slider("q2", "Yük q₂", -5.0, 5.0, 0.5, "μC"),
        ControlDef.Slider("sep", "Mesafe (r)", 0.2, 0.7, 0.05, "m")
    )
    override val defaultParams = mapOf("q1" to 3.0, "q2" to -3.0, "sep" to 0.45)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Coulomb Yasası", "F = k · |q₁q₂| / r²"),
        FormulaItem("Elektrik Alan", "E = Σ k·q_i / r_i² r̂_i")
    )
    override val theoryTr = "Nokta yükler etraflarında vektörel elektrik alanı oluşturur; zıt yükler birbirini çeker, aynı işaretliler iter."
    override val theoryEn = "Point charges produce a superposition electric field E; opposite charges attract and like charges repel."

    override fun initState(params: ParamsMap) = CoulombState()
    override fun step(state: CoulombState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: CoulombState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "ELECTROSTATIC FIELD") else scope.drawGrid(pal)
        val q1 = params.num("q1", 3.0)
        val q2 = params.num("q2", -3.0)
        val half = (params.num("sep", 0.45) * w * 0.40).toFloat()
        val cx = w / 2f; val cy = h / 2f
        val p1 = Offset(cx - half, cy); val p2 = Offset(cx + half, cy)

        val cols = 12; val rows = 8
        for (i in 1 until cols) {
            for (j in 1 until rows) {
                val x = w * i / cols; val y = h * j / rows
                val dx1 = x - p1.x; val dy1 = y - p1.y
                val dx2 = x - p2.x; val dy2 = y - p2.y
                val minR2 = (22f * d).pow(2)
                val r1 = (dx1 * dx1 + dy1 * dy1).coerceAtLeast(minR2)
                val r2 = (dx2 * dx2 + dy2 * dy2).coerceAtLeast(minR2)
                val ex = q1 * dx1 / (r1 * sqrt(r1)) + q2 * dx2 / (r2 * sqrt(r2))
                val ey = q1 * dy1 / (r1 * sqrt(r1)) + q2 * dy2 / (r2 * sqrt(r2))
                val mag = hypot(ex, ey)
                if (mag > 1e-8) {
                    val len = (14f * d)
                    val ux = (ex / mag).toFloat(); val uy = (ey / mag).toFloat()
                    scope.drawArrow(Offset(x - ux * len * 0.5f, y - uy * len * 0.5f), Offset(x + ux * len * 0.5f, y + uy * len * 0.5f), pal.muted.copy(alpha = 0.8f), 1.3f * d, 4.5f * d, alreadyScaled = true)
                }
            }
        }
        val c1 = if (q1 >= 0) pal.primary else pal.secondary
        val c2 = if (q2 >= 0) pal.primary else pal.secondary
        val rCharge = 14f * d

        // Force arrows on the two charges
        val attract = q1 * q2 < 0
        val dir1 = if (attract) 1f else -1f
        scope.drawArrow(p1, Offset(p1.x + dir1 * 34f * d, p1.y), pal.amber, 2f * d, 6.5f * d, alreadyScaled = true)
        scope.drawArrow(p2, Offset(p2.x - dir1 * 34f * d, p2.y), pal.amber, 2f * d, 6.5f * d, alreadyScaled = true)

        if (pal.illustrated) {
            scope.drawRect(SceneMaterials.steelDark(pal.isDark), Offset(p1.x - 2.5f * d, p1.y + rCharge), Size(5f * d, h - p1.y - rCharge - 10f * d))
            scope.drawRect(SceneMaterials.steelDark(pal.isDark), Offset(p2.x - 2.5f * d, p2.y + rCharge), Size(5f * d, h - p2.y - rCharge - 10f * d))
            scope.drawShadedBall(p1, rCharge, c1, alreadyScaled = true)
            scope.drawShadedBall(p2, rCharge, c2, alreadyScaled = true)
        } else {
            scope.drawDashedLine(p1, p2, pal.axis, 1.3f * d, 5f * d, 4f * d, alreadyScaled = true)
            scope.drawCircle(c1.copy(alpha = 0.25f), rCharge, p1)
            scope.drawCircle(c1, rCharge, p1, style = Stroke(2.2f * d))
            scope.drawCircle(c2.copy(alpha = 0.25f), rCharge, p2)
            scope.drawCircle(c2, rCharge, p2, style = Stroke(2.2f * d))
        }
        scope.drawLabel(if (q1 >= 0) "+" else "−", p1.x, p1.y + 5.5f * d, if (pal.illustrated) Color.White else c1, 15f * d, Paint.Align.CENTER, alreadyScaled = true)
        scope.drawLabel(if (q2 >= 0) "+" else "−", p2.x, p2.y + 5.5f * d, if (pal.illustrated) Color.White else c2, 15f * d, Paint.Align.CENTER, alreadyScaled = true)
    }

    override fun getReadouts(state: CoulombState, params: ParamsMap): List<ReadoutItem> {
        val q1 = params.num("q1", 3.0) * 1e-6
        val q2 = params.num("q2", -3.0) * 1e-6
        val r = params.num("sep", 0.45)
        val f = 8.988e9 * abs(q1 * q2) / (r * r)
        return listOf(
            ReadoutItem("F", fmt(f, 3), "N", 1),
            ReadoutItem("Etkileşim", if (q1 * q2 < 0) "Çekme" else "İtme", "", 2)
        )
    }
}

// 21. Gauss's Law & Conducting Spheres
class GaussState(var dummy: Int = 0)

val gaussLawSpheresSpec = object : ExperimentSpec<GaussState> {
    override val controls = listOf(
        ControlDef.Slider("q", "Toplam Yük (Q)", 1.0, 10.0, 0.5, "μC"),
        ControlDef.Slider("R", "Küre Yarıçapı (R)", 0.2, 0.8, 0.05, "m"),
        ControlDef.Slider("r", "Gauss Yüzeyi (r)", 0.05, 1.5, 0.05, "m"),
        ControlDef.Toggle("conductor", "İletken Küre")
    )
    override val defaultParams = mapOf("q" to 5.0, "R" to 0.5, "r" to 0.8, "conductor" to true)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Gauss Yasası", "∮ E·dA = Q_iç / ε₀"),
        FormulaItem("Dış Alan (r > R)", "E(r) = k·Q / r²")
    )
    override val theoryTr = "İletken kürenin içinde elektrik alan sıfırdır; yalıtkan homojen kürede ise r < R için E(r) yarıçapla doğrusal artar."
    override val theoryEn = "Inside a conducting sphere E = 0; inside a uniformly charged insulating sphere E scales linearly with r."

    override fun initState(params: ParamsMap) = GaussState()
    override fun step(state: GaussState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: GaussState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "GAUSSIAN SHELL") else scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f
        val sc = min(w, h) * 0.27f
        val R = params.num("R", 0.5).toFloat() * sc
        val r = params.num("r", 0.8).toFloat() * sc
        val cond = params.bool("conductor", true)

        if (pal.illustrated) {
            scope.drawShadedBall(Offset(cx, cy), R, if (cond) SceneMaterials.copperFill(pal.isDark) else pal.primary.copy(alpha = 0.75f), alreadyScaled = true)
            for (k in 0..7) {
                val a = k * 2 * PI / 8
                val qr = if (cond) R * 0.80f else R * 0.48f
                scope.drawLabel("+", cx + (cos(a) * qr).toFloat(), cy + (sin(a) * qr).toFloat() + 4f * d, Color.White, 11f * d, Paint.Align.CENTER, alreadyScaled = true)
            }
            scope.drawCircle(pal.secondary.copy(alpha = 0.12f), r, Offset(cx, cy))
            scope.drawCircle(pal.secondary, r, Offset(cx, cy), style = Stroke(2.2f * d))
        } else {
            scope.drawCircle(pal.primary.copy(alpha = if (cond) 0.14f else 0.28f), R, Offset(cx, cy))
            scope.drawCircle(pal.primary, R, Offset(cx, cy), style = Stroke(2.4f * d))
            scope.drawCircle(pal.secondary, r, Offset(cx, cy), style = Stroke(2f * d))
            scope.drawArrow(Offset(cx, cy), Offset(cx + R, cy), pal.primary, 1.6f * d, 5.5f * d, alreadyScaled = true)
            scope.drawArrow(Offset(cx, cy), Offset(cx, cy - r), pal.secondary, 1.6f * d, 5.5f * d, alreadyScaled = true)
            scope.drawCanvasTag("R", cx + R * 0.5f, cy + 14f * d, pal.primary, pal, Paint.Align.CENTER)
            scope.drawCanvasTag("r", cx + 14f * d, cy - r * 0.5f, pal.secondary, pal)
        }

        for (k in 0..11) {
            val a = k * 2 * PI / 12
            val startR = if (cond) R + 4f * d else 8f * d
            scope.drawArrow(
                Offset(cx + (cos(a) * startR).toFloat(), cy + (sin(a) * startR).toFloat()),
                Offset(cx + (cos(a) * (R + 36f * d)).toFloat(), cy + (sin(a) * (R + 36f * d)).toFloat()),
                pal.muted, 1.4f * d, 5f * d, alreadyScaled = true
            )
        }
    }

    override fun getReadouts(state: GaussState, params: ParamsMap): List<ReadoutItem> {
        val q = params.num("q", 5.0) * 1e-6
        val R = params.num("R", 0.5)
        val r = params.num("r", 0.8)
        val cond = params.bool("conductor", true)
        val qEnc = if (r >= R) q else if (cond) 0.0 else q * (r / R).pow(3)
        val eField = if (r > 1e-3) 8.988e9 * qEnc / (r * r) else 0.0
        return listOf(
            ReadoutItem("Q_iç", fmt(qEnc * 1e6, 2), "μC", 1),
            ReadoutItem("E(r)", fmt(eField / 1e3, 1), "kN/C", 2),
            ReadoutItem("Φ", fmt(qEnc / 8.854e-12 / 1e3, 1), "kN·m²/C", 3)
        )
    }

    override fun getCharts(state: GaussState, params: ParamsMap): List<ChartConfig> {
        val q = params.num("q", 5.0)
        val R = params.num("R", 0.5)
        val cond = params.bool("conductor", true)
        val pts = (1..60).map { i ->
            val r = i * 0.03
            val qEnc = if (r >= R) q else if (cond) 0.0 else q * (r / R).pow(3)
            ChartPoint(r, qEnc / (r * r).coerceAtLeast(0.02))
        }
        return listOf(ChartConfig("E(r) Profili", "r (m)", "E", listOf(ChartSeries("E(r)", 0, pts))))
    }
}

// 22. RLC Circuit Lab
class RlcState(var q: Double = 1.0, var i: Double = 0.0, var t: Double = 0.0, val histI: MutableList<Pair<Double, Double>> = mutableListOf(), val histV: MutableList<Pair<Double, Double>> = mutableListOf())

val rlcCircuitLabSpec = object : ExperimentSpec<RlcState> {
    override val controls = listOf(
        ControlDef.Slider("r", "Direnç (R)", 0.5, 25.0, 0.5, "Ω"),
        ControlDef.Slider("l", "İndüktans (L)", 0.1, 5.0, 0.1, "H"),
        ControlDef.Slider("c", "Sığa (C)", 0.05, 1.0, 0.05, "F"),
        ControlDef.Slider("v0", "AC Gerilim (V₀)", 0.0, 12.0, 0.5, "V")
    )
    override val defaultParams = mapOf("r" to 2.0, "l" to 1.0, "c" to 0.25, "v0" to 5.0)
    override val formulas = listOf(
        FormulaItem("Kirchhoff", "L·q'' + R·q' + q/C = V₀ sin(ωt)"),
        FormulaItem("Rezonans", "ω₀ = 1 / √(LC)")
    )
    override val theoryTr = "Seri RLC devresinde enerji bobinin manyetik alanı ile kondansatörün elektrik alanı arasında salınır; direnç enerjiyi ısıya çevirir."
    override val theoryEn = "In a series RLC circuit, energy oscillates between L and C while R damps the current."

    override fun initState(params: ParamsMap) = RlcState()

    override fun step(state: RlcState, params: ParamsMap, dt: Double) {
        val r = params.num("r", 2.0)
        val l = params.num("l", 1.0)
        val c = params.num("c", 0.25)
        val v0 = params.num("v0", 5.0)
        val w0 = 1.0 / sqrt(l * c)
        val sub = 6
        val h = dt / sub
        repeat(sub) {
            val di = (v0 * sin(w0 * state.t) - r * state.i - state.q / c) / l
            state.i += di * h
            state.q += state.i * h
            state.t += h
        }
        state.histI.add(state.t to state.i)
        state.histV.add(state.t to state.q / c)
        if (state.histI.size > 200) { state.histI.removeAt(0); state.histV.removeAt(0) }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: RlcState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "RLC OSCILLOSCOPE") else scope.drawGrid(pal)

        // Circuit topology strip along top (physical components in Illustrated, crisp symbols in Schematic)
        val sy = 44f * d
        val xL = 22f * d; val xR = w - 22f * d
        scope.drawLine(if (pal.illustrated) SceneMaterials.copperFill(pal.isDark) else pal.axis, Offset(xL, sy), Offset(xR, sy), 2f * d)
        val rx = xL + (xR - xL) * 0.24f
        scope.drawRoundRect(if (pal.illustrated) SceneMaterials.woodHighlight(pal.isDark) else pal.surface, Offset(rx - 14f * d, sy - 6f * d), Size(28f * d, 12f * d), CornerRadius(3f * d, 3f * d))
        if (!pal.illustrated) scope.drawRoundRect(pal.primary, Offset(rx - 14f * d, sy - 6f * d), Size(28f * d, 12f * d), CornerRadius(3f * d, 3f * d), style = Stroke(1.6f * d))
        scope.drawLabel("R", rx, sy - 10f * d, pal.muted, 10f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)

        val lx = xL + (xR - xL) * 0.52f
        for (k in -1..1) scope.drawArc(if (pal.illustrated) SceneMaterials.copperFill(pal.isDark) else pal.secondary, 180f, 180f, false, Offset(lx + k * 10f * d - 5f * d, sy - 8f * d), Size(10f * d, 14f * d), style = Stroke(2.2f * d))
        scope.drawLabel("L", lx, sy - 11f * d, pal.muted, 10f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)

        val cxC = xL + (xR - xL) * 0.78f
        scope.drawRect(pal.bg, Offset(cxC - 4f * d, sy - 10f * d), Size(8f * d, 20f * d))
        scope.drawLine(if (pal.illustrated) SceneMaterials.brassFill(pal.isDark) else pal.amber, Offset(cxC - 4f * d, sy - 10f * d), Offset(cxC - 4f * d, sy + 10f * d), 2.5f * d)
        scope.drawLine(if (pal.illustrated) SceneMaterials.brassFill(pal.isDark) else pal.amber, Offset(cxC + 4f * d, sy - 10f * d), Offset(cxC + 4f * d, sy + 10f * d), 2.5f * d)
        scope.drawLabel("C", cxC, sy - 12f * d, pal.muted, 10f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)

        val cy = h * 0.64f
        val ampH = h * 0.25f
        if (state.histI.size < 2) return
        val maxVal = max(state.histI.maxOf { abs(it.second) }, state.histV.maxOf { abs(it.second) }).coerceAtLeast(1.0)
        val pathI = Path(); val pathV = Path()
        val n = state.histI.size
        state.histI.forEachIndexed { idx, (_, iv) ->
            val x = 18f * d + (idx.toFloat() / (n - 1)) * (w - 36f * d)
            val y = cy - ((iv / maxVal) * ampH).toFloat()
            if (idx == 0) pathI.moveTo(x, y) else pathI.lineTo(x, y)
        }
        state.histV.forEachIndexed { idx, (_, vv) ->
            val x = 18f * d + (idx.toFloat() / (n - 1)) * (w - 36f * d)
            val y = cy - ((vv / maxVal) * ampH).toFloat()
            if (idx == 0) pathV.moveTo(x, y) else pathV.lineTo(x, y)
        }
        scope.drawLine(pal.axis, Offset(18f * d, cy), Offset(w - 18f * d, cy), 1.4f * d)
        scope.drawPath(pathV, pal.secondary, style = Stroke(2f * d))
        scope.drawPath(pathI, pal.primary, style = Stroke(2.5f * d))
        scope.drawCanvasTag("I(t)", 20f * d, h - 18f * d, pal.primary, pal)
        scope.drawCanvasTag("Vc(t)", 64f * d, h - 18f * d, pal.secondary, pal)
    }

    override fun getReadouts(state: RlcState, params: ParamsMap): List<ReadoutItem> {
        val l = params.num("l", 1.0); val c = params.num("c", 0.25)
        val f0 = 1.0 / (2 * PI * sqrt(l * c))
        return listOf(
            ReadoutItem("I", fmt(state.i, 2), "A", 1),
            ReadoutItem("Vc", fmt(state.q / c, 2), "V", 2),
            ReadoutItem("f₀", fmt(f0, 2), "Hz", 3)
        )
    }

    override fun getCharts(state: RlcState, params: ParamsMap) = listOf(
        ChartConfig("Akım & Gerilim", "t (s)", "Değer", listOf(
            ChartSeries("I(t)", 0, state.histI.map { ChartPoint(it.first, it.second) }),
            ChartSeries("Vc(t)", 1, state.histV.map { ChartPoint(it.first, it.second) })
        ))
    )
}

// 23. Lorentz Force & Cyclotron (3D)
class LorentzState(
    var x: Double = 0.0, var y: Double = 0.0, var z: Double = -1.5,
    var vx: Double = 1.6, var vy: Double = 0.0, var vz: Double = 0.5,
    var yaw: Double = 0.55, var pitch: Double = 0.35,
    val trail: MutableList<Vec3> = mutableListOf()
)

val lorentzCyclotronSpec = object : ExperimentSpec<LorentzState> {
    override val controls = listOf(
        ControlDef.Slider("b", "Manyetik Alan (B_z)", 0.5, 5.0, 0.2, "T"),
        ControlDef.Slider("q", "Yük (q)", -2.0, 2.0, 0.5, "C"),
        ControlDef.Slider("vz", "Eksenel Hız (v_z)", 0.0, 1.5, 0.1, "m/s")
    )
    override val defaultParams = mapOf("b" to 2.2, "q" to 1.0, "vz" to 0.45)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Lorentz Kuvveti", "F = q(E + v × B)"),
        FormulaItem("Siklotron Yarıçapı", "r = m·v_⊥ / (|q|B)")
    )
    override val theoryTr = "Düzgün manyetik alana giren yüklü parçacık v × B kuvveti altında sarmal (helis) yörünge çizer. 3D döndürmek için sürükleyin."
    override val theoryEn = "A charged particle in a uniform magnetic field follows a helical trajectory under F = q(v × B). Drag to rotate in 3D."

    override fun initState(params: ParamsMap) = LorentzState(vz = params.num("vz", 0.45)).apply {
        trail.add(Vec3(x, y, z))
    }

    override fun onDrag(dx: Float, dy: Float, x: Float, y: Float, w: Float, h: Float, state: LorentzState, params: ParamsMap) {
        state.yaw += dx * 0.008
        state.pitch = (state.pitch + dy * 0.008).coerceIn(-1.2, 1.2)
    }

    override fun step(state: LorentzState, params: ParamsMap, dt: Double) {
        val b = params.num("b", 2.2)
        val q = params.num("q", 1.0)
        val sub = 6; val h = dt / sub
        repeat(sub) {
            val ax = q * state.vy * b
            val ay = -q * state.vx * b
            state.vx += ax * h; state.vy += ay * h
            state.x += state.vx * h; state.y += state.vy * h; state.z += state.vz * h
            if (state.z > 2.2) { state.z = -2.2; state.trail.clear() }
        }
        state.trail.add(Vec3(state.x, state.y, state.z))
        if (state.trail.size > 360) state.trail.removeAt(0)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: LorentzState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "CYCLOTRON CHAMBER") else scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.22f

        if (pal.illustrated) {
            listOf(-1.8, 1.8).forEach { zr ->
                val ring = Path()
                for (i in 0..32) {
                    val a = i * 2 * PI / 32
                    val p = project3D(Vec3(cos(a) * 1.4, sin(a) * 1.4, zr), state.yaw, state.pitch, cx, cy, sc)
                    if (i == 0) ring.moveTo(p.x, p.y) else ring.lineTo(p.x, p.y)
                }
                ring.close()
                scope.drawPath(ring, SceneMaterials.copperFill(pal.isDark).copy(alpha = 0.65f), style = Stroke(2.6f * d))
            }
        }

        val z0 = project3D(Vec3(0.0, 0.0, -2.0), state.yaw, state.pitch, cx, cy, sc)
        val z1 = project3D(Vec3(0.0, 0.0, 2.0), state.yaw, state.pitch, cx, cy, sc)
        scope.drawArrow(Offset(z0.x, z0.y), Offset(z1.x, z1.y), pal.secondary.copy(alpha = 0.7f), 2f * d, 7f * d, alreadyScaled = true)
        scope.drawCanvasTag("B", z1.x + 8f * d, z1.y, pal.secondary, pal)

        if (state.trail.size > 1) {
            val path = Path()
            state.trail.forEachIndexed { idx, v ->
                val p = project3D(v, state.yaw, state.pitch, cx, cy, sc)
                if (idx == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            scope.drawPath(path, pal.primary, style = Stroke(2.3f * d))
        }
        val cur = project3D(Vec3(state.x, state.y, state.z), state.yaw, state.pitch, cx, cy, sc)
        if (pal.illustrated) scope.drawShadedBall(Offset(cur.x, cur.y), 6.5f * d, pal.amber, alreadyScaled = true)
        else scope.drawCircle(pal.amber, 6f * d, Offset(cur.x, cur.y))
    }

    override fun getReadouts(state: LorentzState, params: ParamsMap): List<ReadoutItem> {
        val b = params.num("b", 2.2)
        val q = abs(params.num("q", 1.0)).coerceAtLeast(0.01)
        val vPerp = hypot(state.vx, state.vy)
        return listOf(
            ReadoutItem("r_L", fmt(vPerp / (q * b), 2), "m", 1),
            ReadoutItem("ω_c", fmt(q * b, 2), "rad/s", 2),
            ReadoutItem("v", fmt(sqrt(vPerp * vPerp + state.vz * state.vz), 2), "m/s", 0)
        )
    }
}

// 24. Faraday Induction & Lenz's Law
class FaradayState(var t: Double = 0.0, var emf: Double = 0.0, val hist: MutableList<Pair<Double, Double>> = mutableListOf())

val faradayInductionSpec = object : ExperimentSpec<FaradayState> {
    override val controls = listOf(
        ControlDef.Slider("turns", "Sarım Sayısı (N)", 5.0, 50.0, 5.0, ""),
        ControlDef.Slider("freq", "Salınım Frekansı", 0.3, 3.0, 0.1, "Hz"),
        ControlDef.Slider("b0", "Mıknatıs Gücü", 0.5, 3.0, 0.2, "T")
    )
    override val defaultParams = mapOf("turns" to 20.0, "freq" to 1.0, "b0" to 1.5)
    override val formulas = listOf(
        FormulaItem("Faraday Yasası", "ε = -N · dΦ_B / dt")
    )
    override val theoryTr = "Bobin içindeki manyetik akının zamana göre değişimi indüksiyon EMK'sı oluşturur; yönü akı değişimine karşı koyar (Lenz)."
    override val theoryEn = "Changing magnetic flux through a coil induces an EMF opposing the flux change according to Faraday-Lenz law."

    override fun initState(params: ParamsMap) = FaradayState()

    override fun step(state: FaradayState, params: ParamsMap, dt: Double) {
        val n = params.num("turns", 20.0)
        val f = params.num("freq", 1.0)
        val b0 = params.num("b0", 1.5)
        state.t += dt
        val x = sin(2 * PI * f * state.t)
        val vx = 2 * PI * f * cos(2 * PI * f * state.t)
        val dPhiDx = -12.0 * b0 * x / (1.0 + 4.0 * x * x).pow(2.5)
        state.emf = -n * dPhiDx * vx * 0.08
        state.hist.add(state.t to state.emf)
        if (state.hist.size > 200) state.hist.removeAt(0)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: FaradayState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val cx = w / 2f; val cy = h * 0.64f
        val f = params.num("freq", 1.0)
        val mx = cx + (sin(2 * PI * f * state.t) * w * 0.28).toFloat()

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.88f)
            // Analog needle galvanometer dial at top
            val gx = cx; val gy = 58f * d; val gr = 34f * d
            scope.drawArc(pal.surface, 180f, 180f, true, Offset(gx - gr, gy - gr), Size(gr * 2, gr * 2))
            scope.drawArc(SceneMaterials.steelHighlight(pal.isDark), 180f, 180f, false, Offset(gx - gr, gy - gr), Size(gr * 2, gr * 2), style = Stroke(2.4f * d))
            val needleAng = (-PI / 2.0 + (state.emf * 0.09).coerceIn(-1.2, 1.2))
            scope.drawLine(pal.primary, Offset(gx, gy), Offset(gx + (cos(needleAng) * gr * 0.82).toFloat(), gy + (sin(needleAng) * gr * 0.82).toFloat()), 2.4f * d)
            scope.drawCircle(SceneMaterials.brassFill(pal.isDark), 4.5f * d, Offset(gx, gy))
            scope.drawCanvasTag("G · EMK", gx, gy + 14f * d, pal.muted, pal, Paint.Align.CENTER)

            scope.drawLine(SceneMaterials.copperFill(pal.isDark), Offset(cx - 24f * d, cy - 38f * d), Offset(gx - 18f * d, gy), 2f * d)
            scope.drawLine(SceneMaterials.copperFill(pal.isDark), Offset(cx + 24f * d, cy - 38f * d), Offset(gx + 18f * d, gy), 2f * d)

            scope.drawCopperCoil(cx, cy, (params.num("turns", 20.0) / 5.0).toInt(), 64f * d, 84f * d, pal, alreadyScaled = true)
            scope.drawBarMagnet(mx, cy, 68f * d, 26f * d, pal, alreadyScaled = true)
        } else {
            scope.drawGrid(pal)
            for (i in -3..3) {
                scope.drawOval(pal.secondary, Offset(cx + i * 8f * d - 6f * d, cy - 40f * d), Size(12f * d, 80f * d), style = Stroke(2.2f * d))
            }
            val mw = 64f * d; val mh = 24f * d
            scope.drawRect(pal.red.copy(alpha = 0.85f), Offset(mx - mw / 2f, cy - mh / 2f), Size(mw / 2f, mh))
            scope.drawRect(pal.primary.copy(alpha = 0.85f), Offset(mx, cy - mh / 2f), Size(mw / 2f, mh))
            scope.drawRect(pal.axis, Offset(mx - mw / 2f, cy - mh / 2f), Size(mw, mh), style = Stroke(1.6f * d))
            scope.drawLabel("N", mx - mw * 0.25f, cy + 4f * d, Color.White, 11f * d, Paint.Align.CENTER, alreadyScaled = true)
            scope.drawLabel("S", mx + mw * 0.25f, cy + 4f * d, pal.bg, 11f * d, Paint.Align.CENTER, alreadyScaled = true)

            val barW = (state.emf * 9f * d).toFloat().coerceIn(-w * 0.35f, w * 0.35f)
            scope.drawLine(pal.axis, Offset(cx, 16f * d), Offset(cx, 44f * d), 1.8f * d)
            scope.drawRect(if (barW >= 0) pal.primary else pal.secondary, Offset(min(cx, cx + barW), 22f * d), Size(abs(barW), 14f * d))
            scope.drawCanvasTag("EMK = ${fmt(state.emf, 1)} V", cx, 56f * d, pal.primary, pal, Paint.Align.CENTER)
        }
    }

    override fun getReadouts(state: FaradayState, params: ParamsMap) = listOf(
        ReadoutItem("EMK (ε)", fmt(state.emf, 2), "V", 1),
        ReadoutItem("Sarım N", fmt(params.num("turns", 20.0), 0), "", 2)
    )

    override fun getCharts(state: FaradayState, params: ParamsMap) = listOf(
        ChartConfig("İndüklenen EMK ε(t)", "t (s)", "ε (V)", listOf(
            ChartSeries("ε(t)", 0, state.hist.map { ChartPoint(it.first, it.second) })
        ))
    )
}

// 25. EM Wave Propagation (3D)
class EmWaveState(var phase: Double = 0.0, var yaw: Double = 0.65, var pitch: Double = 0.32)

val emWavePropagationSpec = object : ExperimentSpec<EmWaveState> {
    override val controls = listOf(
        ControlDef.Slider("k", "Dalga Sayısı (k)", 1.0, 5.0, 0.2, ""),
        ControlDef.Slider("amp", "Genlik (E₀)", 0.3, 1.0, 0.05, "")
    )
    override val defaultParams = mapOf("k" to 2.6, "amp" to 0.75)
    override val formulas = listOf(
        FormulaItem("E ve B Alanı", "E = E₀ sin(kx - ωt) ŷ,   B = (E₀/c) sin(kx - ωt) ẑ"),
        FormulaItem("Poynting Vektörü", "S = (1/μ₀)(E × B)")
    )
    override val theoryTr = "Elektromanyetik dalgalarda E ve B alanları hem birbirine hem de yayılma yönüne diktir ve aynı fazda salınır."
    override val theoryEn = "In an electromagnetic wave, E and B oscillate in phase perpendicular to each other and to propagation. Drag to rotate 3D."

    override fun initState(params: ParamsMap) = EmWaveState()
    override fun step(state: EmWaveState, params: ParamsMap, dt: Double) { state.phase += dt * 3.8 }
    override fun onDrag(dx: Float, dy: Float, x: Float, y: Float, w: Float, h: Float, state: EmWaveState, params: ParamsMap) {
        state.yaw += dx * 0.008
        state.pitch = (state.pitch + dy * 0.008).coerceIn(-1.2, 1.2)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: EmWaveState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "3D EM WAVE · E ⊥ B") else scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.24f
        val k = params.num("k", 2.6)
        val amp = params.num("amp", 0.75)

        val x0 = project3D(Vec3(-2.3, 0.0, 0.0), state.yaw, state.pitch, cx, cy, sc)
        val x1 = project3D(Vec3(2.3, 0.0, 0.0), state.yaw, state.pitch, cx, cy, sc)
        scope.drawArrow(Offset(x0.x, x0.y), Offset(x1.x, x1.y), pal.axis, 1.8f * d, 7f * d, alreadyScaled = true)

        val ePath = Path(); val bPath = Path()
        val n = 72
        for (i in 0..n) {
            val x = -2.2 + 4.4 * i / n
            val v = amp * sin(k * x - state.phase)
            val pe = project3D(Vec3(x, v, 0.0), state.yaw, state.pitch, cx, cy, sc)
            val pb = project3D(Vec3(x, 0.0, v), state.yaw, state.pitch, cx, cy, sc)
            val p0 = project3D(Vec3(x, 0.0, 0.0), state.yaw, state.pitch, cx, cy, sc)
            if (i % 4 == 0) {
                scope.drawLine(pal.primary.copy(alpha = 0.45f), Offset(p0.x, p0.y), Offset(pe.x, pe.y), 1.3f * d)
                scope.drawLine(pal.secondary.copy(alpha = 0.45f), Offset(p0.x, p0.y), Offset(pb.x, pb.y), 1.3f * d)
            }
            if (i == 0) { ePath.moveTo(pe.x, pe.y); bPath.moveTo(pb.x, pb.y) }
            else { ePath.lineTo(pe.x, pe.y); bPath.lineTo(pb.x, pb.y) }
        }
        scope.drawPath(ePath, pal.primary, style = Stroke(2.5f * d))
        scope.drawPath(bPath, pal.secondary, style = Stroke(2.5f * d))
        scope.drawCanvasTag("E (y)", 18f * d, h - 18f * d, pal.primary, pal)
        scope.drawCanvasTag("B (z)", 74f * d, h - 18f * d, pal.secondary, pal)
    }

    override fun getReadouts(state: EmWaveState, params: ParamsMap): List<ReadoutItem> {
        val k = params.num("k", 2.6)
        return listOf(
            ReadoutItem("λ", fmt(2 * PI / k, 2), "m", 1),
            ReadoutItem("c", "3.00×10⁸", "m/s", 2)
        )
    }
}
