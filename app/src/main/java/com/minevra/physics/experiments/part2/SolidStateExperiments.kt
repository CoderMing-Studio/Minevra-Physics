package com.minevra.physics.experiments.part2

import android.graphics.Paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.minevra.physics.model.*
import com.minevra.physics.ui.*
import kotlin.math.*

// 61. Kronig-Penney Band Structure
class KronigState(var dummy: Int = 0)

val kronigPenneySpec = object : ExperimentSpec<KronigState> {
    override val controls = listOf(
        ControlDef.Slider("p", "Bariyer Gücü (P)", 0.5, 10.0, 0.5, "")
    )
    override val defaultParams = mapOf("p" to 3.5)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Kronig-Penney", "P · sin(αa)/(αa) + cos(αa) = cos(ka)")
    )
    override val theoryTr = "Periyodik kristal potansiyelinde |f(αa)| ≤ 1 olan enerji aralıkları izinli bantları, dışındakiler yasak enerji bantlarını (band gap) oluşturur."
    override val theoryEn = "Periodic crystal potentials permit electron energies only where |P sin(αa)/(αa) + cos(αa)| ≤ 1, opening band gaps."

    override fun initState(params: ParamsMap) = KronigState()
    override fun step(state: KronigState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: KronigState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val pVal = params.num("p", 3.5)
        val cy = h / 2f; val scY = h * 0.14f
        val padL = 32f; val pw = w - 64f

        // Allowed band strip [-1, 1]
        scope.drawRect(pal.primary.copy(alpha = 0.12f), Offset(padL, cy - scY), Size(pw, 2 * scY))
        scope.drawDashedLine(Offset(padL, cy - scY), Offset(padL + pw, cy - scY), pal.primary)
        scope.drawDashedLine(Offset(padL, cy + scY), Offset(padL + pw, cy + scY), pal.primary)

        val path = Path()
        val n = 160
        for (i in 1..n) {
            val x = (i.toDouble() / n) * 4 * PI
            val fx = pVal * sin(x) / x + cos(x)
            val px = padL + (i.toFloat() / n) * pw
            val py = (cy - (fx * scY).toFloat()).coerceIn(14f, h - 14f)
            if (i == 1) path.moveTo(px, py) else path.lineTo(px, py)
        }
        scope.drawPath(path, pal.secondary, style = Stroke(2.5f))
    }

    override fun getReadouts(state: KronigState, params: ParamsMap) = listOf(
        ReadoutItem("P", fmt(params.num("p", 3.5), 1), "", 1),
        ReadoutItem("Bant Aralığı", if (params.num("p", 3.5) > 5.0) "Geniş" else "Dar", "", 2)
    )
}

// 62. Bravais Lattices & Brillouin Zones (3D Interactive)
class BravaisState(var yaw: Double = 0.55, var pitch: Double = 0.35)

