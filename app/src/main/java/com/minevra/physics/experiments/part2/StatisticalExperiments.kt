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

// 52. 2D Ising Model (Ferromagnetic Crystal Sample Holder)
class IsingState(val n: Int = 24, val spins: IntArray = IntArray(24 * 24) { if (Random.nextBoolean()) 1 else -1 })

val ising2DSpec = object : ExperimentSpec<IsingState> {
    override val controls = listOf(
        ControlDef.Slider("temp", "Sıcaklık (T / T_c)", 0.4, 2.2, 0.05, ""),
        ControlDef.Slider("hField", "Dış Alan (h)", -1.0, 1.0, 0.1, "")
    )
    override val defaultParams = mapOf("temp" to 0.95, "hField" to 0.0)
    override val formulas = listOf(
        FormulaItem("Hamiltonyen", "H = -J Σ s_i s_j - h Σ s_i"),
        FormulaItem("Kritik Sıcaklık", "k_B T_c / J = 2 / ln(1 + √2) ≈ 2.269")
    )
    override val theoryTr = "2D Ising modelinde T < T_c altında spinler kendiliğinden hizalanarak ferromanyetik faz geçişi oluşturur."
    override val theoryEn = "Below T_c ≈ 2.269 J/k_B, spins align spontaneously via a second-order ferromagnetic phase transition."

    override fun initState(params: ParamsMap) = IsingState()

    override fun step(state: IsingState, params: ParamsMap, dt: Double) {
        val t = (params.num("temp", 0.95) * 2.269).coerceAtLeast(0.1)
        val hField = params.num("hField", 0.0)
        val n = state.n
        repeat(280) {
            val x = Random.nextInt(n); val y = Random.nextInt(n)
            val idx = y * n + x
            val s = state.spins[idx]
            val nb = state.spins[((y + 1) % n) * n + x] + state.spins[((y - 1 + n) % n) * n + x] +
                state.spins[y * n + ((x + 1) % n)] + state.spins[y * n + ((x - 1 + n) % n)]
            val dE = 2.0 * s * (nb + hField)
            if (dE <= 0.0 || Random.nextDouble() < exp(-dE / t)) {
                state.spins[idx] = -s
            }
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: IsingState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val temp = params.num("temp", 0.95)
        val hField = params.num("hField", 0.0)
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "FERROMAGNETIC DOMAINS") else scope.drawGrid(pal)

        val n = state.n
        val pad = if (pal.illustrated) 34f * d else 24f * d
        val side = (min(w, h) - pad * 2f).coerceAtLeast(80f * d)
        val ox = (w - side) / 2f
        val oy = (h - side) / 2f + (if (pal.illustrated) 4f * d else 2f * d)
        val cw = side / n
        val gap = (0.45f * d).coerceAtMost(cw * 0.14f)

        if (pal.illustrated) {
            // Cryostat metallic sample frame & external magnetic field coil rails
            scope.drawRoundRect(
                SceneMaterials.steelDark(pal.isDark),
                Offset(ox - 8f * d, oy - 8f * d),
                Size(side + 16f * d, side + 16f * d),
                CornerRadius(7f * d, 7f * d)
            )
            if (abs(hField) > 0.05) {
                val arrLen = (24f * d * abs(hField)).toFloat().coerceAtLeast(10f * d)
                val dir = if (hField > 0) -1f else 1f
                val bx = (ox - 18f * d).coerceAtLeast(12f * d)
                scope.drawArrow(
                    Offset(bx, oy + side * 0.5f - dir * arrLen * 0.5f),
                    Offset(bx, oy + side * 0.5f + dir * arrLen * 0.5f),
                    pal.amber, 2.2f * d, 7f * d, alreadyScaled = true
                )
            }
        }

        for (y in 0 until n) {
            for (x in 0 until n) {
                val up = state.spins[y * n + x] > 0
                val col = if (pal.illustrated) {
                    if (up) pal.primary else pal.secondary.copy(alpha = 0.34f)
                } else {
                    if (up) pal.primary.copy(alpha = 0.88f) else pal.surface
                }
                scope.drawRect(col, Offset(ox + x * cw, oy + y * cw), Size(cw - gap, cw - gap))
            }
        }

        if (pal.illustrated) {
            scope.drawRoundRect(
                SceneMaterials.brassFill(pal.isDark),
                Offset(ox - 3f * d, oy - 3f * d),
                Size(side + 6f * d, side + 6f * d),
                CornerRadius(4f * d, 4f * d),
                style = Stroke(2.2f * d)
            )
        } else {
            scope.drawRect(pal.axis, Offset(ox, oy), Size(side, side), style = Stroke(1.8f * d))
        }

        val mag = state.spins.sum().toDouble() / state.spins.size
        scope.drawCanvasTag("↑ +1", ox, oy - 12f * d, pal.primary, pal)
        scope.drawCanvasTag("↓ -1", ox + 52f * d, oy - 12f * d, pal.secondary, pal)
        scope.drawCanvasTag("M=${fmt(mag, 2)} | T/Tc=${fmt(temp, 2)}", ox + side, oy - 12f * d, pal.amber, pal, Paint.Align.RIGHT)
    }

    override fun getReadouts(state: IsingState, params: ParamsMap): List<ReadoutItem> {
        val mag = state.spins.sum().toDouble() / state.spins.size
        return listOf(
            ReadoutItem("Mıknatıslanma", fmt(mag, 3), "", 1),
            ReadoutItem("T / T_c", fmt(params.num("temp", 0.95), 2), "", 2)
        )
    }
}

