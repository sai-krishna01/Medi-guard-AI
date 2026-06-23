package com.example.data.repository

import com.example.data.dao.MediGuardDao
import com.example.data.model.Medication
import com.example.data.model.AdherenceLog
import com.example.data.model.DoctorAppointment
import com.example.data.model.EmergencyProfile
import kotlinx.coroutines.flow.Flow

class MediGuardRepository(private val dao: MediGuardDao) {

    val allMedications: Flow<List<Medication>> = dao.getAllMedications()
    val allAdherenceLogs: Flow<List<AdherenceLog>> = dao.getAllAdherenceLogs()
    val allAppointments: Flow<List<DoctorAppointment>> = dao.getAllAppointments()
    val emergencyProfile: Flow<EmergencyProfile?> = dao.getEmergencyProfileFlow()

    suspend fun getMedicationById(id: Int): Medication? {
        return dao.getMedicationById(id)
    }

    suspend fun insertMedication(medication: Medication): Long {
        return dao.insertMedication(medication)
    }

    suspend fun updateMedication(medication: Medication) {
        dao.updateMedication(medication)
    }

    suspend fun deleteMedication(medication: Medication) {
        dao.deleteMedication(medication)
    }

    suspend fun updateRefillCount(id: Int, remaining: Int) {
        dao.updateRefillCount(id, remaining)
    }

    fun getLogsForDate(date: String): Flow<List<AdherenceLog>> {
        return dao.getLogsForDate(date)
    }

    suspend fun insertAdherenceLog(log: AdherenceLog): Long {
        return dao.insertAdherenceLog(log)
    }

    suspend fun deleteAdherenceLog(id: Int) {
        dao.deleteAdherenceLog(id)
    }

    suspend fun insertAppointment(appointment: DoctorAppointment): Long {
        return dao.insertAppointment(appointment)
    }

    suspend fun deleteAppointment(appointment: DoctorAppointment) {
        dao.deleteAppointment(appointment)
    }

    suspend fun getEmergencyProfileDirect(): EmergencyProfile? {
        return dao.getEmergencyProfile()
    }

    suspend fun saveEmergencyProfile(profile: EmergencyProfile) {
        dao.insertOrUpdateEmergencyProfile(profile)
    }
}
