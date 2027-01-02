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

// 38. 2D Laplace & Poisson Solver (Electrode Plate Chamber)
class LaplaceState(val n: Int = 24, val grid: DoubleArray = DoubleArray(24 * 24))

val laplacePoisson2DSpec = object : ExperimentSpec<LaplaceState> {
    override val controls = listOf(
        ControlDef.Slider("vTop", "Üst Sınır (V)", -10.0, 10.0, 1.0, "V"),
        ControlDef.Slider("rho", "Merkez Yük (ρ)", -5.0, 5.0, 0.5, "")
    )
    override val defaultParams = mapOf("vTop" to 10.0, "rho" to 0.0)
    override val formulas = listOf(
        FormulaItem("Poisson Denklemi", "∇²V = -ρ / ε₀")
    )
    override val theoryTr = "Sonlu farklar gevşeme (relaxation) yöntemiyle 2D potansiyel haritası ∇²V = -ρ/ε₀ sınır koşullarından çözülür."
    override val theoryEn = "Finite-difference relaxation iteratively solves ∇²V = -ρ/ε₀ for the 2D electrostatic potential."

    override fun initState(params: ParamsMap) = LaplaceState()

    override fun step(state: LaplaceState, params: ParamsMap, dt: Double) {
        val n = state.n
        val vTop = params.num("vTop", 10.0)
        val rho = params.num("rho", 0.0)
        for (i in 0 until n) {
            state.grid[i] = vTop
            state.grid[(n - 1) * n + i] = 0.0
            state.grid[i * n] = 0.0
            state.grid[i * n + (n - 1)] = 0.0
        }
        repeat(6) {
            for (y in 1 until n - 1) {
                for (x in 1 until n - 1) {
                    val src = if (x == n / 2 && y == n / 2) rho * 2.5 else 0.0
                    state.grid[y * n + x] = 0.25 * (
                        state.grid[(y - 1) * n + x] + state.grid[(y + 1) * n + x] +
                            state.grid[y * n + x - 1] + state.grid[y * n + x + 1] + src
                        )
                }
            }
        }
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: LaplaceState, params: ParamsMap, pal: CanvasPalette) {
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "POISSON SOLVER") else scope.drawGrid(pal)
        val n = state.n
        val side = min(w, h) - (if (pal.illustrated) 52f else 32f)
        val ox = (w - side) / 2f; val oy = (h - side) / 2f + (if (pal.illustrated) 8f else 0f)
        val cw = side / n
        for (y in 0 until n) {
            for (x in 0 until n) {
                val v = (state.grid[y * n + x] + 10.0) / 20.0
                scope.drawRect(heatColor(v), Offset(ox + x * cw, oy + y * cw), Size(cw + 0.5f, cw + 0.5f))
            }
        }
        if (pal.illustrated) {
            // Copper energized top plate + grounded steel side/bottom walls
            scope.drawRect(SceneMaterials.copperFill(pal.isDark), Offset(ox - 4f, oy - 7f), Size(side + 8f, 7f))
            scope.drawRect(SceneMaterials.steelFill(pal.isDark), Offset(ox - 6f, oy), Size(6f, side))
            scope.drawRect(SceneMaterials.steelFill(pal.isDark), Offset(ox + side, oy), Size(6f, side))
            scope.drawRect(SceneMaterials.steelFill(pal.isDark), Offset(ox - 6f, oy + side), Size(side + 12f, 6f))
        } else {
            scope.drawRect(pal.axis, Offset(ox, oy), Size(side, side), style = Stroke(2f))
        }
    }

    override fun getReadouts(state: LaplaceState, params: ParamsMap): List<ReadoutItem> {
        val mid = state.grid[(state.n / 2) * state.n + (state.n / 2)]
        return listOf(
            ReadoutItem("V_merkez", fmt(mid, 2), "V", 1),
            ReadoutItem("V_üst", fmt(params.num("vTop", 10.0), 1), "V", 2)
        )
    }
}

// 39. Method of Images (Grounded Conducting Mirror Plate)
class ImagesState(var dummy: Int = 0)

