package com.minevra.physics.ui

import android.graphics.Paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.minevra.physics.model.CanvasPalette
import kotlin.math.*

/**
 * Rich editorial-style physical apparatus and environment primitives for Illustrated mode.
 * Inspired by clean physics-textbook / diorama illustrations (no neon glow slop).
 */
object SceneMaterials {
    fun woodFill(dark: Boolean) = if (dark) Color(0xFF8C5E3C) else Color(0xFFC28E5C)
    fun woodStroke(dark: Boolean) = if (dark) Color(0xFF5C3A21) else Color(0xFF7B502B)
    fun woodHighlight(dark: Boolean) = if (dark) Color(0xFFA8764F) else Color(0xFFD9AA7A)

    fun steelFill(dark: Boolean) = if (dark) Color(0xFF4A4E54) else Color(0xFF8B929B)
    fun steelDark(dark: Boolean) = if (dark) Color(0xFF2C2F33) else Color(0xFF545A62)
    fun steelHighlight(dark: Boolean) = if (dark) Color(0xFF757B84) else Color(0xFFC5CBD3)

    fun brassFill(dark: Boolean) = if (dark) Color(0xFFC49A3D) else Color(0xFFD4A742)
    fun brassDark(dark: Boolean) = if (dark) Color(0xFF7D5F1E) else Color(0xFF916E22)

    fun copperFill(dark: Boolean) = if (dark) Color(0xFFB86B43) else Color(0xFFC9784B)
    fun copperDark(dark: Boolean) = if (dark) Color(0xFF733D21) else Color(0xFF8A4B2A)

    fun earthTop(dark: Boolean) = if (dark) Color(0xFF2D3A29) else Color(0xFF7EA06B)
    fun earthBody(dark: Boolean) = if (dark) Color(0xFF2A241E) else Color(0xFFB8A286)
    fun earthDeep(dark: Boolean) = if (dark) Color(0xFF1D1915) else Color(0xFF9A8366)

    fun skyTop(dark: Boolean) = if (dark) Color(0xFF141614) else Color(0xFFEBE8DE)
    fun skyBottom(dark: Boolean) = if (dark) Color(0xFF1E221E) else Color(0xFFF6F2E7)

    fun labWallTop(dark: Boolean) = if (dark) Color(0xFF161616) else Color(0xFFF3F1EA)
    fun labWallBot(dark: Boolean) = if (dark) Color(0xFF1D1D1C) else Color(0xFFE8E4D8)
    fun benchTop(dark: Boolean) = if (dark) Color(0xFF332D27) else Color(0xFFCBBBA4)
    fun benchEdge(dark: Boolean) = if (dark) Color(0xFF221E1A) else Color(0xFFA7947A)

    fun spaceTop(dark: Boolean) = if (dark) Color(0xFF0C0C0E) else Color(0xFF1D1C22)
    fun spaceBot(dark: Boolean) = if (dark) Color(0xFF16141A) else Color(0xFF2B2832)

    fun glassTint(dark: Boolean) = if (dark) Color(0x38D8E4DC) else Color(0x458EB0A4)
    fun glassBorder(dark: Boolean) = if (dark) Color(0x88A0B4AA) else Color(0x995B7A70)

    fun waterTop(dark: Boolean) = if (dark) Color(0x552E8B6E) else Color(0x5534A885)
    fun waterBot(dark: Boolean) = if (dark) Color(0x88184E3E) else Color(0x881F6D56)
}

