package com.minevra.physics.experiments.part1

import android.graphics.Paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.minevra.physics.model.*
import com.minevra.physics.ui.*
import kotlin.math.*
import kotlin.random.Random

// 9. Bernoulli & Venturi
class BernoulliState(var phase: Double = 0.0)

val bernoulliVenturiSpec = object : ExperimentSpec<BernoulliState> {
    override val controls = listOf(
        ControlDef.Slider("v1", "Giriş Hızı (v₁)", 1.0, 8.0, 0.2, "m/s"),
        ControlDef.Slider("ratio", "Daralma Oranı (r₂/r₁)", 0.35, 0.9, 0.05, ""),
        ControlDef.Slider("rho", "Yoğunluk (ρ)", 600.0, 1400.0, 50.0, "kg/m³")
    )
    override val defaultParams = mapOf("v1" to 3.0, "ratio" to 0.55, "rho" to 1000.0)
    override val formulas = listOf(
        FormulaItem("Süreklilik", "A₁v₁ = A₂v₂"),
        FormulaItem("Bernoulli", "P₁ + ½ρv₁² = P₂ + ½ρv₂²")
    )
    override val theoryTr = "Boru kesiti daraldıkça akışkan hızlanır ve statik basınç düşer (Venturi etkisi)."
    override val theoryEn = "In a constriction, fluid speed increases by continuity while static pressure drops according to Bernoulli's equation."

    override fun initState(params: ParamsMap) = BernoulliState()
    override fun step(state: BernoulliState, params: ParamsMap, dt: Double) {
        state.phase = (state.phase + dt * params.num("v1", 3.0) * 0.45) % 1.0
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: BernoulliState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val cy = h * 0.66f
        val r1 = 36f * d
        val ratio = params.num("ratio", 0.55).toFloat()
        val r2 = r1 * ratio

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.90f)
        } else {
            scope.drawGrid(pal)
        }

        fun pipeHalfH(u: Float): Float {
            val pinch = exp(-((u - 0.5f) / 0.16f).pow(2))
            return r1 - (r1 - r2) * pinch
        }

        val padX = 18f * d
        val topPath = Path()
        val botPath = Path()
        val fillPath = Path()
        val n = 60
        for (i in 0..n) {
            val u = i.toFloat() / n
            val x = padX + u * (w - 2 * padX)
            val hh = pipeHalfH(u)
            if (i == 0) {
                topPath.moveTo(x, cy - hh); botPath.moveTo(x, cy + hh); fillPath.moveTo(x, cy - hh)
            } else {
                topPath.lineTo(x, cy - hh); botPath.lineTo(x, cy + hh); fillPath.lineTo(x, cy - hh)
            }
        }
        for (i in n downTo 0) {
            val u = i.toFloat() / n
            val x = padX + u * (w - 2 * padX)
            fillPath.lineTo(x, cy + pipeHalfH(u))
        }
        fillPath.close()

        if (pal.illustrated) {
            scope.drawPath(
                fillPath,
                Brush.verticalGradient(listOf(SceneMaterials.waterTop(pal.isDark), SceneMaterials.waterBot(pal.isDark)), startY = cy - r1, endY = cy + r1)
            )
            scope.drawPath(topPath, SceneMaterials.steelHighlight(pal.isDark), style = Stroke(3.5f * d))
            scope.drawPath(botPath, SceneMaterials.steelHighlight(pal.isDark), style = Stroke(3.5f * d))
            scope.drawRoundRect(SceneMaterials.steelFill(pal.isDark), Offset(padX - 5f * d, cy - r1 - 6f * d), Size(8f * d, r1 * 2 + 12f * d), CornerRadius(2.5f * d, 2.5f * d))
            scope.drawRoundRect(SceneMaterials.steelFill(pal.isDark), Offset(w - padX - 3f * d, cy - r1 - 6f * d), Size(8f * d, r1 * 2 + 12f * d), CornerRadius(2.5f * d, 2.5f * d))
        } else {
            scope.drawPath(fillPath, pal.surface.copy(alpha = 0.6f))
            scope.drawPath(topPath, pal.axis, style = Stroke(2.2f * d))
            scope.drawPath(botPath, pal.axis, style = Stroke(2.2f * d))
            scope.drawDashedLine(Offset(padX, cy), Offset(w - padX, cy), pal.muted.copy(alpha = 0.45f), 1.1f * d, 5f * d, 4f * d, alreadyScaled = true)
        }

        // Manometer tubes at u=0.22 and u=0.50
        val v1 = params.num("v1", 3.0)
        val v2 = v1 / (ratio * ratio)
        val maxColH = (cy - r1 - 28f * d).coerceAtLeast(36f * d)
        val h1 = maxColH * 0.85f
        val drop = ((0.5 * (v2 * v2 - v1 * v1)) * 0.75 * d).toFloat().coerceIn(0f, h1 * 0.78f)
        val h2 = (h1 - drop).coerceAtLeast(10f * d)
        val x1 = padX + 0.22f * (w - 2 * padX)
        val x2 = padX + 0.50f * (w - 2 * padX)
        val tubeW = 14f * d

        scope.drawRect(if (pal.illustrated) SceneMaterials.glassTint(pal.isDark) else pal.surface, Offset(x1 - tubeW / 2f, cy - r1 - maxColH), Size(tubeW, maxColH))
        scope.drawRect(if (pal.illustrated) SceneMaterials.glassTint(pal.isDark) else pal.surface, Offset(x2 - tubeW / 2f, cy - r2 - maxColH), Size(tubeW, maxColH))
        scope.drawRect(pal.primary.copy(alpha = 0.75f), Offset(x1 - tubeW / 2f + 1.5f * d, cy - r1 - h1), Size(tubeW - 3f * d, h1))
        scope.drawRect(pal.secondary.copy(alpha = 0.80f), Offset(x2 - tubeW / 2f + 1.5f * d, cy - r2 - h2), Size(tubeW - 3f * d, h2))
        scope.drawRect(if (pal.illustrated) SceneMaterials.glassBorder(pal.isDark) else pal.axis, Offset(x1 - tubeW / 2f, cy - r1 - maxColH), Size(tubeW, maxColH), style = Stroke(1.5f * d))
        scope.drawRect(if (pal.illustrated) SceneMaterials.glassBorder(pal.isDark) else pal.axis, Offset(x2 - tubeW / 2f, cy - r2 - maxColH), Size(tubeW, maxColH), style = Stroke(1.5f * d))

        scope.drawCanvasTag("P₁", x1, cy - r1 - maxColH - 8f * d, pal.primary, pal, Paint.Align.CENTER)
        scope.drawCanvasTag("P₂", x2, cy - r2 - maxColH - 8f * d, pal.secondary, pal, Paint.Align.CENTER)

        for (lane in -2..2) {
            for (k in 0..7) {
                val u = ((k / 8.0 + state.phase) % 1.0).toFloat()
                val x = padX + u * (w - 2 * padX)
                val hh = pipeHalfH(u)
                val y = cy + lane * (hh * 0.34f)
                val streakLen = (if (abs(u - 0.5f) < 0.16f) 14f else 7f) * d
                scope.drawLine(pal.primary, Offset(x - streakLen * 0.5f, y), Offset(x + streakLen * 0.5f, y), 2.2f * d, cap = StrokeCap.Round)
            }
        }
    }

    override fun getReadouts(state: BernoulliState, params: ParamsMap): List<ReadoutItem> {
        val v1 = params.num("v1", 3.0)
        val r = params.num("ratio", 0.55)
        val rho = params.num("rho", 1000.0)
        val v2 = v1 / (r * r)
        val dp = 0.5 * rho * (v2 * v2 - v1 * v1) / 1000.0
        return listOf(
            ReadoutItem("v₁", fmt(v1, 1), "m/s", 1),
            ReadoutItem("v₂", fmt(v2, 1), "m/s", 2),
            ReadoutItem("ΔP", fmt(dp, 2), "kPa", 3)
        )
    }
}

