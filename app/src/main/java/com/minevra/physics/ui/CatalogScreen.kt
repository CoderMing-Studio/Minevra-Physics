package com.minevra.physics.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.physics.data.ExperimentsCatalog
import com.minevra.physics.model.AppLang
import com.minevra.physics.model.CategoryId
import com.minevra.physics.model.ExperimentMeta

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
    var onlyFavorites by remember { mutableStateOf(false) }

    val groupedByCategory = remember(query, onlyFavorites, favorites, lang) {
        val q = query.trim().lowercase()
        val filtered = ExperimentsCatalog.all.filter { exp ->
            val favOk = !onlyFavorites || exp.id in favorites
            val qOk = q.isEmpty() ||
                exp.titleTr.lowercase().contains(q) ||
                exp.titleEn.lowercase().contains(q) ||
                exp.category.title(lang).lowercase().contains(q)
            favOk && qOk
        }
        CategoryId.entries.mapNotNull { cat ->
            val items = filtered.filter { it.category == cat }
            if (items.isEmpty()) null else cat to items
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Modern clean top bar (no glow, crisp tonal icon buttons)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (searchOpen) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = colors.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { inner ->
                            if (query.isEmpty()) {
                                Text(
                                    text = if (lang == AppLang.TR) "Deney veya konu ara..." else "Search experiments...",
                                    color = colors.textMuted,
                                    fontSize = 14.sp
                                )
                            }
                            inner()
                        }
                    )
                }
                TonalIconButton(
                    icon = Icons.Outlined.Close,
                    active = false,
                    onClick = { query = ""; searchOpen = false }
                )
            } else {
                Text(
                    text = "Minevra Physics",
                    color = colors.text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.4).sp,
                    modifier = Modifier.weight(1f)
                )
                TonalIconButton(
                    icon = Icons.Outlined.Search,
                    active = false,
                    onClick = { searchOpen = true }
                )
                TonalIconButton(
                    icon = if (onlyFavorites) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                    active = onlyFavorites,
                    onClick = { onlyFavorites = !onlyFavorites }
                )
                TonalIconButton(
                    icon = Icons.Outlined.Settings,
                    active = false,
                    onClick = onOpenSettings
                )
            }
        }

        HorizontalDivider(color = colors.border, thickness = 1.dp)

        if (groupedByCategory.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (onlyFavorites) {
                        if (lang == AppLang.TR) "Henüz favori deney yok." else "No favorite experiments yet."
                    } else {
                        if (lang == AppLang.TR) "Sonuç bulunamadı." else "No results found."
                    },
                    color = colors.textMuted,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(groupedByCategory, key = { it.first.name }) { (category, list) ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Category section header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = category.title(lang),
                                color = colors.text,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.2).sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.border, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${list.size}",
                                    color = colors.textMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Horizontally scrollable cards with procedural code-drawn illustrations
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(list, key = { it.id }) { exp ->
                                val isFav = exp.id in favorites
                                ExperimentCard(
                                    meta = exp,
                                    lang = lang,
                                    isFavorite = isFav,
                                    onClick = { onSelectExperiment(exp) },
                                    onToggleFavorite = { onToggleFavorite(exp.id) }
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun ExperimentCard(
    meta: ExperimentMeta,
    lang: AppLang,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .width(184.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
        ) {
            ExperimentThumbnail(
                experimentId = meta.id,
                modifier = Modifier.fillMaxSize()
            )
            // Compact modern favorite button on card corner
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.surface.copy(alpha = 0.88f))
                    .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggleFavorite),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                    contentDescription = null,
                    tint = if (isFavorite) colors.accent else colors.textMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        HorizontalDivider(color = colors.border, thickness = 1.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = meta.title(lang),
                color = colors.text,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TonalIconButton(
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) colors.accentSubtle else colors.surface)
            .border(1.dp, if (active) colors.accent else colors.border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) colors.accent else colors.text,
            modifier = Modifier.size(19.dp)
        )
    }
}
