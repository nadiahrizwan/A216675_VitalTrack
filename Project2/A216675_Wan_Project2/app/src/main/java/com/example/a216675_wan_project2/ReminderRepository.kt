package com.example.a216675_wan_project2.data

import kotlinx.coroutines.flow.Flow

class ReminderRepository(private val dao: ReminderDao) {

    private val defaults = listOf(
        ReminderEntity("meal",    "Meal Reminder",    "8:00 AM · 12:00 PM · 7:00 PM", true),
        ReminderEntity("workout", "Workout Reminder", "6:00 PM every day",             true),
        ReminderEntity("water",   "Water Reminder",   "Every 2 hours",                 true),
        ReminderEntity("sleep",   "Sleep Reminder",   "10:30 PM",                      true)
    )

    suspend fun seedIfEmpty() {
        if (dao.count() == 0) {
            defaults.forEach { dao.insert(it) }
        }
    }

    fun getAllReminders(): Flow<List<ReminderEntity>> = dao.getAll()

    suspend fun setEnabled(id: String, enabled: Boolean) {
        dao.setEnabled(id, enabled)
    }
}