/** Outdoor atmospheric backdrop with sky gradient, distant hills, sun/moon, and layered ground */
fun DrawScope.drawOutdoorBackdrop(pal: CanvasPalette, groundY: Float, showSunOrMoon: Boolean = true) {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(SceneMaterials.skyTop(pal.isDark), SceneMaterials.skyBottom(pal.isDark)),
            startY = 0f,
            endY = groundY
        ),
        size = Size(size.width, groundY)
    )
    // Subtle sun (light) or crescent moon + stars (dark)
    if (showSunOrMoon) {
        val sx = size.width * 0.86f
        val sy = size.height * 0.16f
        if (pal.isDark) {
            // Subtle night stars
            val stars = listOf(0.12f to 0.12f, 0.28f to 0.20f, 0.44f to 0.10f, 0.62f to 0.18f, 0.74f to 0.11f, 0.35f to 0.28f, 0.55f to 0.26f)
            stars.forEach { (fx, fy) ->
                drawCircle(Color(0x55F2EFE6), 1.6f, Offset(size.width * fx, groundY * fy))
            }
            // Crescent moon
            drawCircle(Color(0xFFE6D9A8), 12f, Offset(sx, sy))
            drawCircle(SceneMaterials.skyTop(true), 10f, Offset(sx + 5f, sy - 3f))
        } else {
            drawCircle(Color(0x33E6B44C), 24f, Offset(sx, sy))
            drawCircle(Color(0xFFE8B94E), 13f, Offset(sx, sy))
        }
    }

    // Soft distant hills silhouette
    val hill = Path().apply {
        moveTo(0f, groundY)
        quadraticTo(size.width * 0.22f, groundY - 26f, size.width * 0.48f, groundY - 10f)
        quadraticTo(size.width * 0.76f, groundY - 30f, size.width, groundY - 8f)
        lineTo(size.width, groundY)
        close()
    }
    drawPath(hill, if (pal.isDark) Color(0xFF1F261F) else Color(0xFFDCD8C8))

    // Ground strata
    drawRect(
        brush = Brush.verticalGradient(
            listOf(SceneMaterials.earthBody(pal.isDark), SceneMaterials.earthDeep(pal.isDark)),
            startY = groundY,
            endY = size.height
        ),
        topLeft = Offset(0f, groundY),
        size = Size(size.width, (size.height - groundY).coerceAtLeast(0f))
    )
    // Grass / topsoil strip
    drawRect(SceneMaterials.earthTop(pal.isDark), Offset(0f, groundY), Size(size.width, 5f))
    drawLine(pal.axis.copy(alpha = 0.6f), Offset(0f, groundY), Offset(size.width, groundY), 1.5f)
}

/** Laboratory bench backdrop with subtle wall grid & wooden/slate workbench at bottom */
fun DrawScope.drawLabBenchBackdrop(pal: CanvasPalette, benchY: Float = size.height * 0.85f) {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(SceneMaterials.labWallTop(pal.isDark), SceneMaterials.labWallBot(pal.isDark)),
            startY = 0f,
            endY = benchY
        ),
        size = Size(size.width, benchY)
    )
    // Very faint drafting lines
    val step = 48f
    val lineCol = pal.grid.copy(alpha = 0.45f)
    var x = step
    while (x < size.width) { drawLine(lineCol, Offset(x, 0f), Offset(x, benchY), 1f); x += step }
    var y = step
    while (y < benchY) { drawLine(lineCol, Offset(0f, y), Offset(size.width, y), 1f); y += step }

    // Lab bench surface
    drawRect(SceneMaterials.benchTop(pal.isDark), Offset(0f, benchY), Size(size.width, 10f))
    drawRect(SceneMaterials.benchEdge(pal.isDark), Offset(0f, benchY + 10f), Size(size.width, (size.height - benchY - 10f).coerceAtLeast(0f)))
    drawLine(pal.axis.copy(alpha = 0.55f), Offset(0f, benchY), Offset(size.width, benchY), 1.6f)
}

/** Deep-space starfield backdrop for orbital, relativity, and astrophysics scenes */
fun DrawScope.drawSpaceBackdrop(pal: CanvasPalette) {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(SceneMaterials.spaceTop(pal.isDark), SceneMaterials.spaceBot(pal.isDark))
        ),
        size = size
    )
    // Deterministic subtle starfield
    for (i in 0..42) {
        val fx = ((i * 73 + 19) % 97) / 97f
        val fy = ((i * 41 + 11) % 89) / 89f
        val r = if (i % 7 == 0) 1.9f else 1.1f
        val alpha = if (i % 5 == 0) 0.65f else 0.30f
        drawCircle(Color(0xFFF3EFE6).copy(alpha = alpha), r, Offset(size.width * fx, size.height * fy))
    }
}

