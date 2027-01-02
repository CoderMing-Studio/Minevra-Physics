package com.minevra.physics.experiments.part2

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
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "FERROMAGNETIC DOMAINS") else scope.drawGrid(pal)
        val n = state.n
        val side = min(w, h) - (if (pal.illustrated) 54f else 28f)
        val ox = (w - side) / 2f; val oy = (h - side) / 2f + (if (pal.illustrated) 8f else 0f)
        val cw = side / n
        for (y in 0 until n) {
            for (x in 0 until n) {
                val up = state.spins[y * n + x] > 0
                val col = if (pal.illustrated) {
                    if (up) pal.primary else pal.secondary.copy(alpha = 0.28f)
                } else {
                    if (up) pal.primary else pal.surface
                }
                scope.drawRect(col, Offset(ox + x * cw, oy + y * cw), Size(cw - 0.6f, cw - 0.6f))
            }
        }
        if (pal.illustrated) {
            scope.drawRoundRect(SceneMaterials.steelHighlight(pal.isDark), Offset(ox - 3f, oy - 3f), Size(side + 6f, side + 6f), CornerRadius(5f, 5f), style = Stroke(3.5f))
        } else {
            scope.drawRect(pal.axis, Offset(ox, oy), Size(side, side), style = Stroke(2f))
        }
    }

    override fun getReadouts(state: IsingState, params: ParamsMap): List<ReadoutItem> {
        val mag = state.spins.sum().toDouble() / state.spins.size
        return listOf(
            ReadoutItem("Mıknatıslanma", fmt(mag, 3), "", 1),
            ReadoutItem("T / T_c", fmt(params.num("temp", 0.95), 2), "", 2)
        )
    }
}

// 53. Lennard-Jones Molecular Dynamics (Thermal Cell + Bonds)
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
        val side = min(w, h) - (if (pal.illustrated) 54f else 32f)
        val ox = (w - side) / 2f; val oy = (h - side) / 2f
        val temp = params.num("temp", 0.7)

        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, oy + side + 16f)
            scope.drawThermalPlate(ox + 12f, oy + side + 5f, side - 24f, 12f, hot = temp >= 0.7, pal = pal)
            scope.drawRoundRect(pal.bg.copy(alpha = 0.85f), Offset(ox, oy), Size(side, side), CornerRadius(6f, 6f))
            scope.drawRoundRect(SceneMaterials.steelHighlight(pal.isDark), Offset(ox, oy), Size(side, side), CornerRadius(6f, 6f), style = Stroke(3.5f))
            // Van der Waals attraction bonds between close neighbors
            for (i in state.atoms.indices) {
                for (j in i + 1 until state.atoms.size) {
                    val a = state.atoms[i]; val b = state.atoms[j]
                    val dist = hypot(a.x - b.x, a.y - b.y)
                    if (dist < 1.65) {
                        scope.drawLine(
                            pal.secondary.copy(alpha = ((1.65 - dist) * 0.55).toFloat()),
                            Offset(ox + (a.x / 8.5 * side).toFloat(), oy + (a.y / 8.5 * side).toFloat()),
                            Offset(ox + (b.x / 8.5 * side).toFloat(), oy + (b.y / 8.5 * side).toFloat()),
                            1.8f
                        )
                    }
                }
            }
        } else {
            scope.drawGrid(pal)
            scope.drawRect(pal.axis, Offset(ox, oy), Size(side, side), style = Stroke(2f))
        }

        state.atoms.forEach { a ->
            val sx = ox + (a.x / 8.5 * side).toFloat()
            val sy = oy + (a.y / 8.5 * side).toFloat()
            if (pal.illustrated) scope.drawShadedBall(Offset(sx, sy), 9.5f, if (temp > 1.3) pal.amber else pal.primary)
            else scope.drawCircle(pal.primary, 9f, Offset(sx, sy))
        }
    }

    override fun getReadouts(state: LjState, params: ParamsMap): List<ReadoutItem> {
        val ke = state.atoms.sumOf { 0.5 * (it.vx * it.vx + it.vy * it.vy) } / state.atoms.size.coerceAtLeast(1)
        return listOf(
            ReadoutItem("T*", fmt(ke, 2), "", 1),
            ReadoutItem("Atom", "${state.atoms.size}", "", 2)
        )
    }
}

