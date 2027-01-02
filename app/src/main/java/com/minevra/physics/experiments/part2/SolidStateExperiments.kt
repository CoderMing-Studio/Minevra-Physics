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

// 61. Kronig-Penney Band Structure (Split 1D Crystal Lattice + Band Gap Plot)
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
        val d = scope.dpPx
        val pVal = params.num("p", 3.5)
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "CRYSTAL LATTICE & BANDS") else scope.drawGrid(pal)

        val padL = 24f * d
        val pw = (w - padL * 2f).coerceAtLeast(60f * d)

        if (pal.illustrated) {
            // Top physical 1D crystal ion chain with periodic potential barriers scaling with P
            val chainY = h * 0.23f
            val baseWallY = chainY + 14f * d
            val barrierH = (8f + pVal.toFloat() * 2.2f) * d
            scope.drawLine(SceneMaterials.steelHighlight(pal.isDark).copy(alpha = 0.65f), Offset(padL, baseWallY), Offset(padL + pw, baseWallY), 2f * d)
            val ions = 7
            val stepX = pw / ions
            for (i in 0 until ions) {
                val ix = padL + (i + 0.5f) * stepX
                // Periodic potential barrier pillar between ions
                val bx = padL + i * stepX
                scope.drawRect(pal.amber.copy(alpha = 0.35f), Offset(bx - 3f * d, baseWallY - barrierH), Size(6f * d, barrierH))
                scope.drawRect(pal.amber, Offset(bx - 3f * d, baseWallY - barrierH), Size(6f * d, barrierH), style = Stroke(1.2f * d))
                // Ion core sphere (+)
                scope.drawShadedBall(Offset(ix, chainY), 6.5f * d, SceneMaterials.brassFill(pal.isDark), alreadyScaled = true)
                scope.drawLabel("+", ix, chainY + 3f * d, Color.Black, 9f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
            }
            // Bloch electron wave undulating through crystal
            val bloch = Path()
            for (s in 0..90) {
                val frac = s / 90f
                val bx = padL + frac * pw
                val by = chainY - 12f * d - sin(frac * 2 * PI * ions).toFloat() * (4f * d) * cos(frac * PI * 2).toFloat()
                if (s == 0) bloch.moveTo(bx, by) else bloch.lineTo(bx, by)
            }
            scope.drawPath(bloch, pal.primary.copy(alpha = 0.85f), style = Stroke(1.6f * d))
        }

        val plotTop = if (pal.illustrated) h * 0.42f else 24f * d
        val plotBot = h - 28f * d
        val cy = (plotTop + plotBot) * 0.5f
        val scY = (plotBot - plotTop) * 0.22f

        // Allowed [-1, +1] corridor
        scope.drawRect(pal.primary.copy(alpha = 0.14f), Offset(padL, cy - scY), Size(pw, 2 * scY))
        scope.drawDashedLine(Offset(padL, cy - scY), Offset(padL + pw, cy - scY), pal.primary, 1.3f * d, 5f * d, 4f * d, alreadyScaled = true)
        scope.drawDashedLine(Offset(padL, cy + scY), Offset(padL + pw, cy + scY), pal.primary, 1.3f * d, 5f * d, 4f * d, alreadyScaled = true)
        scope.drawLine(pal.axis, Offset(padL, cy), Offset(padL + pw, cy), 1.3f * d)
        scope.drawLabel("+1", padL - 4f * d, cy - scY + 3f * d, pal.primary, 9f * d, Paint.Align.RIGHT, mono = true, alreadyScaled = true)
        scope.drawLabel("-1", padL - 4f * d, cy + scY + 3f * d, pal.primary, 9f * d, Paint.Align.RIGHT, mono = true, alreadyScaled = true)

        val path = Path()
        val n = 180
        val stripY = h - 18f * d
        for (i in 1..n) {
            val x = (i.toDouble() / n) * 4 * PI
            val fx = pVal * sin(x) / x + cos(x)
            val px = padL + (i.toFloat() / n) * pw
            val py = (cy - (fx * scY).toFloat()).coerceIn(plotTop, plotBot)
            if (abs(fx) <= 1.0) {
                scope.drawLine(pal.primary, Offset(px, stripY - 4f * d), Offset(px, stripY + 4f * d), (pw / n) + 1f)
            }
            if (i == 1) path.moveTo(px, py) else path.lineTo(px, py)
        }
        scope.drawPath(path, pal.secondary, style = Stroke(2.4f * d))
        scope.drawCanvasTag("İzinli Bantlar (|f| ≤ 1)", padL, stripY - 12f * d, pal.primary, pal)
        scope.drawCanvasTag("P = ${fmt(pVal, 1)}", padL + pw, plotTop + 10f * d, pal.amber, pal, Paint.Align.RIGHT)
    }

    override fun getReadouts(state: KronigState, params: ParamsMap) = listOf(
        ReadoutItem("P", fmt(params.num("p", 3.5), 1), "", 1),
        ReadoutItem("Bant Aralığı", if (params.num("p", 3.5) > 5.0) "Geniş" else "Dar", "", 2)
    )
}

