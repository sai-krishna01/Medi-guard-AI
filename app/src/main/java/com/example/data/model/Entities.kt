package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val brandName: String = "",
    val genericName: String = "",
    val dosage: String = "1 tablet",
    val strength: String = "",
    val frequency: String = "Daily",
    val scheduledTime: String = "08:00 AM", // e.g., "08:00 AM"
    val purpose: String = "",
    val sideEffects: String = "",
    val doctorNotes: String = "",
    val remainingDoses: Int = 30,
    val refillThreshold: Int = 7,
    val imageUri: String? = null,
    val barcode: String? = null
) : Serializable

@Entity(tableName = "adherence_logs")
data class AdherenceLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val medicationId: Int,
    val medName: String,
    val scheduledDate: String, // YYYY-MM-DD
    val scheduledTime: String, // HH:MM AM/PM
    val status: String, // "TAKEN", "MISSED", "PENDING"
    val actionTime: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "doctor_appointments")
data class DoctorAppointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val doctorName: String,
    val specialty: String = "",
    val date: String, // YYYY-MM-DD
    val time: String, // HH:MM AM/PM
    val notes: String = ""
) : Serializable

@Entity(tableName = "emergency_profile")
data class EmergencyProfile(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "",
    val age: Int = 0,
    val bloodGroup: String = "",
    val allergies: String = "",
    val chronicConditions: String = "",
    val doctorContact: String = "",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = ""
) : Serializable