/** Optical darkroom / chamber backdrop with instrument frame and millimeter ruler */
fun DrawScope.drawInstrumentBackdrop(pal: CanvasPalette, label: String = "") {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(
                if (pal.isDark) Color(0xFF121312) else Color(0xFFF2F0E8),
                if (pal.isDark) Color(0xFF181A18) else Color(0xFFE7E4DA)
            )
        ),
        size = size
    )
    val step = 44f
    val gCol = pal.grid.copy(alpha = 0.55f)
    var x = step
    while (x < size.width) { drawLine(gCol, Offset(x, 0f), Offset(x, size.height), 1f); x += step }
    var y = step
    while (y < size.height) { drawLine(gCol, Offset(0f, y), Offset(size.width, y), 1f); y += step }

    // Subtle recessed instrument bezel border
    drawRoundRect(
        color = pal.axis.copy(alpha = 0.35f),
        topLeft = Offset(10f, 10f),
        size = Size(size.width - 20f, size.height - 20f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(1.5f)
    )
    // Scale ticks along bottom edge
    val tickY = size.height - 10f
    var tx = 28f
    var idx = 0
    while (tx < size.width - 24f) {
        val len = if (idx % 5 == 0) 8f else 4f
        drawLine(pal.muted.copy(alpha = 0.45f), Offset(tx, tickY - len), Offset(tx, tickY), 1.2f)
        tx += 14f
        idx++
    }
    if (label.isNotEmpty()) {
        drawLabel(label, 22f, 30f, pal.muted.copy(alpha = 0.75f), 20f, mono = true)
    }
}

/** 3D-shaded solid sphere with specular highlight (clean textbook shading, no neon glow) */
fun DrawScope.drawShadedBall(center: Offset, radius: Float, baseColor: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.55f),
                baseColor,
                Color(
                    (baseColor.red * 0.52f).coerceIn(0f, 1f),
                    (baseColor.green * 0.52f).coerceIn(0f, 1f),
                    (baseColor.blue * 0.52f).coerceIn(0f, 1f),
                    1f
                )
            ),
            center = Offset(center.x - radius * 0.32f, center.y - radius * 0.32f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )
    drawCircle(Color.Black.copy(alpha = 0.28f), radius, center, style = Stroke(1.2f))
}

/** Textured wooden physics crate with diagonal brace and bolts */
fun DrawScope.drawWoodenCrate(center: Offset, w: Float, h: Float, angleDeg: Float, pal: CanvasPalette, label: String = "") {
    rotate(angleDeg, pivot = center) {
        val tl = Offset(center.x - w / 2f, center.y - h / 2f)
        drawRoundRect(SceneMaterials.woodFill(pal.isDark), tl, Size(w, h), CornerRadius(4f, 4f))
        // Inner plank lines
        drawLine(SceneMaterials.woodHighlight(pal.isDark), Offset(tl.x + 4f, tl.y + 4f), Offset(tl.x + w - 4f, tl.y + 4f), 1.6f)
        drawLine(SceneMaterials.woodStroke(pal.isDark), Offset(tl.x + 5f, tl.y + 5f), Offset(tl.x + w - 5f, tl.y + h - 5f), 1.5f)
        drawLine(SceneMaterials.woodStroke(pal.isDark), Offset(tl.x + w - 5f, tl.y + 5f), Offset(tl.x + 5f, tl.y + h - 5f), 1.5f)
        drawRoundRect(SceneMaterials.woodStroke(pal.isDark), tl, Size(w, h), CornerRadius(4f, 4f), style = Stroke(2f))
    }
    if (label.isNotEmpty()) {
        drawLabel(label, center.x, center.y + 6f, Color.White, 21f, Paint.Align.CENTER)
    }
}