// 62. Bravais Lattices & Brillouin Zones (3D Metallic Crystal Unit Cell)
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
        val d = scope.dpPx
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "3D CRYSTAL UNIT CELL") else scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f + 4f * d; val sc = min(w, h) * 0.27f
        val corners = listOf(
            Vec3(-1.0, -1.0, -1.0), Vec3(1.0, -1.0, -1.0), Vec3(1.0, 1.0, -1.0), Vec3(-1.0, 1.0, -1.0),
            Vec3(-1.0, -1.0, 1.0), Vec3(1.0, -1.0, 1.0), Vec3(1.0, 1.0, 1.0), Vec3(-1.0, 1.0, 1.0)
        )
        val edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 0, 4 to 5, 5 to 6, 6 to 7, 7 to 4, 0 to 4, 1 to 5, 2 to 6, 3 to 7)
        val proj = corners.map { project3D(it, state.yaw, state.pitch, cx, cy, sc) }
        edges.forEach { (a, b) ->
            val avgDepth = (proj[a].depth + proj[b].depth) * 0.5
            val alpha = if (avgDepth > 0) 0.45f else 0.92f
            scope.drawLine(
                (if (pal.illustrated) SceneMaterials.steelHighlight(pal.isDark) else pal.axis).copy(alpha = alpha),
                Offset(proj[a].x, proj[a].y),
                Offset(proj[b].x, proj[b].y),
                (if (pal.illustrated) 2.2f else 1.8f) * d
            )
        }

        // Depth-sort all atoms (corners + BCC/FCC interior atoms) so front atoms occlude back atoms cleanly!
        data class AtomDraw(val p: ProjectedPoint, val rad: Float, val col: Color)
        val atoms = mutableListOf<AtomDraw>()
        proj.forEach { atoms.add(AtomDraw(it, 8.5f * d, pal.primary)) }

        val type = params.str("type", "fcc")
        if (type == "bcc") {
            val c = project3D(Vec3(0.0, 0.0, 0.0), state.yaw, state.pitch, cx, cy, sc)
            atoms.add(AtomDraw(c, 10.5f * d, pal.secondary))
        } else if (type == "fcc") {
            listOf(
                Vec3(1.0, 0.0, 0.0), Vec3(-1.0, 0.0, 0.0),
                Vec3(0.0, 1.0, 0.0), Vec3(0.0, -1.0, 0.0),
                Vec3(0.0, 0.0, 1.0), Vec3(0.0, 0.0, -1.0)
            ).forEach { f ->
                atoms.add(AtomDraw(project3D(f, state.yaw, state.pitch, cx, cy, sc), 8.2f * d, pal.secondary))
            }
        }

        atoms.sortedByDescending { it.p.depth }.forEach { a ->
            if (pal.illustrated) {
                scope.drawShadedBall(Offset(a.p.x, a.p.y), a.rad, a.col, alreadyScaled = true)
            } else {
                scope.drawCircle(a.col.copy(alpha = 0.28f), a.rad, Offset(a.p.x, a.p.y))
                scope.drawCircle(a.col, a.rad, Offset(a.p.x, a.p.y), style = Stroke(1.8f * d))
            }
        }

        val pack = when (type) { "sc" -> "52%"; "bcc" -> "68%"; else -> "74%" }
        scope.drawCanvasTag("${type.uppercase()} | Paketleme: $pack", w - 12f * d, 20f * d, pal.primary, pal, Paint.Align.RIGHT)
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

