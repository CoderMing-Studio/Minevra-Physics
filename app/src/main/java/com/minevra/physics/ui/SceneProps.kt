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
 * Rich, density-scaled (dp-aware) editorial physics apparatus and environment primitives.
 * Designed for clear, visible, textbook/diorama proportions on high-DPI Android screens.
 */
object SceneMaterials {
    fun woodFill(dark: Boolean) = if (dark) Color(0xFFA06C43) else Color(0xFFC8935E)
    fun woodStroke(dark: Boolean) = if (dark) Color(0xFF5D3A1F) else Color(0xFF7B502B)
    fun woodHighlight(dark: Boolean) = if (dark) Color(0xFFC48C5E) else Color(0xFFE0B382)

    fun steelFill(dark: Boolean) = if (dark) Color(0xFF5B616A) else Color(0xFF8B929B)
    fun steelDark(dark: Boolean) = if (dark) Color(0xFF33373D) else Color(0xFF545A62)
    fun steelHighlight(dark: Boolean) = if (dark) Color(0xFF8E95A0) else Color(0xFFC5CBD3)

    fun brassFill(dark: Boolean) = if (dark) Color(0xFFD6AA47) else Color(0xFFD4A742)
    fun brassDark(dark: Boolean) = if (dark) Color(0xFF87671F) else Color(0xFF916E22)

    fun copperFill(dark: Boolean) = if (dark) Color(0xFFC8794D) else Color(0xFFC9784B)
    fun copperDark(dark: Boolean) = if (dark) Color(0xFF7E4424) else Color(0xFF8A4B2A)

    fun earthTop(dark: Boolean) = if (dark) Color(0xFF3C5438) else Color(0xFF7EA06B)
    fun earthBody(dark: Boolean) = if (dark) Color(0xFF3A3128) else Color(0xFFB8A286)
    fun earthDeep(dark: Boolean) = if (dark) Color(0xFF27211B) else Color(0xFF9A8366)

    // Visible atmospheric sky gradient (no pitch-black void in dark mode, no blue slop!)
    fun skyTop(dark: Boolean) = if (dark) Color(0xFF181B18) else Color(0xFFE6E3D7)
    fun skyMid(dark: Boolean) = if (dark) Color(0xFF212621) else Color(0xFFF0ECE0)
    fun skyBottom(dark: Boolean) = if (dark) Color(0xFF2C312A) else Color(0xFFF8F4EA)

    fun labWallTop(dark: Boolean) = if (dark) Color(0xFF1A1B1A) else Color(0xFFF3F1EA)
    fun labWallBot(dark: Boolean) = if (dark) Color(0xFF242523) else Color(0xFFE5E0D4)
    fun benchTop(dark: Boolean) = if (dark) Color(0xFF473D34) else Color(0xFFCBBBA4)
    fun benchEdge(dark: Boolean) = if (dark) Color(0xFF2E2721) else Color(0xFFA7947A)

    fun spaceTop(dark: Boolean) = if (dark) Color(0xFF0E0E11) else Color(0xFF1D1C22)
    fun spaceBot(dark: Boolean) = if (dark) Color(0xFF1B1921) else Color(0xFF2B2832)

    fun glassTint(dark: Boolean) = if (dark) Color(0x45DCEAE2) else Color(0x4A8EB0A4)
    fun glassBorder(dark: Boolean) = if (dark) Color(0xAAA8BEB3) else Color(0xAA5B7A70)

    fun waterTop(dark: Boolean) = if (dark) Color(0x6636A17E) else Color(0x5534A885)
    fun waterBot(dark: Boolean) = if (dark) Color(0x991C5A46) else Color(0x881F6D56)
}