/** Classic brass/steel laboratory cannon for projectile motion */
fun DrawScope.drawCannon(origin: Offset, angleDeg: Double, pal: CanvasPalette) {
    // Barrel rotated by -angleDeg
    rotate(-angleDeg.toFloat(), pivot = origin) {
        val barrel = Path().apply {
            moveTo(origin.x - 10f, origin.y - 9f)
            lineTo(origin.x + 30f, origin.y - 6f)
            lineTo(origin.x + 30f, origin.y + 6f)
            lineTo(origin.x - 10f, origin.y + 9f)
            close()
        }
        drawPath(barrel, SceneMaterials.steelDark(pal.isDark))
        drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(origin.x - 6f, origin.y - 4f), Offset(origin.x + 26f, origin.y - 3f), 2f)
        drawPath(barrel, SceneMaterials.steelHighlight(pal.isDark).copy(alpha = 0.5f), style = Stroke(1.3f))
        // Muzzle rim
        drawRect(SceneMaterials.brassFill(pal.isDark), Offset(origin.x + 27f, origin.y - 7.5f), Size(4.5f, 15f))
    }
    // Wooden carriage & spoked wheel
    val wheelCenter = Offset(origin.x - 2f, origin.y + 6f)
    drawCircle(SceneMaterials.woodFill(pal.isDark), 12f, wheelCenter)
    drawCircle(SceneMaterials.woodStroke(pal.isDark), 12f, wheelCenter, style = Stroke(2.5f))
    for (k in 0..3) {
        val a = k * PI / 4
        drawLine(
            SceneMaterials.woodStroke(pal.isDark),
            Offset(wheelCenter.x - cos(a).toFloat() * 10f, wheelCenter.y - sin(a).toFloat() * 10f),
            Offset(wheelCenter.x + cos(a).toFloat() * 10f, wheelCenter.y + sin(a).toFloat() * 10f),
            1.4f
        )
    }
    drawCircle(SceneMaterials.brassFill(pal.isDark), 3.5f, wheelCenter)
}

/** Little house with pitched roof, chimney, window, and pine trees (inspired by reference screenshot) */
fun DrawScope.drawHouseWithTrees(x: Float, groundY: Float, pal: CanvasPalette, scale: Float = 1f) {
    val hw = 34f * scale
    val hh = 24f * scale
    val wallCol = if (pal.isDark) Color(0xFF47443D) else Color(0xFFEBE6D8)
    val roofCol = Color(0xFFA64B38)
    val winCol = if (pal.isDark) Color(0xFFE5BE5B) else Color(0xFF4D6B5E)

    // Small flanking pine trees
    listOf(-hw * 0.85f, hw * 0.85f).forEach { dx ->
        val tx = x + dx
        val tree = Path().apply {
            moveTo(tx, groundY - 26f * scale)
            lineTo(tx - 9f * scale, groundY - 4f * scale)
            lineTo(tx + 9f * scale, groundY - 4f * scale)
            close()
        }
        drawPath(tree, if (pal.isDark) Color(0xFF2B4A34) else Color(0xFF4C7A56))
        drawRect(SceneMaterials.woodStroke(pal.isDark), Offset(tx - 2f * scale, groundY - 5f * scale), Size(4f * scale, 5f * scale))
    }
    // House body
    drawRect(wallCol, Offset(x - hw / 2f, groundY - hh), Size(hw, hh))
    drawRect(pal.axis.copy(alpha = 0.5f), Offset(x - hw / 2f, groundY - hh), Size(hw, hh), style = Stroke(1.2f))
    // Roof
    val roof = Path().apply {
        moveTo(x - hw * 0.62f, groundY - hh)
        lineTo(x, groundY - hh - 16f * scale)
        lineTo(x + hw * 0.62f, groundY - hh)
        close()
    }
    drawPath(roof, roofCol)
    // Door & lit windows
    drawRect(SceneMaterials.woodStroke(pal.isDark), Offset(x - 4f * scale, groundY - 12f * scale), Size(8f * scale, 12f * scale))
    drawRect(winCol, Offset(x - hw * 0.36f, groundY - hh + 6f * scale), Size(7f * scale, 7f * scale))
    drawRect(winCol, Offset(x + hw * 0.16f, groundY - hh + 6f * scale), Size(7f * scale, 7f * scale))
}

