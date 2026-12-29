package com.minevra.physics.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.physics.data.ExperimentsCatalog
import com.minevra.physics.model.AppLang
import com.minevra.physics.model.CategoryId
import com.minevra.physics.model.ExperimentLevel
import com.minevra.physics.model.ExperimentMeta

private enum class LevelFilter { ALL, PART1, PART2, FAVORITES }

@Composable
fun CatalogScreen(
    lang: AppLang,
    favorites: Set<String>,
    onSelectExperiment: (ExperimentMeta) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalAppColors.current
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var levelFilter by remember { mutableStateOf(LevelFilter.ALL) }
    var selectedCategory by remember { mutableStateOf<CategoryId?>(null) }

    val visibleCategories = remember(levelFilter) {
        when (levelFilter) {
            LevelFilter.PART1 -> CategoryId.entries.filter { it.level == ExperimentLevel.PART1 }
            LevelFilter.PART2 -> CategoryId.entries.filter { it.level == ExperimentLevel.PART2 }
            else -> CategoryId.entries
        }
    }

    val filtered = remember(query, levelFilter, selectedCategory, favorites, lang) {
        val q = query.trim().lowercase()
        ExperimentsCatalog.all.filter { exp ->
            val levelOk = when (levelFilter) {
                LevelFilter.ALL -> true
                LevelFilter.PART1 -> exp.level == ExperimentLevel.PART1
                LevelFilter.PART2 -> exp.level == ExperimentLevel.PART2
                LevelFilter.FAVORITES -> exp.id in favorites
            }
            val catOk = selectedCategory == null || exp.category == selectedCategory
            val qOk = q.isEmpty() ||
                exp.titleTr.lowercase().contains(q) ||
                exp.titleEn.lowercase().contains(q) ||
                exp.category.title(lang).lowercase().contains(q)
            levelOk && catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
    ) {
        // Minimal top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (searchOpen) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = colors.text, fontSize = 15.sp),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        Box {
                            if (query.isEmpty()) {
                                Text(
                                    text = if (lang == AppLang.TR) "Deney ara..." else "Search experiments...",
                                    color = colors.textMuted,
                                    fontSize = 15.sp
                                )
                            }
                            inner()
                        }
                    }
                )
                IconButton(onClick = { query = ""; searchOpen = false }) {
                    Icon(Icons.Outlined.Close, contentDescription = null, tint = colors.textMuted)
                }
            } else {
                Text(
                    text = "Minevra Physics",
                    color = colors.text,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { searchOpen = true }) {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = colors.textMuted)
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Outlined.Settings, contentDescription = null, tint = colors.textMuted)
                }
            }
        }

        // Level filter row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                LevelFilter.ALL to (if (lang == AppLang.TR) "Tümü" else "All"),
                LevelFilter.PART1 to (if (lang == AppLang.TR) "Lise" else "Intro"),
                LevelFilter.PART2 to (if (lang == AppLang.TR) "Üniversite" else "Advanced"),
                LevelFilter.FAVORITES to (if (lang == AppLang.TR) "Favoriler" else "Favorites")
            ).forEach { (lf, label) ->
                FilterPill(
                    text = label,
                    selected = levelFilter == lf,
                    onClick = {
                        levelFilter = lf
                        selectedCategory = null
                    }
                )
            }
        }

        // Category row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterPill(
                text = if (lang == AppLang.TR) "Tüm Konular" else "All Topics",
                selected = selectedCategory == null,
                secondary = true,
                onClick = { selectedCategory = null }
            )
            visibleCategories.forEach { cat ->
                FilterPill(
                    text = cat.title(lang),
                    selected = selectedCategory == cat,
                    secondary = true,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat }
                )
            }
        }

        HorizontalDivider(color = colors.border, thickness = 1.dp)

        // Clean flat list of experiments
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { exp ->
                val isFav = exp.id in favorites
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectExperiment(exp) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exp.title(lang),
                            color = colors.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = exp.category.title(lang),
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = { onToggleFavorite(exp.id) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                            contentDescription = null,
                            tint = if (isFav) colors.accent else colors.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                HorizontalDivider(
                    color = colors.border,
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun FilterPill(
    text: String,
    selected: Boolean,
    secondary: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val activeColor = if (secondary) colors.accentSecondary else colors.accent
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) activeColor.copy(alpha = 0.14f) else colors.surface)
            .border(1.dp, if (selected) activeColor else colors.border, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) activeColor else colors.textMuted
        )
    }
}