/** Outdoor atmospheric diorama backdrop with visible layered mountains, clouds, sun/moon, and ground */
fun DrawScope.drawOutdoorBackdrop(pal: CanvasPalette, groundY: Float, showSunOrMoon: Boolean = true) {
    val d = dpPx
    drawRect(
        brush = Brush.verticalGradient(
            listOf(SceneMaterials.skyTop(pal.isDark), SceneMaterials.skyMid(pal.isDark), SceneMaterials.skyBottom(pal.isDark)),
            startY = 0f,
            endY = groundY
        ),
        size = Size(size.width, groundY)
    )

    if (showSunOrMoon) {
        val sx = size.width * 0.85f
        val sy = groundY * 0.22f
        if (pal.isDark) {
            // Crisp starfield in upper night sky
            val stars = listOf(
                0.08f to 0.14f, 0.18f to 0.26f, 0.27f to 0.11f, 0.39f to 0.21f,
                0.51f to 0.13f, 0.63f to 0.24f, 0.72f to 0.12f, 0.44f to 0.32f,
                0.14f to 0.36f, 0.68f to 0.34f
            )
            stars.forEachIndexed { idx, (fx, fy) ->
                drawCircle(Color(0x99F5F1E6), (if (idx % 3 == 0) 1.6f else 1.0f) * d, Offset(size.width * fx, groundY * fy))
            }
            // Luminous crescent moon with soft atmospheric halo
            drawCircle(Color(0x22E8DCA8), 22f * d, Offset(sx, sy))
            drawCircle(Color(0xFFEDE1B2), 11f * d, Offset(sx, sy))
            drawCircle(SceneMaterials.skyTop(true), 9.2f * d, Offset(sx + 4.5f * d, sy - 2.5f * d))
        } else {
            drawCircle(Color(0x33E8B94E), 26f * d, Offset(sx, sy))
            drawCircle(Color(0xFFE8B94E), 13f * d, Offset(sx, sy))
        }
    }

    // Soft atmospheric clouds
    val cloudCol = if (pal.isDark) Color(0x16DCE4DC) else Color(0x66FFFFFF)
    listOf(0.22f to 0.26f, 0.56f to 0.18f).forEach { (cxF, cyF) ->
        val cx = size.width * cxF
        val cy = groundY * cyF
        drawOval(cloudCol, Offset(cx - 28f * d, cy - 8f * d), Size(56f * d, 16f * d))
        drawOval(cloudCol, Offset(cx - 16f * d, cy - 14f * d), Size(32f * d, 16f * d))
    }

    // Two layered distant rolling hill ridges (real depth!)
    val backHill = Path().apply {
        moveTo(0f, groundY)
        quadraticTo(size.width * 0.20f, groundY - 42f * d, size.width * 0.45f, groundY - 18f * d)
        quadraticTo(size.width * 0.72f, groundY - 48f * d, size.width, groundY - 16f * d)
        lineTo(size.width, groundY)
        close()
    }
    drawPath(backHill, if (pal.isDark) Color(0xFF242B24) else Color(0xFFDAD5C4))

    val frontHill = Path().apply {
        moveTo(0f, groundY)
        quadraticTo(size.width * 0.30f, groundY - 22f * d, size.width * 0.58f, groundY - 8f * d)
        quadraticTo(size.width * 0.84f, groundY - 26f * d, size.width, groundY - 6f * d)
        lineTo(size.width, groundY)
        close()
    }
    drawPath(frontHill, if (pal.isDark) Color(0xFF2B352A) else Color(0xFFC8C5B0))

    // Layered earth ground strata
    drawRect(
        brush = Brush.verticalGradient(
            listOf(SceneMaterials.earthBody(pal.isDark), SceneMaterials.earthDeep(pal.isDark)),
            startY = groundY,
            endY = size.height
        ),
        topLeft = Offset(0f, groundY),
        size = Size(size.width, (size.height - groundY).coerceAtLeast(0f))
    )
    // Grass topsoil strip
    drawRect(SceneMaterials.earthTop(pal.isDark), Offset(0f, groundY), Size(size.width, 5f * d))
    drawLine(pal.axis.copy(alpha = 0.6f), Offset(0f, groundY), Offset(size.width, groundY), 1.4f * d)
}

