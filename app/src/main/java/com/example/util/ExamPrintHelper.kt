package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.domain.ActiveExam
import com.example.domain.MiqyasFormatting
import com.example.domain.SavedExamRecord
import com.example.domain.SavedQuestionSnapshot
import com.example.ui.theme.AppColorTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExamPrintHelper {
    private var activeWebView: WebView? = null

    fun printActiveExamSheet(
        context: Context,
        exam: ActiveExam,
        elapsedSeconds: Int,
        palette: AppColorTheme = AppColorTheme.ROYAL_EMERALD
    ) {
        val snapshots = exam.questions.map { q ->
            SavedQuestionSnapshot(
                questionNumber = q.questionNumber,
                assignedJuz = q.assignedJuz,
                startSurahName = q.startAyah.surahName,
                startAyahNumber = q.startAyah.ayahNumber,
                startPage = q.startAyah.page,
                startText = q.startAyah.text,
                endSurahName = q.endAyah.surahName,
                endAyahNumber = q.endAyah.ayahNumber,
                endPage = q.endAyah.page,
                endText = q.endAyah.text,
                actualLines = q.actualLines,
                isCompleted = q.isCompleted,
                passageAyahs = emptyList()
            )
        }
        val html = buildQuestionSheetHtml(
            studentName = exam.studentName,
            modelLabel = exam.modelLabel,
            juzSummary = MiqyasFormatting.formatJuzSelectionSummary(exam.selectedJuz),
            linesPerQuestion = exam.linesPerQuestion,
            durationMinutes = exam.durationMinutes,
            elapsedSeconds = elapsedSeconds,
            dateText = formatDate(System.currentTimeMillis()),
            questions = snapshots,
            palette = palette
        )
        printHtml(context, "مقياس - ورقة الاختبار (${exam.modelLabel})", html)
    }

    fun printSavedExamSheet(
        context: Context,
        record: SavedExamRecord,
        palette: AppColorTheme = AppColorTheme.ROYAL_EMERALD
    ) {
        val html = buildQuestionSheetHtml(
            studentName = record.studentName,
            modelLabel = record.modelLabel,
            juzSummary = MiqyasFormatting.formatJuzSelectionSummary(record.selectedJuz),
            linesPerQuestion = record.linesPerQuestion,
            durationMinutes = record.durationMinutes,
            elapsedSeconds = record.elapsedSeconds,
            dateText = formatDate(record.timestamp),
            questions = record.questions,
            palette = palette
        )
        printHtml(context, "مقياس - ورقة الاختبار (${record.modelLabel})", html)
    }

    private fun printHtml(context: Context, jobName: String, html: String) {
        val webView = WebView(context)
        activeWebView = webView
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
            override fun onPageFinished(view: WebView, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager != null) {
                    val adapter = view.createPrintDocumentAdapter(jobName)
                    val attributes = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                        .build()
                    printManager.print(jobName, adapter, attributes)
                }
                activeWebView = null
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html; charset=utf-8", "UTF-8", null)
    }

    private data class PrintPaletteCss(
        val id: String,
        val primary: String,
        val primarySoft: String,
        val primaryBorder: String,
        val primaryText: String,
        val accent: String,
        val accentSoft: String
    )

    private fun resolvePrintPalette(palette: AppColorTheme): PrintPaletteCss = when (palette) {
        AppColorTheme.ROYAL_EMERALD -> PrintPaletteCss(
            id = "royal-emerald",
            primary = "#059669",
            primarySoft = "#ECFDF5",
            primaryBorder = "#A7F3D0",
            primaryText = "#047857",
            accent = "#D97706",
            accentSoft = "#FFFBEB"
        )
        AppColorTheme.ROYAL_SAPPHIRE -> PrintPaletteCss(
            id = "royal-sapphire",
            primary = "#2563EB",
            primarySoft = "#EFF6FF",
            primaryBorder = "#BFDBFE",
            primaryText = "#1D4ED8",
            accent = "#0891B2",
            accentSoft = "#ECFEFF"
        )
        AppColorTheme.OBSIDIAN_AMBER -> PrintPaletteCss(
            id = "obsidian-amber",
            primary = "#D97706",
            primarySoft = "#FFFBEB",
            primaryBorder = "#FDE68A",
            primaryText = "#B45309",
            accent = "#0D9488",
            accentSoft = "#F0FDFA"
        )
        AppColorTheme.MODERN_INDIGO -> PrintPaletteCss(
            id = "modern-indigo",
            primary = "#4F46E5",
            primarySoft = "#EEF2FF",
            primaryBorder = "#C7D2FE",
            primaryText = "#4338CA",
            accent = "#059669",
            accentSoft = "#ECFDF5"
        )
    }

    private fun buildQuestionSheetHtml(
        studentName: String,
        modelLabel: String,
        juzSummary: String,
        linesPerQuestion: Int,
        durationMinutes: Int,
        elapsedSeconds: Int,
        dateText: String,
        questions: List<SavedQuestionSnapshot>,
        palette: AppColorTheme = AppColorTheme.ROYAL_EMERALD
    ): String {
        val css = resolvePrintPalette(palette)
        val rows = buildString {
            for (q in questions) {
                val startSnippet = escapeHtml(MiqyasFormatting.cleanVersePreview(q.startText, 12))
                val endSnippet = escapeHtml(MiqyasFormatting.cleanVerseEndingPreview(q.endText, 10))
                val statusBadge = if (q.isCompleted) {
                    """<span class="badge done">تم التسميع ✓</span>"""
                } else ""
                append(
                    """
                    <div class="q-card">
                        <div class="q-head">
                            <span class="q-num">السؤال ${q.questionNumber}</span>
                            <div class="badges">
                                <span class="badge">الجزء ${q.assignedJuz}</span>
                                <span class="badge">${escapeHtml(q.startSurahName)}</span>
                                <span class="badge">صفحة ${q.startPage}</span>
                                <span class="badge">≈ ${MiqyasFormatting.formatDecimal(q.actualLines)} سطر</span>
                                $statusBadge
                            </div>
                        </div>
                        <div class="cue start">
                            <div class="cue-label">اقرأ من قوله تعالى (${escapeHtml(q.startSurahName)} : آية ${q.startAyahNumber}):</div>
                            <div class="quran">$startSnippet</div>
                        </div>
                        <div class="cue stop">
                            <div class="cue-label">إلى قوله تعالى (${escapeHtml(q.endSurahName)} : آية ${q.endAyahNumber} • ص ${q.endPage}):</div>
                            <div class="quran">$endSnippet</div>
                        </div>
                    </div>
                    """.trimIndent()
                )
            }
        }

        val timeLine = if (elapsedSeconds > 0) {
            "<div><strong>الوقت المستغرق:</strong> ${MiqyasFormatting.formatElapsedLabel(elapsedSeconds)} (من $durationMinutes د)</div>"
        } else {
            "<div><strong>مدة الاختبار:</strong> $durationMinutes دقيقة</div>"
        }

        return """
            <!DOCTYPE html>
            <html lang="ar" dir="rtl" data-palette="${css.id}" data-theme="light">
            <head>
            <meta charset="UTF-8" />
            <style>
                :root {
                    --miqyas-primary: ${css.primary};
                    --miqyas-primary-soft: ${css.primarySoft};
                    --miqyas-primary-border: ${css.primaryBorder};
                    --miqyas-primary-text: ${css.primaryText};
                    --miqyas-accent: ${css.accent};
                    --miqyas-accent-soft: ${css.accentSoft};
                    --miqyas-bg: #FFFFFF;
                    --miqyas-surface-muted: #F8FAFC;
                    --miqyas-border: #E2E8F0;
                    --miqyas-text-primary: #0F172A;
                    --miqyas-text-secondary: #475569;
                }
                @page { size: A4; margin: 16mm; }
                * { box-sizing: border-box; }
                body { font-family: sans-serif; color: var(--miqyas-text-primary); background: var(--miqyas-bg); margin: 0; padding: 16px; line-height: 1.6; }
                .header { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid var(--miqyas-primary); padding-bottom: 12px; margin-bottom: 16px; }
                .brand { font-size: 22px; font-weight: 800; color: var(--miqyas-primary); }
                .meta-grid { display: flex; flex-wrap: wrap; gap: 8px 18px; background: var(--miqyas-surface-muted); border: 1px solid var(--miqyas-border); border-radius: 10px; padding: 10px 14px; margin-bottom: 16px; font-size: 13px; color: #334155; }
                .q-card { border: 1px solid var(--miqyas-border); border-radius: 10px; padding: 12px 14px; margin-bottom: 12px; page-break-inside: avoid; }
                .q-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
                .q-num { font-weight: 700; font-size: 14px; color: var(--miqyas-primary); }
                .badges { display: flex; gap: 6px; flex-wrap: wrap; }
                .badge { background: #F1F5F9; border: 1px solid var(--miqyas-border); border-radius: 6px; padding: 2px 8px; font-size: 11px; color: var(--miqyas-text-secondary); }
                .badge.done { background: var(--miqyas-primary-soft); border-color: var(--miqyas-primary-border); color: var(--miqyas-primary-text); font-weight: 700; }
                .cue { padding: 8px 10px; border-radius: 8px; margin-top: 6px; }
                .cue.start { background: var(--miqyas-primary-soft); border-right: 3px solid var(--miqyas-primary); }
                .cue.stop { background: var(--miqyas-accent-soft); border-right: 3px solid var(--miqyas-accent); }
                .cue-label { font-size: 11px; color: var(--miqyas-text-secondary); font-weight: 600; margin-bottom: 3px; }
                .quran { font-family: serif; font-size: 18px; line-height: 1.9; color: var(--miqyas-text-primary); }
                .footer { margin-top: 22px; display: flex; justify-content: space-between; font-size: 12px; color: #64748B; border-top: 1px solid var(--miqyas-border); padding-top: 10px; }
                @media print { body { padding: 0; } }
            </style>
            </head>
            <body>
                <div class="header">
                    <div class="brand">مِقياس • ورقة الاختبار</div>
                    <div style="text-align:left;font-size:13px;color:#475569;">
                        <div style="font-weight:700;color:#0F172A;">${escapeHtml(modelLabel)}</div>
                        <div>$dateText</div>
                    </div>
                </div>
                <div class="meta-grid">
                    ${if (studentName.isNotBlank()) "<div><strong>الطالب:</strong> ${escapeHtml(studentName)}</div>" else "<div><strong>الطالب:</strong> _____________________</div>"}
                    <div><strong>النطاق:</strong> ${escapeHtml(juzSummary)}</div>
                    <div><strong>الأسئلة:</strong> ${questions.size} (${linesPerQuestion} أسطر)</div>
                    $timeLine
                </div>
                $rows
                <div class="footer">
                    <div>توقيع المُختبِر: _____________________</div>
                    <div>مِقياس • اختبار حفظ القرآن الكريم</div>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun formatDate(timestamp: Long): String {
        val formatter = SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale("ar"))
        return formatter.format(Date(timestamp))
    }

    private fun escapeHtml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }
}
