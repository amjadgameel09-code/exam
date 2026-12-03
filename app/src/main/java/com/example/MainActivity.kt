package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.BootstrapState
import com.example.ui.MainTab
import com.example.ui.MiqyasViewModel
import com.example.ui.components.EditorialEasing
import com.example.ui.components.snappyClickable
import com.example.ui.screens.ActiveExamScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.SyncOnboardingScreen
import com.example.ui.theme.LocalMiqyasColors
import com.example.ui.theme.MiqyasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MiqyasViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as? ComponentActivity)?.window
                    if (window != null) {
                        val controller = WindowCompat.getInsetsController(window, view)
                        controller.isAppearanceLightStatusBars = !settings.isDarkMode
                        controller.isAppearanceLightNavigationBars = !settings.isDarkMode
                    }
                }
            }

            MiqyasTheme(
                darkTheme = settings.isDarkMode,
                palette = settings.colorTheme
            ) {
                MiqyasAppRoot(viewModel = viewModel)
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String
)

// Unified thin-stroke Lucide/Phosphor-inspired outlined icons
private val NAV_DESTINATIONS = listOf(
    NavDestination(
        tab = MainTab.SETUP,
        labelRes = R.string.nav_setup,
        icon = Icons.Outlined.Tune,
        testTag = "nav_setup"
    ),
    NavDestination(
        tab = MainTab.ACTIVE_EXAM,
        labelRes = R.string.nav_active_exam,
        icon = Icons.Outlined.MenuBook,
        testTag = "nav_active_exam"
    ),
    NavDestination(
        tab = MainTab.HISTORY,
        labelRes = R.string.nav_history,
        icon = Icons.Outlined.History,
        testTag = "nav_history"
    ),
    NavDestination(
        tab = MainTab.SETTINGS,
        labelRes = R.string.nav_settings,
        icon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@Composable
private fun MiqyasAppRoot(viewModel: MiqyasViewModel) {
    val bootstrapState by viewModel.bootstrapState.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val setupState by viewModel.setupState.collectAsStateWithLifecycle()
    val activeExam by viewModel.activeExam.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val storedAyahCount by viewModel.storedAyahCount.collectAsStateWithLifecycle()
    val allSavedExams by viewModel.savedExams.collectAsStateWithLifecycle()
    val filteredHistory by viewModel.filteredHistory.collectAsStateWithLifecycle()
    val historySearchQuery by viewModel.historySearchQuery.collectAsStateWithLifecycle()
    val selectedHistoryRecord by viewModel.selectedHistoryRecord.collectAsStateWithLifecycle()
    val manualSyncState by viewModel.manualSyncState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    if (bootstrapState !is BootstrapState.Ready) {
        SyncOnboardingScreen(
            state = bootstrapState,
            onRetry = viewModel::startInitialQuranSync
        )
        return
    }

    BackHandler(enabled = currentTab != MainTab.SETUP && selectedHistoryRecord == null) {
        viewModel.selectTab(MainTab.SETUP)
    }

    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.background

    // Auto-hide bottom dock during an active unfinished exam (Editorial Focus Mode)
    val isFocusModeActive = currentTab == MainTab.ACTIVE_EXAM &&
        activeExam != null &&
        !activeExam!!.isFinished

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            // Architectural 7% Radial Ambient Glow at top center of the viewport
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            extra.ambientGlow,
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.95f
                    ),
                    radius = size.width * 0.95f,
                    center = Offset(size.width * 0.5f, 0f)
                )
            }
    ) {
        val useNavigationRail = maxWidth >= 840.dp
        val showFloatingDock = !useNavigationRail && !isFocusModeActive

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(
                            start = 18.dp,
                            end = 18.dp,
                            bottom = if (showFloatingDock) 94.dp else 16.dp
                        )
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(16.dp),
                        containerColor = extra.surfaceElevated,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        actionColor = primary
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    if (useNavigationRail && !isFocusModeActive) {
                        Surface(
                            modifier = Modifier.fillMaxHeight(),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.85.dp, extra.border)
                        ) {
                            NavigationRail(
                                modifier = Modifier.navigationBarsPadding(),
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                NAV_DESTINATIONS.forEach { dest ->
                                    val selected = currentTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        modifier = Modifier.testTag(dest.testTag),
                                        icon = {
                                            Icon(
                                                imageVector = dest.icon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = primary,
                                            selectedTextColor = primary,
                                            indicatorColor = extra.primarySoft,
                                            unselectedIconColor = extra.textSecondary,
                                            unselectedTextColor = extra.textSecondary
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Smooth GPU-accelerated Tab Transitions (Fade + Subtle Vertical Slide)
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                (fadeIn(tween(240, easing = EditorialEasing)) +
                                    slideInVertically(tween(240, easing = EditorialEasing)) { it / 32 }) togetherWith
                                    fadeOut(tween(150))
                            },
                            label = "tab_content_transition"
                        ) { tab ->
                            when (tab) {
                                MainTab.SETUP -> SetupScreen(
                                    state = setupState,
                                    isDarkMode = settings.isDarkMode,
                                    onToggleTheme = viewModel::toggleDarkMode,
                                    onSelectedJuzChange = viewModel::setSelectedJuz,
                                    onQuestionCountChange = viewModel::setQuestionCount,
                                    onLinesPerQuestionChange = viewModel::setLinesPerQuestion,
                                    onDistributionModeChange = viewModel::setDistributionMode,
                                    onDurationMinutesChange = viewModel::setDurationMinutes,
                                    onStudentNameChange = viewModel::setStudentName,
                                    onStartExam = viewModel::startNewExam
                                )

                                MainTab.ACTIVE_EXAM -> ActiveExamScreen(
                                    exam = activeExam,
                                    timerState = timerState,
                                    settings = settings,
                                    onGoToSetup = { viewModel.selectTab(MainTab.SETUP) },
                                    onToggleTimer = viewModel::toggleTimerPauseResume,
                                    onResetTimer = viewModel::resetTimer,
                                    onToggleSound = viewModel::toggleSoundEnabled,
                                    onSwitchModel = viewModel::switchToNextModel,
                                    onSwapCurrentQuestion = viewModel::swapCurrentQuestion,
                                    onToggleCurrentPassage = viewModel::toggleCurrentQuestionPassage,
                                    onNextOrFinish = viewModel::nextQuestionOrFinish,
                                    onPreviousQuestion = viewModel::previousQuestion,
                                    onJumpToQuestion = viewModel::jumpToQuestion,
                                    onSaveHistory = viewModel::saveCurrentExamToHistory
                                )

                                MainTab.HISTORY -> HistoryScreen(
                                    allRecordsCount = allSavedExams.size,
                                    records = filteredHistory,
                                    searchQuery = historySearchQuery,
                                    selectedRecordForDetail = selectedHistoryRecord,
                                    quranFontSizeSp = settings.quranFontSizeSp,
                                    onSearchQueryChange = viewModel::setHistorySearchQuery,
                                    onOpenDetail = viewModel::openHistoryDetail,
                                    onCloseDetail = viewModel::closeHistoryDetail,
                                    onDeleteRecord = viewModel::deleteHistoryRecord
                                )

                                MainTab.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    storedAyahCount = storedAyahCount,
                                    manualSyncState = manualSyncState,
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onSelectColorTheme = viewModel::setColorTheme,
                                    onToggleSound = viewModel::toggleSoundEnabled,
                                    onPreviewSound = viewModel::previewCompletionSound,
                                    onQuranFontSizeChange = viewModel::updateQuranFontSize,
                                    onRefreshQuranData = viewModel::refreshQuranDataManually
                                )
                            }
                        }
                    }
                }

                // Floating Glassmorphic Pill Bar (Elevated 14dp, 28dp Radius, Smooth Sliding Active Pill)
                AnimatedVisibility(
                    visible = showFloatingDock,
                    enter = slideInVertically(tween(260, easing = EditorialEasing)) { it } + fadeIn(tween(200)),
                    exit = slideOutVertically(tween(200, easing = EditorialEasing)) { it } + fadeOut(tween(140)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    FloatingGlassPillDock(
                        currentTab = currentTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingGlassPillDock(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val extra = LocalMiqyasColors.current
    val primary = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.background
    val selectedIndex = NAV_DESTINATIONS.indexOfFirst { it.tab == currentTab }.coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        bgColor.copy(alpha = if (extra.isDark) 0.72f else 0.74f),
                        bgColor.copy(alpha = if (extra.isDark) 0.96f else 0.96f)
                    )
                )
            )
            .navigationBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        val dockShape = RoundedCornerShape(28.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .shadow(
                    elevation = if (extra.isDark) 20.dp else 14.dp,
                    shape = dockShape,
                    ambientColor = Color.Black.copy(alpha = if (extra.isDark) 0.65f else 0.14f),
                    spotColor = Color.Black.copy(alpha = if (extra.isDark) 0.72f else 0.18f)
                )
                .clip(dockShape)
                .background(extra.glassSurface)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (extra.isDark) 0.06f else 0.65f),
                            Color.White.copy(alpha = if (extra.isDark) 0.01f else 0.18f)
                        )
                    )
                )
                .border(0.85.dp, extra.glassBorder, dockShape)
                .drawWithContent {
                    drawContent()
                    if (extra.isDark) {
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.11f),
                                    Color.White.copy(alpha = 0.11f),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(28.dp.toPx(), 0.75.dp.toPx()),
                            end = Offset(size.width - 28.dp.toPx(), 0.75.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                val tabWidth = maxWidth / NAV_DESTINATIONS.size
                val pillOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = tween(durationMillis = 280, easing = EditorialEasing),
                    label = "dock_active_pill_offset"
                )

                // Gliding Soft Active Pill
                Box(
                    modifier = Modifier
                        .offset(x = pillOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (extra.isDark) extra.surfaceElevated else extra.primarySoft
                        )
                        .border(
                            0.85.dp,
                            if (extra.isDark) primary.copy(alpha = 0.24f) else primary.copy(alpha = 0.20f),
                            RoundedCornerShape(22.dp)
                        )
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NAV_DESTINATIONS.forEach { dest ->
                        val selected = currentTab == dest.tab
                        val tint by animateColorAsState(
                            targetValue = if (selected) primary else extra.textSecondary,
                            animationSpec = tween(220, easing = EditorialEasing),
                            label = "dock_tint_${dest.tab}"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(22.dp))
                                .snappyClickable { onSelectTab(dest.tab) }
                                .testTag(dest.testTag),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = dest.icon,
                                contentDescription = stringResource(dest.labelRes),
                                tint = tint,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = stringResource(dest.labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = tint,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}