/** Laboratory workbench backdrop with subtle wall grid & wood bench top */
fun DrawScope.drawLabBenchBackdrop(pal: CanvasPalette, benchY: Float = size.height * 0.84f) {
    val d = dpPx
    drawRect(
        brush = Brush.verticalGradient(
            listOf(SceneMaterials.labWallTop(pal.isDark), SceneMaterials.labWallBot(pal.isDark)),
            startY = 0f,
            endY = benchY
        ),
        size = Size(size.width, benchY)
    )
    val step = 28f * d
    val lineCol = pal.grid.copy(alpha = 0.55f)
    var x = step
    while (x < size.width) { drawLine(lineCol, Offset(x, 0f), Offset(x, benchY), 1f); x += step }
    var y = step
    while (y < benchY) { drawLine(lineCol, Offset(0f, y), Offset(size.width, y), 1f); y += step }

    // Solid wood bench slab
    drawRect(SceneMaterials.benchTop(pal.isDark), Offset(0f, benchY), Size(size.width, 9f * d))
    drawRect(SceneMaterials.benchEdge(pal.isDark), Offset(0f, benchY + 9f * d), Size(size.width, (size.height - benchY - 9f * d).coerceAtLeast(0f)))
    drawLine(SceneMaterials.woodHighlight(pal.isDark).copy(alpha = 0.45f), Offset(0f, benchY + 1f * d), Offset(size.width, benchY + 1f * d), 1.4f * d)
}

/** Deep-space starfield backdrop for orbital, relativity, and astrophysics scenes */
fun DrawScope.drawSpaceBackdrop(pal: CanvasPalette) {
    val d = dpPx
    drawRect(
        brush = Brush.verticalGradient(
            listOf(SceneMaterials.spaceTop(pal.isDark), SceneMaterials.spaceBot(pal.isDark))
        ),
        size = size
    )
    for (i in 0..48) {
        val fx = ((i * 73 + 19) % 97) / 97f
        val fy = ((i * 41 + 11) % 89) / 89f
        val r = (if (i % 7 == 0) 1.5f else 0.9f) * d
        val alpha = if (i % 5 == 0) 0.72f else 0.34f
        drawCircle(Color(0xFFF3EFE6).copy(alpha = alpha), r, Offset(size.width * fx, size.height * fy))
    }
}

/** Optical / laboratory instrument backdrop with recessed bezel and millimeter ruler ticks */
fun DrawScope.drawInstrumentBackdrop(pal: CanvasPalette, label: String = "") {
    val d = dpPx
    drawRect(
        brush = Brush.verticalGradient(
            listOf(
                if (pal.isDark) Color(0xFF151715) else Color(0xFFF2F0E8),
                if (pal.isDark) Color(0xFF1D201D) else Color(0xFFE7E4DA)
            )
        ),
        size = size
    )
    val step = 26f * d
    val gCol = pal.grid.copy(alpha = 0.6f)
    var x = step
    while (x < size.width) { drawLine(gCol, Offset(x, 0f), Offset(x, size.height), 1f); x += step }
    var y = step
    while (y < size.height) { drawLine(gCol, Offset(0f, y), Offset(size.width, y), 1f); y += step }

    val pad = 7f * d
    drawRoundRect(
        color = pal.axis.copy(alpha = 0.45f),
        topLeft = Offset(pad, pad),
        size = Size(size.width - pad * 2f, size.height - pad * 2f),
        cornerRadius = CornerRadius(8f * d, 8f * d),
        style = Stroke(1.3f * d)
    )
    val tickY = size.height - pad
    var tx = 18f * d
    var idx = 0
    while (tx < size.width - 16f * d) {
        val len = (if (idx % 5 == 0) 6f else 3f) * d
        drawLine(pal.muted.copy(alpha = 0.5f), Offset(tx, tickY - len), Offset(tx, tickY), 1f * d)
        tx += 10f * d
        idx++
    }
    if (label.isNotEmpty()) {
        drawLabel(label, 16f * d, 21f * d, pal.muted.copy(alpha = 0.85f), 10f * d, mono = true, alreadyScaled = true)
    }
}

