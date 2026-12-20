package com.example.navigation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.backhandler.BackHandlerOwner
import com.example.domain.attendance.AppTab
import com.example.domain.attendance.AttendeePreferences
import com.example.domain.attendance.AttendeeRepository
import com.example.domain.attendance.AttendeeUiState
import com.example.domain.attendance.LogFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable

@Serializable
sealed interface RootConfig {
    @Serializable
    data object MainShell : RootConfig

    @Serializable
    data class LogDetail(val logId: String) : RootConfig
}

interface RootComponent : BackHandlerOwner {
    val childStack: Value<ChildStack<*, Child>>

    fun onBackClicked()

    sealed interface Child {
        data class MainShell(val component: MainShellComponent) : Child
        data class LogDetail(val component: LogDetailComponent) : Child
    }
}

interface MainShellComponent {
    val uiState: StateFlow<AttendeeUiState>
    val activeTab: StateFlow<AppTab>
    val selectedLogFilter: StateFlow<LogFilter>
    val selectedRoomFilterId: StateFlow<String?>

    fun onSelectTab(tab: AppTab)
    fun onToggleCheckIn(): Boolean
    fun onSelectRoom(roomId: String)
    fun onSwitchActiveRoom(roomId: String)
    fun onSelectLogFilter(filter: LogFilter)
    fun onSelectRoomFilter(roomId: String?)
    fun onClearLogFilters()
    fun onOpenLogDetail(logId: String)
    fun onUpdatePreferences(transform: (AttendeePreferences) -> AttendeePreferences)
    fun onDeleteLog(logId: String)
    fun onPerformUndo()
    fun onDismissUndo()
    fun onClearFeedback()
}

interface LogDetailComponent {
    val logId: String
    val uiState: StateFlow<AttendeeUiState>

    fun onToggleCheckIn(): Boolean
    fun onUpdateNote(note: String)
    fun onBackClicked()
}

class DefaultRootComponent(
    componentContext: ComponentContext,
    private val repository: AttendeeRepository,
) : RootComponent, ComponentContext by componentContext {

    private val navigation = StackNavigation<RootConfig>()

    override val childStack: Value<ChildStack<*, RootComponent.Child>> = childStack(
        source = navigation,
        serializer = RootConfig.serializer(),
        initialConfiguration = RootConfig.MainShell,
        handleBackButton = true,
        childFactory = ::createChild,
    )

    override fun onBackClicked() {
        navigation.pop()
    }

    private fun createChild(
        config: RootConfig,
        childContext: ComponentContext,
    ): RootComponent.Child = when (config) {
        is RootConfig.MainShell -> RootComponent.Child.MainShell(
            DefaultMainShellComponent(
                componentContext = childContext,
                repository = repository,
                onNavigateToLog = { logId ->
                    navigation.pushNew(RootConfig.LogDetail(logId))
                },
            )
        )
        is RootConfig.LogDetail -> RootComponent.Child.LogDetail(
            DefaultLogDetailComponent(
                componentContext = childContext,
                logId = config.logId,
                repository = repository,
                onNavigateBack = ::onBackClicked,
            )
        )
    }
}

private class DefaultMainShellComponent(
    componentContext: ComponentContext,
    private val repository: AttendeeRepository,
    private val onNavigateToLog: (String) -> Unit,
) : MainShellComponent, ComponentContext by componentContext {

    override val uiState: StateFlow<AttendeeUiState> = repository.state

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    override val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _selectedLogFilter = MutableStateFlow(LogFilter.ALL)
    override val selectedLogFilter: StateFlow<LogFilter> = _selectedLogFilter.asStateFlow()

    private val _selectedRoomFilterId = MutableStateFlow<String?>(null)
    override val selectedRoomFilterId: StateFlow<String?> = _selectedRoomFilterId.asStateFlow()

    override fun onSelectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    override fun onToggleCheckIn(): Boolean = repository.toggleCheckIn()

    override fun onSelectRoom(roomId: String) {
        repository.selectRoom(roomId)
    }

    override fun onSwitchActiveRoom(roomId: String) {
        repository.switchActiveRoom(roomId)
    }

    override fun onSelectLogFilter(filter: LogFilter) {
        _selectedLogFilter.value = filter
    }

    override fun onSelectRoomFilter(roomId: String?) {
        _selectedRoomFilterId.value = roomId
    }

    override fun onClearLogFilters() {
        _selectedLogFilter.value = LogFilter.ALL
        _selectedRoomFilterId.value = null
    }

    override fun onOpenLogDetail(logId: String) {
        onNavigateToLog(logId)
    }

    override fun onUpdatePreferences(transform: (AttendeePreferences) -> AttendeePreferences) {
        repository.updatePreferences(transform)
    }

    override fun onDeleteLog(logId: String) {
        repository.deleteLog(logId)
    }

    override fun onPerformUndo() {
        repository.performUndo()
    }

    override fun onDismissUndo() {
        repository.dismissUndo()
    }

    override fun onClearFeedback() {
        repository.clearFeedbackMessage()
    }
}

private class DefaultLogDetailComponent(
    componentContext: ComponentContext,
    override val logId: String,
    private val repository: AttendeeRepository,
    private val onNavigateBack: () -> Unit,
) : LogDetailComponent, ComponentContext by componentContext {

    override val uiState: StateFlow<AttendeeUiState> = repository.state

    override fun onToggleCheckIn(): Boolean = repository.toggleCheckIn()

    override fun onUpdateNote(note: String) {
        repository.updateLogNote(logId, note)
    }

    override fun onBackClicked() {
        onNavigateBack()
    }
}
