package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.prefs.AppSettings
import com.example.domain.ActiveExam
import com.example.domain.ExamQuestion
import com.example.domain.MiqyasFormatting
import com.example.ui.ExamTimerState
import com.example.ui.components.BentoCard
import com.example.ui.components.EditorialEasing
import com.example.ui.components.PassageVerseDisplay
import com.example.ui.components.QuranPassageBox
import com.example.ui.components.snappyClickable
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalMiqyasColors
import com.example.util.ExamPrintHelper

@Composable
fun ActiveExamScreen(
    exam: ActiveExam?,
    timerState: ExamTimerState,
    settings: AppSettings,
    onGoToSetup: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSwitchModel: () -> Unit,
    onSwapCurrentQuestion: () -> Unit,
    onToggleCurrentPassage: () -> Unit,
    onNextOrFinish: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onSaveHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    val context = LocalContext.current

    if (exam == null || exam.questions.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 120.dp),
            contentAlignment = Alignment.Center
        ) {
            BentoCard(
                modifier = Modifier.widthIn(max = 420.dp),
                contentPadding = PaddingValues(24.dp),
                ambientGlow = true
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(extra.primarySoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.exam_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.exam_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onGoToSetup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("empty_exam_go_setup"),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.exam_go_to_setup),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        return
    }

    AnimatedContent(
        targetState = exam.isFinished,
        transitionSpec = {
            (fadeIn(tween(260, easing = EditorialEasing)) +
                scaleIn(initialScale = 0.96f, animationSpec = tween(260, easing = EditorialEasing))) togetherWith
                fadeOut(tween(180))
        },
        label = "exam_finished_transition",
        modifier = modifier.fillMaxSize()
    ) { isFinished ->
        if (isFinished) {
            ExamCompletionSummaryView(
                exam = exam,
                timerState = timerState,
                onSaveHistory = onSaveHistory,
                onPrintPdf = {
                    ExamPrintHelper.printActiveExamSheet(
                        context = context,
                        exam = exam,
                        elapsedSeconds = timerState.elapsedSeconds,
                        palette = extra.palette
                    )
                },
                onNewExam = onGoToSetup,
                onReviewQuestions = onPreviousQuestion
            )
        } else {
            val activeIndex = exam.currentQuestionIndex.coerceIn(0, exam.questions.lastIndex)
            val isLastQuestion = activeIndex == exam.questions.lastIndex

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Minimal HUD Top Bar + Ultra-Slim Segmented Progress Bar
                MinimalFocusHudHeader(
                    exam = exam,
                    activeIndex = activeIndex,
                    timerState = timerState,
                    soundEnabled = settings.soundEnabled,
                    onExit = onGoToSetup,
                    onToggleSound = { onToggleSound(!settings.soundEnabled) },
                    onToggleTimer = onToggleTimer,
                    onResetTimer = onResetTimer,
                    onSwitchModel = onSwitchModel,
                    onJumpToQuestion = onJumpToQuestion
                )

                // 2. Unified Recitation Stage Card (Architectural Dark Surface + Vertical Timeline)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 740.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    val direction = exam.navigationDirection
                    AnimatedContent(
                        targetState = activeIndex,
                        transitionSpec = {
                            val slideSpec = tween<IntOffset>(
                                durationMillis = 280,
                                easing = EditorialEasing
                            )
                            val enterOffset: (Int) -> Int = { width ->
                                if (direction >= 0) -width / 4 else width / 4
                            }
                            val exitOffset: (Int) -> Int = { width ->
                                if (direction >= 0) width / 4 else -width / 4
                            }
                            (slideInHorizontally(slideSpec, enterOffset) + fadeIn(tween(230))) togetherWith
                                (slideOutHorizontally(slideSpec, exitOffset) + fadeOut(tween(170)))
                        },
                        label = "question_step_slide"
                    ) { targetIdx ->
                        val question = exam.questions.getOrNull(targetIdx) ?: exam.questions.first()
                        Crossfade(
                            targetState = question.id,
                            animationSpec = tween(220),
                            label = "question_swap_crossfade"
                        ) { _ ->
                            UnifiedRecitationStageCard(
                                question = question,
                                quranFontSizeSp = settings.quranFontSizeSp,
                                onSwapQuestion = onSwapCurrentQuestion,
                                onTogglePassage = onToggleCurrentPassage
                            )
                        }
                    }
                }

                // 3. Bottom Control Bar: 70% Primary Next/Finish CTA + 30% Calm Borderless Previous Button
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizontalDivider(color = extra.border, thickness = 0.85.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 740.dp)
                            .navigationBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Primary Next / Finish CTA (70% width)
                        val primaryBrush = Brush.horizontalGradient(
                            colors = listOf(primary, extra.primaryDeep)
                        )
                        Row(
                            modifier = Modifier
                                .weight(0.70f)
                                .height(54.dp)
                                .drawBehind {
                                    drawRoundRect(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                primary.copy(alpha = if (extra.isDark) 0.22f else 0.16f),
                                                Color.Transparent
                                            )
                                        ),
                                        topLeft = Offset(10.dp.toPx(), 8.dp.toPx()),
                                        size = Size(size.width - 20.dp.toPx(), size.height),
                                        cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                                    )
                                }
                                .clip(RoundedCornerShape(16.dp))
                                .background(primaryBrush)
                                .then(
                                    if (isLastQuestion) {
                                        Modifier.border(
                                            0.9.dp,
                                            extra.accent.copy(alpha = 0.60f),
                                            RoundedCornerShape(16.dp)
                                        )
                                    } else Modifier
                                )
                                .snappyClickable(onClick = onNextOrFinish)
                                .testTag(if (isLastQuestion) "finish_exam_button" else "next_question_button"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isLastQuestion) "إنهاء الاختبار ✓" else "السؤال التالي",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (!isLastQuestion) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Quiet Secondary Previous Button (30% width, no harsh borders)
                        val canGoBack = activeIndex > 0
                        Row(
                            modifier = Modifier
                                .weight(0.30f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (canGoBack) extra.surfaceElevated
                                    else extra.surfaceElevated.copy(alpha = 0.35f)
                                )
                                .snappyClickable(enabled = canGoBack, onClick = onPreviousQuestion)
                                .testTag("prev_question_button"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                tint = if (canGoBack) MaterialTheme.colorScheme.onSurface else extra.textMuted.copy(alpha = 0.5f),
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "السابق",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (canGoBack) MaterialTheme.colorScheme.onSurface else extra.textMuted.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalFocusHudHeader(
    exam: ActiveExam,
    activeIndex: Int,
    timerState: ExamTimerState,
    soundEnabled: Boolean,
    onExit: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSwitchModel: () -> Unit,
    onJumpToQuestion: (Int) -> Unit
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    val total = exam.questions.size.coerceAtLeast(1)

    val timerAccentTarget = when {
        timerState.isFinished -> extra.danger
        timerState.remainingSeconds > 300 -> MaterialTheme.colorScheme.onBackground
        timerState.remainingSeconds >= 120 -> extra.accent
        else -> extra.danger
    }
    val timerColor by animateColorAsState(
        targetValue = timerAccentTarget,
        animationSpec = tween(240),
        label = "hud_timer_color"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 740.dp)
            .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Single Sleek HUD Row: Exit | Tabular Countdown + Micro Controls | Model Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Exit Button (Right / Start in RTL)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(0.85.dp, extra.border, CircleShape)
                    .snappyClickable(onClick = onExit)
                    .testTag("exam_exit_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.exam_exit),
                    tint = extra.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Center Cluster: Tabular Bold Countdown Timer + Soft Micro Icons (Pause, Sound, Reset)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (timerState.isFinished) extra.dangerSoft
                        else MaterialTheme.colorScheme.surface
                    )
                    .border(
                        0.85.dp,
                        if (timerState.isFinished) extra.danger.copy(alpha = 0.4f) else extra.border,
                        RoundedCornerShape(999.dp)
                    )
                    .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = MiqyasFormatting.formatClock(timerState.remainingSeconds),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontFeatureSettings = "tnum",
                            fontSize = 16.sp
                        ),
                        color = timerColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("countdown_timer_text")
                    )
                }

                // Soft micro controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudMicroIconButton(
                        icon = if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (timerState.isRunning) "إيقاف مؤقت" else "استئناف",
                        tint = if (timerState.isRunning) primary else extra.accent,
                        onClick = onToggleTimer,
                        testTag = "timer_toggle_button"
                    )
                    HudMicroIconButton(
                        icon = if (soundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                        contentDescription = if (soundEnabled) "كتم الصوت" else "تفعيل الصوت",
                        tint = if (soundEnabled) extra.textSecondary else extra.textMuted,
                        onClick = onToggleSound,
                        testTag = "exam_sound_toggle"
                    )
                    HudMicroIconButton(
                        icon = Icons.Outlined.Replay,
                        contentDescription = "إعادة ضبط المؤقت",
                        tint = extra.textSecondary,
                        onClick = onResetTimer,
                        testTag = "timer_reset_button"
                    )
                }
            }

            // Sleek Model Switcher Pill (Left / End in RTL)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(extra.primarySoft)
                    .border(0.85.dp, primary.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
                    .snappyClickable(onClick = onSwitchModel)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("switch_model_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = exam.modelLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Rounded.Autorenew,
                    contentDescription = stringResource(R.string.exam_switch_model),
                    tint = primary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        // Ultra-Thin Segmented Progress Bar + Quiet Step Label (Replaces Bulky Circles)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("timer_progress_bar"),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                exam.questions.forEachIndexed { idx, q ->
                    val isCurrent = idx == activeIndex
                    val isDone = q.isCompleted
                    val segmentColor by animateColorAsState(
                        targetValue = when {
                            isCurrent -> primary
                            isDone -> primary.copy(alpha = 0.45f)
                            else -> extra.surfaceElevated
                        },
                        animationSpec = tween(240, easing = EditorialEasing),
                        label = "seg_prog_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isCurrent) 3.5.dp else 3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(segmentColor)
                            .snappyClickable { onJumpToQuestion(idx) }
                            .testTag("step_dot_${idx + 1}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "السؤال ${activeIndex + 1} من $total",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = extra.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("step_counter_text")
                )

                if (exam.studentName.isNotBlank()) {
                    Text(
                        text = exam.studentName,
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HudMicroIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val extra = LocalMiqyasColors.current
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(extra.surfaceElevated.copy(alpha = 0.72f))
            .snappyClickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun UnifiedRecitationStageCard(
    question: ExamQuestion,
    quranFontSizeSp: Float,
    onSwapQuestion: () -> Unit,
    onTogglePassage: () -> Unit
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    val accent = extra.accent

    BentoCard(
        modifier = Modifier.testTag("focus_question_card_${question.questionNumber}"),
        contentPadding = PaddingValues(20.dp),
        ambientGlow = true
    ) {
        // 1. Calm Single-Line Horizontal Metadata Header + Quiet Swap Icon Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "الجزء ${question.assignedJuz} · ${question.startAyah.surahName} · ص ${question.startAyah.page} · ${MiqyasFormatting.formatDecimal(question.actualLines)} سطر",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = extra.textSecondary,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(extra.surfaceElevated.copy(alpha = 0.72f))
                    .snappyClickable(onClick = onSwapQuestion)
                    .padding(horizontal = 9.dp, vertical = 6.dp)
                    .testTag("swap_current_question"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = stringResource(R.string.exam_swap_question),
                    tint = extra.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "تبديل",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = extra.border, thickness = 0.85.dp)
        Spacer(modifier = Modifier.height(22.dp))

        // 2. Architectural Vertical Timeline (Zero Green/Brown Boxes — Pure Dark Stage + Ivory Quran Script)
        Column(modifier = Modifier.fillMaxWidth()) {
            // Node 1: Starting Ayah (Glowing Emerald Node + Gradient Stem Downward)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val dotCenterY = 9.dp.toPx()
                        // Thin vertical timeline flowing smoothly from Emerald to Champagne Gold
                        drawLine(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    primary.copy(alpha = 0.65f),
                                    Color.White.copy(alpha = if (extra.isDark) 0.12f else 0.18f),
                                    accent.copy(alpha = 0.60f)
                                ),
                                startY = dotCenterY + 7.dp.toPx(),
                                endY = size.height
                            ),
                            start = Offset(cx, dotCenterY + 7.dp.toPx()),
                            end = Offset(cx, size.height),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        // Soft Emerald radial glow around Node 1
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = 0.32f), Color.Transparent),
                                center = Offset(cx, dotCenterY),
                                radius = 10.dp.toPx()
                            ),
                            radius = 10.dp.toPx(),
                            center = Offset(cx, dotCenterY)
                        )
                        // Core Emerald Dot
                        drawCircle(
                            color = primary,
                            radius = 4.dp.toPx(),
                            center = Offset(cx, dotCenterY)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.exam_start_cue),
                            style = MaterialTheme.typography.labelMedium,
                            color = primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${question.startAyah.surahName} · آية ${question.startAyah.ayahNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textMuted
                        )
                    }

                    Text(
                        text = MiqyasFormatting.cleanVersePreview(question.startAyah.text, 14),
                        fontFamily = AmiriFontFamily,
                        fontSize = (quranFontSizeSp * 1.06f).coerceIn(22f, 33f).sp,
                        lineHeight = ((quranFontSizeSp * 1.06f).coerceIn(22f, 33f) * 2.1f).sp,
                        color = extra.quranText
                    )
                }
            }

            // Node 2: Stopping Ayah (Muted Champagne Gold Dot — Zero Solid Background)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val dotCenterY = 9.dp.toPx()
                        // Upper stem connecting seamlessly into Node 2
                        drawLine(
                            color = accent.copy(alpha = 0.60f),
                            start = Offset(cx, 0f),
                            end = Offset(cx, (dotCenterY - 6.dp.toPx()).coerceAtLeast(0f)),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        // Soft Champagne Gold halo
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(accent.copy(alpha = 0.26f), Color.Transparent),
                                center = Offset(cx, dotCenterY),
                                radius = 9.dp.toPx()
                            ),
                            radius = 9.dp.toPx(),
                            center = Offset(cx, dotCenterY)
                        )
                        // Muted Champagne Gold core dot (#D9B462)
                        drawCircle(
                            color = accent,
                            radius = 4.dp.toPx(),
                            center = Offset(cx, dotCenterY)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.exam_stop_cue),
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${question.endAyah.surahName} · آية ${question.endAyah.ayahNumber} · ص ${question.endAyah.page}",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textMuted
                        )
                    }

                    Text(
                        text = MiqyasFormatting.cleanVerseEndingPreview(question.endAyah.text, 12),
                        fontFamily = AmiriFontFamily,
                        fontSize = (quranFontSizeSp * 0.96f).coerceIn(20f, 29f).sp,
                        lineHeight = ((quranFontSizeSp * 0.96f).coerceIn(20f, 29f) * 2.1f).sp,
                        color = extra.quranText.copy(alpha = 0.92f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        HorizontalDivider(color = extra.border, thickness = 0.85.dp)
        Spacer(modifier = Modifier.height(14.dp))

        // 3. Sleek Integrated Glass / Text Toggle for Full Passage Follow-Along
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (question.isPassageExpanded) extra.primarySoft
                    else extra.surfaceElevated.copy(alpha = 0.70f)
                )
                .border(
                    0.85.dp,
                    if (question.isPassageExpanded) primary.copy(alpha = 0.25f) else extra.border,
                    RoundedCornerShape(14.dp)
                )
                .snappyClickable(onClick = onTogglePassage)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("toggle_current_passage"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (question.isPassageExpanded) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = null,
                    tint = if (question.isPassageExpanded) primary else extra.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (question.isPassageExpanded) {
                        stringResource(R.string.exam_hide_passage)
                    } else {
                        "إظهار المقطع للمتابعة"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (question.isPassageExpanded) primary else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Icon(
                imageVector = if (question.isPassageExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = if (question.isPassageExpanded) primary else extra.textMuted,
                modifier = Modifier.size(19.dp)
            )
        }

        AnimatedVisibility(
            visible = question.isPassageExpanded,
            enter = expandVertically(tween(280, easing = EditorialEasing)) + fadeIn(tween(220)),
            exit = shrinkVertically(tween(220, easing = EditorialEasing)) + fadeOut(tween(150))
        ) {
            Column {
                Spacer(modifier = Modifier.height(14.dp))
                QuranPassageBox(
                    verses = question.passageAyahs.map { a ->
                        PassageVerseDisplay(
                            surahName = a.surahName,
                            surahNumber = a.surahNumber,
                            ayahNumber = a.ayahNumber,
                            page = a.page,
                            text = a.text
                        )
                    },
                    fontSizeSp = quranFontSizeSp
                )
            }
        }
    }
}

@Composable
private fun ExamCompletionSummaryView(
    exam: ActiveExam,
    timerState: ExamTimerState,
    onSaveHistory: () -> Unit,
    onPrintPdf: () -> Unit,
    onNewExam: () -> Unit,
    onReviewQuestions: () -> Unit
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary

    val burstScale = remember { Animatable(0.55f) }
    val ringProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        burstScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.54f, stiffness = 360f)
        )
    }
    LaunchedEffect(Unit) {
        ringProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 720, easing = EditorialEasing)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 122.dp),
        contentAlignment = Alignment.Center
    ) {
        BentoCard(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .testTag("exam_completion_card"),
            contentPadding = PaddingValues(24.dp),
            ambientGlow = true
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(90.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val p = ringProgress.value
                        drawCircle(
                            color = primary.copy(alpha = (1f - p) * 0.45f),
                            radius = size.minDimension * (0.30f + p * 0.22f),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = extra.accent.copy(alpha = (1f - p) * 0.35f),
                            radius = size.minDimension * (0.24f + p * 0.28f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .graphicsLayer {
                                scaleX = burstScale.value
                                scaleY = burstScale.value
                            }
                            .clip(CircleShape)
                            .background(extra.primarySoft)
                            .border(1.5.dp, primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "تم إنهاء الاختبار",
                            tint = primary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "تم إتمام الاختبار بنجاح",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    if (exam.studentName.isNotBlank()) {
                        Text(
                            text = exam.studentName,
                            style = MaterialTheme.typography.titleMedium,
                            color = primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(extra.surfaceElevated)
                        .border(0.85.dp, extra.border, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryMetricRow(label = "النموذج", value = exam.modelLabel)
                    HorizontalDivider(color = extra.border, thickness = 0.85.dp)
                    SummaryMetricRow(
                        label = "نطاق الأجزاء",
                        value = MiqyasFormatting.formatJuzSelectionSummary(exam.selectedJuz)
                    )
                    HorizontalDivider(color = extra.border, thickness = 0.85.dp)
                    SummaryMetricRow(
                        label = "الأسئلة المكتملة",
                        value = "${exam.completedCount} من ${exam.questions.size}"
                    )
                    HorizontalDivider(color = extra.border, thickness = 0.85.dp)
                    SummaryMetricRow(
                        label = "الوقت المستغرق",
                        value = "${MiqyasFormatting.formatClock(timerState.elapsedSeconds)} من ${MiqyasFormatting.formatClock(timerState.totalSeconds)}"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val saveBrush = Brush.horizontalGradient(listOf(primary, extra.primaryDeep))
                    Row(
                        modifier = Modifier
                            .weight(1.1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .then(
                                if (exam.isSaved) Modifier.background(extra.primarySoft)
                                else Modifier.background(saveBrush)
                            )
                            .snappyClickable(onClick = onSaveHistory)
                            .padding(horizontal = 10.dp)
                            .testTag("completion_save_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (exam.isSaved) Icons.Rounded.CheckCircle else Icons.Outlined.Save,
                            contentDescription = null,
                            tint = if (exam.isSaved) primary else MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (exam.isSaved) "تم الحفظ" else stringResource(R.string.exam_save_history),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (exam.isSaved) primary else MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(0.9f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(extra.surfaceElevated)
                            .snappyClickable(onClick = onPrintPdf)
                            .padding(horizontal = 10.dp)
                            .testTag("completion_print_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Print,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.exam_print_pdf),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(extra.primarySoft)
                        .snappyClickable(onClick = onNewExam)
                        .testTag("completion_new_exam_button"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "اختبار جديد",
                        style = MaterialTheme.typography.labelLarge,
                        color = primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = onReviewQuestions,
                    modifier = Modifier.testTag("completion_review_questions")
                ) {
                    Text(
                        text = "مراجعة الأسئلة",
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricRow(
    label: String,
    value: String
) {
    val extra = LocalMiqyasColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = extra.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
    }
}
