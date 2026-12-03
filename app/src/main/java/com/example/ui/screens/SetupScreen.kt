package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.DistributionMode
import com.example.domain.MiqyasFormatting
import com.example.ui.SetupUiState
import com.example.ui.components.BentoCard
import com.example.ui.components.CompactStepperButton
import com.example.ui.components.EditorialEasing
import com.example.ui.components.MiqyasPillBadge
import com.example.ui.components.SlidingTwoOptionToggle
import com.example.ui.components.snappyClickable
import com.example.ui.theme.LocalMiqyasColors
import kotlin.math.max
import kotlin.math.min

private data class QuickJuzPreset(
    val id: String,
    val label: String,
    val juzSet: Set<Int>
)

private val QUICK_JUZ_PRESETS = listOf(
    QuickJuzPreset("amma", "عمّ", setOf(30)),
    QuickJuzPreset("last3", "آخر 3", (28..30).toSet()),
    QuickJuzPreset("last5", "آخر 5", (26..30).toSet()),
    QuickJuzPreset("last10", "آخر 10", (21..30).toSet()),
    QuickJuzPreset("half", "النصف", (16..30).toSet()),
    QuickJuzPreset("full", "الكامل", (1..30).toSet())
)

private val TIMER_OPTIONS = listOf(10, 15, 20, 30, 45)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    state: SetupUiState,
    isDarkMode: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onSelectedJuzChange: (Set<Int>) -> Unit,
    onQuestionCountChange: (Int) -> Unit,
    onLinesPerQuestionChange: (Int) -> Unit,
    onDistributionModeChange: (DistributionMode) -> Unit,
    onDurationMinutesChange: (Int) -> Unit,
    onStudentNameChange: (String) -> Unit,
    onStartExam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    var showJuzSheet by remember { mutableStateOf(false) }

    if (showJuzSheet) {
        JuzSelectorBottomSheet(
            initialSelection = state.selectedJuz,
            onDismiss = { showJuzSheet = false },
            onConfirm = { newSelection ->
                onSelectedJuzChange(newSelection)
                showJuzSheet = false
            }
        )
    }

    // Quiet breathing pulse for the offline indicator dot
    val pulseTransition = rememberInfiniteTransition(label = "offline_dot_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = EditorialEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = EditorialEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Ultra-Clean Editorial Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .graphicsLayer {
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                        alpha = pulseAlpha
                                    }
                                    .clip(CircleShape)
                                    .background(primary)
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(primary)
                            )
                        }
                        Text(
                            text = stringResource(R.string.setup_offline_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Small Circular Glass Theme Switcher
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(extra.glassSurface)
                        .border(0.85.dp, extra.glassBorder, CircleShape)
                        .snappyClickable { onToggleTheme(!isDarkMode) }
                        .testTag("setup_theme_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = if (isDarkMode) "تفعيل الوضع النهاري" else "تفعيل الوضع الداكن",
                        tint = if (isDarkMode) extra.accent else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 2. Slim Frameless Student Name Input Strip
            SlimStudentNameStrip(
                value = state.studentName,
                onValueChange = onStudentNameChange
            )

            // 3. Juz Scope Section (Smooth Borderless Chips + Integrated Custom Range Row)
            BentoCard(
                contentPadding = PaddingValues(18.dp),
                ambientGlow = true
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.setup_juz_scope),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (state.selectedJuz.isEmpty()) "غير محدد" else "${state.selectedJuz.size} من 30",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.selectedJuz.isEmpty()) extra.danger else extra.textMuted,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(QUICK_JUZ_PRESETS, key = { it.id }) { preset ->
                        val active = state.selectedJuz == preset.juzSet
                        val bg by animateColorAsState(
                            targetValue = if (active) extra.primarySoft else extra.surfaceElevated,
                            animationSpec = tween(180, easing = EditorialEasing),
                            label = "preset_bg_${preset.id}"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (active) primary else extra.textSecondary,
                            animationSpec = tween(180, easing = EditorialEasing),
                            label = "preset_fg_${preset.id}"
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (active) {
                                        Modifier.drawBehind {
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(primary.copy(alpha = 0.22f), Color.Transparent),
                                                    center = Offset(size.width / 2f, size.height / 2f),
                                                    radius = size.maxDimension * 0.75f
                                                ),
                                                radius = size.maxDimension * 0.75f,
                                                center = Offset(size.width / 2f, size.height / 2f)
                                            )
                                        }
                                    } else Modifier
                                )
                                .background(bg)
                                .then(
                                    if (active) {
                                        Modifier.border(0.85.dp, primary.copy(alpha = 0.36f), RoundedCornerShape(12.dp))
                                    } else Modifier
                                )
                                .snappyClickable { onSelectedJuzChange(preset.juzSet) }
                                .padding(horizontal = 15.dp, vertical = 9.dp)
                                .testTag("preset_${preset.id}")
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = fg,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = extra.border, thickness = 0.85.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // Integrated "Customize Juz" Action Row with Calm Current Scope Display
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .snappyClickable { showJuzSheet = true }
                        .padding(vertical = 4.dp)
                        .testTag("customize_juz_button"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.setup_customize_juz),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = MiqyasFormatting.formatJuzSelectionSummary(state.selectedJuz.toList()),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.selectedJuz.isEmpty()) extra.danger else extra.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = null,
                            tint = extra.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 4. 2-Column Bento Grid: Bold 32sp Numbers + Soft Circular Translucent Steppers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EditorialStepperCard(
                    title = stringResource(R.string.setup_questions_count),
                    value = state.questionCount,
                    minValue = 1,
                    maxValue = 20,
                    onValueChange = onQuestionCountChange,
                    testTagPrefix = "questions_count",
                    modifier = Modifier.weight(1f)
                )
                EditorialStepperCard(
                    title = stringResource(R.string.setup_lines_per_question),
                    value = state.linesPerQuestion,
                    minValue = 1,
                    maxValue = 25,
                    onValueChange = onLinesPerQuestionChange,
                    testTagPrefix = "lines_count",
                    modifier = Modifier.weight(1f)
                )
            }

            // 5. Smart Settings Row: Smooth Sliding Pill Toggle + Frosted Glass Duration Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SlidingTwoOptionToggle(
                    firstLabel = stringResource(R.string.setup_mode_balanced),
                    secondLabel = stringResource(R.string.setup_mode_random),
                    selectedIndex = if (state.distributionMode == DistributionMode.BALANCED) 0 else 1,
                    onSelect = { idx ->
                        onDistributionModeChange(
                            if (idx == 0) DistributionMode.BALANCED else DistributionMode.RANDOM
                        )
                    },
                    firstTestTag = "mode_balanced",
                    secondTestTag = "mode_random",
                    modifier = Modifier.weight(1.32f)
                )

                var showTimerMenu by remember { mutableStateOf(false) }
                Box(modifier = Modifier.weight(0.92f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(extra.glassSurface)
                            .border(0.85.dp, extra.glassBorder, RoundedCornerShape(14.dp))
                            .snappyClickable { showTimerMenu = true }
                            .padding(horizontal = 10.dp)
                            .testTag("timer_duration_chip"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = extra.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${state.durationMinutes} دقيقة",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = extra.textMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showTimerMenu,
                        onDismissRequest = { showTimerMenu = false }
                    ) {
                        TIMER_OPTIONS.forEach { mins ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "$mins دقيقة",
                                        fontWeight = if (mins == state.durationMinutes) FontWeight.Bold else FontWeight.Normal,
                                        color = if (mins == state.durationMinutes) primary else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    onDurationMinutesChange(mins)
                                    showTimerMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // 6. Hero Primary CTA: 60dp Height, 18dp Radius, Deep Emerald Gradient + Ambient Glow Below
            val canStart = state.selectedJuz.isNotEmpty()
            val ctaBrush = if (canStart) {
                Brush.horizontalGradient(listOf(primary, extra.primaryDeep))
            } else {
                Brush.horizontalGradient(listOf(extra.surfaceElevated, extra.surfaceElevated))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .then(
                        if (canStart) {
                            Modifier.drawBehind {
                                // Subtle ambient glow beneath the Hero CTA
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            primary.copy(alpha = if (extra.isDark) 0.24f else 0.18f),
                                            Color.Transparent
                                        )
                                    ),
                                    topLeft = Offset(14.dp.toPx(), 10.dp.toPx()),
                                    size = Size(size.width - 28.dp.toPx(), size.height),
                                    cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx())
                                )
                            }
                        } else Modifier
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .background(ctaBrush)
                    .snappyClickable(enabled = canStart, onClick = onStartExam)
                    .padding(horizontal = 20.dp)
                    .testTag("start_exam_button"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = if (canStart) MaterialTheme.colorScheme.onPrimary else extra.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (canStart) {
                                stringResource(R.string.setup_start_exam)
                            } else {
                                stringResource(R.string.setup_select_at_least_one)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (canStart) MaterialTheme.colorScheme.onPrimary else extra.textSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (canStart) {
                        Text(
                            text = "${state.questionCount} أسئلة · ${state.linesPerQuestion} أسطر · ${state.durationMinutes} د",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SlimStudentNameStrip(
    value: String,
    onValueChange: (String) -> Unit
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    var isFocused by remember { mutableStateOf(false) }

    val indicatorColor by animateColorAsState(
        targetValue = if (isFocused) primary.copy(alpha = 0.65f) else extra.border,
        animationSpec = tween(180, easing = EditorialEasing),
        label = "student_strip_line"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = if (extra.isDark) 0.72f else 1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                tint = if (isFocused) primary else extra.textMuted,
                modifier = Modifier.size(18.dp)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = stringResource(R.string.setup_student_name_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textMuted,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag("student_name_input")
                )
            }

            if (value.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(extra.surfaceElevated)
                        .snappyClickable { onValueChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "مسح الاسم",
                        tint = extra.textSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = indicatorColor, thickness = if (isFocused) 1.2.dp else 0.85.dp)
    }
}

@Composable
private fun EditorialStepperCard(
    title: String,
    value: Int,
    minValue: Int,
    maxValue: Int,
    onValueChange: (Int) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val extra = LocalMiqyasColors.current
    BentoCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = extra.textSecondary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompactStepperButton(
                icon = Icons.Rounded.Remove,
                contentDescription = "إنقاص $title",
                enabled = value > minValue,
                onClick = { onValueChange((value - 1).coerceAtLeast(minValue)) },
                modifier = Modifier.testTag("${testTagPrefix}_dec")
            )

            Text(
                text = value.toString(),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 32.sp,
                    lineHeight = 36.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            CompactStepperButton(
                icon = Icons.Rounded.Add,
                contentDescription = "زيادة $title",
                enabled = value < maxValue,
                onClick = { onValueChange((value + 1).coerceAtMost(maxValue)) },
                modifier = Modifier.testTag("${testTagPrefix}_inc")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JuzSelectorBottomSheet(
    initialSelection: Set<Int>,
    onDismiss: () -> Unit,
    onConfirm: (Set<Int>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary

    var activeTab by remember { mutableIntStateOf(0) }
    val sortedInit = initialSelection.sorted()
    var rangeFrom by remember { mutableIntStateOf(sortedInit.firstOrNull() ?: 26) }
    var rangeTo by remember { mutableIntStateOf(sortedInit.lastOrNull() ?: 30) }
    var customSet by remember { mutableStateOf(initialSelection) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = Color.Black.copy(alpha = 0.72f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تخصيص نطاق الأجزاء",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                val previewSet = if (activeTab == 0) {
                    (min(rangeFrom, rangeTo)..max(rangeFrom, rangeTo)).toSet()
                } else {
                    customSet
                }
                MiqyasPillBadge(
                    text = "${previewSet.size} من 30 جزءاً",
                    containerColor = extra.primarySoft,
                    contentColor = primary
                )
            }

            SlidingTwoOptionToggle(
                firstLabel = "نطاق متتابع (من - إلى)",
                secondLabel = "تحديد مخصص",
                selectedIndex = activeTab,
                onSelect = { activeTab = it },
                firstTestTag = "juz_sheet_tab_range",
                secondTestTag = "juz_sheet_tab_custom",
                containerColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            )

            if (activeTab == 0) {
                val lo = min(rangeFrom, rangeTo)
                val hi = max(rangeFrom, rangeTo)
                val count = hi - lo + 1

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    RangeNumberPickerRow(
                        label = "من الجزء",
                        selectedNumber = rangeFrom,
                        highlightRange = lo..hi,
                        onSelect = { rangeFrom = it },
                        testTagPrefix = "range_from"
                    )
                    RangeNumberPickerRow(
                        label = "إلى الجزء",
                        selectedNumber = rangeTo,
                        highlightRange = lo..hi,
                        onSelect = { rangeTo = it },
                        testTagPrefix = "range_to"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(extra.primarySoft)
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lo == hi) "الجزء $lo فقط" else "من الجزء $lo إلى الجزء $hi",
                            style = MaterialTheme.typography.titleSmall,
                            color = primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$count أجزاء",
                            style = MaterialTheme.typography.labelMedium,
                            color = primary
                        )
                    }

                    Button(
                        onClick = { onConfirm((lo..hi).toSet()) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("confirm_juz_range"),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = "تأكيد النطاق",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    for (row in 0 until 5) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            for (col in 0 until 6) {
                                val num = row * 6 + col + 1
                                val selected = num in customSet
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (selected) primary else extra.surfaceElevated)
                                        .snappyClickable {
                                            customSet = if (selected) customSet - num else customSet + num
                                        }
                                        .testTag("custom_juz_$num"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = num.toString(),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { customSet = emptySet() },
                            modifier = Modifier
                                .weight(0.75f)
                                .height(48.dp)
                                .testTag("clear_custom_juz"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.85.dp, extra.danger.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "مسح",
                                color = extra.danger,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = { onConfirm(customSet) },
                            enabled = customSet.isNotEmpty(),
                            modifier = Modifier
                                .weight(1.25f)
                                .height(48.dp)
                                .testTag("confirm_custom_juz"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(
                                text = "تأكيد (${customSet.size})",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RangeNumberPickerRow(
    label: String,
    selectedNumber: Int,
    highlightRange: IntRange,
    onSelect: (Int) -> Unit,
    testTagPrefix: String
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "الجزء $selectedNumber",
                style = MaterialTheme.typography.labelLarge,
                color = primary,
                fontWeight = FontWeight.Bold
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items((1..30).toList()) { num ->
                val isEndpoint = num == selectedNumber
                val isInRange = num in highlightRange
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            when {
                                isEndpoint -> primary
                                isInRange -> extra.primarySoft
                                else -> extra.surfaceElevated
                            }
                        )
                        .snappyClickable { onSelect(num) }
                        .testTag("${testTagPrefix}_$num"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = num.toString(),
                        fontSize = 13.sp,
                        color = when {
                            isEndpoint -> MaterialTheme.colorScheme.onPrimary
                            isInRange -> primary
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        fontWeight = if (isEndpoint || isInRange) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}