// 10. Archimedes Buoyancy
class BuoyancyState(var y: Double = -0.5, var vy: Double = 0.0, var t: Double = 0.0)

val archimedesBuoyancySpec = object : ExperimentSpec<BuoyancyState> {
    override val controls = listOf(
        ControlDef.Slider("rhoObj", "Cisim Yoğunluğu", 200.0, 2000.0, 50.0, "kg/m³"),
        ControlDef.Slider("rhoFluid", "Sıvı Yoğunluğu", 600.0, 2000.0, 50.0, "kg/m³"),
        ControlDef.Slider("vol", "Hacim (V)", 0.5, 3.0, 0.1, "m³")
    )
    override val defaultParams = mapOf("rhoObj" to 700.0, "rhoFluid" to 1000.0, "vol" to 1.0)
    override val formulas = listOf(
        FormulaItem("Kaldırma Kuvveti", "F_k = ρ_sıvı · V_batan · g"),
        FormulaItem("Batan Oran", "V_batan / V = min(1, ρ_cisim / ρ_sıvı)")
    )
    override val theoryTr = "Sıvı içindeki cisme, yerini değiştirdiği sıvının ağırlığına eşit yukarı yönlü kaldırma kuvveti etki eder."
    override val theoryEn = "A submerged or floating object experiences an upward buoyant force equal to the weight of displaced fluid."

    override fun initState(params: ParamsMap) = BuoyancyState(y = -0.3, vy = 0.0)

    override fun step(state: BuoyancyState, params: ParamsMap, dt: Double) {
        val rhoObj = params.num("rhoObj", 700.0)
        val rhoFluid = params.num("rhoFluid", 1000.0)
        val subFrac = ((state.y + 0.5) / 1.0).coerceIn(0.0, 1.0)
        val a = 9.81 * (1.0 - (rhoFluid / rhoObj) * subFrac) - 2.4 * state.vy
        state.vy += a * dt
        state.y = (state.y + state.vy * dt).coerceIn(-0.9, 1.55)
        if (state.y >= 1.55 || state.y <= -0.9) state.vy *= -0.3
        state.t += dt
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: BuoyancyState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val waterY = h * 0.42f
        val tankL = w * 0.16f
        val tankR = w * 0.84f
        val tankB = h * 0.86f
        val boxH = 44f * d
        val boxW = 54f * d
        val cy = (waterY + (state.y * boxH).toFloat()).coerceAtMost(tankB - boxH / 2f - 4f * d)
        val cx = w / 2f
        val rhoObj = params.num("rhoObj", 700.0)

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, tankB + 2f * d)
            scope.drawWaterTank(tankL, h * 0.16f, tankR, tankB, waterY, state.t, pal)
            if (rhoObj < 950.0) {
                scope.drawWoodenCrate(Offset(cx, cy), boxW, boxH, 0f, pal, "${fmt(rhoObj, 0)}", alreadyScaled = true)
            } else {
                scope.drawRoundRect(SceneMaterials.steelFill(pal.isDark), Offset(cx - boxW / 2f, cy - boxH / 2f), Size(boxW, boxH), CornerRadius(4f * d, 4f * d))
                scope.drawRoundRect(SceneMaterials.steelHighlight(pal.isDark), Offset(cx - boxW / 2f, cy - boxH / 2f), Size(boxW, boxH), CornerRadius(4f * d, 4f * d), style = Stroke(1.8f * d))
                scope.drawLabel("${fmt(rhoObj, 0)}", cx, cy + 4f * d, Color.White, 11f * d, Paint.Align.CENTER, alreadyScaled = true)
            }
        } else {
            scope.drawGrid(pal)
            scope.drawRect(pal.secondary.copy(alpha = 0.14f), Offset(tankL, waterY), Size(tankR - tankL, tankB - waterY))
            scope.drawDashedLine(Offset(tankL, waterY), Offset(tankR, waterY), pal.secondary, 1.8f * d, 6f * d, 4f * d, alreadyScaled = true)
            scope.drawLine(pal.axis, Offset(tankL, h * 0.18f), Offset(tankL, tankB), 2.2f * d)
            scope.drawLine(pal.axis, Offset(tankR, h * 0.18f), Offset(tankR, tankB), 2.2f * d)
            scope.drawLine(pal.axis, Offset(tankL, tankB), Offset(tankR, tankB), 2.2f * d)
            scope.drawRoundRect(pal.primary.copy(alpha = 0.22f), Offset(cx - boxW / 2f, cy - boxH / 2f), Size(boxW, boxH), CornerRadius(4f * d, 4f * d))
            scope.drawRoundRect(pal.primary, Offset(cx - boxW / 2f, cy - boxH / 2f), Size(boxW, boxH), CornerRadius(4f * d, 4f * d), style = Stroke(2.2f * d))
        }
        val arrowLen = 36f * d
        scope.drawArrow(Offset(cx, cy), Offset(cx, cy + arrowLen), pal.amber, 2.2f * d, 7f * d, alreadyScaled = true)
        scope.drawArrow(Offset(cx, cy), Offset(cx, cy - arrowLen), pal.secondary, 2.2f * d, 7f * d, alreadyScaled = true)
        scope.drawCanvasTag("G", cx + 10f * d, cy + arrowLen, pal.amber, pal)
        scope.drawCanvasTag("Fk", cx + 10f * d, cy - arrowLen, pal.secondary, pal)
    }

    override fun getReadouts(state: BuoyancyState, params: ParamsMap): List<ReadoutItem> {
        val rhoObj = params.num("rhoObj", 700.0)
        val rhoFluid = params.num("rhoFluid", 1000.0)
        val v = params.num("vol", 1.0)
        val sub = (rhoObj / rhoFluid).coerceIn(0.0, 1.0)
        return listOf(
            ReadoutItem("Batan", "${fmt(sub * 100, 0)}%", "", 1),
            ReadoutItem("Fk", fmt(rhoFluid * v * sub * 9.81 / 1000.0, 2), "kN", 2),
            ReadoutItem("G", fmt(rhoObj * v * 9.81 / 1000.0, 2), "kN", 3)
        )
    }
}

