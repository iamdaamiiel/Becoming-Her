package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class,
        PeriodEntryEntity::class,
        SymptomLogEntity::class,
        AppStateEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class BecomingHerDatabase : RoomDatabase() {
    abstract fun dao(): BecomingHerDao

    companion object {
        @Volatile
        private var INSTANCE: BecomingHerDatabase? = null

        fun getInstance(context: Context): BecomingHerDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BecomingHerDatabase::class.java,
                    "becoming_her.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