val methodOfImagesSpec = object : ExperimentSpec<ImagesState> {
    override val controls = listOf(
        ControlDef.Slider("q", "Gerçek Yük (q)", 1.0, 10.0, 0.5, "μC"),
        ControlDef.Slider("d", "Düzleme Mesafe (d)", 0.15, 0.42, 0.02, "m")
    )
    override val defaultParams = mapOf("q" to 4.0, "d" to 0.25)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Çekim Kuvveti", "F = k·q² / (4d²)"),
        FormulaItem("Yüzey Yükü", "σ(r) = -q·d / (2π(r² + d²)^(3/2))")
    )
    override val theoryTr = "Topraklanmış iletken düzlem önündeki +q yükünün elektrik alanı, düzlemin arkasındaki -q görüntü yükü ile birebir aynıdır."
    override val theoryEn = "The field of +q above a grounded conducting plane is identical in the upper half-space to +q plus an image charge -q."

    override fun initState(params: ParamsMap) = ImagesState()
    override fun step(state: ImagesState, params: ParamsMap, dt: Double) {}

    override fun render(scope: DrawScope, w: Float, h: Float, state: ImagesState, params: ParamsMap, pal: CanvasPalette) {
        val cx = w / 2f; val cy = h / 2f
        val dPx = (params.num("d", 0.25) * w).toFloat()
        val pReal = Offset(cx + dPx, cy)
        val pImg = Offset(cx - dPx, cy)

        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "CONDUCTING PLANE")
            // Shaded conductor slab on left side
            scope.drawRect(SceneMaterials.steelDark(pal.isDark).copy(alpha = 0.55f), Offset(12f, 12f), Size(cx - 12f, h - 24f))
            scope.drawRect(SceneMaterials.steelHighlight(pal.isDark), Offset(cx - 4f, 12f), Size(8f, h - 24f))
            // Ground symbol at bottom of conducting plane
            scope.drawLine(pal.muted, Offset(cx - 14f, h - 20f), Offset(cx + 14f, h - 20f), 2f)
            scope.drawLine(pal.muted, Offset(cx - 8f, h - 15f), Offset(cx + 8f, h - 15f), 2f)
        } else {
            scope.drawGrid(pal)
            scope.drawRect(pal.surface, Offset(0f, 0f), Size(cx, h))
            scope.drawLine(pal.secondary, Offset(cx, 0f), Offset(cx, h), 3.5f)
        }

        for (i in 1..6) {
            for (j in 1..7) {
                val x = cx + (w - cx) * i / 7f
                val y = h * j / 8f
                val dx1 = x - pReal.x; val dy1 = y - pReal.y
                val dx2 = x - pImg.x; val dy2 = y - pImg.y
                val r1 = (dx1 * dx1 + dy1 * dy1).coerceAtLeast(300f)
                val r2 = (dx2 * dx2 + dy2 * dy2).coerceAtLeast(300f)
                val ex = dx1 / (r1 * sqrt(r1)) - dx2 / (r2 * sqrt(r2))
                val ey = dy1 / (r1 * sqrt(r1)) - dy2 / (r2 * sqrt(r2))
                val mag = hypot(ex, ey)
                if (mag > 1e-6) {
                    val ux = (ex / mag) * 14f; val uy = (ey / mag) * 14f
                    scope.drawArrow(Offset(x - ux * 0.5f, y - uy * 0.5f), Offset(x + ux * 0.5f, y + uy * 0.5f), pal.muted, 1.5f, 5f)
                }
            }
        }
        if (pal.illustrated) scope.drawShadedBall(pReal, 15f, pal.primary) else scope.drawCircle(pal.primary, 13f, pReal)
        scope.drawCircle(pal.secondary.copy(alpha = 0.45f), 14f, pImg, style = Stroke(2.5f))
        scope.drawLabel("+q", pReal.x, pReal.y + 7f, Color.White, 21f, Paint.Align.CENTER)
        scope.drawLabel("-q", pImg.x, pImg.y + 7f, pal.secondary, 21f, Paint.Align.CENTER)
    }

    override fun getReadouts(state: ImagesState, params: ParamsMap): List<ReadoutItem> {
        val q = params.num("q", 4.0) * 1e-6
        val d = params.num("d", 0.25)
        val f = 8.988e9 * q * q / (4.0 * d * d)
        return listOf(
            ReadoutItem("F_çekim", fmt(f, 3), "N", 1),
            ReadoutItem("d", fmt(d, 2), "m", 2)
        )
    }
}