// 11. Ideal Gas & Kinetic Theory
class GasParticle(var x: Double, var y: Double, var vx: Double, var vy: Double)
class IdealGasState(val particles: MutableList<GasParticle> = mutableListOf())

val idealGasKineticSpec = object : ExperimentSpec<IdealGasState> {
    override val controls = listOf(
        ControlDef.Slider("temp", "Sıcaklık (T)", 100.0, 800.0, 20.0, "K"),
        ControlDef.Slider("vol", "Hacim (V)", 0.4, 1.0, 0.05, ""),
        ControlDef.Slider("n", "Parçacık (N)", 20.0, 90.0, 5.0, "")
    )
    override val defaultParams = mapOf("temp" to 300.0, "vol" to 0.8, "n" to 45.0)
    override val formulas = listOf(
        FormulaItem("İdeal Gaz Yasası", "P·V = n·R·T"),
        FormulaItem("Ortalama Kinetik Enerji", "E_k = (3/2) k_B T,   v_rms = √(3k_B T / m)")
    )
    override val theoryTr = "Gaz basıncı moleküllerin kap duvarlarına yaptığı elastik çarpışmalardan doğar; sıcaklık arttıkça hız dağılımı genişler."
    override val theoryEn = "Gas pressure emerges from elastic molecular collisions with container walls; temperature sets mean kinetic energy."

    override fun initState(params: ParamsMap): IdealGasState {
        val st = IdealGasState()
        val n = params.num("n", 45.0).toInt()
        val rng = Random(42)
        repeat(n) {
            val a = rng.nextDouble() * 2 * PI
            val sp = 0.6 + rng.nextDouble() * 0.9
            st.particles.add(GasParticle(rng.nextDouble(0.1, 0.9), rng.nextDouble(0.1, 0.9), cos(a) * sp, sin(a) * sp))
        }
        return st
    }

    override fun step(state: IdealGasState, params: ParamsMap, dt: Double) {
        val targetN = params.num("n", 45.0).toInt()
        val rng = Random.Default
        while (state.particles.size < targetN) {
            val a = rng.nextDouble() * 2 * PI
            state.particles.add(GasParticle(0.3, 0.5, cos(a), sin(a)))
        }
        while (state.particles.size > targetN) state.particles.removeAt(state.particles.lastIndex)

        val vScale = sqrt(params.num("temp", 300.0) / 300.0) * 0.65
        val maxX = params.num("vol", 0.8)
        state.particles.forEach { p ->
            p.x += p.vx * vScale * dt
            p.y += p.vy * vScale * dt
            if (p.x < 0.03) { p.x = 0.03; p.vx = abs(p.vx) }
            if (p.x > maxX - 0.03) { p.x = maxX - 0.03; p.vx = -abs(p.vx) }
            if (p.y < 0.04) { p.y = 0.04; p.vy = abs(p.vy) }
            if (p.y > 0.96) { p.y = 0.96; p.vy = -abs(p.vy) }
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: IdealGasState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val pad = 22f * d
        val boxW = w - 2 * pad
        val boxH = h - 54f * d
        val pistonX = pad + boxW * params.num("vol", 0.8).toFloat()
        val temp = params.num("temp", 300.0)

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, pad + boxH + 14f * d)
            scope.drawThermalPlate(pad + 8f * d, pad + boxH + 6f * d, (pistonX - pad - 16f * d).coerceAtLeast(32f * d), 11f * d, hot = temp >= 300.0, pal = pal)
            scope.drawRect(pal.bg.copy(alpha = 0.85f), Offset(pad, pad), Size(pistonX - pad, boxH))
            scope.drawRoundRect(SceneMaterials.steelHighlight(pal.isDark), Offset(pad, pad), Size(boxW, boxH), CornerRadius(5f * d, 5f * d), style = Stroke(3f * d))
            scope.drawRect(SceneMaterials.steelFill(pal.isDark), Offset(pistonX, pad + 2f * d), Size(12f * d, boxH - 4f * d))
            scope.drawRect(SceneMaterials.brassFill(pal.isDark), Offset(pistonX + 12f * d, pad + boxH / 2f - 5f * d), Size((pad + boxW - pistonX - 8f * d).coerceAtLeast(10f * d), 10f * d))
        } else {
            scope.drawGrid(pal)
            scope.drawRect(pal.surface, Offset(pad, pad), Size(pistonX - pad, boxH))
            scope.drawRect(pal.axis, Offset(pad, pad), Size(boxW, boxH), style = Stroke(2f * d))
            scope.drawLine(pal.secondary, Offset(pistonX, pad), Offset(pistonX, pad + boxH), 3.5f * d)
            scope.drawCanvasTag("V = ${fmt(params.num("vol", 0.8), 2)}", (pad + pistonX) * 0.5f, pad + boxH + 16f * d, pal.secondary, pal, Paint.Align.CENTER)
        }

        state.particles.forEach { p ->
            val sx = pad + (p.x * boxW).toFloat()
            val sy = pad + (p.y * boxH).toFloat()
            if (pal.illustrated) {
                val hotCol = if (temp > 450.0) pal.amber else pal.primary
                scope.drawShadedBall(Offset(sx, sy), 4.5f * d, hotCol, alreadyScaled = true)
            } else {
                scope.drawCircle(pal.primary, 4f * d, Offset(sx, sy))
            }
        }
    }

    override fun getReadouts(state: IdealGasState, params: ParamsMap): List<ReadoutItem> {
        val t = params.num("temp", 300.0)
        val v = params.num("vol", 0.8)
        val n = params.num("n", 45.0) / 45.0
        val p = n * 8.314 * t / (v * 25.0)
        val vrms = sqrt(3 * 8.314 * t / 0.028)
        return listOf(
            ReadoutItem("P", fmt(p, 1), "kPa", 1),
            ReadoutItem("T", fmt(t, 0), "K", 2),
            ReadoutItem("v_rms", fmt(vrms, 0), "m/s", 3)
        )
    }
}

