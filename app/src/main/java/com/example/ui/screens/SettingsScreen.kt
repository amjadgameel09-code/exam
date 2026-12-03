package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.prefs.AppSettings
import com.example.ui.ManualSyncState
import com.example.ui.components.BentoCard
import com.example.ui.components.EditorialEasing
import com.example.ui.components.SlidingTwoOptionToggle
import com.example.ui.components.snappyClickable
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AppColorTheme
import com.example.ui.theme.LocalMiqyasColors
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AppSettings,
    storedAyahCount: Int,
    manualSyncState: ManualSyncState,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectColorTheme: (AppColorTheme) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onPreviewSound: () -> Unit,
    onQuranFontSizeChange: (Float) -> Unit,
    onRefreshQuranData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.nav_settings),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }

            // Group 1: Appearance & Compact 4-Column Gradient Swatch Picker
            item {
                PreferenceGroupSection(title = stringResource(R.string.settings_appearance)) {
                    SlidingTwoOptionToggle(
                        firstLabel = stringResource(R.string.settings_dark_mode),
                        secondLabel = stringResource(R.string.settings_light_mode),
                        selectedIndex = if (settings.isDarkMode) 0 else 1,
                        onSelect = { onToggleDarkMode(it == 0) },
                        firstTestTag = "settings_dark_mode",
                        secondTestTag = "settings_light_mode",
                        firstIcon = Icons.Outlined.DarkMode,
                        secondIcon = Icons.Outlined.LightMode,
                        containerColor = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = extra.border, thickness = 0.85.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "سمة الألوان",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = settings.colorTheme.arabicName,
                            style = MaterialTheme.typography.labelSmall,
                            color = primary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Compact 4-Item Horizontal Gradient Swatch Grid with Glowing Active Ring
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppColorTheme.entries.forEach { theme ->
                            CompactGradientSwatchItem(
                                theme = theme,
                                isDark = settings.isDarkMode,
                                selected = settings.colorTheme == theme,
                                onClick = { onSelectColorTheme(theme) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_swatch_${theme.id}")
                            )
                        }
                    }
                }
            }

            // Group 2: Quran Typography with Live Ivory Preview & Clean Arabic Unit ("29 نقطة")
            item {
                PreferenceGroupSection(title = stringResource(R.string.settings_typography)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "حجم الآيات",
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.textSecondary
                        )
                        Text(
                            text = "${settings.quranFontSizeSp.roundToInt()} نقطة",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("quran_font_size_value")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Slider(
                        value = settings.quranFontSizeSp,
                        onValueChange = onQuranFontSizeChange,
                        valueRange = 18f..36f,
                        steps = 17,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quran_font_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = primary,
                            activeTrackColor = primary,
                            inactiveTrackColor = extra.surfaceElevated
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Compact Live Preview Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (extra.isDark) MaterialTheme.colorScheme.background.copy(alpha = 0.72f)
                                else extra.surfaceElevated.copy(alpha = 0.65f)
                            )
                            .border(0.85.dp, extra.border, RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            fontFamily = AmiriFontFamily,
                            fontSize = settings.quranFontSizeSp.sp,
                            lineHeight = (settings.quranFontSizeSp * 2.1f).sp,
                            color = extra.quranText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Group 3: Audio Alerts
            item {
                PreferenceGroupSection(title = "الأصوات والتنبيهات") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (settings.soundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                                contentDescription = null,
                                tint = if (settings.soundEnabled) primary else extra.textMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "نغمات التنبيه",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "نغمات انتهاء الوقت والاختبار (أوفلاين)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textMuted
                                )
                            }
                        }

                        Switch(
                            checked = settings.soundEnabled,
                            onCheckedChange = onToggleSound,
                            modifier = Modifier.testTag("settings_sound_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = primary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = extra.border, thickness = 0.85.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .snappyClickable(onClick = onPreviewSound)
                            .padding(vertical = 6.dp)
                            .testTag("preview_sound_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GraphicEq,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "تجربة صوت الانتهاء",
                            style = MaterialTheme.typography.labelLarge,
                            color = primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Group 4: Local Offline Mushaf Data
            item {
                PreferenceGroupSection(title = stringResource(R.string.settings_storage)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (storedAyahCount >= 6236) {
                                stringResource(R.string.settings_storage_ready)
                            } else {
                                "محفوظ محلياً ($storedAyahCount آية)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.testTag("offline_status_badge")
                        )
                    }

                    if (manualSyncState.isSyncing) {
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { manualSyncState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.5.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = primary,
                            trackColor = extra.surfaceElevated,
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = manualSyncState.detailText,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = extra.border, thickness = 0.85.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .snappyClickable(
                                enabled = !manualSyncState.isSyncing,
                                onClick = onRefreshQuranData
                            )
                            .padding(vertical = 6.dp)
                            .testTag("refresh_quran_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudSync,
                            contentDescription = null,
                            tint = if (manualSyncState.isSyncing) extra.textMuted else primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = if (manualSyncState.isSyncing) {
                                "جاري التحديث..."
                            } else {
                                stringResource(R.string.settings_refresh_quran)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (manualSyncState.isSyncing) extra.textMuted else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreferenceGroupSection(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val extra = LocalMiqyasColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = extra.textMuted,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        BentoCard(
            contentPadding = PaddingValues(18.dp),
            content = content
        )
    }
}

@Composable
private fun CompactGradientSwatchItem(
    theme: AppColorTheme,
    isDark: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalMiqyasColors.current
    val swatchPrimary = if (isDark) theme.darkPrimary else theme.lightPrimary
    val swatchDeep = if (isDark) theme.darkPrimaryDeep else theme.lightPrimaryDeep
    val labelColor by animateColorAsState(
        targetValue = if (selected) swatchPrimary else extra.textSecondary,
        animationSpec = tween(200, easing = EditorialEasing),
        label = "swatch_label_${theme.id}"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .snappyClickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Gradient Circle Swatch with Glowing Selection Ring
        Box(
            modifier = Modifier
                .size(44.dp)
                .then(
                    if (selected) {
                        Modifier.drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(swatchPrimary.copy(alpha = 0.34f), Color.Transparent),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.maxDimension * 0.72f
                                ),
                                radius = size.maxDimension * 0.72f,
                                center = Offset(size.width / 2f, size.height / 2f)
                            )
                        }
                    } else Modifier
                )
                .clip(CircleShape)
                .then(
                    if (selected) {
                        Modifier.border(1.75.dp, swatchPrimary, CircleShape)
                    } else {
                        Modifier.border(0.85.dp, extra.border, CircleShape)
                    }
                )
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(swatchPrimary, swatchDeep)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = if (isDark) theme.darkOnPrimary else theme.lightOnPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Text(
            text = theme.shortName,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