// 40. Biot-Savart & Magnetic Mirror (Copper Mirror Coils + Bottle Flux Lines)
class MirrorState(var z: Double = 0.0, var vz: Double = 1.4, var phase: Double = 0.0, val trail: MutableList<Pair<Double, Double>> = mutableListOf())

val biotSavartMirrorSpec = object : ExperimentSpec<MirrorState> {
    override val controls = listOf(
        ControlDef.Slider("ratio", "Ayna Oranı (B_max/B_0)", 1.5, 5.0, 0.2, ""),
        ControlDef.Slider("vPerp", "Dik Hız (v_⊥)", 0.5, 2.5, 0.1, "")
    )
    override val defaultParams = mapOf("ratio" to 3.0, "vPerp" to 1.4)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Manyetik Moment", "μ = m v_⊥² / (2B) = sabit"),
        FormulaItem("Ayna Kuvveti", "F_z = -μ · ∂B/∂z")
    )
    override val theoryTr = "Uçlarda güçlenen manyetik alan (manyetik şişe) adyabatik moment korunumuyla yüklü parçacığı iki uç arasında hapseder."
    override val theoryEn = "A magnetic bottle traps charged particles between high-field coils by conserving the magnetic moment μ = mv_⊥²/(2B)."

    override fun initState(params: ParamsMap) = MirrorState()

    override fun step(state: MirrorState, params: ParamsMap, dt: Double) {
        val r = params.num("ratio", 3.0)
        val mu = 0.5 * params.num("vPerp", 1.4).pow(2)
        val sub = 6; val h = dt / sub
        repeat(sub) {
            val dBdz = 2.0 * (r - 1.0) * state.z
            state.vz += (-mu * dBdz) * h
            state.z = (state.z + state.vz * h).coerceIn(-1.2, 1.2)
            state.phase += (1.0 + (r - 1.0) * state.z * state.z) * 7.0 * h
        }
        val b = 1.0 + (r - 1.0) * state.z * state.z
        val rad = 0.35 / sqrt(b)
        state.trail.add(state.z to (rad * sin(state.phase)))
        if (state.trail.size > 260) state.trail.removeAt(0)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: MirrorState, params: ParamsMap, pal: CanvasPalette) {
        val cy = h / 2f; val cx = w / 2f
        val sx = w * 0.36f; val sy = h * 0.65f
        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "MAGNETIC BOTTLE")
            // Pinched magnetic bottle field lines
            listOf(-1f, 1f).forEach { sgn ->
                val bLine = Path().apply {
                    moveTo(cx - sx, cy + sgn * 32f)
                    quadraticTo(cx, cy + sgn * 84f, cx + sx, cy + sgn * 32f)
                }
                scope.drawPath(bLine, pal.secondary.copy(alpha = 0.32f), style = Stroke(1.6f))
            }
            scope.drawCopperCoil(cx - sx, cy, 4, 34f, 126f, pal)
            scope.drawCopperCoil(cx + sx, cy, 4, 34f, 126f, pal)
        } else {
            scope.drawGrid(pal)
            scope.drawOval(pal.secondary, Offset(cx - sx - 14f, cy - 64f), Size(28f, 128f), style = Stroke(3.5f))
            scope.drawOval(pal.secondary, Offset(cx + sx - 14f, cy - 64f), Size(28f, 128f), style = Stroke(3.5f))
        }

        if (state.trail.size > 1) {
            val path = Path()
            state.trail.forEachIndexed { i, (tz, ty) ->
                val px = cx + (tz * sx).toFloat(); val py = cy + (ty * sy).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            scope.drawPath(path, pal.primary, style = Stroke(2.2f))
        }
        val last = state.trail.lastOrNull() ?: (0.0 to 0.0)
        val pos = Offset(cx + (last.first * sx).toFloat(), cy + (last.second * sy).toFloat())
        if (pal.illustrated) scope.drawShadedBall(pos, 7.5f, pal.amber) else scope.drawCircle(pal.amber, 7f, pos)
    }

    override fun getReadouts(state: MirrorState, params: ParamsMap): List<ReadoutItem> {
        val r = params.num("ratio", 3.0)
        val lossCone = Math.toDegrees(asin(1.0 / sqrt(r)))
        return listOf(
            ReadoutItem("z", fmt(state.z, 2), "", 1),
            ReadoutItem("v_z", fmt(state.vz, 2), "", 2),
            ReadoutItem("Kayıp Konisi", fmt(lossCone, 1), "°", 3)
        )
    }
}

