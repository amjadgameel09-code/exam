package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.prefs.AppSettings
import com.example.ui.ManualSyncState
import com.example.ui.components.CompactStepperButton
import com.example.ui.components.EditorialEasing
import com.example.ui.components.MiqyasPillBadge
import com.example.ui.components.SlidingTwoOptionToggle
import com.example.ui.components.snappyClickable
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AppColorTheme
import com.example.ui.theme.LocalMiqyasColors
import kotlin.math.roundToInt

private data class FontSizePreset(
    val label: String,
    val sizeSp: Float
)

private val FONT_SIZE_PRESETS = listOf(
    FontSizePreset("صغير", 20f),
    FontSizePreset("متوسط", 24f),
    FontSizePreset("مريح", 29f),
    FontSizePreset("كبير", 34f)
)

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
            // Guaranteed safe bottom clearance (>= 110dp) above the floating glass navigation dock
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Editorial Screen Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.nav_settings),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "تخصيص المظهر وحجم المصحف والتنبيهات المحلية",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textMuted
                    )
                }
            }

            // Logical Group 1: Appearance & Curated Color Palettes (Glassmorphism Card)
            item {
                GlassPreferenceGroup(
                    title = stringResource(R.string.settings_appearance),
                    icon = Icons.Outlined.Palette,
                    ambientAccent = true
                ) {
                    SlidingTwoOptionToggle(
                        firstLabel = stringResource(R.string.settings_dark_mode),
                        secondLabel = stringResource(R.string.settings_light_mode),
                        selectedIndex = if (settings.isDarkMode) 0 else 1,
                        onSelect = { onToggleDarkMode(it == 0) },
                        firstTestTag = "settings_dark_mode",
                        secondTestTag = "settings_light_mode",
                        firstIcon = Icons.Outlined.DarkMode,
                        secondIcon = Icons.Outlined.LightMode,
                        containerColor = MaterialTheme.colorScheme.background.copy(
                            alpha = if (extra.isDark) 0.72f else 0.90f
                        ),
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
                        MiqyasPillBadge(
                            text = settings.colorTheme.arabicName,
                            containerColor = extra.primarySoft,
                            contentColor = primary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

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

            // Logical Group 2: Mushaf Typography & Dedicated Live Preview Module
            item {
                GlassPreferenceGroup(
                    title = stringResource(R.string.settings_typography),
                    icon = Icons.Outlined.MenuBook
                ) {
                    QuranFontLivePreviewModule(
                        fontSizeSp = settings.quranFontSizeSp,
                        onFontSizeChange = onQuranFontSizeChange
                    )
                }
            }

            // Logical Group 3: Offline Audio & Alerts
            item {
                GlassPreferenceGroup(
                    title = "الأصوات والتنبيهات",
                    icon = Icons.Outlined.Notifications
                ) {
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
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (settings.soundEnabled) extra.primarySoft
                                        else extra.surfaceElevated.copy(alpha = 0.65f)
                                    )
                                    .border(0.85.dp, extra.border, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (settings.soundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                                    contentDescription = null,
                                    tint = if (settings.soundEnabled) primary else extra.textMuted,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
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
                                checkedTrackColor = primary,
                                uncheckedBorderColor = extra.glassBorder,
                                uncheckedTrackColor = extra.surfaceElevated
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = extra.border, thickness = 0.85.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(13.dp))
                            .background(extra.surfaceElevated.copy(alpha = if (extra.isDark) 0.58f else 0.85f))
                            .border(0.85.dp, extra.border, RoundedCornerShape(13.dp))
                            .snappyClickable(onClick = onPreviewSound)
                            .padding(vertical = 11.dp, horizontal = 14.dp)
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
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = "تجربة صوت الانتهاء",
                            style = MaterialTheme.typography.labelLarge,
                            color = primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Logical Group 4: Offline Local Mushaf Storage & Sync
            item {
                GlassPreferenceGroup(
                    title = stringResource(R.string.settings_storage),
                    icon = Icons.Outlined.Storage
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(extra.primarySoft.copy(alpha = if (extra.isDark) 0.72f else 0.85f))
                            .border(0.85.dp, primary.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(19.dp)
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
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(13.dp))
                            .background(extra.surfaceElevated.copy(alpha = if (extra.isDark) 0.58f else 0.85f))
                            .border(0.85.dp, extra.border, RoundedCornerShape(13.dp))
                            .snappyClickable(
                                enabled = !manualSyncState.isSyncing,
                                onClick = onRefreshQuranData
                            )
                            .padding(vertical = 11.dp, horizontal = 14.dp)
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

/**
 * Logical settings group with Glassmorphism frosted surface, specular top sheen,
 * and delicate hairline border.
 */
@Composable
private fun GlassPreferenceGroup(
    title: String,
    icon: ImageVector,
    ambientAccent: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(22.dp)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = primary.copy(alpha = 0.88f),
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = extra.textSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(extra.glassSurface)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (extra.isDark) 0.055f else 0.72f),
                            Color.White.copy(alpha = if (extra.isDark) 0.012f else 0.25f)
                        )
                    )
                )
                .then(
                    if (ambientAccent) {
                        Modifier.drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(extra.ambientGlow, Color.Transparent),
                                    center = Offset(size.width * 0.5f, 0f),
                                    radius = size.maxDimension * 0.78f
                                ),
                                radius = size.maxDimension * 0.78f,
                                center = Offset(size.width * 0.5f, 0f)
                            )
                        }
                    } else Modifier
                )
                .border(0.85.dp, extra.glassBorder, shape)
                .drawWithContent {
                    drawContent()
                    if (extra.isDark) {
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.10f),
                                    Color.White.copy(alpha = 0.10f),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(22.dp.toPx(), 0.75.dp.toPx()),
                            end = Offset(size.width - 22.dp.toPx(), 0.75.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }
                .padding(18.dp),
            content = content
        )
    }
}

