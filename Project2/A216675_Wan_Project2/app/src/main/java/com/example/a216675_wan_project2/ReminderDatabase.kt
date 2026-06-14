package com.example.a216675_wan_project2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ReminderEntity::class,
        UserProfileEntity::class,
        FoodLogEntity::class        // ADD THIS
    ],
    version = 2                     // BUMP version from 1 to 2
)
abstract class ReminderDatabase : RoomDatabase() {


    abstract fun reminderDao(): ReminderDao

    abstract fun userProfileDao(): UserProfileDao
    abstract fun foodLogDao(): FoodLogDao

    companion object {

        @Volatile
        private var INSTANCE: ReminderDatabase? = null

        fun getDatabase(context: Context): ReminderDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ReminderDatabase::class.java,
                    "vitaltrack_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}