package com.alexandria.chalk

import android.app.Application
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

class ChalkApplication : Application() {
    val database by lazy {
        Room.databaseBuilder(this, ChalkDatabase::class.java, "chalk_database").build()
    }
}

@Database(entities = [SavedGymEntity::class], version = 1, exportSchema = false)
abstract class ChalkDatabase : RoomDatabase() {
    abstract fun savedGymDao(): SavedGymDao
}