val bravaisBrillouinSpec = object : ExperimentSpec<BravaisState> {
    override val controls = listOf(
        ControlDef.Select("type", "Kübik Örgü", listOf("sc" to "Basit (SC)", "bcc" to "Hacim Merkezli (BCC)", "fcc" to "Yüzey Merkezli (FCC)"))
    )
    override val defaultParams = mapOf("type" to "fcc")
    override val formulas = listOf(
        FormulaItem("Paketleme Oranı", "SC: 52%,  BCC: 68%,  FCC: 74%")
    )
    override val theoryTr = "Kübik Bravais örgüleri kristal atomlarının 3D periyodik dizilimini tanımlar. 3D döndürmek için sürükleyin."
    override val theoryEn = "Cubic Bravais lattices (SC, BCC, FCC) define 3D crystal periodicity and packing efficiency. Drag to rotate in 3D."

    override fun initState(params: ParamsMap) = BravaisState()
    override fun step(state: BravaisState, params: ParamsMap, dt: Double) { state.yaw += dt * 0.45 }
    override fun onDrag(dx: Float, dy: Float, x: Float, y: Float, w: Float, h: Float, state: BravaisState, params: ParamsMap) {
        state.yaw += dx * 0.008; state.pitch = (state.pitch + dy * 0.008).coerceIn(-1.2, 1.2)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: BravaisState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.28f
        val corners = listOf(
            Vec3(-1.0, -1.0, -1.0), Vec3(1.0, -1.0, -1.0), Vec3(1.0, 1.0, -1.0), Vec3(-1.0, 1.0, -1.0),
            Vec3(-1.0, -1.0, 1.0), Vec3(1.0, -1.0, 1.0), Vec3(1.0, 1.0, 1.0), Vec3(-1.0, 1.0, 1.0)
        )
        val edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 0, 4 to 5, 5 to 6, 6 to 7, 7 to 4, 0 to 4, 1 to 5, 2 to 6, 3 to 7)
        val proj = corners.map { project3D(it, state.yaw, state.pitch, cx, cy, sc) }
        edges.forEach { (a, b) ->
            scope.drawLine(pal.axis, Offset(proj[a].x, proj[a].y), Offset(proj[b].x, proj[b].y), 2f)
        }
        proj.forEach { p -> scope.drawCircle(pal.primary, 9f, Offset(p.x, p.y)) }

        val type = params.str("type", "fcc")
        if (type == "bcc") {
            val c = project3D(Vec3(0.0, 0.0, 0.0), state.yaw, state.pitch, cx, cy, sc)
            scope.drawCircle(pal.secondary, 11f, Offset(c.x, c.y))
        } else if (type == "fcc") {
            listOf(
                Vec3(1.0, 0.0, 0.0), Vec3(-1.0, 0.0, 0.0),
                Vec3(0.0, 1.0, 0.0), Vec3(0.0, -1.0, 0.0),
                Vec3(0.0, 0.0, 1.0), Vec3(0.0, 0.0, -1.0)
            ).forEach { f ->
                val p = project3D(f, state.yaw, state.pitch, cx, cy, sc)
                scope.drawCircle(pal.secondary, 9f, Offset(p.x, p.y))
            }
        }
    }

    override fun getReadouts(state: BravaisState, params: ParamsMap): List<ReadoutItem> {
        val t = params.str("type", "fcc")
        return listOf(
            ReadoutItem("Örgü", t.uppercase(), "", 1),
            ReadoutItem("Atom/Hücre", when (t) { "sc" -> "1"; "bcc" -> "2"; else -> "4" }, "", 2),
            ReadoutItem("Doluluk", when (t) { "sc" -> "52%"; "bcc" -> "68%"; else -> "74%" }, "", 3)
        )
    }
}

// 63. p-n Junction (Semiconductor Physics)
class PnState(var dummy: Int = 0)

val pnJunctionSpec = object : ExperimentSpec<PnState> {
    override val controls = listOf(
        ControlDef.Slider("vBias", "Polarmalama (V)", -2.0, 0.85, 0.05, "V")
    )
    override val defaultParams = mapOf("vBias" to 0.4)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Shockley Diyot Denklemi", "I = I_s (e^(qV / kT) - 1)")
    )
    override val theoryTr = "İleri polarma (V > 0) tükenme bölgesini daraltır ve akım üstel olarak artar; ters polarma bariyeri genişletir."
    override val theoryEn = "Forward bias narrows the depletion zone and drives exponential current; reverse bias widens the barrier."

    override fun initState(params: ParamsMap) = PnState()
    override fun step(state: PnState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: PnState, params: ParamsMap, pal: CanvasPalette) {
        scope.drawGrid(pal)
        val v = params.num("vBias", 0.4)
        val cx = w / 2f
        val depW = (sqrt((0.9 - v).coerceAtLeast(0.05)) * w * 0.14).toFloat()

        scope.drawRect(pal.primary.copy(alpha = 0.14f), Offset(24f, h * 0.22f), Size(cx - depW - 24f, h * 0.56f))
        scope.drawRect(pal.secondary.copy(alpha = 0.14f), Offset(cx + depW, h * 0.22f), Size(w - 24f - (cx + depW), h * 0.56f))
        scope.drawRect(pal.amber.copy(alpha = 0.18f), Offset(cx - depW, h * 0.22f), Size(depW * 2, h * 0.56f))
        scope.drawRect(pal.axis, Offset(24f, h * 0.22f), Size(w - 48f, h * 0.56f), style = Stroke(2f))
        scope.drawLabel("p-tipi", w * 0.18f, h * 0.52f, pal.primary, 24f, Paint.Align.CENTER)
        scope.drawLabel("n-tipi", w * 0.82f, h * 0.52f, pal.secondary, 24f, Paint.Align.CENTER)
        scope.drawLabel("Tükenme Bölgesi", cx, h * 0.16f, pal.amber, 22f, Paint.Align.CENTER)
    }

    override fun getReadouts(state: PnState, params: ParamsMap): List<ReadoutItem> {
        val v = params.num("vBias", 0.4)
        val curr = 1e-6 * (exp((v / 0.05).coerceIn(-40.0, 22.0)) - 1.0)
        return listOf(
            ReadoutItem("V", fmt(v, 2), "V", 1),
            ReadoutItem("I", fmt(curr, 3), "mA", 2),
            ReadoutItem("Durum", if (v > 0.5) "İletim" else if (v < 0) "Ters" else "Eşik Altı", "", 3)
        )
    }
}