/** Steam locomotive train (directly inspired by user's Philosophy of Physics screenshot!) */
fun DrawScope.drawLocomotive(center: Offset, pal: CanvasPalette, puffPhase: Double = 0.0, scale: Float = 1f) {
    val x = center.x
    val y = center.y
    val bodyCol = if (pal.isDark) Color(0xFF3E4247) else Color(0xFF3B3F46)
    val cabCol = if (pal.isDark) Color(0xFF53585F) else Color(0xFF4F555E)
    val trimCol = SceneMaterials.brassFill(pal.isDark)

    // Smoke puffs rising from stack
    for (k in 0..2) {
        val u = ((puffPhase + k * 0.33) % 1.0).toFloat()
        val px = x + 16f * scale - u * 26f * scale
        val py = y - 22f * scale - u * 22f * scale
        drawCircle(pal.muted.copy(alpha = (1f - u) * 0.38f), (4f + u * 6f) * scale, Offset(px, py))
    }
    // Boiler
    drawRoundRect(bodyCol, Offset(x - 10f * scale, y - 14f * scale), Size(32f * scale, 16f * scale), CornerRadius(3f, 3f))
    // Smokestack
    drawRect(bodyCol, Offset(x + 12f * scale, y - 23f * scale), Size(6f * scale, 10f * scale))
    drawRect(trimCol, Offset(x + 11f * scale, y - 24f * scale), Size(8f * scale, 2.5f * scale))
    // Cab
    drawRect(cabCol, Offset(x - 24f * scale, y - 22f * scale), Size(16f * scale, 24f * scale))
    drawRect(trimCol, Offset(x - 26f * scale, y - 24f * scale), Size(20f * scale, 3f * scale))
    // Warm cab window
    drawRect(Color(0xFFE5BE5B), Offset(x - 20f * scale, y - 18f * scale), Size(8f * scale, 8f * scale))
    // Brass headlight cone
    drawCircle(Color(0xFFF5D469), 3.5f * scale, Offset(x + 23f * scale, y - 9f * scale))
    // Wheels + connecting rod
    val wy = y + 6f * scale
    listOf(-16f, -3f, 11f).forEach { wx ->
        drawCircle(SceneMaterials.steelDark(pal.isDark), 5.5f * scale, Offset(x + wx * scale, wy))
        drawCircle(trimCol, 5.5f * scale, Offset(x + wx * scale, wy), style = Stroke(1.6f * scale))
    }
    drawLine(trimCol, Offset(x - 16f * scale, wy), Offset(x + 11f * scale, wy), 1.8f * scale)
}

/** Spoked brass pulley wheel with ceiling mount */
fun DrawScope.drawPulleyWheel(center: Offset, radius: Float, angleRad: Double, pal: CanvasPalette) {
    // Mounting bracket
    drawLine(SceneMaterials.steelFill(pal.isDark), Offset(center.x, 0f), Offset(center.x, center.y), 5f)
    // Rim & recessed groove
    drawCircle(SceneMaterials.brassDark(pal.isDark), radius, center)
    drawCircle(SceneMaterials.brassFill(pal.isDark), radius * 0.84f, center)
    drawCircle(pal.bg, radius * 0.62f, center)
    // Rotating spokes
    for (k in 0..3) {
        val a = angleRad + k * PI / 4
        drawLine(
            SceneMaterials.brassDark(pal.isDark),
            Offset(center.x - cos(a).toFloat() * radius * 0.72f, center.y - sin(a).toFloat() * radius * 0.72f),
            Offset(center.x + cos(a).toFloat() * radius * 0.72f, center.y + sin(a).toFloat() * radius * 0.72f),
            2.4f
        )
    }
    drawCircle(SceneMaterials.steelFill(pal.isDark), radius * 0.22f, center)
    drawCircle(SceneMaterials.brassFill(pal.isDark), radius, center, style = Stroke(2.2f))
}