// 41. E x B Drift & Plasma Motion (Crossed-Field Chamber)
class ExbState(var x: Double = -2.2, var y: Double = 0.0, var vx: Double = 0.0, var vy: Double = 1.2, val trail: MutableList<Pair<Double, Double>> = mutableListOf())

val exbDriftPlasmaSpec = object : ExperimentSpec<ExbState> {
    override val controls = listOf(
        ControlDef.Slider("e", "Elektrik Alan (E_y)", -3.0, 3.0, 0.2, "V/m"),
        ControlDef.Slider("b", "Manyetik Alan (B_z)", 0.5, 4.0, 0.2, "T")
    )
    override val defaultParams = mapOf("e" to 1.2, "b" to 2.0)
    override val resetOnParamChange = true
    override val formulas = listOf(
        FormulaItem("Sürüklenme Hızı", "v_d = (E × B) / B²")
    )
    override val theoryTr = "Çapraz E ve B alanlarındaki yüklü parçacık sikloid yörünge çizerek yük işaretinden bağımsız olarak E × B yönünde sürüklenir."
    override val theoryEn = "In crossed E and B fields, charged particles execute cycloidal E × B drift independent of charge sign."

    override fun initState(params: ParamsMap) = ExbState()

    override fun step(state: ExbState, params: ParamsMap, dt: Double) {
        val ey = params.num("e", 1.2); val bz = params.num("b", 2.0)
        val sub = 6; val h = dt / sub
        repeat(sub) {
            val ax = state.vy * bz
            val ay = ey - state.vx * bz
            state.vx += ax * h; state.vy += ay * h
            state.x += state.vx * h; state.y += state.vy * h
            if (state.x > 2.6 || state.x < -2.6) { state.x = -2.2; state.y = 0.0; state.trail.clear() }
        }
        state.trail.add(state.x to state.y)
        if (state.trail.size > 320) state.trail.removeAt(0)
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: ExbState, params: ParamsMap, pal: CanvasPalette) {
        val cx = w / 2f; val cy = h / 2f; val sc = min(w, h) * 0.18f
        if (pal.illustrated) {
            scope.drawInstrumentBackdrop(pal, "PLASMA E × B CHAMBER")
            // Top & bottom parallel capacitor plates
            scope.drawRect(SceneMaterials.copperFill(pal.isDark), Offset(22f, 36f), Size(w - 44f, 8f))
            scope.drawRect(SceneMaterials.steelFill(pal.isDark), Offset(22f, h - 28f), Size(w - 44f, 8f))
            // Out-of-plane B field dots
            for (i in 1..5) for (j in 1..3) {
                val bx = w * i / 6f; val by = 52f + (h - 90f) * j / 4f
                scope.drawCircle(pal.secondary.copy(alpha = 0.3f), 7f, Offset(bx, by), style = Stroke(1.3f))
                scope.drawCircle(pal.secondary.copy(alpha = 0.4f), 2f, Offset(bx, by))
            }
        } else {
            scope.drawGrid(pal)
        }

        if (state.trail.size > 1) {
            val path = Path()
            state.trail.forEachIndexed { i, (tx, ty) ->
                val sx = cx + (tx * sc).toFloat(); val sy = cy - (ty * sc).toFloat()
                if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
            }
            scope.drawPath(path, pal.primary, style = Stroke(2.6f))
        }
        val ion = Offset(cx + (state.x * sc).toFloat(), cy - (state.y * sc).toFloat())
        if (pal.illustrated) scope.drawShadedBall(ion, 8f, pal.secondary) else scope.drawCircle(pal.secondary, 7f, ion)
        scope.drawArrow(Offset(34f, h - 38f), Offset(34f, h - 82f), pal.amber, 2.5f)
        scope.drawLabel("E", 44f, h - 72f, pal.amber, 21f)
    }

    override fun getReadouts(state: ExbState, params: ParamsMap): List<ReadoutItem> {
        val e = params.num("e", 1.2); val b = params.num("b", 2.0)
        return listOf(
            ReadoutItem("v_drift", fmt(e / b, 2), "m/s", 1),
            ReadoutItem("E / B", "${fmt(e, 1)} / ${fmt(b, 1)}", "", 2)
        )
    }
}