/** 3D-shaded solid sphere with crisp specular highlight */
fun DrawScope.drawShadedBall(center: Offset, radius: Float, baseColor: Color, alreadyScaled: Boolean = false) {
    val r = if (alreadyScaled) radius else radius * (dpPx / 1.45f).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.60f),
                baseColor,
                Color(
                    (baseColor.red * 0.48f).coerceIn(0f, 1f),
                    (baseColor.green * 0.48f).coerceIn(0f, 1f),
                    (baseColor.blue * 0.48f).coerceIn(0f, 1f),
                    1f
                )
            ),
            center = Offset(center.x - r * 0.30f, center.y - r * 0.30f),
            radius = r * 1.35f
        ),
        radius = r,
        center = center
    )
    drawCircle(Color.Black.copy(alpha = 0.32f), r, center, style = Stroke(1.1f * dpPx))
}

/** Textured wooden physics crate with cross-brace and bolts (density-scaled) */
fun DrawScope.drawWoodenCrate(
    center: Offset,
    wDp: Float,
    hDp: Float,
    angleDeg: Float,
    pal: CanvasPalette,
    label: String = "",
    alreadyScaled: Boolean = false
) {
    val d = dpPx
    val sc = if (alreadyScaled) 1f else (d / 1.45f).coerceAtLeast(1f)
    val w = wDp * sc
    val h = hDp * sc
    rotate(angleDeg, pivot = center) {
        val tl = Offset(center.x - w / 2f, center.y - h / 2f)
        drawRoundRect(SceneMaterials.woodFill(pal.isDark), tl, Size(w, h), CornerRadius(3.5f * d, 3.5f * d))
        drawLine(SceneMaterials.woodHighlight(pal.isDark), Offset(tl.x + 3f * d, tl.y + 3f * d), Offset(tl.x + w - 3f * d, tl.y + 3f * d), 1.4f * d)
        drawLine(SceneMaterials.woodStroke(pal.isDark), Offset(tl.x + 4f * d, tl.y + 4f * d), Offset(tl.x + w - 4f * d, tl.y + h - 4f * d), 1.3f * d)
        drawLine(SceneMaterials.woodStroke(pal.isDark), Offset(tl.x + w - 4f * d, tl.y + 4f * d), Offset(tl.x + 4f * d, tl.y + h - 4f * d), 1.3f * d)
        drawRoundRect(SceneMaterials.woodStroke(pal.isDark), tl, Size(w, h), CornerRadius(3.5f * d, 3.5f * d), style = Stroke(1.8f * d))
    }
    if (label.isNotEmpty()) {
        drawLabel(label, center.x, center.y + 4f * d, Color.White, 10.5f * d, Paint.Align.CENTER, alreadyScaled = true)
    }
}

/** Bold, properly-scaled brass/steel laboratory cannon on spoked carriage */
fun DrawScope.drawCannon(origin: Offset, angleDeg: Double, pal: CanvasPalette) {
    val d = dpPx
    rotate(-angleDeg.toFloat(), pivot = origin) {
        val barrel = Path().apply {
            moveTo(origin.x - 10f * d, origin.y - 8f * d)
            lineTo(origin.x + 28f * d, origin.y - 5.2f * d)
            lineTo(origin.x + 28f * d, origin.y + 5.2f * d)
            lineTo(origin.x - 10f * d, origin.y + 8f * d)
            close()
        }
        drawPath(barrel, SceneMaterials.steelDark(pal.isDark))
        drawLine(SceneMaterials.steelHighlight(pal.isDark), Offset(origin.x - 6f * d, origin.y - 3.5f * d), Offset(origin.x + 24f * d, origin.y - 2.5f * d), 2f * d)
        drawPath(barrel, SceneMaterials.steelHighlight(pal.isDark).copy(alpha = 0.65f), style = Stroke(1.2f * d))
        // Breech knob & brass muzzle ring
        drawCircle(SceneMaterials.brassFill(pal.isDark), 4.5f * d, Offset(origin.x - 11f * d, origin.y))
        drawRoundRect(SceneMaterials.brassFill(pal.isDark), Offset(origin.x + 25f * d, origin.y - 6.8f * d), Size(4.5f * d, 13.6f * d), CornerRadius(1.5f * d, 1.5f * d))
    }
    // Wooden carriage trail + spoked wheel
    val wheelCenter = Offset(origin.x - 2f * d, origin.y + 6f * d)
    drawCircle(SceneMaterials.woodFill(pal.isDark), 10.5f * d, wheelCenter)
    drawCircle(SceneMaterials.woodStroke(pal.isDark), 10.5f * d, wheelCenter, style = Stroke(2.2f * d))
    for (k in 0..3) {
        val a = k * PI / 4
        drawLine(
            SceneMaterials.woodStroke(pal.isDark),
            Offset(wheelCenter.x - cos(a).toFloat() * 9f * d, wheelCenter.y - sin(a).toFloat() * 9f * d),
            Offset(wheelCenter.x + cos(a).toFloat() * 9f * d, wheelCenter.y + sin(a).toFloat() * 9f * d),
            1.3f * d
        )
    }
    drawCircle(SceneMaterials.brassFill(pal.isDark), 3.2f * d, wheelCenter)
}