/** Glass water tank with animated wave surface, depth shading, and volume ruler ticks */
fun DrawScope.drawWaterTank(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    waterY: Float,
    wavePhase: Double,
    pal: CanvasPalette
) {
    val tankW = right - left
    // Water body with gentle animated surface
    val waterPath = Path().apply {
        moveTo(left, waterY)
        val n = 28
        for (i in 0..n) {
            val u = i.toFloat() / n
            val wx = left + u * tankW
            val wy = waterY + sin(u * 10.0 + wavePhase * 3.0).toFloat() * 3.2f
            lineTo(wx, wy)
        }
        lineTo(right, bottom)
        lineTo(left, bottom)
        close()
    }
    drawPath(
        path = waterPath,
        brush = Brush.verticalGradient(
            listOf(SceneMaterials.waterTop(pal.isDark), SceneMaterials.waterBot(pal.isDark)),
            startY = waterY,
            endY = bottom
        )
    )
    // Crisp meniscus highlight
    drawLine(pal.primary.copy(alpha = 0.65f), Offset(left + 2f, waterY), Offset(right - 2f, waterY), 2f)

    // Beaker glass walls & graduation ticks
    val glassPath = Path().apply {
        moveTo(left, top)
        lineTo(left, bottom)
        lineTo(right, bottom)
        lineTo(right, top)
    }
    drawPath(glassPath, SceneMaterials.glassBorder(pal.isDark), style = Stroke(4f, join = StrokeJoin.Round, cap = StrokeCap.Round))
    for (k in 1..6) {
        val ty = bottom - k * (bottom - top) / 7f
        drawLine(SceneMaterials.glassBorder(pal.isDark), Offset(left + 4f, ty), Offset(left + if (k % 2 == 0) 16f else 10f, ty), 1.5f)
    }
}

/** Realistic biconvex or biconcave optical glass lens */
fun DrawScope.drawGlassLens(cx: Float, topY: Float, botY: Float, converging: Boolean, pal: CanvasPalette) {
    val halfH = (botY - topY) / 2f
    val cy = (topY + botY) / 2f
    val lensPath = if (converging) {
        Path().apply {
            moveTo(cx, topY)
            quadraticTo(cx + 22f, cy, cx, botY)
            quadraticTo(cx - 22f, cy, cx, topY)
            close()
        }
    } else {
        Path().apply {
            moveTo(cx - 14f, topY)
            lineTo(cx + 14f, topY)
            quadraticTo(cx + 4f, cy, cx + 14f, botY)
            lineTo(cx - 14f, botY)
            quadraticTo(cx - 4f, cy, cx - 14f, topY)
            close()
        }
    }
    drawPath(lensPath, SceneMaterials.glassTint(pal.isDark))
    drawPath(lensPath, SceneMaterials.glassBorder(pal.isDark), style = Stroke(2.2f))
    // Specular glass highlight streak
    drawLine(Color.White.copy(alpha = 0.25f), Offset(cx - 3f, topY + halfH * 0.3f), Offset(cx - 3f, topY + halfH * 0.85f), 2f, cap = StrokeCap.Round)
}

/** Classic optics lit candle object */
fun DrawScope.drawCandle(baseX: Float, baseY: Float, height: Float, pal: CanvasPalette, color: Color = pal.primary) {
    val sign = if (height >= 0f) -1f else 1f
    val absH = abs(height).coerceAtLeast(16f)
    val bodyH = absH * 0.72f
    val topY = baseY + sign * bodyH
    val tipY = baseY + sign * absH

    // Wax body
    drawRoundRect(
        color = color.copy(alpha = 0.85f),
        topLeft = Offset(baseX - 6f, min(baseY, topY)),
        size = Size(12f, bodyH),
        cornerRadius = CornerRadius(2f, 2f)
    )
    drawRoundRect(
        color = pal.axis.copy(alpha = 0.4f),
        topLeft = Offset(baseX - 6f, min(baseY, topY)),
        size = Size(12f, bodyH),
        cornerRadius = CornerRadius(2f, 2f),
        style = Stroke(1.2f)
    )
    // Flame teardrop
    val flame = Path().apply {
        moveTo(baseX, tipY)
        quadraticTo(baseX + 7f, topY + sign * absH * 0.12f, baseX, topY)
        quadraticTo(baseX - 7f, topY + sign * absH * 0.12f, baseX, tipY)
        close()
    }
    drawPath(flame, Color(0xFFF59E0B))
    drawCircle(Color(0xFFFFF3B0), 2.5f, Offset(baseX, topY + sign * absH * 0.10f))
}