// 42. Fresnel Equations & Brewster Angle
class FresnelState(var dummy: Int = 0)

val fresnelBrewsterSpec = object : ExperimentSpec<FresnelState> {
    override val controls = listOf(
        ControlDef.Slider("n2", "Kırıcılık İndisi (n₂)", 1.1, 2.5, 0.05, ""),
        ControlDef.Slider("theta", "Geliş Açısı (θ)", 0.0, 89.0, 1.0, "°")
    )
    override val defaultParams = mapOf("n2" to 1.5, "theta" to 56.0)
    override val autoStart = false
    override val formulas = listOf(
        FormulaItem("Brewster Açısı", "θ_B = arctan(n₂ / n₁)"),
        FormulaItem("Yansıtıcılık", "R_p(θ_B) = 0 (tam geçiş)")
    )
    override val theoryTr = "Brewster açısında p-polarize ışığın yansıması sıfıra düşer; yansıyan ışık tamamen s-polarize olur."
    override val theoryEn = "At Brewster's angle θ_B = arctan(n₂/n₁), p-polarized reflection vanishes completely."

    override fun initState(params: ParamsMap) = FresnelState()
    override fun step(state: FresnelState, params: ParamsMap, dt: Double) {}

    private fun reflectances(deg: Double, n2: Double): Pair<Double, Double> {
        val th1 = Math.toRadians(deg)
        val sin2 = sin(th1) / n2
        val cos2 = sqrt((1.0 - sin2 * sin2).coerceAtLeast(0.0))
        val cos1 = cos(th1)
        val rs = ((cos1 - n2 * cos2) / (cos1 + n2 * cos2)).pow(2)
        val rp = ((n2 * cos1 - cos2) / (n2 * cos1 + cos2)).pow(2)
        return rs to rp
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: FresnelState, params: ParamsMap, pal: CanvasPalette) {
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "FRESNEL GONIOMETER") else scope.drawGrid(pal)
        val n2 = params.num("n2", 1.5)
        val padL = 44f; val padB = h - 38f; val pw = w - 68f; val ph = h - 78f
        scope.drawLine(pal.axis, Offset(padL, 38f), Offset(padL, padB), 1.5f)
        scope.drawLine(pal.axis, Offset(padL, padB), Offset(padL + pw, padB), 1.5f)

        val pS = Path(); val pP = Path(); val fillP = Path()
        for (i in 0..89) {
            val (rs, rp) = reflectances(i.toDouble(), n2)
            val x = padL + (i / 89f) * pw
            val ys = padB - (rs * ph).toFloat()
            val yp = padB - (rp * ph).toFloat()
            if (i == 0) {
                pS.moveTo(x, ys); pP.moveTo(x, yp)
                fillP.moveTo(x, padB); fillP.lineTo(x, yp)
            } else {
                pS.lineTo(x, ys); pP.lineTo(x, yp); fillP.lineTo(x, yp)
            }
        }
        fillP.lineTo(padL + pw, padB); fillP.close()
        if (pal.illustrated) scope.drawPath(fillP, pal.primary.copy(alpha = 0.12f))
        scope.drawPath(pS, pal.secondary, style = Stroke(2.5f))
        scope.drawPath(pP, pal.primary, style = Stroke(2.8f))

        val thB = Math.toDegrees(atan(n2))
        val bx = padL + (thB / 89.0 * pw).toFloat()
        scope.drawDashedLine(Offset(bx, 38f), Offset(bx, padB), pal.amber, 2f)
        scope.drawCircle(pal.amber, 6f, Offset(bx, padB))
        scope.drawLabel("θ_B = ${fmt(thB, 1)}°", bx.coerceIn(padL + 46f, w - 70f), 34f, pal.amber, 19f, Paint.Align.CENTER, mono = true)
    }

    override fun getReadouts(state: FresnelState, params: ParamsMap): List<ReadoutItem> {
        val n2 = params.num("n2", 1.5)
        val th = params.num("theta", 56.0)
        val (rs, rp) = reflectances(th, n2)
        return listOf(
            ReadoutItem("R_p", "${fmt(rp * 100, 1)}%", "", 1),
            ReadoutItem("R_s", "${fmt(rs * 100, 1)}%", "", 2),
            ReadoutItem("θ_B", fmt(Math.toDegrees(atan(n2)), 1), "°", 3)
        )
    }
}

