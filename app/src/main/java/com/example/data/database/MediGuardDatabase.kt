package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.MediGuardDao
import com.example.data.model.Medication
import com.example.data.model.AdherenceLog
import com.example.data.model.DoctorAppointment
import com.example.data.model.EmergencyProfile

@Database(
    entities = [
        Medication::class,
        AdherenceLog::class,
        DoctorAppointment::class,
        EmergencyProfile::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MediGuardDatabase : RoomDatabase() {
    abstract fun mediGuardDao(): MediGuardDao

    companion object {
        @Volatile
        private var INSTANCE: MediGuardDatabase? = null

        fun getDatabase(context: Context): MediGuardDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MediGuardDatabase::class.java,
                    "mediguard_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
