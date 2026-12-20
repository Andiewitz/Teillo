package com.example.domain.attendance

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppTab(val label: String) {
    HOME("Home"),
    LOGS("Logs"),
    PROFILE("Profile"),
}

enum class LogFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    COMPLETED("Completed"),
}

enum class RoomAccent {
    BLUE,
    TEAL,
    INDIGO,
    ORANGE,
}

data class AttendeeProfile(
    val id: String,
    val fullName: String,
    val role: String,
    val memberCode: String,
    val email: String,
    val department: String,
    val avatarUrl: String? = null,
    val initials: String = fullName
        .split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString(""),
)

data class RoomInfo(
    val id: String,
    val name: String,
    val building: String,
    val floor: String,
    val accent: RoomAccent = RoomAccent.BLUE,
) {
    val shortLabel: String
        get() = "$name · $building"
}

data class RoomLogEntry(
    val id: String,
    val room: RoomInfo,
    val checkInEpochMillis: Long,
    val checkOutEpochMillis: Long? = null,
    val methodLabel: String = "Instant Tap",
    val note: String? = null,
) {
    val isActive: Boolean
        get() = checkOutEpochMillis == null

    fun durationSeconds(nowMillis: Long): Long {
        val end = checkOutEpochMillis ?: nowMillis
        return ((end - checkInEpochMillis) / 1000L).coerceAtLeast(0L)
    }

    fun dateGroupLabel(nowMillis: Long): String {
        val entryCal = Calendar.getInstance().apply { timeInMillis = checkInEpochMillis }
        val todayCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val yesterdayCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return when {
            entryCal.isSameDay(todayCal) -> "Today"
            entryCal.isSameDay(yesterdayCal) -> "Yesterday"
            else -> SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(checkInEpochMillis))
        }
    }
}

data class DailyActivityBar(
    val dayInitial: String,
    val dateLabel: String,
    val totalMinutes: Long,
    val visitCount: Int,
    val isToday: Boolean,
)

data class AttendeePreferences(
    val hapticsEnabled: Boolean = true,
    val checkOutReminders: Boolean = true,
    val defaultRoomId: String = "room_3b",
    val dailyGoalMinutes: Int = 240,
    val darkAppearanceOverride: Boolean? = false,
)

sealed interface UndoBannerAction {
    val message: String

    data class RestoreDeletedLog(
        val entry: RoomLogEntry,
        val originalIndex: Int,
        override val message: String = "Removed ${entry.room.name}",
    ) : UndoBannerAction

    data class UndoCheckOut(
        val logId: String,
        val roomName: String,
        override val message: String = "Checked out of $roomName",
    ) : UndoBannerAction
}

data class AttendeeUiState(
    val profile: AttendeeProfile,
    val rooms: List<RoomInfo>,
    val selectedRoom: RoomInfo,
    val logs: List<RoomLogEntry>,
    val streakDays: Int,
    val preferences: AttendeePreferences,
    val lastFeedbackMessage: String? = null,
    val pendingUndo: UndoBannerAction? = null,
) {
    val activeLog: RoomLogEntry?
        get() = logs.firstOrNull { it.isActive }

    val isCheckedIn: Boolean
        get() = activeLog != null

    val latestLog: RoomLogEntry?
        get() = logs.firstOrNull()

    val totalVisits: Int
        get() = logs.size

    fun totalMinutesLogged(nowMillis: Long): Long =
        logs.sumOf { it.durationSeconds(nowMillis) } / 60L

    fun todaySecondsLogged(nowMillis: Long): Long {
        val todayCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return logs
            .filter { entry ->
                val entryCal = Calendar.getInstance().apply { timeInMillis = entry.checkInEpochMillis }
                entryCal.isSameDay(todayCal)
            }
            .sumOf { it.durationSeconds(nowMillis) }
    }

    fun todayMinutesLogged(nowMillis: Long): Long = todaySecondsLogged(nowMillis) / 60L

    fun todayGoalProgress(nowMillis: Long): Float {
        val goalSeconds = (preferences.dailyGoalMinutes.coerceAtLeast(60) * 60L).toFloat()
        return (todaySecondsLogged(nowMillis).toFloat() / goalSeconds).coerceIn(0f, 1f)
    }

    fun weeklyActivityBars(nowMillis: Long): List<DailyActivityBar> {
        val dayFmt = SimpleDateFormat("EEEEE", Locale.getDefault())
        val labelFmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        return (6 downTo 0).map { daysAgo ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -daysAgo)
            }
            val dayLogs = logs.filter { entry ->
                val entryCal = Calendar.getInstance().apply { timeInMillis = entry.checkInEpochMillis }
                entryCal.isSameDay(cal)
            }
            val totalMin = dayLogs.sumOf { it.durationSeconds(nowMillis) } / 60L
            DailyActivityBar(
                dayInitial = dayFmt.format(Date(cal.timeInMillis)).uppercase(Locale.getDefault()),
                dateLabel = if (daysAgo == 0) "Today" else labelFmt.format(Date(cal.timeInMillis)),
                totalMinutes = totalMin,
                visitCount = dayLogs.size,
                isToday = daysAgo == 0,
            )
        }
    }
}

private fun Calendar.isSameDay(other: Calendar): Boolean =
    get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
        get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)

object TimeFormatters {
    fun formatClockTime(epochMillis: Long): String =
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(epochMillis))

    fun formatFullDate(epochMillis: Long): String =
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date(epochMillis))

    fun formatShortDate(epochMillis: Long): String =
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(epochMillis))

    fun formatElapsedTimer(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600L
        val minutes = (safe % 3600L) / 60L
        val seconds = safe % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun formatDurationSummary(totalSeconds: Long): String {
        val minutes = (totalSeconds.coerceAtLeast(0L) / 60L)
        return formatMinutesSummary(minutes)
    }

    fun formatMinutesSummary(minutes: Long): String {
        if (minutes < 1L) return "0m"
        val hours = minutes / 60L
        val remMin = minutes % 60L
        return when {
            hours > 0L && remMin > 0L -> "${hours}h ${remMin}m"
            hours > 0L -> "${hours}h"
            else -> "${remMin}m"
        }
    }
}