// 43. Rectangular Waveguides (Brass Microwave Waveguide Cross-Section)
class WaveguideState(var phase: Double = 0.0)

val waveguidesModesSpec = object : ExperimentSpec<WaveguideState> {
    override val controls = listOf(
        ControlDef.Slider("m", "Mod m", 1.0, 4.0, 1.0, ""),
        ControlDef.Slider("n", "Mod n", 0.0, 4.0, 1.0, "")
    )
    override val defaultParams = mapOf("m" to 2.0, "n" to 1.0)
    override val formulas = listOf(
        FormulaItem("Kesim Frekansı", "f_c = (c/2) √((m/a)² + (n/b)²)"),
        FormulaItem("Alan Profili", "H_z(x,y) = cos(mπx/a) cos(nπy/b)")
    )
    override val theoryTr = "Dikdörtgen metal dalga kılavuzları yalnızca kesim frekansının üzerindeki TE/TM modlarının yayılmasına izin verir."
    override val theoryEn = "Rectangular metallic waveguides support discrete TE/TM modes above their cutoff frequency f_c."

    override fun initState(params: ParamsMap) = WaveguideState()
    override fun step(state: WaveguideState, params: ParamsMap, dt: Double) { state.phase += dt * 3.0 }

    override fun render(scope: DrawScope, w: Float, h: Float, state: WaveguideState, params: ParamsMap, pal: CanvasPalette) {
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "BRASS WAVEGUIDE") else scope.drawGrid(pal)
        val m = params.num("m", 2.0)
        val n = params.num("n", 1.0)
        val pad = if (pal.illustrated) 34f else 24f
        val rw = w - 2 * pad; val rh = h - 2 * pad - (if (pal.illustrated) 10f else 0f)
        val oy = pad + (if (pal.illustrated) 10f else 0f)
        val cols = 28; val rows = 18
        val cw = rw / cols; val ch = rh / rows
        val osc = cos(state.phase)
        for (j in 0 until rows) {
            for (i in 0 until cols) {
                val u = (i + 0.5) / cols; val v = (j + 0.5) / rows
                val amp = cos(m * PI * u) * cos(n * PI * v) * osc
                val col = if (amp >= 0) pal.primary.copy(alpha = abs(amp).toFloat().coerceIn(0.05f, 0.95f))
                else pal.secondary.copy(alpha = abs(amp).toFloat().coerceIn(0.05f, 0.95f))
                scope.drawRect(col, Offset(pad + i * cw, oy + j * ch), Size(cw + 0.5f, ch + 0.5f))
            }
        }
        if (pal.illustrated) {
            // Heavy metallic brass waveguide casing + flange corner bolts
            scope.drawRect(SceneMaterials.brassFill(pal.isDark), Offset(pad, oy), Size(rw, rh), style = Stroke(8f))
            scope.drawRect(SceneMaterials.brassDark(pal.isDark), Offset(pad - 4f, oy - 4f), Size(rw + 8f, rh + 8f), style = Stroke(1.6f))
        } else {
            scope.drawRect(pal.axis, Offset(pad, oy), Size(rw, rh), style = Stroke(2.5f))
        }
    }

    override fun getReadouts(state: WaveguideState, params: ParamsMap): List<ReadoutItem> {
        val m = params.num("m", 2.0); val n = params.num("n", 1.0)
        val fc = 15.0 * hypot(m, n * 1.5)
        return listOf(
            ReadoutItem("Mod", "TE${m.toInt()}${n.toInt()}", "", 1),
            ReadoutItem("f_c", fmt(fc, 1), "GHz", 2)
        )
    }
}