// 53. Lennard-Jones Molecular Dynamics (Thermal Cell + Van der Waals Bonds)
class LjAtom(var x: Double, var y: Double, var vx: Double, var vy: Double)
class LjState(val atoms: MutableList<LjAtom> = mutableListOf())

val lennardJonesMdSpec = object : ExperimentSpec<LjState> {
    override val controls = listOf(
        ControlDef.Slider("temp", "Sıcaklık (T*)", 0.1, 2.5, 0.1, "")
    )
    override val defaultParams = mapOf("temp" to 0.7)
    override val formulas = listOf(
        FormulaItem("Lennard-Jones", "V(r) = 4ε [ (σ/r)¹² - (σ/r)⁶ ]")
    )
    override val theoryTr = "Atomlar kısa mesafede güçlü Pauli itmesi (r⁻¹²), orta mesafede Van der Waals çekimi (r⁻⁶) ile etkileşir."
    override val theoryEn = "Atoms interact via short-range repulsion (r⁻¹²) and van der Waals attraction (r⁻⁶), forming solid, liquid, or gas phases."

    override fun initState(params: ParamsMap): LjState {
        val st = LjState()
        val rng = Random(12)
        for (i in 0 until 5) {
            for (j in 0 until 5) {
                st.atoms.add(LjAtom(1.5 + i * 1.4, 1.5 + j * 1.4, rng.nextDouble(-0.8, 0.8), rng.nextDouble(-0.8, 0.8)))
            }
        }
        return st
    }

    override fun step(state: LjState, params: ParamsMap, dt: Double) {
        val n = state.atoms.size
        val box = 8.5
        val sub = 4; val h = (dt * 0.45) / sub
        val targetT = params.num("temp", 0.7)
        repeat(sub) {
            val fx = DoubleArray(n); val fy = DoubleArray(n)
            for (i in 0 until n) {
                for (j in i + 1 until n) {
                    val dx = state.atoms[i].x - state.atoms[j].x
                    val dy = state.atoms[i].y - state.atoms[j].y
                    val r2 = (dx * dx + dy * dy).coerceAtLeast(0.75)
                    if (r2 < 9.0) {
                        val inv2 = 1.0 / r2
                        val inv6 = inv2 * inv2 * inv2
                        val f = 24.0 * inv2 * (2.0 * inv6 * inv6 - inv6)
                        fx[i] += f * dx; fy[i] += f * dy
                        fx[j] -= f * dx; fy[j] -= f * dy
                    }
                }
            }
            var ke = 0.0
            for (i in 0 until n) {
                val a = state.atoms[i]
                a.vx += fx[i] * h; a.vy += fy[i] * h
                a.x += a.vx * h; a.y += a.vy * h
                if (a.x < 0.4) { a.x = 0.4; a.vx = abs(a.vx) }
                if (a.x > box - 0.4) { a.x = box - 0.4; a.vx = -abs(a.vx) }
                if (a.y < 0.4) { a.y = 0.4; a.vy = abs(a.vy) }
                if (a.y > box - 0.4) { a.y = box - 0.4; a.vy = -abs(a.vy) }
                ke += 0.5 * (a.vx * a.vx + a.vy * a.vy)
            }
            val curT = (ke / n).coerceAtLeast(0.05)
            val rescale = sqrt(1.0 + 0.05 * (targetT / curT - 1.0))
            state.atoms.forEach { it.vx *= rescale; it.vy *= rescale }
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: LjState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val pad = if (pal.illustrated) 30f * d else 22f * d
        val side = (min(w, h) - pad * 2f).coerceAtLeast(80f * d)
        val ox = (w - side) / 2f
        val oy = (h - side) / 2f - (if (pal.illustrated) 6f * d else 0f)
        val temp = params.num("temp", 0.7)

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, oy + side + 18f * d)
            scope.drawThermalPlate(ox + 10f * d, oy + side + 4f * d, side - 20f * d, 12f * d, hot = temp >= 0.7, pal = pal)
            scope.drawRoundRect(pal.bg.copy(alpha = 0.88f), Offset(ox, oy), Size(side, side), CornerRadius(6f * d, 6f * d))
            scope.drawRoundRect(SceneMaterials.steelHighlight(pal.isDark), Offset(ox, oy), Size(side, side), CornerRadius(6f * d, 6f * d), style = Stroke(3f * d))
        } else {
            scope.drawGrid(pal)
            scope.drawRect(pal.axis, Offset(ox, oy), Size(side, side), style = Stroke(1.8f * d))
        }

        // Van der Waals attraction bonds between close neighbors (visible in both modes)
        for (i in state.atoms.indices) {
            for (j in i + 1 until state.atoms.size) {
                val a = state.atoms[i]; val b = state.atoms[j]
                val dist = hypot(a.x - b.x, a.y - b.y)
                if (dist < 1.65) {
                    scope.drawLine(
                        pal.secondary.copy(alpha = ((1.65 - dist) * 0.62).toFloat()),
                        Offset(ox + (a.x / 8.5 * side).toFloat(), oy + (a.y / 8.5 * side).toFloat()),
                        Offset(ox + (b.x / 8.5 * side).toFloat(), oy + (b.y / 8.5 * side).toFloat()),
                        1.5f * d
                    )
                }
            }
        }

        val atomR = (side / 26f).coerceIn(5.5f * d, 10f * d)
        state.atoms.forEach { a ->
            val sx = ox + (a.x / 8.5 * side).toFloat()
            val sy = oy + (a.y / 8.5 * side).toFloat()
            val spd = hypot(a.vx, a.vy)
            val col = when {
                spd > 1.8 -> pal.red
                temp > 1.3 -> pal.amber
                else -> pal.primary
            }
            if (pal.illustrated) {
                scope.drawShadedBall(Offset(sx, sy), atomR, col, alreadyScaled = true)
            } else {
                scope.drawCircle(col.copy(alpha = 0.25f), atomR, Offset(sx, sy))
                scope.drawCircle(col, atomR, Offset(sx, sy), style = Stroke(1.5f * d))
            }
        }

        val phaseLabel = when {
            temp < 0.45 -> "Katı (Kristal)"
            temp < 1.2 -> "Sıvı (Akışkan)"
            else -> "Gaz (Buhar)"
        }
        scope.drawCanvasTag("T*=${fmt(temp, 1)} | $phaseLabel", ox + side, oy - 10f * d, if (temp > 1.3) pal.amber else pal.primary, pal, Paint.Align.RIGHT)
    }

    override fun getReadouts(state: LjState, params: ParamsMap): List<ReadoutItem> {
        val ke = state.atoms.sumOf { 0.5 * (it.vx * it.vx + it.vy * it.vy) } / state.atoms.size.coerceAtLeast(1)
        return listOf(
            ReadoutItem("T*", fmt(ke, 2), "", 1),
            ReadoutItem("Atom", "${state.atoms.size}", "", 2)
        )
    }
}

