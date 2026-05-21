package com.example.a216675_wan_lab5.data

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FoodEntry(val name: String, val calories: Int)

data class WorkoutEntry(
    val name: String,
    val duration: Int,
    val caloriesBurned: Int
)

data class UserProfile(
    val name: String = "Nadiah Rizwan",
    val email: String = "ndhrzwn@gmail.com",
    val weight: Float = 58f,
    val height: Float = 163f,
    val age: Int = 22,
    val dailyCalorieGoal: Int = 1500,
    val dailyStepsGoal: Int = 8000,
    val waterGoal: Int = 8
)

class VitalTrackViewModel(application: Application)
    : AndroidViewModel(application) {

    private val repository: ReminderRepository

    private val profileDao: UserProfileDao

    val reminders: StateFlow<List<ReminderEntity>>

    var userProfile by mutableStateOf(UserProfile())
        private set

    init {

        val db = ReminderDatabase.getDatabase(application)

        val dao = db.reminderDao()

        profileDao = db.userProfileDao()

        repository = ReminderRepository(dao)

        viewModelScope.launch {

            repository.seedIfEmpty()

            val savedProfile = profileDao.getProfile()

            if (savedProfile != null) {

                userProfile = UserProfile(
                    name = savedProfile.name,
                    email = savedProfile.email,
                    weight = savedProfile.weight,
                    height = savedProfile.height,
                    age = savedProfile.age,
                    dailyCalorieGoal = savedProfile.dailyCalorieGoal,
                    dailyStepsGoal = savedProfile.dailyStepsGoal,
                    waterGoal = savedProfile.waterGoal
                )

            } else {

                profileDao.insert(
                    UserProfileEntity(
                        name = userProfile.name,
                        email = userProfile.email,
                        weight = userProfile.weight,
                        height = userProfile.height,
                        age = userProfile.age,
                        dailyCalorieGoal = userProfile.dailyCalorieGoal,
                        dailyStepsGoal = userProfile.dailyStepsGoal,
                        waterGoal = userProfile.waterGoal
                    )
                )
            }
        }

        reminders = repository.getAllReminders().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun toggleReminder(id: String, enabled: Boolean) {

        viewModelScope.launch {
            repository.setEnabled(id, enabled)
        }
    }

    fun updateProfile(updated: UserProfile) {

        userProfile = updated

        viewModelScope.launch {

            profileDao.insert(
                UserProfileEntity(
                    id = 1,
                    name = updated.name,
                    email = updated.email,
                    weight = updated.weight,
                    height = updated.height,
                    age = updated.age,
                    dailyCalorieGoal = updated.dailyCalorieGoal,
                    dailyStepsGoal = updated.dailyStepsGoal,
                    waterGoal = updated.waterGoal
                )
            )
        }
    }

    var foodEntries by mutableStateOf(listOf<FoodEntry>())
        private set

    var workoutEntries by mutableStateOf(listOf<WorkoutEntry>())
        private set

    var waterGlasses by mutableStateOf(0)
        private set

    val totalCaloriesConsumed
        get() = foodEntries.sumOf { it.calories }

    val totalCaloriesBurned
        get() = workoutEntries.sumOf { it.caloriesBurned }

    fun addFood(entry: FoodEntry) {
        foodEntries = foodEntries + entry
    }

    fun addWorkout(entry: WorkoutEntry) {
        workoutEntries = workoutEntries + entry
    }

    fun addWater() {
        if (waterGlasses < userProfile.waterGoal) {
            waterGlasses++
        }
    }
}