// 12. Carnot Engine & PV Diagram
class CarnotState(var u: Double = 0.0)

val carnotEngineSpec = object : ExperimentSpec<CarnotState> {
    override val controls = listOf(
        ControlDef.Slider("th", "Sıcak Kaynak (T_H)", 400.0, 900.0, 20.0, "K"),
        ControlDef.Slider("tc", "Soğuk Kaynak (T_C)", 200.0, 380.0, 10.0, "K")
    )
    override val defaultParams = mapOf("th" to 600.0, "tc" to 300.0)
    override val formulas = listOf(
        FormulaItem("Carnot Verimi", "η = 1 - T_C / T_H"),
        FormulaItem("Çevrim", "2 İzotermal + 2 Adyabatik süreç")
    )
    override val theoryTr = "Carnot çevrimi iki sıcaklık kaynağı arasında ulaşılabilecek teorik maksimum termodinamik verimi belirler."
    override val theoryEn = "The Carnot cycle consists of two isothermal and two adiabatic processes, setting the upper bound on heat engine efficiency."

    override fun initState(params: ParamsMap) = CarnotState()
    override fun step(state: CarnotState, params: ParamsMap, dt: Double) {
        state.u = (state.u + dt * 0.22) % 1.0
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: CarnotState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val th = params.num("th", 600.0)
        val tc = params.num("tc", 300.0).coerceAtMost(th - 40.0)

        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "CARNOT ENGINE")
            val cylX = 18f * d; val cylY = 38f * d; val cylW = w * 0.24f; val cylH = h - 76f * d
            val expFrac = if (state.u < 0.5) (state.u / 0.5).toFloat() else (1.0 - (state.u - 0.5) / 0.5).toFloat()
            val pistonY = cylY + cylH * (0.24f + (1f - expFrac) * 0.46f)
            val isHotStroke = state.u < 0.25
            val isColdStroke = state.u in 0.5..0.75
            scope.drawRect(
                if (isHotStroke) pal.amber.copy(alpha = 0.28f) else if (isColdStroke) pal.secondary.copy(alpha = 0.24f) else pal.primary.copy(alpha = 0.20f),
                Offset(cylX + 3f * d, pistonY),
                Size(cylW - 6f * d, cylY + cylH - pistonY)
            )
            scope.drawRoundRect(SceneMaterials.steelHighlight(pal.isDark), Offset(cylX, cylY), Size(cylW, cylH), CornerRadius(4f * d, 4f * d), style = Stroke(2.5f * d))
            scope.drawRect(SceneMaterials.steelFill(pal.isDark), Offset(cylX + 2.5f * d, pistonY - 8f * d), Size(cylW - 5f * d, 10f * d))
            scope.drawLine(SceneMaterials.brassFill(pal.isDark), Offset(cylX + cylW / 2f, cylY - 8f * d), Offset(cylX + cylW / 2f, pistonY - 8f * d), 3.5f * d)
            scope.drawThermalPlate(cylX, cylY + cylH + 6f * d, cylW, 11f * d, hot = !isColdStroke, pal = pal)
        } else {
            scope.drawGrid(pal)
        }

        val padL = if (pal.illustrated) w * 0.38f else 38f * d
        val padB = h - 32f * d
        val plotW = w - padL - 22f * d
        val plotH = h - 66f * d
        scope.drawSchematicAxes(pal, padL, padB, padL + plotW, 24f * d, "V", "P")

        val v1 = 1.0; val v2 = 2.2
        val gamma = 1.4
        val v3 = v2 * (th / tc).pow(1.0 / (gamma - 1.0))
        val v4 = v1 * (th / tc).pow(1.0 / (gamma - 1.0))
        val maxV = v3 * 1.15
        val maxP = (th / v1) * 1.15

        fun pt(v: Double, p: Double) = Offset(
            padL + ((v / maxV) * plotW).toFloat(),
            padB - ((p / maxP) * plotH).toFloat()
        )

        val path = Path()
        val pts = mutableListOf<Offset>()
        for (i in 0..25) { val v = v1 + (v2 - v1) * i / 25.0; pts.add(pt(v, th / v)) }
        for (i in 1..25) { val v = v2 + (v3 - v2) * i / 25.0; pts.add(pt(v, (th / v2) * (v2 / v).pow(gamma))) }
        for (i in 1..25) { val v = v3 + (v4 - v3) * i / 25.0; pts.add(pt(v, tc / v)) }
        for (i in 1..25) { val v = v4 + (v1 - v4) * i / 25.0; pts.add(pt(v, (tc / v4) * (v4 / v).pow(gamma))) }
        pts.forEachIndexed { i, o -> if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y) }
        path.close()
        scope.drawPath(path, pal.primary.copy(alpha = 0.16f))
        scope.drawPath(path, pal.primary, style = Stroke(2.4f * d))

        val cur = pts[(state.u * pts.size).toInt().coerceIn(0, pts.lastIndex)]
        if (pal.illustrated) scope.drawShadedBall(cur, 6.5f * d, pal.secondary, alreadyScaled = true)
        else scope.drawCircle(pal.secondary, 6f * d, cur)

        val strokeName = when {
            state.u < 0.25 -> "İzotermal Genleşme"
            state.u < 0.50 -> "Adyabatik Genleşme"
            state.u < 0.75 -> "İzotermal Sıkışma"
            else -> "Adyabatik Sıkışma"
        }
        scope.drawCanvasTag(strokeName, padL + plotW, 24f * d, pal.amber, pal, Paint.Align.RIGHT)
    }

    override fun getReadouts(state: CarnotState, params: ParamsMap): List<ReadoutItem> {
        val th = params.num("th", 600.0)
        val tc = params.num("tc", 300.0).coerceAtMost(th - 20.0)
        val eff = (1.0 - tc / th) * 100.0
        return listOf(
            ReadoutItem("Verim η", "${fmt(eff, 1)}%", "", 1),
            ReadoutItem("T_H", fmt(th, 0), "K", 3),
            ReadoutItem("T_C", fmt(tc, 0), "K", 2)
        )
    }
}