// 54. Quantum Statistics (Split Physical Occupancy Wells + f(E) Distribution Curves)
class QStatState(var dummy: Int = 0)

val quantumStatisticsSpec = object : ExperimentSpec<QStatState> {
    override val controls = listOf(
        ControlDef.Slider("kT", "Termal Enerji (k_B T)", 0.15, 2.5, 0.05, "eV"),
        ControlDef.Slider("mu", "Kimyasal Potansiyel (μ)", -1.0, 2.5, 0.1, "eV")
    )
    override val defaultParams = mapOf("kT" to 0.5, "mu" to 1.2)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Dağılımlar", "f(E) = 1 / (e^((E-μ)/kT) + a)  [a=+1 FD, 0 MB, -1 BE]")
    )
    override val theoryTr = "Fermiyonlar (FD) Pauli dışarlama ilkesine uyarak f ≤ 1 ile sınırlanır; bozonlar (BE) düşük enerjide yoğunlaşabilir."
    override val theoryEn = "Fermions obey Fermi-Dirac (f ≤ 1), bosons follow Bose-Einstein condensation, and both approach Maxwell-Boltzmann at high T."

    override fun initState(params: ParamsMap) = QStatState()
    override fun step(state: QStatState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: QStatState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val kT = params.num("kT", 0.5)
        val mu = params.num("mu", 1.2)

        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "QUANTUM OCCUPANCY")
            // Top Split Diorama: 3 physical energy-level wells (FD Pauli, BE Condensate, MB Classical)
            val wellTop = 28f * d
            val wellH = h * 0.34f
            val gapX = 8f * d
            val leftM = 16f * d
            val wellW = (w - leftM * 2f - gapX * 2f) / 3f

            data class WellSpec(val title: String, val col: Color, val counts: IntArray)
            val warm = (kT / 2.5).coerceIn(0.0, 1.0)
            val fdCounts = if (warm < 0.45) intArrayOf(1, 1, 1, 1, 0) else intArrayOf(1, 1, 0, 1, 1)
            val beCounts = if (warm < 0.45) intArrayOf(4, 1, 0, 0, 0) else intArrayOf(2, 2, 1, 0, 0)
            val mbCounts = if (warm < 0.45) intArrayOf(2, 2, 1, 0, 0) else intArrayOf(1, 1, 1, 1, 1)

            val wells = listOf(
                WellSpec("FD (Pauli)", pal.primary, fdCounts),
                WellSpec("BE (Yoğun)", pal.secondary, beCounts),
                WellSpec("MB (Klasik)", pal.amber, mbCounts)
            )
            wells.forEachIndexed { idx, spec ->
                val wx = leftM + idx * (wellW + gapX)
                scope.drawRoundRect(
                    pal.bg.copy(alpha = 0.72f),
                    Offset(wx, wellTop),
                    Size(wellW, wellH),
                    CornerRadius(6f * d, 6f * d)
                )
                scope.drawRoundRect(
                    spec.col.copy(alpha = 0.45f),
                    Offset(wx, wellTop),
                    Size(wellW, wellH),
                    CornerRadius(6f * d, 6f * d),
                    style = Stroke(1.3f * d)
                )
                scope.drawLabel(spec.title, wx + wellW * 0.5f, wellTop + 12f * d, spec.col, 9.5f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
                val levels = 5
                val r = (3.4f * d).coerceAtMost(wellW * 0.08f)
                for (lv in 0 until levels) {
                    val ly = wellTop + wellH - 8f * d - lv * ((wellH - 22f * d) / levels)
                    scope.drawLine(pal.muted.copy(alpha = 0.42f), Offset(wx + 8f * d, ly), Offset(wx + wellW - 8f * d, ly), 1.1f * d)
                    val cnt = spec.counts[lv]
                    for (p in 0 until cnt) {
                        val px = wx + wellW * 0.5f + (p - (cnt - 1) * 0.5f) * (r * 2.5f)
                        scope.drawShadedBall(Offset(px, ly - r - 0.8f * d), r, spec.col, alreadyScaled = true)
                    }
                }
            }
        } else {
            scope.drawGrid(pal)
        }

        // Bottom (or full in schematic) f(E) curve plot
        val padL = 32f * d
        val plotTop = if (pal.illustrated) h * 0.46f else 26f * d
        val padB = h - 24f * d
        val pw = (w - padL - 18f * d).coerceAtLeast(40f * d)
        val ph = (padB - plotTop).coerceAtLeast(40f * d)

        scope.drawSchematicAxes(pal, padL, padB, padL + pw, plotTop, xLabel = "E (eV)", yLabel = "f(E)")

        // f = 1 reference line (Pauli ceiling)
        val yOne = padB - (1.0 / 2.5 * ph).toFloat()
        scope.drawDashedLine(Offset(padL, yOne), Offset(padL + pw, yOne), pal.muted.copy(alpha = 0.55f), 1.2f * d, 5f * d, 4f * d, alreadyScaled = true)
        scope.drawLabel("1", padL - 6f * d, yOne + 3.5f * d, pal.muted, 9.5f * d, Paint.Align.RIGHT, mono = true, alreadyScaled = true)

        val pFd = Path(); val pMb = Path(); val pBe = Path(); val fFd = Path()
        var startedBe = false
        for (i in 0..100) {
            val e = 4.0 * i / 100.0
            val ex = exp(((e - mu) / kT).coerceIn(-40.0, 40.0))
            val fd = 1.0 / (ex + 1.0)
            val mb = (1.0 / ex).coerceAtMost(2.5)
            val be = if (e > mu + 0.08) (1.0 / (ex - 1.0)).coerceAtMost(2.5) else Double.NaN
            val x = padL + (i / 100f) * pw
            val yFd = padB - (fd / 2.5 * ph).toFloat()
            val yMb = padB - (mb / 2.5 * ph).toFloat()
            if (i == 0) {
                pFd.moveTo(x, yFd); pMb.moveTo(x, yMb)
                fFd.moveTo(x, padB); fFd.lineTo(x, yFd)
            } else {
                pFd.lineTo(x, yFd); pMb.lineTo(x, yMb); fFd.lineTo(x, yFd)
            }
            if (!be.isNaN()) {
                val yBe = padB - (be / 2.5 * ph).toFloat()
                if (!startedBe) { pBe.moveTo(x, yBe); startedBe = true } else pBe.lineTo(x, yBe)
            }
        }
        fFd.lineTo(padL + pw, padB); fFd.close()

        val muX = padL + ((mu / 4.0) * pw).toFloat().coerceIn(0f, pw)
        if (mu in 0.0..4.0) {
            scope.drawDashedLine(Offset(muX, plotTop), Offset(muX, padB), pal.muted, 1.3f * d, 5f * d, 4f * d, alreadyScaled = true)
            scope.drawLabel("μ", muX + 4f * d, plotTop + 12f * d, pal.muted, 10f * d, mono = true, alreadyScaled = true)
        }
        if (pal.illustrated) scope.drawPath(fFd, pal.primary.copy(alpha = 0.16f))
        scope.drawPath(pFd, pal.primary, style = Stroke(2.4f * d))
        scope.drawPath(pBe, pal.secondary, style = Stroke(2.2f * d))
        scope.drawPath(pMb, pal.amber, style = Stroke(1.8f * d))

        val legY = plotTop + 14f * d
        scope.drawCanvasTag("FD", padL + pw - 96f * d, legY, pal.primary, pal)
        scope.drawCanvasTag("BE", padL + pw - 62f * d, legY, pal.secondary, pal)
        scope.drawCanvasTag("MB", padL + pw - 28f * d, legY, pal.amber, pal)
    }

    override fun getReadouts(state: QStatState, params: ParamsMap) = listOf(
        ReadoutItem("k_B T", fmt(params.num("kT", 0.5), 2), "eV", 1),
        ReadoutItem("μ", fmt(params.num("mu", 1.2), 2), "eV", 2)
    )
}