// 63. p-n Junction (Semiconductor Wafer Die with Copper Terminals & Charge Carriers)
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
        val d = scope.dpPx
        if (pal.illustrated) scope.drawLabBenchBackdrop(pal, h * 0.86f) else scope.drawGrid(pal)
        val v = params.num("vBias", 0.4)
        val cx = w / 2f
        val leftX = 28f * d; val rightX = w - 28f * d
        val depW = (sqrt((0.9 - v).coerceAtLeast(0.05)) * (rightX - leftX) * 0.16).toFloat().coerceIn(8f * d, (rightX - leftX) * 0.34f)
        val topY = h * 0.25f; val boxH = h * 0.48f

        scope.drawRect(pal.primary.copy(alpha = 0.16f), Offset(leftX, topY), Size((cx - depW - leftX).coerceAtLeast(4f * d), boxH))
        scope.drawRect(pal.secondary.copy(alpha = 0.16f), Offset(cx + depW, topY), Size((rightX - (cx + depW)).coerceAtLeast(4f * d), boxH))
        scope.drawRect(pal.amber.copy(alpha = 0.22f), Offset(cx - depW, topY), Size(depW * 2, boxH))

        // Depletion boundary dashed lines
        scope.drawDashedLine(Offset(cx - depW, topY), Offset(cx - depW, topY + boxH), pal.amber, 1.4f * d, 5f * d, 4f * d, alreadyScaled = true)
        scope.drawDashedLine(Offset(cx + depW, topY), Offset(cx + depW, topY + boxH), pal.amber, 1.4f * d, 5f * d, 4f * d, alreadyScaled = true)

        if (pal.illustrated) {
            // Copper metal terminal leads on left & right of diode wafer
            scope.drawRoundRect(SceneMaterials.copperFill(pal.isDark), Offset(leftX - 14f * d, topY + 6f * d), Size(14f * d, boxH - 12f * d), CornerRadius(3f * d, 3f * d))
            scope.drawRoundRect(SceneMaterials.copperFill(pal.isDark), Offset(rightX, topY + 6f * d), Size(14f * d, boxH - 12f * d), CornerRadius(3f * d, 3f * d))
            // P-type holes (hollow rings) and N-type electrons (shaded spheres)
            val pSpan = (cx - depW - leftX - 12f * d).coerceAtLeast(8f * d)
            val nSpan = (rightX - (cx + depW) - 12f * d).coerceAtLeast(8f * d)
            for (r in 0..2) for (c in 0..2) {
                val hx = leftX + 6f * d + pSpan * (c + 0.5f) / 3f
                val hy = topY + boxH * (r + 0.5f) / 3f
                scope.drawCircle(pal.primary, 4.5f * d, Offset(hx, hy), style = Stroke(1.8f * d))
                val ex = cx + depW + 6f * d + nSpan * (c + 0.5f) / 3f
                scope.drawShadedBall(Offset(ex, hy), 4.5f * d, pal.secondary, alreadyScaled = true)
            }
            scope.drawRect(SceneMaterials.steelHighlight(pal.isDark), Offset(leftX, topY), Size(rightX - leftX, boxH), style = Stroke(2.2f * d))
        } else {
            scope.drawRect(pal.axis, Offset(leftX, topY), Size(rightX - leftX, boxH), style = Stroke(1.8f * d))
            // Schematic +/- polarity markers
            scope.drawLabel(if (v >= 0) "+" else "-", leftX - 12f * d, topY + boxH * 0.5f + 4f * d, pal.primary, 13f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
            scope.drawLabel(if (v >= 0) "-" else "+", rightX + 12f * d, topY + boxH * 0.5f + 4f * d, pal.secondary, 13f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
        }

        // Built-in electric field arrow inside depletion zone (n -> p)
        val eY = topY + boxH * 0.5f
        if (depW > 14f * d) {
            scope.drawArrow(Offset(cx + depW * 0.72f, eY), Offset(cx - depW * 0.72f, eY), pal.amber, 2f * d, 6.5f * d, alreadyScaled = true)
            scope.drawLabel("E_iç", cx, eY - 8f * d, pal.amber, 9.5f * d, Paint.Align.CENTER, mono = true, alreadyScaled = true)
        }

        scope.drawCanvasTag("p-tipi (○)", leftX + 2f * d, topY - 12f * d, pal.primary, pal)
        scope.drawCanvasTag("n-tipi (●)", rightX - 2f * d, topY - 12f * d, pal.secondary, pal, Paint.Align.RIGHT)
        scope.drawCanvasTag("Tükenme (W)", cx, topY + boxH + 16f * d, pal.amber, pal, Paint.Align.CENTER)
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