/**
 * Interactive Live Preview Module for Mushaf Quranic Font Sizing.
 * Updates verse typography in real time via slider, +/- fine steppers, or quick presets.
 */
@Composable
private fun QuranFontLivePreviewModule(
    fontSizeSp: Float,
    onFontSizeChange: (Float) -> Unit
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    val roundedSize = fontSizeSp.roundToInt()

    // 1. Live Frosted Preview Stage
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (extra.isDark) MaterialTheme.colorScheme.background.copy(alpha = 0.76f)
                else extra.surfaceElevated.copy(alpha = 0.72f)
            )
            .border(0.85.dp, extra.glassBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("quran_font_live_preview"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(primary)
                )
                Text(
                    text = "معاينة حية",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            MiqyasPillBadge(
                text = "$roundedSize نقطة",
                containerColor = extra.primarySoft,
                contentColor = primary,
                modifier = Modifier.testTag("quran_font_size_value")
            )
        }

        HorizontalDivider(color = extra.border, thickness = 0.75.dp)

        val previewText = buildAnnotatedString {
            withStyle(SpanStyle(color = extra.quranText)) {
                append("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ")
            }
            withStyle(
                SpanStyle(
                    color = primary,
                    fontSize = (fontSizeSp * 0.78f).sp,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(" ﴿١﴾ ")
            }
            withStyle(SpanStyle(color = extra.quranText.copy(alpha = 0.94f))) {
                append("ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ")
            }
            withStyle(
                SpanStyle(
                    color = extra.accent,
                    fontSize = (fontSizeSp * 0.78f).sp,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(" ﴿٢﴾")
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = previewText,
                fontFamily = AmiriFontFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 2.1f).sp,
                textAlign = TextAlign.Center
            )
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 2. Slider with Fine-Tune +/- Steppers
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CompactStepperButton(
            icon = Icons.Rounded.Remove,
            contentDescription = "تصغير حجم الخط",
            enabled = roundedSize > 18,
            onClick = { onFontSizeChange((roundedSize - 1).coerceAtLeast(18).toFloat()) },
            modifier = Modifier.testTag("quran_font_dec")
        )

        Slider(
            value = fontSizeSp,
            onValueChange = onFontSizeChange,
            valueRange = 18f..36f,
            steps = 17,
            modifier = Modifier
                .weight(1f)
                .testTag("quran_font_slider"),
            colors = SliderDefaults.colors(
                thumbColor = primary,
                activeTrackColor = primary,
                inactiveTrackColor = extra.surfaceElevated
            )
        )

        CompactStepperButton(
            icon = Icons.Rounded.Add,
            contentDescription = "تكبير حجم الخط",
            enabled = roundedSize < 36,
            onClick = { onFontSizeChange((roundedSize + 1).coerceAtMost(36).toFloat()) },
            modifier = Modifier.testTag("quran_font_inc")
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // 3. Quick Size Preset Pills
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FONT_SIZE_PRESETS.forEach { preset ->
            val selected = roundedSize == preset.sizeSp.roundToInt()
            val bg by animateColorAsState(
                targetValue = if (selected) extra.primarySoft else extra.surfaceElevated.copy(
                    alpha = if (extra.isDark) 0.55f else 0.80f
                ),
                animationSpec = tween(180, easing = EditorialEasing),
                label = "font_preset_bg_${preset.sizeSp}"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) primary else extra.textSecondary,
                animationSpec = tween(180, easing = EditorialEasing),
                label = "font_preset_fg_${preset.sizeSp}"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(bg)
                    .border(
                        width = 0.85.dp,
                        color = if (selected) primary.copy(alpha = 0.35f) else extra.border,
                        shape = RoundedCornerShape(11.dp)
                    )
                    .snappyClickable { onFontSizeChange(preset.sizeSp) }
                    .padding(vertical = 8.dp)
                    .testTag("quran_font_preset_${preset.sizeSp.roundToInt()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = fg,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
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
