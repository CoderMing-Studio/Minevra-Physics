package com.minevra.physics.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.physics.experiments.ExperimentRegistry
import com.minevra.physics.model.AppLang
import com.minevra.physics.model.ControlDef
import com.minevra.physics.model.ExperimentMeta
import com.minevra.physics.model.ExperimentSpec
import com.minevra.physics.model.ParamsMap
import com.minevra.physics.model.fmt
import kotlin.math.round

@Composable
fun ExperimentScreen(
    meta: ExperimentMeta,
    lang: AppLang,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    @Suppress("UNCHECKED_CAST")
    val spec = remember(meta.id) { ExperimentRegistry.get(meta.id) as ExperimentSpec<Any> }
    ExperimentScreenBody(
        meta = meta,
        spec = spec,
        lang = lang,
        isFavorite = isFavorite,
        onToggleFavorite = onToggleFavorite,
        onBack = onBack
    )
}

@Composable
private fun <S> ExperimentScreenBody(
    meta: ExperimentMeta,
    spec: ExperimentSpec<S>,
    lang: AppLang,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalAppColors.current
    val renderStyle = LocalRenderStyle.current
    val pal = colors.toCanvasPalette(illustrated = renderStyle == com.minevra.physics.model.RenderStyle.ILLUSTRATED)

    var params by remember(meta.id) { mutableStateOf(ParamsMap(spec.defaultParams)) }
    var simState by remember(meta.id) { mutableStateOf(spec.initState(ParamsMap(spec.defaultParams))) }
    var running by remember(meta.id) { mutableStateOf(spec.autoStart) }
    var speed by remember(meta.id) { mutableDoubleStateOf(1.0) }
    var frameTick by remember(meta.id) { mutableIntStateOf(0) }
    var activeTab by remember(meta.id) { mutableIntStateOf(0) }

    // 60/120 FPS simulation loop
    LaunchedEffect(meta.id, running) {
        if (!running) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val rawDt = ((now - lastNanos) / 1_000_000_000.0).coerceIn(0.001, 0.05)
                    spec.step(simState, params, rawDt * speed)
                    frameTick++
                }
                lastNanos = now
            }
        }
    }

    val readouts = remember(frameTick, params) { spec.getReadouts(simState, params) }
    val charts = remember(frameTick / 3, params, activeTab) {
        if (activeTab == 1) spec.getCharts(simState, params) else emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Modern clean top bar with tonal rounded buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TonalIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                active = false,
                onClick = onBack
            )
            Text(
                text = meta.title(lang),
                color = colors.text,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            TonalIconButton(
                icon = if (running) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                active = running,
                onClick = { running = !running }
            )
            TonalIconButton(
                icon = Icons.Outlined.Refresh,
                active = false,
                onClick = {
                    simState = spec.initState(params)
                    frameTick++
                }
            )
            TonalIconButton(
                icon = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                active = isFavorite,
                onClick = onToggleFavorite
            )
        }

        HorizontalDivider(color = colors.border, thickness = 1.dp)

        // Simulation canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.15f)
                .background(pal.bg)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(meta.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            spec.onDrag(
                                dragAmount.x,
                                dragAmount.y,
                                change.position.x,
                                change.position.y,
                                size.width.toFloat(),
                                size.height.toFloat(),
                                simState,
                                params
                            )
                            frameTick++
                        }
                    }
                    .pointerInput(meta.id) {
                        detectTapGestures { offset ->
                            spec.onTap(
                                offset.x,
                                offset.y,
                                size.width.toFloat(),
                                size.height.toFloat(),
                                simState,
                                params
                            )
                            frameTick++
                        }
                    }
            ) {
                @Suppress("UNUSED_EXPRESSION")
                frameTick
                @Suppress("UNUSED_EXPRESSION")
                params
                spec.render(this, size.width, size.height, simState, params, pal)
            }
        }

        HorizontalDivider(color = colors.border, thickness = 1.dp)

        // Compact single-row readouts strip with tofu-free math labels
        if (readouts.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                readouts.forEach { item ->
                    val valColor = when (item.accent) {
                        1 -> colors.accent
                        2 -> colors.accentSecondary
                        3 -> colors.amber
                        4 -> colors.red
                        else -> colors.text
                    }
                    Column {
                        Text(
                            text = formatMath(item.label, 11.sp),
                            color = colors.textMuted,
                            fontSize = 11.sp
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = formatMath(item.value, 13.sp),
                                color = valColor,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (item.unit.isNotEmpty()) {
                                Text(
                                    text = formatMath(" ${item.unit}", 11.sp),
                                    color = colors.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.border, thickness = 1.dp)
        }

        // Modern segmented control for Controls / Graphs / Theory (no glow)
        val tabLabels = if (lang == AppLang.TR) {
            listOf("Kontroller", "Grafik", "Teori")
        } else {
            listOf("Controls", "Graphs", "Theory")
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(11.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabLabels.forEachIndexed { idx, label ->
                val selected = activeTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) colors.surfaceElevated else colors.surface)
                        .border(
                            width = 1.dp,
                            color = if (selected) colors.accent else colors.surface,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { activeTab = idx }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) colors.accent else colors.textMuted
                    )
                }
            }
        }

        // Tab content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.95f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                0 -> {
                    // Speed segmented pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lang == AppLang.TR) "Simülasyon Hızı" else "Speed",
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(9.dp))
                                .padding(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            listOf(0.5, 1.0, 2.0).forEach { sp ->
                                val active = speed == sp
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (active) colors.accentSubtle else colors.surface)
                                        .clickable { speed = sp }
                                        .padding(horizontal = 11.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "${if (sp == 1.0) "1" else if (sp == 2.0) "2" else "0.5"}x",
                                        fontSize = 11.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (active) colors.accent else colors.textMuted
                                    )
                                }
                            }
                        }
                    }

                    spec.controls.forEach { ctrl ->
                        when (ctrl) {
                            is ControlDef.Slider -> {
                                val current = params.num(ctrl.id, ctrl.min)
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = formatMath(ctrl.label, 13.sp),
                                            color = colors.text,
                                            fontSize = 13.sp
                                        )
                                        val dec = if (ctrl.step >= 1.0) 0 else if (ctrl.step >= 0.1) 1 else 2
                                        Text(
                                            text = formatMath(
                                                "${fmt(current, dec)}${if (ctrl.unit.isNotEmpty()) " ${ctrl.unit}" else ""}",
                                                12.sp
                                            ),
                                            color = colors.accent,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Slider(
                                        value = current.toFloat().coerceIn(ctrl.min.toFloat(), ctrl.max.toFloat()),
                                        onValueChange = { raw ->
                                            val stepped = round(raw / ctrl.step) * ctrl.step
                                            val next = params.with(ctrl.id, stepped.coerceIn(ctrl.min, ctrl.max))
                                            params = next
                                            if (spec.resetOnParamChange) simState = spec.initState(next)
                                            frameTick++
                                        },
                                        valueRange = ctrl.min.toFloat()..ctrl.max.toFloat(),
                                        colors = SliderDefaults.colors(
                                            thumbColor = colors.accent,
                                            activeTrackColor = colors.accent,
                                            inactiveTrackColor = colors.surfaceElevated
                                        ),
                                        modifier = Modifier.height(28.dp)
                                    )
                                }
                            }
                            is ControlDef.Toggle -> {
                                val checked = params.bool(ctrl.id, false)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.surface)
                                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(formatMath(ctrl.label, 13.sp), color = colors.text, fontSize = 13.sp)
                                    Switch(
                                        checked = checked,
                                        onCheckedChange = { v ->
                                            val next = params.with(ctrl.id, v)
                                            params = next
                                            if (spec.resetOnParamChange) simState = spec.initState(next)
                                            frameTick++
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = colors.bg,
                                            checkedTrackColor = colors.accent,
                                            uncheckedThumbColor = colors.textMuted,
                                            uncheckedTrackColor = colors.surfaceElevated
                                        )
                                    )
                                }
                            }
                            is ControlDef.Select -> {
                                val selectedVal = params.str(ctrl.id, ctrl.options.firstOrNull()?.first ?: "")
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(formatMath(ctrl.label, 13.sp), color = colors.text, fontSize = 13.sp)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ctrl.options.forEach { (value, label) ->
                                            val active = selectedVal == value
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(if (active) colors.accentSecondary.copy(alpha = 0.16f) else colors.surface)
                                                    .border(1.dp, if (active) colors.accentSecondary else colors.border, RoundedCornerShape(9.dp))
                                                    .clickable {
                                                        val next = params.with(ctrl.id, value)
                                                        params = next
                                                        if (spec.resetOnParamChange) simState = spec.initState(next)
                                                        frameTick++
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                                            ) {
                                                Text(
                                                    text = formatMath(label, 12.sp),
                                                    fontSize = 12.sp,
                                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = if (active) colors.accentSecondary else colors.textMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (charts.isEmpty()) {
                        Text(
                            text = if (lang == AppLang.TR) "Bu deney için grafik verisi yok." else "No graph data for this experiment.",
                            color = colors.textMuted,
                            fontSize = 13.sp
                        )
                    } else {
                        charts.forEach { chart -> LiveChartView(chart) }
                    }
                }

                2 -> {
                    Text(
                        text = formatMath(if (lang == AppLang.TR) spec.theoryTr else spec.theoryEn, 13.sp),
                        color = colors.text,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                    spec.formulas.forEach { f ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                                .padding(13.dp)
                        ) {
                            Text(f.label, color = colors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = formatMath(f.expr, 15.sp),
                                color = colors.accent,
                                fontSize = 15.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
