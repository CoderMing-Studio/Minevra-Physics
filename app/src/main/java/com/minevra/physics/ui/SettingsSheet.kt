package com.minevra.physics.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.physics.model.AccentChoice
import com.minevra.physics.model.AppLang
import com.minevra.physics.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    themeMode: ThemeMode,
    accentChoice: AccentChoice,
    lang: AppLang,
    onThemeChange: (ThemeMode) -> Unit,
    onAccentChange: (AccentChoice) -> Unit,
    onLangChange: (AppLang) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        contentColor = colors.text
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = if (lang == AppLang.TR) "Ayarlar" else "Settings",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.text
            )

            // Theme
            SettingSection(label = if (lang == AppLang.TR) "Tema" else "Theme") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ThemeMode.DARK to (if (lang == AppLang.TR) "Koyu" else "Dark"),
                        ThemeMode.LIGHT to (if (lang == AppLang.TR) "Açık" else "Light"),
                        ThemeMode.SYSTEM to (if (lang == AppLang.TR) "Sistem" else "System")
                    ).forEach { (mode, title) ->
                        OptionChip(
                            label = title,
                            selected = themeMode == mode,
                            onClick = { onThemeChange(mode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Accent
            SettingSection(label = if (lang == AppLang.TR) "Vurgu Rengi" else "Accent") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccentOptionChip(
                        label = if (lang == AppLang.TR) "Yeşil" else "Green",
                        swatch = Color(0xFF22C55E),
                        selected = accentChoice == AccentChoice.GREEN,
                        onClick = { onAccentChange(AccentChoice.GREEN) },
                        modifier = Modifier.weight(1f)
                    )
                    AccentOptionChip(
                        label = if (lang == AppLang.TR) "Mor" else "Purple",
                        swatch = Color(0xFFA855F7),
                        selected = accentChoice == AccentChoice.PURPLE,
                        onClick = { onAccentChange(AccentChoice.PURPLE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Language
            SettingSection(label = if (lang == AppLang.TR) "Dil" else "Language") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLang.entries.forEach { l ->
                        OptionChip(
                            label = l.label,
                            selected = lang == l,
                            onClick = { onLangChange(l) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun SettingSection(label: String, content: @Composable () -> Unit) {
    val colors = LocalAppColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, fontSize = 12.sp, color = colors.textMuted, fontWeight = FontWeight.Medium)
        content()
    }
}

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) colors.accentSubtle else colors.surfaceElevated)
            .border(1.dp, if (selected) colors.accent else colors.border, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.accent else colors.text
        )
    }
}

@Composable
private fun AccentOptionChip(
    label: String,
    swatch: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) colors.accentSubtle else colors.surfaceElevated)
            .border(1.dp, if (selected) colors.accent else colors.border, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(swatch)
        )
        Spacer(Modifier.size(8.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.accent else colors.text
        )
    }
}