/** Properly proportioned house with roof, chimney, lit windows, and flanking pine trees */
fun DrawScope.drawHouseWithTrees(x: Float, groundY: Float, pal: CanvasPalette, scale: Float = 1f) {
    val s = dpPx * scale
    val hw = 30f * s
    val hh = 21f * s
    val wallCol = if (pal.isDark) Color(0xFF544F46) else Color(0xFFEBE6D8)
    val roofCol = Color(0xFFB8543F)
    val winCol = if (pal.isDark) Color(0xFFF0C85A) else Color(0xFF4D6B5E)

    listOf(-hw * 0.85f, hw * 0.85f).forEach { dx ->
        val tx = x + dx
        val tree = Path().apply {
            moveTo(tx, groundY - 24f * s)
            lineTo(tx - 8f * s, groundY - 4f * s)
            lineTo(tx + 8f * s, groundY - 4f * s)
            close()
        }
        drawPath(tree, if (pal.isDark) Color(0xFF335B3F) else Color(0xFF4C7A56))
        drawRect(SceneMaterials.woodStroke(pal.isDark), Offset(tx - 1.8f * s, groundY - 4.5f * s), Size(3.6f * s, 4.5f * s))
    }
    // Chimney
    drawRect(SceneMaterials.steelDark(pal.isDark), Offset(x + hw * 0.18f, groundY - hh - 13f * s), Size(5f * s, 10f * s))
    // Body
    drawRect(wallCol, Offset(x - hw / 2f, groundY - hh), Size(hw, hh))
    drawRect(pal.axis.copy(alpha = 0.55f), Offset(x - hw / 2f, groundY - hh), Size(hw, hh), style = Stroke(1f * s))
    // Roof
    val roof = Path().apply {
        moveTo(x - hw * 0.62f, groundY - hh)
        lineTo(x, groundY - hh - 14f * s)
        lineTo(x + hw * 0.62f, groundY - hh)
        close()
    }
    drawPath(roof, roofCol)
    // Door & lit windows
    drawRect(SceneMaterials.woodStroke(pal.isDark), Offset(x - 3.5f * s, groundY - 10.5f * s), Size(7f * s, 10.5f * s))
    drawRect(winCol, Offset(x - hw * 0.36f, groundY - hh + 5f * s), Size(6f * s, 6f * s))
    drawRect(winCol, Offset(x + hw * 0.16f, groundY - hh + 5f * s), Size(6f * s, 6f * s))
}