// 55. Random Walk & Diffusion (Microscope Petri Dish)
class WalkState(val walkersX: DoubleArray = DoubleArray(80), val walkersY: DoubleArray = DoubleArray(80), var steps: Int = 0)

val randomWalkDiffusionSpec = object : ExperimentSpec<WalkState> {
    override val controls = listOf(
        ControlDef.Slider("stepSize", "Adım Boyu", 0.5, 4.0, 0.2, "")
    )
    override val defaultParams = mapOf("stepSize" to 1.5)
    override val formulas = listOf(
        FormulaItem("Ortalama Kare Yer Değiştirme", "⟨r²⟩ = 4·D·t ∝ N")
    )
    override val theoryTr = "Brown hareketi yapan parçacıkların ortalama yer değiştirmesi sıfırdır, ancak ortalama kare mesafe zamanla doğrusal (√t yayılımı) büyür."
    override val theoryEn = "Diffusing random walkers spread out with mean-squared displacement growing linearly in time: ⟨r²⟩ = 4Dt."

    override fun initState(params: ParamsMap) = WalkState()

    override fun step(state: WalkState, params: ParamsMap, dt: Double) {
        val stepLen = params.num("stepSize", 1.5) * sqrt(dt * 30.0)
        for (i in state.walkersX.indices) {
            val a = Random.nextDouble() * 2 * PI
            state.walkersX[i] += cos(a) * stepLen
            state.walkersY[i] += sin(a) * stepLen
        }
        state.steps++
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: WalkState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val cx = w / 2f; val cy = h / 2f
        val dishR = min(w, h) * 0.42f
        val pxPerUnit = dishR / 36f

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.92f)
            // Glass microscope petri dish with fluid medium & reticle rings
            scope.drawCircle(SceneMaterials.waterTop(pal.isDark).copy(alpha = 0.25f), dishR, Offset(cx, cy))
            scope.drawCircle(pal.muted.copy(alpha = 0.22f), dishR * 0.5f, Offset(cx, cy), style = Stroke(1.1f * d))
            scope.drawCircle(SceneMaterials.glassBorder(pal.isDark), dishR, Offset(cx, cy), style = Stroke(3.6f * d))
            scope.drawCircle(SceneMaterials.steelHighlight(pal.isDark).copy(alpha = 0.5f), dishR + 3f * d, Offset(cx, cy), style = Stroke(1.2f * d))
        } else {
            scope.drawGrid(pal)
            scope.drawAxes(pal, cx, cy)
            scope.drawCircle(pal.muted.copy(alpha = 0.30f), dishR, Offset(cx, cy), style = Stroke(1.2f * d))
        }

        val rms = sqrt(state.walkersX.indices.sumOf { state.walkersX[it].pow(2) + state.walkersY[it].pow(2) } / state.walkersX.size)
        val rmsPx = (rms * pxPerUnit).toFloat().coerceAtMost(dishR)
        scope.drawCircle(pal.secondary.copy(alpha = 0.10f), rmsPx, Offset(cx, cy))
        scope.drawCircle(pal.secondary.copy(alpha = 0.78f), rmsPx, Offset(cx, cy), style = Stroke(2.0f * d))
        if (rmsPx > 12f * d) {
            scope.drawArrow(Offset(cx, cy), Offset(cx + rmsPx * 0.707f, cy - rmsPx * 0.707f), pal.secondary, 1.8f * d, 6f * d, alreadyScaled = true)
        }

        val dotR = 3.6f * d
        for (i in state.walkersX.indices) {
            val x = cx + (state.walkersX[i] * pxPerUnit).toFloat()
            val y = cy + (state.walkersY[i] * pxPerUnit).toFloat()
            if (hypot(x - cx, y - cy) <= dishR * 1.15f) {
                if (pal.illustrated) scope.drawShadedBall(Offset(x, y), dotR, pal.primary, alreadyScaled = true)
                else scope.drawCircle(pal.primary, dotR * 0.85f, Offset(x, y))
            }
        }
        scope.drawCanvasTag("r_rms = ${fmt(rms, 1)} | N = ${state.steps}", 12f * d, 20f * d, pal.secondary, pal)
    }

    override fun getReadouts(state: WalkState, params: ParamsMap): List<ReadoutItem> {
        val rms = sqrt(state.walkersX.indices.sumOf { state.walkersX[it].pow(2) + state.walkersY[it].pow(2) } / state.walkersX.size)
        return listOf(
            ReadoutItem("r_rms", fmt(rms, 2), "", 1),
            ReadoutItem("Adım N", "${state.steps}", "", 2)
        )
    }
}

