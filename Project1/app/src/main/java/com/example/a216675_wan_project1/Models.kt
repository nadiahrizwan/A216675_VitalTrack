package com.example.a216675_wan_project1.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// ── Data Classes ──────────────────────────────
data class FoodEntry(
    val name: String,
    val calories: Int
)

data class WorkoutEntry(
    val name: String,
    val duration: Int,       // minutes
    val caloriesBurned: Int
)

data class UserProfile(
    val name: String = "Nadiah Rizwan",
    val email: String = "ndhrzwn@gmail.com",
    val weight: Float = 58f,          // kg
    val height: Float = 163f,         // cm
    val age: Int = 22,
    val dailyCalorieGoal: Int = 1500,
    val dailyStepsGoal: Int = 8000,
    val waterGoal: Int = 8            // glasses
)

// ── ViewModel ────────────────────────────────
class VitalTrackViewModel : ViewModel() {

    var userProfile by mutableStateOf(UserProfile())
        private set

    var foodEntries by mutableStateOf(listOf<FoodEntry>())
        private set

    var workoutEntries by mutableStateOf(listOf<WorkoutEntry>())
        private set

    var waterGlasses by mutableStateOf(0)
        private set

    val totalCaloriesConsumed get() = foodEntries.sumOf { it.calories }
    val totalCaloriesBurned   get() = workoutEntries.sumOf { it.caloriesBurned }

    fun addFood(entry: FoodEntry) {
        foodEntries = foodEntries + entry
    }

    fun addWorkout(entry: WorkoutEntry) {
        workoutEntries = workoutEntries + entry
    }

    fun addWater() {
        if (waterGlasses < waterGoal) waterGlasses++
    }

    private val waterGoal get() = userProfile.waterGoal
}