package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.example.domain.attendance.AppTab
import com.example.navigation.MainShellComponent
import com.example.navigation.RootComponent
import com.example.ui.components.GlassBottomTabBar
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

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .teilloGlassSource(glassState),
        ) {
            Crossfade(
                targetState = activeTab,
                animationSpec = TeilloMotion.snappySpring(),
                label = "main_tab_crossfade",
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
                    )
                    AppTab.PROFILE -> ProfileScreen(
                        uiState = uiState,
                        nowMillis = nowMillis,
                        isDarkActive = isDarkActive,
                        onUpdatePreferences = component::onUpdatePreferences,
                    )
                }
            }
        }

        GlassBottomTabBar(
            glassState = glassState,
            activeTab = activeTab,
            onSelectTab = component::onSelectTab,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
