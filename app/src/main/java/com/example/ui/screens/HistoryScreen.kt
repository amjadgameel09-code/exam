package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.MiqyasFormatting
import com.example.domain.SavedExamRecord
import com.example.ui.components.BentoCard
import com.example.ui.components.EditorialEasing
import com.example.ui.components.MiqyasPillBadge
import com.example.ui.components.PassageVerseDisplay
import com.example.ui.components.QuranPassageBox
import com.example.ui.components.snappyClickable
import com.example.ui.theme.LocalMiqyasColors
import com.example.util.ExamPrintHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    allRecordsCount: Int,
    records: List<SavedExamRecord>,
    searchQuery: String,
    selectedRecordForDetail: SavedExamRecord?,
    quranFontSizeSp: Float,
    onSearchQueryChange: (String) -> Unit,
    onOpenDetail: (SavedExamRecord) -> Unit,
    onCloseDetail: () -> Unit,
    onDeleteRecord: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (selectedRecordForDetail != null) {
        BackHandler { onCloseDetail() }
        HistoryDetailView(
            record = selectedRecordForDetail,
            quranFontSizeSp = quranFontSizeSp,
            onBack = onCloseDetail,
            onDelete = { onDeleteRecord(selectedRecordForDetail.id) },
            modifier = modifier
        )
        return
    }

    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }

    if (pendingDeleteId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("تأكيد حذف السجل", fontWeight = FontWeight.Bold) },
            text = { Text("هل أنت متأكد من حذف هذا الاختبار من السجل المحلي؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteId?.let(onDeleteRecord)
                        pendingDeleteId = null
                    }
                ) {
                    Text("حذف", color = extra.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text("إلغاء", color = extra.textSecondary)
                }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Clean Editorial Header with Quiet Counter Pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.nav_history),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    if (allRecordsCount > 0) {
                        MiqyasPillBadge(
                            text = "$allRecordsCount اختبار",
                            containerColor = extra.surfaceElevated,
                            contentColor = extra.textSecondary
                        )
                    }
                }
            }

            // 2. Full-Pill Search Bar (RoundedCornerShape(999.dp))
            if (allRecordsCount > 0) {
                item {
                    PillHistorySearchBar(
                        query = searchQuery,
                        onQueryChange = onSearchQueryChange
                    )
                }
            }

            // 3. Empty State or Clean Timeline History Cards
            if (records.isEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    BentoCard(contentPadding = PaddingValues(24.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(extra.surfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = null,
                                    tint = extra.textSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = if (allRecordsCount == 0) {
                                    stringResource(R.string.history_empty_title)
                                } else {
                                    "لا توجد نتائج مطابقة"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (allRecordsCount == 0) {
                                    stringResource(R.string.history_empty_subtitle)
                                } else {
                                    "جرّب البحث باسم آخر."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(items = records, key = { it.id }) { record ->
                    EditorialHistoryRecordCard(
                        record = record,
                        onOpen = { onOpenDetail(record) },
                        onDeleteClick = { pendingDeleteId = record.id }
                    )
                }
            }
        }
    }
}

@Composable
private fun PillHistorySearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    var isFocused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) primary.copy(alpha = 0.45f) else extra.border,
        animationSpec = tween(180, easing = EditorialEasing),
        label = "pill_search_border"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(0.85.dp, borderColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = if (isFocused) primary else extra.textMuted,
            modifier = Modifier.size(18.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.history_search_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textMuted,
                    maxLines = 1
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
                    .testTag("history_search_input")
            )
        }
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(extra.surfaceElevated)
                    .snappyClickable { onQueryChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "مسح البحث",
                    tint = extra.textSecondary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun EditorialHistoryRecordCard(
    record: SavedExamRecord,
    onOpen: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    val formattedDate = remember(record.timestamp) {
        SimpleDateFormat("yyyy/MM/dd · hh:mm a", Locale("ar")).format(Date(record.timestamp))
    }

    BentoCard(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .snappyClickable(onClick = onOpen)
            .testTag("history_card_${record.id}"),
        contentPadding = PaddingValues(18.dp)
    ) {
        // 1. Clean Top Header: Student Name + Date/Time | Subtle Model Label
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = record.studentName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textMuted
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            MiqyasPillBadge(
                text = record.modelLabel,
                containerColor = extra.surfaceElevated,
                contentColor = extra.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Clean 3-Column Horizontal Stats Strip with Vertical Hairline Dividers (No Colorful Badges)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (extra.isDark) MaterialTheme.colorScheme.background.copy(alpha = 0.55f)
                    else extra.surfaceElevated.copy(alpha = 0.65f)
                )
                .padding(vertical = 10.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HistoryStatColumn(
                icon = Icons.Outlined.Layers,
                iconTint = extra.textSecondary,
                label = "النطاق",
                value = MiqyasFormatting.formatJuzSelectionSummary(record.selectedJuz),
                modifier = Modifier.weight(1.15f)
            )

            VerticalDivider(
                modifier = Modifier
                    .fillMaxHeight(0.75f)
                    .padding(horizontal = 4.dp),
                thickness = 0.85.dp,
                color = extra.border
            )

            HistoryStatColumn(
                icon = Icons.Outlined.CheckCircle,
                iconTint = primary,
                label = "الإنجاز",
                value = "${record.completedCount} من ${record.questions.size}",
                modifier = Modifier.weight(0.95f)
            )

            VerticalDivider(
                modifier = Modifier
                    .fillMaxHeight(0.75f)
                    .padding(horizontal = 4.dp),
                thickness = 0.85.dp,
                color = extra.border
            )

            HistoryStatColumn(
                icon = Icons.Outlined.Timer,
                iconTint = extra.accent,
                label = "المدة",
                value = MiqyasFormatting.formatElapsedLabel(record.elapsedSeconds),
                modifier = Modifier.weight(0.95f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = extra.border, thickness = 0.85.dp)
        Spacer(modifier = Modifier.height(10.dp))

        // 3. Bottom Action Row: Prominent Soft Action Link | Far-End Muted Red Delete Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(extra.primarySoft)
                    .snappyClickable(onClick = onOpen)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "عرض الأسئلة والطباعة",
                    style = MaterialTheme.typography.labelMedium,
                    color = primary,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(extra.danger.copy(alpha = 0.08f))
                    .snappyClickable(onClick = onDeleteClick)
                    .testTag("delete_history_${record.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.history_delete),
                    tint = extra.danger.copy(alpha = 0.80f),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun HistoryStatColumn(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val extra = LocalMiqyasColors.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = extra.textMuted,
                maxLines = 1
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HistoryDetailView(
    record: SavedExamRecord,
    quranFontSizeSp: Float,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    val context = LocalContext.current
    val formattedDate = remember(record.timestamp) {
        SimpleDateFormat("yyyy/MM/dd · hh:mm a", Locale("ar")).format(Date(record.timestamp))
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.85.dp, extra.border)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("history_detail_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = record.studentName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$formattedDate · ${record.modelLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textMuted
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(extra.danger.copy(alpha = 0.08f))
                            .snappyClickable(onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.history_delete),
                            tint = extra.danger.copy(alpha = 0.80f),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            item {
                BentoCard(ambientGlow = true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (extra.isDark) MaterialTheme.colorScheme.background.copy(alpha = 0.55f)
                                else extra.surfaceElevated.copy(alpha = 0.65f)
                            )
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HistoryStatColumn(
                            icon = Icons.Outlined.Layers,
                            iconTint = extra.textSecondary,
                            label = "النطاق",
                            value = MiqyasFormatting.formatJuzSelectionSummary(record.selectedJuz),
                            modifier = Modifier.weight(1.15f)
                        )
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight(0.75f)
                                .padding(horizontal = 4.dp),
                            thickness = 0.85.dp,
                            color = extra.border
                        )
                        HistoryStatColumn(
                            icon = Icons.Outlined.CheckCircle,
                            iconTint = primary,
                            label = "الإنجاز",
                            value = "${record.completedCount} من ${record.questions.size}",
                            modifier = Modifier.weight(0.95f)
                        )
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight(0.75f)
                                .padding(horizontal = 4.dp),
                            thickness = 0.85.dp,
                            color = extra.border
                        )
                        HistoryStatColumn(
                            icon = Icons.Outlined.Timer,
                            iconTint = extra.accent,
                            label = "المدة",
                            value = MiqyasFormatting.formatElapsedLabel(record.elapsedSeconds),
                            modifier = Modifier.weight(0.95f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val printBrush = Brush.horizontalGradient(listOf(primary, extra.primaryDeep))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(printBrush)
                            .snappyClickable {
                                ExamPrintHelper.printSavedExamSheet(context, record, extra.palette)
                            }
                            .testTag("history_export_sheet"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Print,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = stringResource(R.string.exam_print_pdf),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            items(record.questions) { q ->
                var expanded by remember(q.questionNumber) { mutableStateOf(false) }
                BentoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "س ${q.questionNumber}",
                                style = MaterialTheme.typography.titleSmall,
                                color = primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "الجزء ${q.assignedJuz} · ${q.startSurahName} · ص ${q.startPage}",
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (q.isCompleted) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "تم التسميع",
                                    tint = primary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        if (q.passageAyahs.isNotEmpty()) {
                            TextButton(onClick = { expanded = !expanded }) {
                                Text(
                                    text = if (expanded) "إخفاء" else "المقطع",
                                    color = primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "من: ${q.startSurahName} (${q.startAyahNumber}) — إلى: ${q.endSurahName} (${q.endAyahNumber}) · ص ${q.endPage}",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textMuted
                    )

                    if (expanded && q.passageAyahs.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        QuranPassageBox(
                            verses = q.passageAyahs.map { a ->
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
    }
}
