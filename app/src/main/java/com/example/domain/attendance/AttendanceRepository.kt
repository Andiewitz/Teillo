package com.example.domain.attendance

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar
import java.util.UUID

interface AttendeeRepository {
    val state: StateFlow<AttendeeUiState>
    fun toggleCheckIn(nowMillis: Long = System.currentTimeMillis()): Boolean
    fun selectRoom(roomId: String, nowMillis: Long = System.currentTimeMillis())
    fun switchActiveRoom(roomId: String, nowMillis: Long = System.currentTimeMillis())
    fun updatePreferences(transform: (AttendeePreferences) -> AttendeePreferences)
    fun deleteLog(logId: String)
    fun updateLogNote(logId: String, note: String)
    fun performUndo()
    fun dismissUndo()
    fun clearFeedbackMessage()
}

/**
 * In-memory placeholder repository seeded with 7 days of room visits
 * so the daily goal ring and weekly activity bars feel alive during design review.
 */
class PlaceholderAttendeeRepository : AttendeeRepository {

    private val rooms = listOf(
        RoomInfo(
            id = "room_3b",
            name = "Room 3B",
            building = "Glass Pavilion",
            floor = "Level 3",
            accent = RoomAccent.BLUE,
        ),
        RoomInfo(
            id = "atrium_north",
            name = "Atrium North",
            building = "Main Commons",
            floor = "Level 1",
            accent = RoomAccent.TEAL,
        ),
        RoomInfo(
            id = "lab_204",
            name = "Lab 204",
            building = "Design Wing",
            floor = "Level 2",
            accent = RoomAccent.INDIGO,
        ),
        RoomInfo(
            id = "studio_loft",
            name = "Studio Loft",
            building = "East Annex",
            floor = "Level 4",
            accent = RoomAccent.ORANGE,
        ),
    )

    private val profile = AttendeeProfile(
        id = "att_01",
        fullName = "Jordan Ellis",
        role = "Product Designer",
        memberCode = "TLO-4821",
        email = "jordan.ellis@teilo.app",
        department = "Core Experience",
    )

    private val _state = MutableStateFlow(createInitialState())
    override val state: StateFlow<AttendeeUiState> = _state.asStateFlow()

    override fun toggleCheckIn(nowMillis: Long): Boolean {
        var nowCheckedIn = false
        _state.update { current ->
            val active = current.activeLog
            if (active != null) {
                nowCheckedIn = false
                val updatedLogs = current.logs.map { entry ->
                    if (entry.id == active.id) {
                        entry.copy(checkOutEpochMillis = nowMillis.coerceAtLeast(entry.checkInEpochMillis))
                    } else {
                        entry
                    }
                }
                current.copy(
                    logs = updatedLogs,
                    lastFeedbackMessage = "Checked out of ${active.room.name}",
                    pendingUndo = UndoBannerAction.UndoCheckOut(
                        logId = active.id,
                        roomName = active.room.name,
                    ),
                )
            } else {
                nowCheckedIn = true
                val newEntry = RoomLogEntry(
                    id = "log_${UUID.randomUUID().toString().take(8)}",
                    room = current.selectedRoom,
                    checkInEpochMillis = nowMillis,
                    checkOutEpochMillis = null,
                    methodLabel = "Instant Tap",
                    note = "Checked in via Teilo",
                )
                current.copy(
                    logs = listOf(newEntry) + current.logs,
                    lastFeedbackMessage = "Checked into ${current.selectedRoom.name}",
                    pendingUndo = null,
                )
            }
        }
        return nowCheckedIn
    }

    override fun selectRoom(roomId: String, nowMillis: Long) {
        val target = rooms.find { it.id == roomId } ?: return
        _state.update { current -> current.copy(selectedRoom = target) }
    }

    override fun switchActiveRoom(roomId: String, nowMillis: Long) {
        val target = rooms.find { it.id == roomId } ?: return
        _state.update { current ->
            val active = current.activeLog
            if (active == null || active.room.id == target.id) {
                current.copy(selectedRoom = target)
            } else {
                val closedLogs = current.logs.map { entry ->
                    if (entry.id == active.id) {
                        entry.copy(
                            checkOutEpochMillis = nowMillis.coerceAtLeast(entry.checkInEpochMillis),
                            note = "Switched to ${target.name}",
                        )
                    } else {
                        entry
                    }
                }
                val nextEntry = RoomLogEntry(
                    id = "log_${UUID.randomUUID().toString().take(8)}",
                    room = target,
                    checkInEpochMillis = nowMillis,
                    checkOutEpochMillis = null,
                    methodLabel = "Room Switch",
                    note = "Moved from ${active.room.name}",
                )
                current.copy(
                    selectedRoom = target,
                    logs = listOf(nextEntry) + closedLogs,
                    lastFeedbackMessage = "Moved to ${target.name}",
                )
            }
        }
    }

    override fun updatePreferences(transform: (AttendeePreferences) -> AttendeePreferences) {
        _state.update { current ->
            val updatedPrefs = transform(current.preferences)
            val syncedRoom = if (!current.isCheckedIn && updatedPrefs.defaultRoomId != current.preferences.defaultRoomId) {
                rooms.find { it.id == updatedPrefs.defaultRoomId } ?: current.selectedRoom
            } else {
                current.selectedRoom
            }
            current.copy(
                preferences = updatedPrefs,
                selectedRoom = syncedRoom,
            )
        }
    }

    override fun deleteLog(logId: String) {
        _state.update { current ->
            val index = current.logs.indexOfFirst { it.id == logId }
            if (index < 0) return@update current
            val target = current.logs[index]
            // Protect live active check-in session from accidental swipe-delete
            if (target.isActive) return@update current
            val remaining = current.logs.toMutableList().apply { removeAt(index) }
            current.copy(
                logs = remaining,
                pendingUndo = UndoBannerAction.RestoreDeletedLog(
                    entry = target,
                    originalIndex = index,
                ),
            )
        }
    }