// 56. Percolation Theory (Porous Filter Bed)
class PercolationState(val n: Int = 24, val open: BooleanArray = BooleanArray(24 * 24), val wet: BooleanArray = BooleanArray(24 * 24), var percolates: Boolean = false)

val percolationTheorySpec = object : ExperimentSpec<PercolationState> {
    override val controls = listOf(
        ControlDef.Slider("p", "Doluluk Olasılığı (p)", 0.1, 0.9, 0.02, "")
    )
    override val defaultParams = mapOf("p" to 0.60)
    override val autoStart = false
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Kritik Eşik (2D Kare)", "p_c ≈ 0.5927")
    )
    override val theoryTr = "2D kare örgüde hücrelerin açık olma olasılığı p_c ≈ 0.593 eşiğini geçtiğinde üstten alta kesintisiz geçiş yolu oluşur."
    override val theoryEn = "On a 2D square lattice, a spanning cluster emerges abruptly above the percolation threshold p_c ≈ 0.5927."

    override fun initState(params: ParamsMap): PercolationState {
        val p = params.num("p", 0.60)
        val st = PercolationState()
        val n = st.n
        val rng = Random(System.nanoTime().toInt())
        for (i in st.open.indices) st.open[i] = rng.nextDouble() < p
        val q = ArrayDeque<Int>()
        for (x in 0 until n) {
            if (st.open[x]) { st.wet[x] = true; q.add(x) }
        }
        while (q.isNotEmpty()) {
            val cur = q.removeFirst()
            val x = cur % n; val y = cur / n
            if (y == n - 1) st.percolates = true
            listOf(x + 1 to y, x - 1 to y, x to y + 1, x to y - 1).forEach { (nx, ny) ->
                if (nx in 0 until n && ny in 0 until n) {
                    val ni = ny * n + nx
                    if (st.open[ni] && !st.wet[ni]) { st.wet[ni] = true; q.add(ni) }
                }
            }
        }
        return st
    }

    override fun step(state: PercolationState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: PercolationState, params: ParamsMap, pal: CanvasPalette) {
        val d = scope.dpPx
        val p = params.num("p", 0.60)
        if (pal.illustrated) scope.drawLabBenchBackdrop(pal, h * 0.90f) else scope.drawGrid(pal)

        val n = state.n
        val pad = if (pal.illustrated) 30f * d else 22f * d
        val side = (min(w, h) - pad * 2f).coerceAtLeast(80f * d)
        val ox = (w - side) / 2f
        val oy = (h - side) / 2f + (if (pal.illustrated) 4f * d else 2f * d)
        val cw = side / n
        val gap = (0.45f * d).coerceAtMost(cw * 0.14f)

        if (pal.illustrated) {
            // Top liquid reservoir tank feeding porous bed
            scope.drawRoundRect(pal.primary.copy(alpha = 0.55f), Offset(ox, oy - 12f * d), Size(side, 12f * d), CornerRadius(3f * d, 3f * d))
            scope.drawRect(SceneMaterials.glassBorder(pal.isDark), Offset(ox, oy - 12f * d), Size(side, 12f * d), style = Stroke(1.5f * d))
            // Bottom drain collector trough (fills green if percolates!)
            val outCol = if (state.percolates) pal.primary.copy(alpha = 0.72f) else pal.surface.copy(alpha = 0.55f)
            scope.drawRoundRect(outCol, Offset(ox + side * 0.15f, oy + side), Size(side * 0.70f, 9f * d), CornerRadius(3f * d, 3f * d))
            scope.drawRoundRect(SceneMaterials.steelHighlight(pal.isDark), Offset(ox + side * 0.15f, oy + side), Size(side * 0.70f, 9f * d), CornerRadius(3f * d, 3f * d), style = Stroke(1.4f * d))
        }

        for (y in 0 until n) {
            for (x in 0 until n) {
                val i = y * n + x
                val col = when {
                    state.wet[i] -> pal.primary
                    state.open[i] -> if (pal.illustrated) SceneMaterials.earthBody(pal.isDark).copy(alpha = 0.42f) else pal.surface
                    else -> if (pal.illustrated) SceneMaterials.earthDeep(pal.isDark) else pal.bg
                }
                scope.drawRect(col, Offset(ox + x * cw, oy + y * cw), Size(cw - gap, cw - gap))
            }
        }
        scope.drawRect(
            if (pal.illustrated) SceneMaterials.steelHighlight(pal.isDark) else pal.axis,
            Offset(ox, oy),
            Size(side, side),
            style = Stroke(if (pal.illustrated) 2.6f * d else 1.8f * d)
        )
        scope.drawCanvasTag(
            "p=${fmt(p, 2)} (pc≈0.59) | ${if (state.percolates) "SIZMA VAR" else "TIKALI"}",
            ox + side * 0.5f,
            16f * d,
            if (state.percolates) pal.primary else pal.amber,
            pal,
            Paint.Align.CENTER
        )
    }

    override fun getReadouts(state: PercolationState, params: ParamsMap) = listOf(
        ReadoutItem("p", fmt(params.num("p", 0.60), 2), "", 1),
        ReadoutItem("Geçiş", if (state.percolates) "VAR" else "YOK", "", if (state.percolates) 1 else 4)
    )
}
