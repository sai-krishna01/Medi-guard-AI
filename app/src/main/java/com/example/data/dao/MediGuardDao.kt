package com.example.data.dao

import androidx.room.*
import com.example.data.model.Medication
import com.example.data.model.AdherenceLog
import com.example.data.model.DoctorAppointment
import com.example.data.model.EmergencyProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface MediGuardDao {
    // --- Medication Queries ---
    @Query("SELECT * FROM medications ORDER BY name ASC")
    fun getAllMedications(): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE id = :id")
    suspend fun getMedicationById(id: Int): Medication?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: Medication): Long

    @Update
    suspend fun updateMedication(medication: Medication)

    @Delete
    suspend fun deleteMedication(medication: Medication)

    @Query("UPDATE medications SET remainingDoses = :remaining WHERE id = :id")
    suspend fun updateRefillCount(id: Int, remaining: Int)

    // --- Adherence Logs Queries ---
    @Query("SELECT * FROM adherence_logs ORDER BY actionTime DESC")
    fun getAllAdherenceLogs(): Flow<List<AdherenceLog>>

    @Query("SELECT * FROM adherence_logs WHERE scheduledDate = :date")
    fun getLogsForDate(date: String): Flow<List<AdherenceLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdherenceLog(log: AdherenceLog): Long

    @Query("DELETE FROM adherence_logs WHERE id = :id")
    suspend fun deleteAdherenceLog(id: Int)

    // --- Doctor Appointment Queries ---
    @Query("SELECT * FROM doctor_appointments ORDER BY date ASC, time ASC")
    fun getAllAppointments(): Flow<List<DoctorAppointment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: DoctorAppointment): Long

    @Delete
    suspend fun deleteAppointment(appointment: DoctorAppointment)

    // --- Emergency Profile Queries ---
    @Query("SELECT * FROM emergency_profile WHERE id = 1")
    fun getEmergencyProfileFlow(): Flow<EmergencyProfile?>

    @Query("SELECT * FROM emergency_profile WHERE id = 1")
    suspend fun getEmergencyProfile(): EmergencyProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateEmergencyProfile(profile: EmergencyProfile)
}
