package com.example.a216675_wan_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(

    @PrimaryKey
    val id: Int = 1,

    val name: String,
    val email: String,
    val weight: Float,
    val height: Float,
    val age: Int,
    val dailyCalorieGoal: Int,
    val dailyStepsGoal: Int,
    val waterGoal: Int
)