// 44. Dipole Radiation (Brass Antenna Tower)
class DipoleState(var phase: Double = 0.0)

val dipoleRadiationSpec = object : ExperimentSpec<DipoleState> {
    override val controls = listOf(
        ControlDef.Slider("freq", "Frekans (ω)", 1.0, 5.0, 0.2, "")
    )
    override val defaultParams = mapOf("freq" to 2.5)
    override val formulas = listOf(
        FormulaItem("Larmor Gücü", "P = μ₀ p₀² ω⁴ / (12π c)"),
        FormulaItem("Açısal Dağılım", "dP/dΩ ∝ sin² θ")
    )
    override val theoryTr = "Salınan elektrik dipolü maksimum ışımayı eksenine dik (θ = 90°) yönde yapar; dipol ekseni boyunca ışıma sıfırdır."
    override val theoryEn = "An oscillating dipole radiates with a sin²θ doughnut pattern, peaking perpendicular to the dipole axis."

    override fun initState(params: ParamsMap) = DipoleState()
    override fun step(state: DipoleState, params: ParamsMap, dt: Double) {
        state.phase += dt * params.num("freq", 2.5) * 1.6
    }

    override fun render(scope: DrawScope, w: Float, h: Float, state: DipoleState, params: ParamsMap, pal: CanvasPalette) {
        if (pal.illustrated) scope.drawInstrumentBackdrop(pal, "DIPOLE ANTENNA") else scope.drawGrid(pal)
        val cx = w / 2f; val cy = h / 2f; val maxR = min(w, h) * 0.44f

        for (k in 0..5) {
            val r = (((k / 6.0 + (state.phase / (2 * PI))) % 1.0) * maxR).toFloat()
            val alpha = (1f - r / maxR).coerceIn(0.1f, 0.85f)
            val path = Path()
            for (i in 0..64) {
                val th = i * 2 * PI / 64
                val rr = r * (0.25 + 0.75 * abs(cos(th)))
                val x = cx + (rr * cos(th)).toFloat()
                val y = cy + (rr * sin(th)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            scope.drawPath(path, pal.primary.copy(alpha = alpha), style = Stroke(if (pal.illustrated) 2.5f else 2f))
        }

        val dy = (sin(state.phase) * 20.0).toFloat()
        if (pal.illustrated) {
            // Physical brass antenna rods & central feed isolator
            scope.drawLine(SceneMaterials.brassFill(pal.isDark), Offset(cx, cy - 30f), Offset(cx, cy + 30f), 5f)
            scope.drawCircle(SceneMaterials.steelDark(pal.isDark), 7f, Offset(cx, cy))
            scope.drawShadedBall(Offset(cx, cy - dy), 7f, pal.primary)
            scope.drawShadedBall(Offset(cx, cy + dy), 7f, pal.secondary)
        } else {
            scope.drawLine(pal.axis, Offset(cx, cy - dy), Offset(cx, cy + dy), 3f)
            scope.drawCircle(pal.primary, 6f, Offset(cx, cy - dy))
            scope.drawCircle(pal.secondary, 6f, Offset(cx, cy + dy))
        }
    }

    override fun getReadouts(state: DipoleState, params: ParamsMap): List<ReadoutItem> {
        val w = params.num("freq", 2.5)
        return listOf(
            ReadoutItem("ω", fmt(w, 1), "", 1),
            ReadoutItem("P ∝ ω⁴", fmt(w.pow(4), 1), "", 2)
        )
    }
}
