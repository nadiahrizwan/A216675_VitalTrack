package com.example.a216675_wan_project2.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(food: FoodLogEntity)

    @Query("SELECT * FROM food_log ORDER BY timestamp DESC")
    fun getAll(): Flow<List<FoodLogEntity>>

    @Query("DELETE FROM food_log WHERE id = :id")
    suspend fun delete(id: Int)
}