/** Properly proportioned steam locomotive train with smoke puffs, brass boiler trim, and headlight */
fun DrawScope.drawLocomotive(center: Offset, pal: CanvasPalette, puffPhase: Double = 0.0, scale: Float = 1f) {
    val s = dpPx * scale
    val x = center.x
    val y = center.y
    val bodyCol = if (pal.isDark) Color(0xFF454A52) else Color(0xFF3B3F46)
    val cabCol = if (pal.isDark) Color(0xFF5A606A) else Color(0xFF4F555E)
    val trimCol = SceneMaterials.brassFill(pal.isDark)

    // Rising steam puffs
    for (k in 0..3) {
        val u = ((puffPhase + k * 0.25) % 1.0).toFloat()
        val px = x + 14f * s - u * 26f * s
        val py = y - 22f * s - u * 22f * s
        drawCircle(Color(0xFFD8D5CC).copy(alpha = (1f - u) * 0.36f), (4f + u * 6.5f) * s, Offset(px, py))
    }
    // Boiler
    drawRoundRect(bodyCol, Offset(x - 9f * s, y - 13f * s), Size(30f * s, 15f * s), CornerRadius(3f * s, 3f * s))
    drawLine(SceneMaterials.steelHighlight(pal.isDark).copy(alpha = 0.5f), Offset(x - 6f * s, y - 10f * s), Offset(x + 18f * s, y - 10f * s), 1.4f * s)
    // Smokestack
    drawRect(bodyCol, Offset(x + 11f * s, y - 22f * s), Size(5.5f * s, 10f * s))
    drawRect(trimCol, Offset(x + 10f * s, y - 23f * s), Size(7.5f * s, 2.4f * s))
    // Cab
    drawRect(cabCol, Offset(x - 23f * s, y - 21f * s), Size(15f * s, 23f * s))
    drawRect(trimCol, Offset(x - 25f * s, y - 23f * s), Size(19f * s, 2.8f * s))
    // Warm lit cab window
    drawRect(Color(0xFFF0C85A), Offset(x - 19f * s, y - 17f * s), Size(7.5f * s, 7.5f * s))
    // Headlight + soft beam cone
    val beam = Path().apply {
        moveTo(x + 22f * s, y - 8f * s)
        lineTo(x + 56f * s, y - 18f * s)
        lineTo(x + 56f * s, y + 3f * s)
        close()
    }
    drawPath(beam, Color(0x28F5D469))
    drawCircle(Color(0xFFF5D469), 3.2f * s, Offset(x + 21.5f * s, y - 8f * s))
    // Spoked wheels + coupling rod
    val wy = y + 5.5f * s
    listOf(-15f, -2.5f, 10f).forEach { wx ->
        drawCircle(SceneMaterials.steelDark(pal.isDark), 5.2f * s, Offset(x + wx * s, wy))
        drawCircle(trimCol, 5.2f * s, Offset(x + wx * s, wy), style = Stroke(1.6f * s))
    }
    drawLine(trimCol, Offset(x - 15f * s, wy), Offset(x + 10f * s, wy), 1.7f * s)
}