    override fun updateLogNote(logId: String, note: String) {
        val trimmed = note.trim().ifBlank { null }
        _state.update { current ->
            val updated = current.logs.map { entry ->
                if (entry.id == logId) entry.copy(note = trimmed) else entry
            }
            current.copy(logs = updated)
        }
    }

    override fun performUndo() {
        _state.update { current ->
            when (val action = current.pendingUndo) {
                is UndoBannerAction.RestoreDeletedLog -> {
                    val restored = current.logs.toMutableList().apply {
                        if (none { it.id == action.entry.id }) {
                            add(action.originalIndex.coerceIn(0, size), action.entry)
                        }
                    }
                    current.copy(
                        logs = restored,
                        pendingUndo = null,
                        lastFeedbackMessage = "Restored ${action.entry.room.name}",
                    )
                }
                is UndoBannerAction.UndoCheckOut -> {
                    // Only reopen if no other session has started since
                    if (current.activeLog != null) {
                        current.copy(pendingUndo = null)
                    } else {
                        val reopened = current.logs.map { entry ->
                            if (entry.id == action.logId) entry.copy(checkOutEpochMillis = null) else entry
                        }
                        current.copy(
                            logs = reopened,
                            pendingUndo = null,
                            lastFeedbackMessage = "Resumed ${action.roomName}",
                        )
                    }
                }
                null -> current
            }
        }
    }

    override fun dismissUndo() {
        _state.update { it.copy(pendingUndo = null) }
    }

    override fun clearFeedbackMessage() {
        _state.update { it.copy(lastFeedbackMessage = null) }
    }

    private fun createInitialState(): AttendeeUiState {
        val now = System.currentTimeMillis()
        fun atDayOffset(daysAgo: Int, startHour: Int, startMinute: Int): Long =
            Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, -daysAgo)
                set(Calendar.HOUR_OF_DAY, startHour)
                set(Calendar.MINUTE, startMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

        val min = 60_000L
        val seededLogs = listOf(
            // Today (already ~2h 40m logged toward 4h goal)
            RoomLogEntry(
                id = "seed_t1",
                room = rooms[0],
                checkInEpochMillis = (atDayOffset(0, 9, 0)).coerceAtMost(now - 95 * min),
                checkOutEpochMillis = (atDayOffset(0, 10, 30)).coerceAtMost(now - 5 * min),
                methodLabel = "Instant Tap",
                note = "Morning focus session",
            ),
            RoomLogEntry(
                id = "seed_t2",
                room = rooms[2],
                checkInEpochMillis = (atDayOffset(0, 11, 0)).coerceAtMost(now - 75 * min),
                checkOutEpochMillis = (atDayOffset(0, 12, 10)).coerceAtMost(now - 5 * min),
                methodLabel = "Instant Tap",
                note = "Design critique",
            ),
            // Yesterday (~4h 15m)
            RoomLogEntry(
                id = "seed_d1a",
                room = rooms[1],
                checkInEpochMillis = atDayOffset(1, 9, 15),
                checkOutEpochMillis = atDayOffset(1, 11, 45),
                methodLabel = "Instant Tap",
                note = "Weekly sync check-in",
            ),
            RoomLogEntry(
                id = "seed_d1b",
                room = rooms[2],
                checkInEpochMillis = atDayOffset(1, 13, 30),
                checkOutEpochMillis = atDayOffset(1, 15, 15),
                methodLabel = "Instant Tap",
                note = "Prototyping workshop",
            ),
            // 2 days ago (~3h 20m)
            RoomLogEntry(
                id = "seed_d2a",
                room = rooms[3],
                checkInEpochMillis = atDayOffset(2, 10, 0),
                checkOutEpochMillis = atDayOffset(2, 13, 20),
                methodLabel = "Instant Tap",
                note = "Quiet studio desk time",
            ),
            // 3 days ago (~4h 40m)
            RoomLogEntry(
                id = "seed_d3a",
                room = rooms[0],
                checkInEpochMillis = atDayOffset(3, 8, 50),
                checkOutEpochMillis = atDayOffset(3, 13, 30),
                methodLabel = "Instant Tap",
                note = "Sprint kickoff & build",
            ),
            // 4 days ago (~2h 15m)
            RoomLogEntry(
                id = "seed_d4a",
                room = rooms[1],
                checkInEpochMillis = atDayOffset(4, 14, 0),
                checkOutEpochMillis = atDayOffset(4, 16, 15),
                methodLabel = "Instant Tap",
                note = "User interviews",
            ),
            // 5 days ago (~3h 55m)
            RoomLogEntry(
                id = "seed_d5a",
                room = rooms[2],
                checkInEpochMillis = atDayOffset(5, 9, 20),
                checkOutEpochMillis = atDayOffset(5, 13, 15),
                methodLabel = "Instant Tap",
                note = "Architecture deep dive",
            ),
            // 6 days ago (~1h 40m)
            RoomLogEntry(
                id = "seed_d6a",
                room = rooms[3],
                checkInEpochMillis = atDayOffset(6, 11, 0),
                checkOutEpochMillis = atDayOffset(6, 12, 40),
                methodLabel = "Instant Tap",
                note = "Weekend studio prep",
            ),
        ).sortedByDescending { it.checkInEpochMillis }

        return AttendeeUiState(
            profile = profile,
            rooms = rooms,
            selectedRoom = rooms.first(),
            logs = seededLogs,
            streakDays = 7,
            preferences = AttendeePreferences(
                defaultRoomId = rooms.first().id,
                dailyGoalMinutes = 240,
            ),
        )
    }
}