// 54. Quantum Statistics (MB / FD / BE)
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
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "QUANTUM OCCUPANCY f(E)") else scope.drawGrid(pal)
        val kT = params.num("kT", 0.5)
        val mu = params.num("mu", 1.2)
        val padL = 40f; val padB = h - 36f; val pw = w - 64f; val ph = h - 78f
        scope.drawLine(pal.axis, Offset(padL, 38f), Offset(padL, padB), 1.5f)
        scope.drawLine(pal.axis, Offset(padL, padB), Offset(padL + pw, padB), 1.5f)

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
        if (pal.illustrated) {
            scope.drawPath(fFd, pal.primary.copy(alpha = 0.16f))
            val muX = padL + ((mu / 4.0) * pw).toFloat().coerceIn(0f, pw)
            scope.drawDashedLine(Offset(muX, 38f), Offset(muX, padB), pal.muted)
        }
        scope.drawPath(pFd, pal.primary, style = Stroke(2.8f))
        scope.drawPath(pBe, pal.secondary, style = Stroke(2.5f))
        scope.drawPath(pMb, pal.amber, style = Stroke(2f))
        scope.drawLabel("FD", 54f, 52f, pal.primary, 20f)
        scope.drawLabel("BE", 94f, 52f, pal.secondary, 20f)
        scope.drawLabel("MB", 134f, 52f, pal.amber, 20f)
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
        val cx = w / 2f; val cy = h / 2f
        val dishR = min(w, h) * 0.44f
        if (pal.illustrated) {
            scope.drawLabBenchBackdrop(pal, h * 0.94f)
            // Glass microscope petri dish with fluid medium inside
            scope.drawCircle(SceneMaterials.waterTop(pal.isDark).copy(alpha = 0.22f), dishR, Offset(cx, cy))
            scope.drawCircle(SceneMaterials.glassBorder(pal.isDark), dishR, Offset(cx, cy), style = Stroke(4f))
            scope.drawCircle(pal.muted.copy(alpha = 0.25f), dishR * 0.5f, Offset(cx, cy), style = Stroke(1f))
        } else {
            scope.drawGrid(pal)
        }
        val rms = sqrt(state.walkersX.indices.sumOf { state.walkersX[it].pow(2) + state.walkersY[it].pow(2) } / state.walkersX.size)
        scope.drawCircle(pal.secondary.copy(alpha = 0.55f), (rms * 4.0).toFloat().coerceAtMost(dishR), Offset(cx, cy), style = Stroke(2.2f))
        for (i in state.walkersX.indices) {
            val x = cx + (state.walkersX[i] * 4.0).toFloat()
            val y = cy + (state.walkersY[i] * 4.0).toFloat()
            if (pal.illustrated) scope.drawShadedBall(Offset(x, y), 5f, pal.primary)
            else scope.drawCircle(pal.primary, 4.5f, Offset(x, y))
        }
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
        if (pal.illustrated) scope.drawLabBenchBackdrop(pal, h * 0.92f) else scope.drawGrid(pal)
        val n = state.n
        val side = min(w, h) - (if (pal.illustrated) 52f else 28f)
        val ox = (w - side) / 2f; val oy = (h - side) / 2f + (if (pal.illustrated) 8f else 0f)
        val cw = side / n

        if (pal.illustrated) {
            // Top liquid feed basin
            scope.drawRect(pal.primary.copy(alpha = 0.45f), Offset(ox, oy - 12f), Size(side, 12f))
        }
        for (y in 0 until n) {
            for (x in 0 until n) {
                val i = y * n + x
                val col = when {
                    state.wet[i] -> pal.primary
                    state.open[i] -> if (pal.illustrated) SceneMaterials.earthBody(pal.isDark).copy(alpha = 0.35f) else pal.surface
                    else -> if (pal.illustrated) SceneMaterials.earthDeep(pal.isDark) else pal.bg
                }
                scope.drawRect(col, Offset(ox + x * cw, oy + y * cw), Size(cw - 0.8f, cw - 0.8f))
            }
        }
        scope.drawRect(if (pal.illustrated) SceneMaterials.steelHighlight(pal.isDark) else pal.axis, Offset(ox, oy), Size(side, side), style = Stroke(if (pal.illustrated) 3f else 2f))
    }

    override fun getReadouts(state: PercolationState, params: ParamsMap) = listOf(
        ReadoutItem("p", fmt(params.num("p", 0.60), 2), "", 1),
        ReadoutItem("Geçiş", if (state.percolates) "VAR" else "YOK", "", if (state.percolates) 1 else 4)
    )
}