/** Spoked brass pulley wheel with ceiling bracket (density-scaled) */
fun DrawScope.drawPulleyWheel(center: Offset, radius: Float, angleRad: Double, pal: CanvasPalette, alreadyScaled: Boolean = false) {
    val d = dpPx
    val r = if (alreadyScaled) radius else radius * (d / 1.45f).coerceAtLeast(1f)
    drawLine(SceneMaterials.steelFill(pal.isDark), Offset(center.x, 0f), Offset(center.x, center.y), 4.5f * d)
    drawCircle(SceneMaterials.brassDark(pal.isDark), r, center)
    drawCircle(SceneMaterials.brassFill(pal.isDark), r * 0.84f, center)
    drawCircle(pal.bg, r * 0.60f, center)
    for (k in 0..3) {
        val a = angleRad + k * PI / 4
        drawLine(
            SceneMaterials.brassDark(pal.isDark),
            Offset(center.x - cos(a).toFloat() * r * 0.72f, center.y - sin(a).toFloat() * r * 0.72f),
            Offset(center.x + cos(a).toFloat() * r * 0.72f, center.y + sin(a).toFloat() * r * 0.72f),
            2.2f * d
        )
    }
    drawCircle(SceneMaterials.steelHighlight(pal.isDark), r * 0.22f, center)
    drawCircle(SceneMaterials.brassFill(pal.isDark), r, center, style = Stroke(2f * d))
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
    val d = dpPx
    val tankW = right - left
    val waterPath = Path().apply {
        moveTo(left, waterY)
        val n = 28
        for (i in 0..n) {
            val u = i.toFloat() / n
            val wx = left + u * tankW
            val wy = waterY + sin(u * 10.0 + wavePhase * 3.0).toFloat() * 2.6f * d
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
    drawLine(pal.primary.copy(alpha = 0.72f), Offset(left + 2f * d, waterY), Offset(right - 2f * d, waterY), 2f * d)

    val glassPath = Path().apply {
        moveTo(left, top)
        lineTo(left, bottom)
        lineTo(right, bottom)
        lineTo(right, top)
    }
    drawPath(glassPath, SceneMaterials.glassBorder(pal.isDark), style = Stroke(3.2f * d, join = StrokeJoin.Round, cap = StrokeCap.Round))
    for (k in 1..6) {
        val ty = bottom - k * (bottom - top) / 7f
        drawLine(SceneMaterials.glassBorder(pal.isDark), Offset(left + 3f * d, ty), Offset(left + (if (k % 2 == 0) 13f else 8f) * d, ty), 1.3f * d)
    }
}

/** Realistic biconvex or biconcave optical glass lens */
fun DrawScope.drawGlassLens(cx: Float, topY: Float, botY: Float, converging: Boolean, pal: CanvasPalette) {
    val d = dpPx
    val halfH = (botY - topY) / 2f
    val cy = (topY + botY) / 2f
    val lensPath = if (converging) {
        Path().apply {
            moveTo(cx, topY)
            quadraticTo(cx + 16f * d, cy, cx, botY)
            quadraticTo(cx - 16f * d, cy, cx, topY)
            close()
        }
    } else {
        Path().apply {
            moveTo(cx - 10f * d, topY)
            lineTo(cx + 10f * d, topY)
            quadraticTo(cx + 3f * d, cy, cx + 10f * d, botY)
            lineTo(cx - 10f * d, botY)
            quadraticTo(cx - 3f * d, cy, cx - 10f * d, topY)
            close()
        }
    }
    drawPath(lensPath, SceneMaterials.glassTint(pal.isDark))
    drawPath(lensPath, SceneMaterials.glassBorder(pal.isDark), style = Stroke(2f * d))
    drawLine(Color.White.copy(alpha = 0.28f), Offset(cx - 2.5f * d, topY + halfH * 0.3f), Offset(cx - 2.5f * d, topY + halfH * 0.85f), 1.8f * d, cap = StrokeCap.Round)
}

/** Classic optics lit candle object */
fun DrawScope.drawCandle(baseX: Float, baseY: Float, height: Float, pal: CanvasPalette, color: Color = pal.primary) {
    val d = dpPx
    val sign = if (height >= 0f) -1f else 1f
    val absH = abs(height).coerceAtLeast(18f * d)
    val bodyH = absH * 0.72f
    val topY = baseY + sign * bodyH
    val tipY = baseY + sign * absH
    val halfW = 5f * d

    drawRoundRect(
        color = color.copy(alpha = 0.88f),
        topLeft = Offset(baseX - halfW, min(baseY, topY)),
        size = Size(halfW * 2f, bodyH),
        cornerRadius = CornerRadius(2f * d, 2f * d)
    )
    drawRoundRect(
        color = pal.axis.copy(alpha = 0.5f),
        topLeft = Offset(baseX - halfW, min(baseY, topY)),
        size = Size(halfW * 2f, bodyH),
        cornerRadius = CornerRadius(2f * d, 2f * d),
        style = Stroke(1.1f * d)
    )
    val flame = Path().apply {
        moveTo(baseX, tipY)
        quadraticTo(baseX + 6f * d, topY + sign * absH * 0.12f, baseX, topY)
        quadraticTo(baseX - 6f * d, topY + sign * absH * 0.12f, baseX, tipY)
        close()
    }
    drawPath(flame, Color(0xFFF59E0B))
    drawCircle(Color(0xFFFFF3B0), 2.2f * d, Offset(baseX, topY + sign * absH * 0.10f))
}

/** Beveled metallic bar magnet with N/S poles */
fun DrawScope.drawBarMagnet(cx: Float, cy: Float, width: Float, height: Float, pal: CanvasPalette, alreadyScaled: Boolean = false) {
    val d = dpPx
    val sc = if (alreadyScaled) 1f else (d / 1.45f).coerceAtLeast(1f)
    val w = width * sc; val h = height * sc
    val hw = w / 2f; val hh = h / 2f
    drawRoundRect(Color(0xFFDC4A3E), Offset(cx - hw, cy - hh), Size(hw, h), CornerRadius(3.5f * d, 3.5f * d))
    drawRoundRect(pal.primary, Offset(cx, cy - hh), Size(hw, h), CornerRadius(3.5f * d, 3.5f * d))
    drawLine(Color.White.copy(alpha = 0.30f), Offset(cx - hw + 3f * d, cy - hh + 2.5f * d), Offset(cx + hw - 3f * d, cy - hh + 2.5f * d), 1.8f * d)
    drawRoundRect(Color.Black.copy(alpha = 0.4f), Offset(cx - hw, cy - hh), Size(w, h), CornerRadius(3.5f * d, 3.5f * d), style = Stroke(1.6f * d))
    drawLabel("N", cx - hw * 0.5f, cy + 4.5f * d, Color.White, 12f * d, Paint.Align.CENTER, alreadyScaled = true)
    drawLabel("S", cx + hw * 0.5f, cy + 4.5f * d, pal.bg, 12f * d, Paint.Align.CENTER, alreadyScaled = true)
}

/** Layered copper solenoid coil */
fun DrawScope.drawCopperCoil(cx: Float, cy: Float, turns: Int, width: Float, height: Float, pal: CanvasPalette, alreadyScaled: Boolean = false) {
    val d = dpPx
    val sc = if (alreadyScaled) 1f else (d / 1.45f).coerceAtLeast(1f)
    val w = width * sc; val h = height * sc
    val halfW = w / 2f; val halfH = h / 2f
    drawRoundRect(
        SceneMaterials.steelDark(pal.isDark).copy(alpha = 0.55f),
        Offset(cx - halfW - 5f * d, cy - halfH + 5f * d),
        Size(w + 10f * d, h - 10f * d),
        CornerRadius(5f * d, 5f * d)
    )
    val n = turns.coerceIn(4, 12)
    val step = w / n
    for (i in 0 until n) {
        val x = cx - halfW + i * step + step * 0.5f
        drawOval(SceneMaterials.copperDark(pal.isDark), Offset(x - 5f * d, cy - halfH), Size(10f * d, h), style = Stroke(3.8f * d))
        drawOval(SceneMaterials.copperFill(pal.isDark), Offset(x - 5f * d, cy - halfH), Size(10f * d, h), style = Stroke(2.2f * d))
    }
}

/** Luminous star with layered soft corona */
fun DrawScope.drawStarCorona(center: Offset, radius: Float, alreadyScaled: Boolean = false) {
    val r = if (alreadyScaled) radius else radius * (dpPx / 1.45f).coerceAtLeast(1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF5CC), Color(0xFFF5B73B), Color(0x55E58E26), Color.Transparent),
            center = center,
            radius = r * 2.4f
        ),
        radius = r * 2.4f,
        center = center
    )
    drawCircle(Color(0xFFFFF6D6), r * 0.72f, center)
}

