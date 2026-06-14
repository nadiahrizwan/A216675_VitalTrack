package com.example.a216675_wan_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_log")
data class FoodLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val brand: String,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val barcode: String,
    val timestamp: Long = System.currentTimeMillis()
)