// 13. Heat Conduction & Blackbody Radiation
class BlackbodyState(var t: Double = 0.0)

val heatBlackbodySpec = object : ExperimentSpec<BlackbodyState> {
    override val controls = listOf(
        ControlDef.Slider("temp", "Sıcaklık (T)", 2000.0, 9000.0, 200.0, "K")
    )
    override val defaultParams = mapOf("temp" to 5800.0)
    override val formulas = listOf(
        FormulaItem("Planck Yasası", "B(λ,T) = (2hc²/λ⁵) / (e^(hc/λkT) - 1)"),
        FormulaItem("Wien Kayma Yasası", "λ_max · T = 2.898 × 10⁻³ m·K")
    )
    override val theoryTr = "Sıcaklık arttıkça kara cisim ışımasının toplam gücü T⁴ ile artar ve tepe dalga boyu kısa dalgalara kayar."
    override val theoryEn = "Increasing temperature shifts the Planck peak toward shorter wavelengths (Wien's law) and raises power as T⁴."

    override fun initState(params: ParamsMap) = BlackbodyState()
    override fun step(state: BlackbodyState, params: ParamsMap, dt: Double) { state.t += dt }

    private fun planck(nm: Double, T: Double): Double {
        val lam = nm * 1e-9
        val x = (6.626e-34 * 3e8) / (lam * 1.38e-23 * T)
        if (x > 60.0) return 0.0
        return 1.0 / (lam.pow(5) * (exp(x) - 1.0))
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: BlackbodyState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val T = params.num("temp", 5800.0)
        val padL = 32f * d; val padB = h - 30f * d; val plotW = w - 50f * d; val plotH = h - 68f * d

        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "PLANCK RADIATOR")
            for (nm in 380..740 step 12) {
                val x0 = padL + ((nm - 100f) / 2400f) * plotW
                val x1 = padL + ((nm + 12 - 100f) / 2400f) * plotW
                scope.drawRect(wavelengthToColor(nm.toDouble()).copy(alpha = 0.28f), Offset(x0, 28f * d), Size((x1 - x0) + 1f, padB - 28f * d))
            }
            val radCol = when {
                T < 3200 -> Color(0xFFD9532F)
                T < 4800 -> Color(0xFFF0983A)
                T < 6600 -> Color(0xFFFFE49E)
                else -> Color(0xFFECF6FF)
            }
            scope.drawShadedBall(Offset(w - 42f * d, 52f * d), 18f * d, radCol, alreadyScaled = true)
            scope.drawCanvasTag("${fmt(T, 0)} K", w - 42f * d, 82f * d, pal.amber, pal, Paint.Align.CENTER)
        } else {
            scope.drawGrid(pal)
            val visL = padL + ((380f - 100f) / 2400f) * plotW
            val visR = padL + ((750f - 100f) / 2400f) * plotW
            scope.drawRect(pal.secondary.copy(alpha = 0.14f), Offset(visL, 26f * d), Size(visR - visL, padB - 26f * d))
        }
        scope.drawSchematicAxes(pal, padL, padB, padL + plotW, 24f * d, "λ (nm)", "B(λ)")

        val n = 100
        val vals = DoubleArray(n + 1) { i -> planck(100.0 + i * 24.0, T) }
        val maxVal = vals.maxOrNull()?.coerceAtLeast(1e-30) ?: 1.0

        val path = Path()
        val fill = Path()
        for (i in 0..n) {
            val sx = padL + (i.toFloat() / n) * plotW
            val sy = padB - ((vals[i] / maxVal) * plotH).toFloat()
            if (i == 0) {
                path.moveTo(sx, sy); fill.moveTo(sx, padB); fill.lineTo(sx, sy)
            } else {
                path.lineTo(sx, sy); fill.lineTo(sx, sy)
            }
        }
        fill.lineTo(padL + plotW, padB); fill.close()
        if (pal.illustrated) scope.drawPath(fill, pal.primary.copy(alpha = 0.16f))
        scope.drawPath(path, pal.primary, style = Stroke(2.5f * d))

        val lamMax = 2.898e6 / T
        val px = padL + (((lamMax - 100.0) / 2400.0) * plotW).toFloat().coerceIn(0f, plotW)
        scope.drawDashedLine(Offset(px, 28f * d), Offset(px, padB), pal.amber, 1.8f * d, 5f * d, 4f * d, alreadyScaled = true)
        scope.drawCanvasTag("λmax=${fmt(lamMax, 0)}nm", px.coerceIn(padL + 44f * d, w - 80f * d), 30f * d, pal.amber, pal, Paint.Align.CENTER)
    }

    override fun getReadouts(state: BlackbodyState, params: ParamsMap): List<ReadoutItem> {
        val T = params.num("temp", 5800.0)
        val lamMax = 2.898e6 / T
        val power = 5.67e-8 * T.pow(4) / 1e6
        return listOf(
            ReadoutItem("λ_max", fmt(lamMax, 0), "nm", 1),
            ReadoutItem("I = σT⁴", fmt(power, 1), "MW/m²", 2),
            ReadoutItem("T", fmt(T, 0), "K", 3)
        )
    }
}