/** Thermal burner (hot) or ice block (cold) indicator */
fun DrawScope.drawThermalPlate(left: Float, top: Float, width: Float, height: Float, hot: Boolean, pal: CanvasPalette) {
    val d = dpPx
    val col = if (hot) Color(0xFFD95338) else Color(0xFF4D9E9E)
    drawRoundRect(col.copy(alpha = 0.28f), Offset(left, top), Size(width, height), CornerRadius(5f * d, 5f * d))
    drawRoundRect(col, Offset(left, top), Size(width, height), CornerRadius(5f * d, 5f * d), style = Stroke(1.6f * d))
    val count = 5
    for (i in 0 until count) {
        val fx = left + width * (i + 0.5f) / count
        if (hot) {
            val f = Path().apply {
                moveTo(fx, top - 10f * d)
                quadraticTo(fx + 4.5f * d, top - 3f * d, fx, top)
                quadraticTo(fx - 4.5f * d, top - 3f * d, fx, top - 10f * d)
                close()
            }
            drawPath(f, Color(0xFFF59E0B))
        } else {
            drawLine(col, Offset(fx - 4f * d, top + height * 0.5f), Offset(fx + 4f * d, top + height * 0.5f), 1.5f * d)
            drawLine(col, Offset(fx, top + height * 0.5f - 4f * d), Offset(fx, top + height * 0.5f + 4f * d), 1.5f * d)
        }
    }
}
