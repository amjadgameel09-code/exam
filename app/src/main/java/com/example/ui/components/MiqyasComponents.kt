package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.MiqyasFormatting
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalMiqyasColors

val EditorialEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Tactile spring-based press scale (0.965x) with subtle ripple feedback.
 */
fun Modifier.snappyClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.74f, stiffness = 720f),
        label = "snappy_press"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Luxury Minimalist Dark Editorial surface card with ultra-fine inset top sheen
 * (rgba(255,255,255,0.06)) and near-invisible perimeter hairline (rgba(255,255,255,0.05)).
 */
@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color? = null,
    ambientGlow: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val extra = LocalMiqyasColors.current
    val shape = RoundedCornerShape(22.dp)

    val borderStroke = BorderStroke(
        width = 0.85.dp,
        color = borderColor ?: extra.border
    )

    val topSheenModifier = if (extra.isDark) {
        Modifier.drawWithContent {
            drawContent()
            // Inset 1px architectural top sheen (rgba(255,255,255,0.06))
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        extra.topHighlight,
                        extra.topHighlight,
                        Color.Transparent
                    )
                ),
                start = Offset(24.dp.toPx(), 0.8.dp.toPx()),
                end = Offset(size.width - 24.dp.toPx(), 0.8.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
    } else {
        Modifier
    }

    val glowModifier = if (ambientGlow) {
        val glowColor = extra.ambientGlow
        Modifier.drawBehind {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.maxDimension * 0.78f
                ),
                radius = size.maxDimension * 0.78f,
                center = Offset(size.width * 0.5f, 0f)
            )
        }
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(glowModifier),
        shape = shape,
        color = containerColor,
        border = borderStroke,
        shadowElevation = if (extra.isDark) 0.dp else 1.5.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .then(topSheenModifier)
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Smooth Sliding Pill Segmented Control for 2 options (Distribution or Appearance Mode).
 */
@Composable
fun SlidingTwoOptionToggle(
    firstLabel: String,
    secondLabel: String,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    firstTestTag: String,
    secondTestTag: String,
    modifier: Modifier = Modifier,
    firstIcon: ImageVector? = null,
    secondIcon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary

    BoxWithConstraints(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .border(0.85.dp, extra.border, RoundedCornerShape(14.dp))
            .padding(4.dp)
    ) {
        val halfWidth = maxWidth / 2f
        val thumbOffset by animateDpAsState(
            targetValue = if (selectedIndex == 0) 0.dp else halfWidth,
            animationSpec = tween(durationMillis = 260, easing = EditorialEasing),
            label = "sliding_pill_offset"
        )

        // Sliding Elevated Pill Thumb
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(halfWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(10.dp))
                .background(if (extra.isDark) extra.surfaceElevated else extra.primarySoft)
                .border(
                    0.85.dp,
                    if (extra.isDark) primary.copy(alpha = 0.30f) else primary.copy(alpha = 0.25f),
                    RoundedCornerShape(10.dp)
                )
        )

        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            listOf(
                Triple(0, firstLabel, firstIcon to firstTestTag),
                Triple(1, secondLabel, secondIcon to secondTestTag)
            ).forEach { (idx, label, iconAndTag) ->
                val selected = selectedIndex == idx
                val fgColor by animateColorAsState(
                    targetValue = if (selected) primary else extra.textSecondary,
                    animationSpec = tween(200),
                    label = "sliding_pill_fg_$idx"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .snappyClickable { onSelect(idx) }
                        .testTag(iconAndTag.second),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (iconAndTag.first != null) {
                        Icon(
                            imageVector = iconAndTag.first!!,
                            contentDescription = null,
                            tint = fgColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = fgColor,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun MiqyasPillBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/**
 * Soft circular translucent stepper button with spring press scale.
 */
@Composable
fun CompactStepperButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalMiqyasColors.current
    val bgColor = when {
        !enabled -> Color.Transparent
        extra.isDark -> Color.White.copy(alpha = 0.055f)
        else -> extra.surfaceElevated
    }
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = 0.85.dp,
                color = if (enabled) extra.border else extra.border.copy(alpha = 0.4f),
                shape = CircleShape
            )
            .snappyClickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) MaterialTheme.colorScheme.onSurface else extra.textMuted.copy(alpha = 0.55f),
            modifier = Modifier.size(17.dp)
        )
    }
}

data class PassageVerseDisplay(
    val surahName: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val page: Int,
    val text: String
)

@Composable
fun QuranPassageBox(
    verses: List<PassageVerseDisplay>,
    fontSizeSp: Float,
    modifier: Modifier = Modifier
) {
    val extra = LocalMiqyasColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = extra.accent
    val quranInk = extra.quranText

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (extra.isDark) MaterialTheme.colorScheme.background.copy(alpha = 0.72f)
                else extra.surfaceElevated.copy(alpha = 0.60f)
            )
            .border(0.85.dp, extra.border, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val segments = mutableListOf<Pair<String, List<Pair<Int, PassageVerseDisplay>>>>()
        verses.forEachIndexed { globalIdx, verse ->
            val last = segments.lastOrNull()
            if (last != null && last.first == verse.surahName) {
                segments[segments.lastIndex] = last.first to (last.second + (globalIdx to verse))
            } else {
                segments.add(verse.surahName to listOf(globalIdx to verse))
            }
        }

        val lastVerseIndex = verses.lastIndex
        segments.forEachIndexed { segIdx, (surahName, indexedVerses) ->
            if (segIdx > 0 || segments.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(extra.surfaceElevated)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = surahName,
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ص ${indexedVerses.first().second.page}",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textMuted
                    )
                }
            }

            val annotated = buildAnnotatedString {
                indexedVerses.forEach { (overallIdx, verse) ->
                    val isStart = overallIdx == 0
                    val isStop = overallIdx == lastVerseIndex && lastVerseIndex > 0
                    val subtleStartWash = if (isStart) {
                        primaryColor.copy(alpha = if (extra.isDark) 0.10f else 0.08f)
                    } else {
                        Color.Transparent
                    }
                    withStyle(
                        SpanStyle(
                            background = subtleStartWash,
                            color = quranInk
                        )
                    ) {
                        append(verse.text)
                    }
                    withStyle(
                        SpanStyle(
                            color = when {
                                isStart -> primaryColor
                                isStop -> accentColor
                                else -> extra.textMuted
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = (fontSizeSp * 0.78f).sp
                        )
                    ) {
                        append(" ﴿${MiqyasFormatting.toArabicIndicNumber(verse.ayahNumber)}﴾ ")
                    }
                }
            }

            Text(
                text = annotated,
                fontFamily = AmiriFontFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 2.1f).sp,
                textAlign = TextAlign.Justify,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(primaryColor)
                )
                Text(
                    text = "آية البداية",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textMuted
                )
            }
            if (verses.size > 1) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Text(
                        text = "آية الوقف",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textMuted
                    )
                }
            }
        }
    }
}
