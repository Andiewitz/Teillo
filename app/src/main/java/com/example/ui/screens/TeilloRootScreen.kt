package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.example.domain.attendance.AppTab
import com.example.navigation.MainShellComponent
import com.example.navigation.RootComponent
import com.example.ui.components.GlassBottomTabBar
import com.example.ui.components.LiveSessionPill
import com.example.ui.components.UndoToastBanner
import com.example.ui.glass.rememberTeilloGlassState
import com.example.ui.glass.teilloGlassSource
import com.example.ui.theme.TeilloMotion
import com.example.ui.theme.TeilloTheme
import io.github.robinpcrd.cupertino.ExperimentalCupertinoApi
import io.github.robinpcrd.cupertino.decompose.cupertinoPredictiveBackAnimation
import kotlinx.coroutines.delay

@OptIn(ExperimentalDecomposeApi::class, ExperimentalCupertinoApi::class)
@Composable
fun TeilloRootScreen(
    component: RootComponent,
    modifier: Modifier = Modifier,
) {
    val stack by component.childStack.subscribeAsState()

    val currentOverride = when (val active = stack.active.instance) {
        is RootComponent.Child.MainShell -> {
            val state by active.component.uiState.collectAsStateWithLifecycle()
            state.preferences.darkAppearanceOverride
        }
        is RootComponent.Child.LogDetail -> {
            val state by active.component.uiState.collectAsStateWithLifecycle()
            state.preferences.darkAppearanceOverride
        }
    }

    // Light-first warm buttercream appearance; dark toggle switches to muted espresso
    val isDarkTheme = currentOverride ?: false

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDarkTheme
            insetsController.isAppearanceLightNavigationBars = !isDarkTheme
        }
    }

    TeilloTheme(darkTheme = isDarkTheme) {
        Children(
            stack = stack,
            modifier = modifier.fillMaxSize(),
            animation = cupertinoPredictiveBackAnimation(
                backHandler = component.backHandler,
                onBack = component::onBackClicked,
            ),
        ) { child ->
            when (val instance = child.instance) {
                is RootComponent.Child.MainShell -> MainShellScreen(
                    component = instance.component,
                    isDarkActive = isDarkTheme,
                )
                is RootComponent.Child.LogDetail -> LogDetailScreen(
                    component = instance.component,
                    isDarkActive = isDarkTheme,
                )
            }
        }
    }
}

@Composable
private fun MainShellScreen(
    component: MainShellComponent,
    isDarkActive: Boolean,
) {
    val uiState by component.uiState.collectAsStateWithLifecycle()
    val activeTab by component.activeTab.collectAsStateWithLifecycle()
    val selectedLogFilter by component.selectedLogFilter.collectAsStateWithLifecycle()
    val selectedRoomFilterId by component.selectedRoomFilterId.collectAsStateWithLifecycle()
    val glassState = rememberTeilloGlassState()

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(uiState.isCheckedIn) {
        nowMillis = System.currentTimeMillis()
        if (!uiState.isCheckedIn) return@LaunchedEffect
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    LaunchedEffect(uiState.pendingUndo) {
        if (uiState.pendingUndo != null) {
            delay(4500L)
            component.onDismissUndo()
        }
    }

    val activeLog = uiState.activeLog
    val showLivePill = activeLog != null && activeTab != AppTab.HOME

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .teilloGlassSource(glassState),
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                    (fadeIn(TeilloMotion.snappySpring()) +
                        slideInHorizontally(TeilloMotion.interactiveSpring()) { width -> direction * (width / 18) } +
                        scaleIn(TeilloMotion.snappySpring(), initialScale = 0.985f))
                        .togetherWith(
                            fadeOut(TeilloMotion.pressSpring()) +
                                slideOutHorizontally(TeilloMotion.snappySpring()) { width -> -direction * (width / 24) } +
                                scaleOut(TeilloMotion.pressSpring(), targetScale = 0.99f),
                        )
                },
                label = "main_tab_glide",
            ) { tab ->
                when (tab) {
                    AppTab.HOME -> HomeScreen(
                        uiState = uiState,
                        nowMillis = nowMillis,
                        isDarkActive = isDarkActive,
                        onToggleCheckIn = { component.onToggleCheckIn() },
                        onSelectRoom = component::onSelectRoom,
                        onSwitchActiveRoom = component::onSwitchActiveRoom,
                        onOpenLogDetail = component::onOpenLogDetail,
                        onNavigateToLogs = { component.onSelectTab(AppTab.LOGS) },
                        onNavigateToProfile = { component.onSelectTab(AppTab.PROFILE) },
                        onClearFeedback = component::onClearFeedback,
                    )
                    AppTab.LOGS -> LogsScreen(
                        uiState = uiState,
                        nowMillis = nowMillis,
                        isDarkActive = isDarkActive,
                        selectedFilter = selectedLogFilter,
                        selectedRoomFilterId = selectedRoomFilterId,
                        onSelectFilter = component::onSelectLogFilter,
                        onSelectRoomFilter = component::onSelectRoomFilter,
                        onClearFilters = component::onClearLogFilters,
                        onOpenLogDetail = component::onOpenLogDetail,
                        onDeleteLog = component::onDeleteLog,
                        showTopPillClearance = uiState.isCheckedIn,
                    )
                    AppTab.PROFILE -> ProfileScreen(
                        uiState = uiState,
                        nowMillis = nowMillis,
                        isDarkActive = isDarkActive,
                        onUpdatePreferences = component::onUpdatePreferences,
                        showTopPillClearance = uiState.isCheckedIn,
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showLivePill,
            enter = fadeIn(TeilloMotion.snappySpring()) +
                slideInVertically(TeilloMotion.overshootSpring()) { -it } +
                scaleIn(TeilloMotion.overshootSpring(), initialScale = 0.88f),
            exit = fadeOut(TeilloMotion.pressSpring()) +
                slideOutVertically(TeilloMotion.pressSpring()) { -it } +
                scaleOut(TeilloMotion.pressSpring(), targetScale = 0.90f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 6.dp),
        ) {
            if (activeLog != null) {
                LiveSessionPill(
                    roomName = activeLog.room.name,
                    elapsedSeconds = activeLog.durationSeconds(nowMillis),
                    onClick = { component.onSelectTab(AppTab.HOME) },
                )
            }
        }

        UndoToastBanner(
            action = uiState.pendingUndo,
            hapticsEnabled = uiState.preferences.hapticsEnabled,
            onUndo = component::onPerformUndo,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp),
        )

        GlassBottomTabBar(
            glassState = glassState,
            activeTab = activeTab,
            onSelectTab = component::onSelectTab,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
