package com.minevra.physics.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

enum class AppLang(val code: String, val label: String) {
    TR("tr", "Türkçe"),
    EN("en", "English")
}

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    DARK("dark"),
    LIGHT("light")
}

enum class AccentChoice(val key: String) {
    GREEN("green"),
    PURPLE("purple")
}

enum class RenderStyle(val key: String) {
    ILLUSTRATED("illustrated"),
    SCHEMATIC("schematic")
}

enum class ExperimentLevel {
    PART1, PART2
}

enum class CategoryId(val tr: String, val en: String, val level: ExperimentLevel) {
    MECHANICS("Mekanik", "Mechanics", ExperimentLevel.PART1),
    FLUIDS_THERMO("Akışkanlar & Termo", "Fluids & Thermo", ExperimentLevel.PART1),
    WAVES_OPTICS("Dalga & Optik", "Waves & Optics", ExperimentLevel.PART1),
    ELECTRICITY_MAGNETISM("Elektrik & Manyetizma", "Electricity & Magnetism", ExperimentLevel.PART1),
    MODERN_PHYSICS("Modern Fizik", "Modern Physics", ExperimentLevel.PART1),

    ANALYTICAL("Analitik Mekanik", "Analytical Mechanics", ExperimentLevel.PART2),
    ELECTRODYNAMICS("Elektrodinamik", "Electrodynamics", ExperimentLevel.PART2),
    QUANTUM("Kuantum Mekaniği", "Quantum Mechanics", ExperimentLevel.PART2),
    STATISTICAL("İstatistiksel Fizik", "Statistical Physics", ExperimentLevel.PART2),
    ADVANCED_OPTICS("İleri Optik & Sinyal", "Advanced Optics", ExperimentLevel.PART2),
    SOLID_STATE("Katıhal Fiziği", "Solid State", ExperimentLevel.PART2),
    RELATIVITY_ASTRO("Görelilik & Astrofizik", "Relativity & Astro", ExperimentLevel.PART2),
    COMPUTATIONAL("Hesaplamalı Fizik", "Computational", ExperimentLevel.PART2);

    fun title(lang: AppLang): String = if (lang == AppLang.TR) tr else en
}

data class ExperimentMeta(
    val id: String,
    val level: ExperimentLevel,
    val category: CategoryId,
    val titleTr: String,
    val titleEn: String,
    val has3D: Boolean = false
) {
    fun title(lang: AppLang): String = if (lang == AppLang.TR) titleTr else titleEn
}

sealed class ControlDef {
    abstract val id: String
    abstract val label: String

    data class Slider(
        override val id: String,
        override val label: String,
        val min: Double,
        val max: Double,
        val step: Double = 0.1,
        val unit: String = ""
    ) : ControlDef()

    data class Toggle(
        override val id: String,
        override val label: String
    ) : ControlDef()

    data class Select(
        override val id: String,
        override val label: String,
        val options: List<Pair<String, String>>
    ) : ControlDef()
}

data class ReadoutItem(
    val label: String,
    val value: String,
    val unit: String = "",
    val accent: Int = 0 // 0=normal, 1=primary(green/purple), 2=secondary(purple/green), 3=amber, 4=red
)

data class ChartPoint(val x: Double, val y: Double)

data class ChartSeries(
    val label: String,
    val colorIndex: Int, // 0=primary, 1=secondary, 2=amber, 3=red
    val points: List<ChartPoint>,
    val dashed: Boolean = false
)

data class ChartConfig(
    val title: String,
    val xLabel: String,
    val yLabel: String,
    val series: List<ChartSeries>,
    val isBar: Boolean = false
)

data class FormulaItem(
    val label: String,
    val expr: String
)

data class CanvasPalette(
    val bg: Color,
    val surface: Color,
    val grid: Color,
    val axis: Color,
    val text: Color,
    val muted: Color,
    val primary: Color,    // Green or Purple
    val secondary: Color,  // Purple or Green
    val amber: Color,
    val red: Color,
    val isDark: Boolean,
    val illustrated: Boolean = true
) {
    fun seriesColor(index: Int): Color = when (index % 4) {
        0 -> primary
        1 -> secondary
        2 -> amber
        else -> red
    }
}

class ParamsMap(private val data: Map<String, Any>) {
    fun num(key: String, default: Double = 0.0): Double = when (val v = data[key]) {
        is Double -> v
        is Float -> v.toDouble()
        is Int -> v.toDouble()
        is Number -> v.toDouble()
        else -> default
    }

    fun bool(key: String, default: Boolean = false): Boolean = (data[key] as? Boolean) ?: default
    fun str(key: String, default: String = ""): String = (data[key] as? String) ?: default
    fun raw(): Map<String, Any> = data
    fun with(key: String, value: Any): ParamsMap = ParamsMap(data + (key to value))
}

interface ExperimentSpec<S> {
    val controls: List<ControlDef>
    val defaultParams: Map<String, Any>
    val formulas: List<FormulaItem>
    val theoryTr: String
    val theoryEn: String
    val autoStart: Boolean get() = true
    val resetOnParamChange: Boolean get() = false

    fun initState(params: ParamsMap): S
    fun step(state: S, params: ParamsMap, dt: Double)
    fun render(scope: DrawScope, w: Float, h: Float, state: S, params: ParamsMap, pal: CanvasPalette)
    fun getReadouts(state: S, params: ParamsMap): List<ReadoutItem>
    fun getCharts(state: S, params: ParamsMap): List<ChartConfig> = emptyList()
    fun onDrag(dx: Float, dy: Float, x: Float, y: Float, w: Float, h: Float, state: S, params: ParamsMap) {}
    fun onTap(x: Float, y: Float, w: Float, h: Float, state: S, params: ParamsMap) {}
}

fun fmt(v: Double, decimals: Int = 2): String {
    if (v.isNaN() || v.isInfinite()) return "—"
    return "%.${decimals}f".format(java.util.Locale.US, v)
}