/** Beveled metallic bar magnet with N/S poles */
fun DrawScope.drawBarMagnet(cx: Float, cy: Float, width: Float, height: Float, pal: CanvasPalette) {
    val hw = width / 2f; val hh = height / 2f
    drawRoundRect(Color(0xFFDC4A3E), Offset(cx - hw, cy - hh), Size(hw, height), CornerRadius(4f, 4f))
    drawRoundRect(pal.primary, Offset(cx, cy - hh), Size(hw, height), CornerRadius(4f, 4f))
    // Center metallic band + bevel highlight
    drawLine(Color.White.copy(alpha = 0.28f), Offset(cx - hw + 3f, cy - hh + 3f), Offset(cx + hw - 3f, cy - hh + 3f), 2.2f)
    drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(cx - hw, cy - hh), Size(width, height), CornerRadius(4f, 4f), style = Stroke(1.8f))
    drawLabel("N", cx - hw * 0.5f, cy + 7f, Color.White, 21f, Paint.Align.CENTER)
    drawLabel("S", cx + hw * 0.5f, cy + 7f, pal.bg, 21f, Paint.Align.CENTER)
}

/** Layered copper solenoid coil */
fun DrawScope.drawCopperCoil(cx: Float, cy: Float, turns: Int, width: Float, height: Float, pal: CanvasPalette) {
    val halfW = width / 2f
    val halfH = height / 2f
    // Cylindrical core tube
    drawRoundRect(
        SceneMaterials.steelDark(pal.isDark).copy(alpha = 0.55f),
        Offset(cx - halfW - 6f, cy - halfH + 6f),
        Size(width + 12f, height - 12f),
        CornerRadius(6f, 6f)
    )
    val n = turns.coerceIn(4, 12)
    val step = width / n
    for (i in 0 until n) {
        val x = cx - halfW + i * step + step * 0.5f
        drawOval(SceneMaterials.copperDark(pal.isDark), Offset(x - 6f, cy - halfH), Size(12f, height), style = Stroke(4.5f))
        drawOval(SceneMaterials.copperFill(pal.isDark), Offset(x - 6f, cy - halfH), Size(12f, height), style = Stroke(2.6f))
    }
}

/** Luminous star with layered soft corona (no harsh neon) */
fun DrawScope.drawStarCorona(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF5CC), Color(0xFFF5B73B), Color(0x55E58E26), Color.Transparent),
            center = center,
            radius = radius * 2.4f
        ),
        radius = radius * 2.4f,
        center = center
    )
    drawCircle(Color(0xFFFFF6D6), radius * 0.72f, center)
}

/** Thermal burner (hot) or ice block (cold) indicator */
fun DrawScope.drawThermalPlate(left: Float, top: Float, width: Float, height: Float, hot: Boolean, pal: CanvasPalette) {
    val col = if (hot) Color(0xFFD95338) else Color(0xFF4D9E9E)
    drawRoundRect(col.copy(alpha = 0.25f), Offset(left, top), Size(width, height), CornerRadius(6f, 6f))
    drawRoundRect(col, Offset(left, top), Size(width, height), CornerRadius(6f, 6f), style = Stroke(1.8f))
    // Small flame tongues or ice chevrons
    val count = 4
    for (i in 0 until count) {
        val fx = left + width * (i + 0.5f) / count
        if (hot) {
            val f = Path().apply {
                moveTo(fx, top - 11f)
                quadraticTo(fx + 5f, top - 3f, fx, top)
                quadraticTo(fx - 5f, top - 3f, fx, top - 11f)
                close()
            }
            drawPath(f, Color(0xFFF59E0B))
        } else {
            drawLine(col, Offset(fx - 5f, top + height * 0.5f), Offset(fx + 5f, top + height * 0.5f), 1.6f)
            drawLine(col, Offset(fx, top + height * 0.5f - 5f), Offset(fx, top + height * 0.5f + 5f), 1.6f)
        }
    }
}
