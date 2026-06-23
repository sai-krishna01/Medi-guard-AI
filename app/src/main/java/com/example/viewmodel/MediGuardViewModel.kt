package com.example.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiHelper
import com.example.data.database.MediGuardDatabase
import com.example.data.model.AdherenceLog
import com.example.data.model.DoctorAppointment
import com.example.data.model.EmergencyProfile
import com.example.data.model.Medication
import com.example.data.repository.MediGuardRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class MediGuardViewModel(
    application: Application,
    private val repository: MediGuardRepository
) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val _selectedDate = MutableStateFlow(getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Database Flows
    val medications: StateFlow<List<Medication>> = repository.allMedications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adherenceLogs: StateFlow<List<AdherenceLog>> = repository.allAdherenceLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appointments: StateFlow<List<DoctorAppointment>> = repository.allAppointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val emergencyProfile: StateFlow<EmergencyProfile> = repository.emergencyProfile
        .map { it ?: EmergencyProfile(fullName = "Senior Patient", age = 70, bloodGroup = "O+", allergies = "Penicillin", chronicConditions = "Hypertension, Diabetes Typ 2", doctorContact = "555-0199", emergencyContactName = "Jane Doe (Daughter)", emergencyContactPhone = "555-0122") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EmergencyProfile())

    // AI Voice & Help states
    private val _aiResponse = MutableStateFlow("Hello! I am MediGuard, your personal voice caregiver. Ask me anything about your medicines, say 'Help Me' in any emergency, or speak a command.")
    val aiResponse: StateFlow<String> = _aiResponse.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("English")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    // Text To Speech
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        tts = TextToSpeech(application, this)
        preloadMockDataIfEmpty()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            isTtsReady = true
            speakAloud("MediGuard AI is active and ready to assist you.")
        } else {
            Log.e("MediGuardVM", "TTS Initialization failed")
        }
    }

    fun speakAloud(text: String) {
        if (isTtsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "MediGuardSpeechID")
        }
    }

    fun stopSpeaking() {
        tts?.stop()
    }

    override fun onCleared() {
        super.onCleared()
        tts?.shutdown()
    }

    fun setLanguage(language: String) {
        _selectedLanguage.value = language
        when (language.lowercase()) {
            "hindi" -> tts?.language = Locale("hi", "IN")
            "tamil" -> tts?.language = Locale("ta", "IN")
            "telugu" -> tts?.language = Locale("te", "IN")
            "kannada" -> tts?.language = Locale("kn", "IN")
            else -> tts?.language = Locale.US
        }
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    // Load Default Mock Data for elderly prototype experience
    private fun preloadMockDataIfEmpty() {
        viewModelScope.launch {
            repository.allMedications.first().let { meds ->
                if (meds.isEmpty()) {
                    val defaultMeds = listOf(
                        Medication(
                            name = "Metformin",
                            brandName = "Glucophage",
                            genericName = "Metformin Hydrochloride",
                            dosage = "1 tablet",
                            strength = "500mg",
                            frequency = "Twice Daily",
                            scheduledTime = "08:00 AM",
                            purpose = "Blood Sugar Control (Type 2 Diabetes)",
                            sideEffects = "Nausea, mild stomach upset",
                            doctorNotes = "Take immediately after breakfast with water.",
                            remainingDoses = 28,
                            refillThreshold = 7
                        ),
                        Medication(
                            name = "Amlodipine",
                            brandName = "Norvasc",
                            genericName = "Amlodipine Besylate",
                            dosage = "1 tablet",
                            strength = "5mg",
                            frequency = "Once Daily",
                            scheduledTime = "09:00 AM",
                            purpose = "Blood Pressure (Hypertension)",
                            sideEffects = "Swelling in ankles, headache",
                            doctorNotes = "Take in the morning. Monitor blood pressure daily.",
                            remainingDoses = 5, // Low refill alert demonstration!
                            refillThreshold = 7
                        ),
                        Medication(
                            name = "Atorvastatin",
                            brandName = "Lipitor",
                            genericName = "Atorvastatin Calcium",
                            dosage = "1 tablet",
                            strength = "20mg",
                            frequency = "Once Daily",
                            scheduledTime = "08:00 PM",
                            purpose = "Cholesterol Control",
                            sideEffects = "Muscle ache, fatigue",
                            doctorNotes = "Take before going to bed. Avoid grapefruit juice.",
                            remainingDoses = 30,
                            refillThreshold = 7
                        )
                    )
                    defaultMeds.forEach { repository.insertMedication(it) }

                    // Preload today's logs for Metformin (TAKEN) to show progress
                    val today = getTodayDateString()
                    repository.insertAdherenceLog(
                        AdherenceLog(
                            medicationId = 1,
                            medName = "Metformin",
                            scheduledDate = today,
                            scheduledTime = "08:00 AM",
                            status = "TAKEN",
                            actionTime = System.currentTimeMillis() - 3600000
                        )
                    )

                    // Preload a mock appointment
                    repository.insertAppointment(
                        DoctorAppointment(
                            doctorName = "Dr. Robert Chen",
                            specialty = "Cardiologist",
                            date = getOffsetDateString(2),
                            time = "10:30 AM",
                            notes = "Amlodipine refill review and ECG. Remember to bring blood pressure logs."
                        )
                    )

                    // Save initial emergency profile
                    repository.saveEmergencyProfile(
                        EmergencyProfile(
                            id = 1,
                            fullName = "Sarah Jenkins",
                            age = 72,
                            bloodGroup = "A-positive",
                            allergies = "Sulfa drugs, Shellfish",
                            chronicConditions = "Hypertension, High Cholesterol, Early-stage Osteoarthritis",
                            doctorContact = "555-0144 (Dr. Chen)",
                            emergencyContactName = "David Jenkins (Son)",
                            emergencyContactPhone = "555-0182"
                        )
                    )
                }
            }
        }
    }

    // Today's custom derived medication schedules with log synchronization
    val todaySchedules: Flow<List<TodayMedicationSchedule>> = combine(
        medications,
        adherenceLogs,
        selectedDate
    ) { meds, logs, sDate ->
        meds.map { med ->
            // Check if there is a log for today & scheduledTime
            val matchLog = logs.firstOrNull { log ->
                log.medicationId == med.id &&
                        log.scheduledDate == sDate &&
                        log.scheduledTime == med.scheduledTime
            }

            TodayMedicationSchedule(
                medication = med,
                status = matchLog?.status ?: "PENDING",
                logId = matchLog?.id,
                actionTime = matchLog?.actionTime
            )
        }.sortedWith(compareBy { parseTimeToMinutes(it.medication.scheduledTime) })
    }

    private fun parseTimeToMinutes(timeStr: String): Int {
        return try {
            val format = SimpleDateFormat("hh:mm a", Locale.US)
            val date = format.parse(timeStr) ?: return 0
            val calendar = Calendar.getInstance().apply { this.time = date }
            calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        } catch (e: Exception) {
            0
        }
    }

    // Calculations
    val adherenceStats: Flow<AdherenceStats> = todaySchedules.map { list ->
        val total = list.size
        val taken = list.count { it.status == "TAKEN" }
        val missed = list.count { it.status == "MISSED" }
        val score = if (total > 0) ((taken.toFloat() / total) * 100).toInt() else 100
        AdherenceStats(total, taken, missed, score)
    }

    // Medication Streak (derived based on historic days)
    val medicationStreak: Flow<Int> = adherenceLogs.map { logs ->
        // Group taken medication counts by day and ensure daily completeness
        val daysWithTaken = logs.filter { it.status == "TAKEN" }
            .groupBy { it.scheduledDate }
            .keys
            .sortedDescending()

        var streak = 0
        var checkDate = Calendar.getInstance()
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        for (i in 0..100) {
            val dateStr = format.format(checkDate.time)
            if (daysWithTaken.contains(dateStr)) {
                streak++
                checkDate.add(Calendar.DATE, -1)
            } else {
                if (i == 0) {
                    // Streak can still continue if today is not fully completed yet, check yesterday
                    checkDate.add(Calendar.DATE, -1)
                    val yesterdayStr = format.format(checkDate.time)
                    if (daysWithTaken.contains(yesterdayStr)) {
                        continue
                    }
                }
                break
            }
        }
        streak
    }

    // Action creators
    fun markAsTaken(schedule: TodayMedicationSchedule) {
        viewModelScope.launch {
            val log = AdherenceLog(
                medicationId = schedule.medication.id,
                medName = schedule.medication.name,
                scheduledDate = _selectedDate.value,
                scheduledTime = schedule.medication.scheduledTime,
                status = "TAKEN",
                actionTime = System.currentTimeMillis()
            )
            repository.insertAdherenceLog(log)
            // Reduce remaining count for refills
            if (schedule.medication.remainingDoses > 0) {
                repository.updateRefillCount(
                    schedule.medication.id,
                    schedule.medication.remainingDoses - 1
                )
            }
            speakAloud("Marked ${schedule.medication.name} as taken. Great job maintaining your schedule.")
        }
    }

    fun markAsMissed(schedule: TodayMedicationSchedule) {
        viewModelScope.launch {
            val log = AdherenceLog(
                medicationId = schedule.medication.id,
                medName = schedule.medication.name,
                scheduledDate = _selectedDate.value,
                scheduledTime = schedule.medication.scheduledTime,
                status = "MISSED",
                actionTime = System.currentTimeMillis()
            )
            repository.insertAdherenceLog(log)
            speakAloud("Marked ${schedule.medication.name} as missed. Reminding your care contacts is advised.")
        }
    }

    fun undoLog(schedule: TodayMedicationSchedule) {
        viewModelScope.launch {
            schedule.logId?.let {
                repository.deleteAdherenceLog(it)
                // Restore refill count if it was taken
                if (schedule.status == "TAKEN") {
                    repository.updateRefillCount(
                        schedule.medication.id,
                        schedule.medication.remainingDoses + 1
                    )
                }
                speakAloud("Reverted action for ${schedule.medication.name}.")
            }
        }
    }

    fun addMedication(med: Medication) {
        viewModelScope.launch {
            repository.insertMedication(med)
            speakAloud("Added new medication: ${med.name}, scheduled for ${med.scheduledTime}.")
        }
    }

    fun deleteMedication(med: Medication) {
        viewModelScope.launch {
            repository.deleteMedication(med)
            speakAloud("Removed medication ${med.name}.")
        }
    }

    fun updateEmergencyProfile(profile: EmergencyProfile) {
        viewModelScope.launch {
            repository.saveEmergencyProfile(profile)
            speakAloud("Emergency health profile updated securely.")
        }
    }

    fun addDoctorAppointment(appointment: DoctorAppointment) {
        viewModelScope.launch {
            repository.insertAppointment(appointment)
            speakAloud("New doctor visit scheduled with ${appointment.doctorName}.")
        }
    }

    fun deleteDoctorAppointment(appointment: DoctorAppointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
            speakAloud("Canceled appointment with ${appointment.doctorName}.")
        }
    }

    // Voice Care Assistant Engine (Natural Conversation & Voice Command Parser)
    fun processVoiceCommand(command: String) {
        _isAiLoading.value = true
        _aiResponse.value = "MediGuard is thinking..."
        val currentLanguage = _selectedLanguage.value

        viewModelScope.launch {
            // 1. Check Offline / Quick Local Command Matching
            val lowerCommand = command.lowercase()
            var handledLocally = false
            var responseSnippet = ""

            val todayMeds = todaySchedules.first()

            if (lowerCommand.contains("help") || lowerCommand.contains("emergency")) {
                val profile = emergencyProfile.value
                responseSnippet = "Emergency mode activated! Accessing health profile for ${profile.fullName}. Allergies: ${profile.allergies}. Emergency contact is ${profile.emergencyContactName} at phone number ${profile.emergencyContactPhone}."
                handledLocally = true
            } else if (lowerCommand.contains("did i take") || lowerCommand.contains("have i taken")) {
                val checkedMed = todayMeds.firstOrNull { lowerCommand.contains(it.medication.name.lowercase()) }
                if (checkedMed != null) {
                    responseSnippet = if (checkedMed.status == "TAKEN") {
                        "Yes, you took your ${checkedMed.medication.name} today at ${getFormattedTimestamp(checkedMed.actionTime ?: System.currentTimeMillis())}."
                    } else {
                        "No, your ${checkedMed.medication.name} is scheduled for ${checkedMed.medication.scheduledTime} and is currently marked as ${checkedMed.status}."
                    }
                    handledLocally = true
                }
            } else if (lowerCommand.contains("what medicine") || lowerCommand.contains("what should i take") || lowerCommand.contains("next dose")) {
                val upcoming = todayMeds.firstOrNull { it.status == "PENDING" }
                responseSnippet = if (upcoming != null) {
                    "Your next scheduled medication is ${upcoming.medication.name} ${upcoming.medication.strength} at ${upcoming.medication.scheduledTime} for ${upcoming.medication.purpose}."
                } else {
                    "You have no pending medications left for today. Splendid job!"
                }
                handledLocally = true
            } else if (lowerCommand.contains("mark") && (lowerCommand.contains("taken") || lowerCommand.contains("took"))) {
                val targetMed = todayMeds.firstOrNull { lowerCommand.contains(it.medication.name.lowercase()) }
                if (targetMed != null) {
                    markAsTaken(targetMed)
                    responseSnippet = "Yes, I have marked your ${targetMed.medication.name} as taken."
                    handledLocally = true
                }
            }

            if (handledLocally) {
                _aiResponse.value = responseSnippet
                speakAloud(responseSnippet)
                _isAiLoading.value = false
                return@launch
            }

            // 2. Offline / No API key fallbacks or Calling Gemini
            val listString = todayMeds.joinToString("\n") {
                "- Name: ${it.medication.name}, Strength: ${it.medication.strength}, Scheduled: ${it.medication.scheduledTime}, Status: ${it.status}, Purpose: ${it.medication.purpose}"
            }
            val profile = emergencyProfile.value
            val appointmentsStr = appointments.value.joinToString("\n") {
                "- Dr ${it.doctorName} on ${it.date} at ${it.time}"
            }

            val systemInstruction = """
                You are MediGuard AI, the world's most intelligent voice-based clinical healthcare and medication companion for elderly users. 
                Keep your responses short, gentle, patient, and spoken in a comforting clinical caregiver tone. 
                Use simple words. Avoid technical medical jargon where possible.
                Always include a medical disclaimer advising them to consult doctors for critical medical decisions.
                Current Patient Profile: Sarah Jenkins, 72 years old.
                Patient's current language preference: $currentLanguage. Respond in that language or style.
                Today's Meds List:
                $listString
                
                Emergency contacts: ${profile.emergencyContactName} (${profile.emergencyContactPhone}).
                Doctor visits:
                $appointmentsStr
            """.trimIndent()

            val aiResult = GeminiHelper.generateResponse(command, systemInstruction)
            _aiResponse.value = aiResult
            speakAloud(aiResult)
            _isAiLoading.value = false
        }
    }

    // Module 2: Smart Prescription Scanner (OCR Parser)
    fun scanPrescription(prescriptionText: String, onCompleted: (List<Medication>) -> Unit) {
        _isAiLoading.value = true
        _aiResponse.value = "Prescription scanner reading your receipt using clinical AI..."

        val prompt = """
            Extract a clean, structured JSON array of medications from this clinical prescription or layout description.
            Prescription content:
            $prescriptionText
            
            Return ONLY a valid JSON list. Each object must have these exact keys:
            - name: The medication name
            - strength: Strength (e.g., 500mg, 5mg)
            - dosage: Dosage notes (e.g., 1 tablet, 2 capsules)
            - frequency: Frequency of intake (e.g., Once Daily, Twice Daily)
            - scheduledTime: Suggested intake time in AM/PM format (e.g., 08:00 AM, 02:00 PM, 08:00 PM)
            - purpose: Intended clinical purpose (e.g., High Blood Pressure, Heart Support)
            
            Format:
            [
              {"name": "...", "strength": "...", "dosage": "...", "frequency": "...", "scheduledTime": "...", "purpose": "..."}
            ]
            No preambles, no markdowns, just the valid JSON list.
        """.trimIndent()

        viewModelScope.launch {
            val response = GeminiHelper.generateResponse(prompt)
            val cleanJson = extractJsonArray(response)
            _isAiLoading.value = false

            if (cleanJson != null) {
                val medicationsList = mutableListOf<Medication>()
                try {
                    val jsonArray = JSONArray(cleanJson)
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val med = Medication(
                            name = obj.getString("name"),
                            strength = obj.optString("strength", ""),
                            dosage = obj.optString("dosage", "1 tablet"),
                            frequency = obj.optString("frequency", "Daily"),
                            scheduledTime = obj.optString("scheduledTime", "08:00 AM"),
                            purpose = obj.optString("purpose", "") + " (from Prescription Scan)"
                        )
                        medicationsList.add(med)
                    }
                    if (medicationsList.isNotEmpty()) {
                        medicationsList.forEach { repository.insertMedication(it) }
                        _aiResponse.value = "Successfully parsed prescription! Successfully imported ${medicationsList.size} medications into your schedule."
                        speakAloud("Success! Imported ${medicationsList.size} medications into your daily cabinet.")
                        onCompleted(medicationsList)
                    } else {
                        _aiResponse.value = "Failed to parse matching medications. Please try typing manually or upload a clearer text."
                        speakAloud("I couldn't identify the medications in the prescription. Please add them manually.")
                    }
                } catch (e: Exception) {
                    Log.e("MediGuardVM", "JSON parsing failed", e)
                    _aiResponse.value = "Failed to extract structured medicines. Please check prescription layout and try again."
                }
            } else {
                _aiResponse.value = "Could not parse or connect to scanner service. Please add medications manually."
                speakAloud("Could not read prescription. Please enter medications manually.")
            }
        }
    }

    // Module 6: Camera ID / Tablets Image analysis simulation
    fun identifyMedicinePhoto(descriptionOrOcrText: String, onCompleted: (Medication?) -> Unit) {
        _isAiLoading.value = true
        _aiResponse.value = "MediGuard Image Analyser is identifying medicine properties..."

        val prompt = """
            You are a clinical pill identification tool. Analyze this tablet visual or descriptive text: "$descriptionOrOcrText".
            Identify the medication name, strength, common dosage, purpose, side effects, and warnings.
            Return ONLY a valid JSON object matching structure:
            {
              "name": "Medication Name",
              "strength": "e.g., 500mg",
              "dosage": "e.g., 1 tablet",
              "purpose": "e.g., Blood sugar control",
              "sideEffects": "e.g., Nausea",
              "warnings": "e.g., Take after meals"
            }
            Do not include any other text, preambles, or markdown formatting.
        """.trimIndent()

        viewModelScope.launch {
            val response = GeminiHelper.generateResponse(prompt)
            val cleanJson = extractJsonObject(response)
            _isAiLoading.value = false

            if (cleanJson != null) {
                try {
                    val obj = JSONObject(cleanJson)
                    val med = Medication(
                        name = obj.getString("name"),
                        strength = obj.optString("strength", ""),
                        dosage = obj.optString("dosage", "1 tablet"),
                        purpose = "Pill Scan ID: " + obj.optString("purpose", ""),
                        sideEffects = obj.optString("sideEffects", ""),
                        doctorNotes = "Warnings: " + obj.optString("warnings", ""),
                        scheduledTime = "08:00 AM",
                        remainingDoses = 30
                    )
                    _aiResponse.value = "Medicine identified! This looks like ${med.name} ${med.strength}. Suggested usage: ${obj.optString("warnings", "take with meals")}."
                    speakAloud("Pill identified as ${med.name}. Usage recommendation: ${obj.optString("warnings", "take with food")}.")
                    onCompleted(med)
                } catch (e: Exception) {
                    _aiResponse.value = "Could not identify medicine with high accuracy. Please type details manually."
                    onCompleted(null)
                }
            } else {
                _aiResponse.value = "MediGuard scanner service returned inconclusive results."
                onCompleted(null)
            }
        }
    }

    private fun extractJsonArray(input: String): String? {
        val startIdx = input.indexOf('[')
        val endIdx = input.lastIndexOf(']')
        if (startIdx != -1 && endIdx != -1 && endIdx > startIdx) {
            return input.substring(startIdx, endIdx + 1)
        }
        return null
    }

    private fun extractJsonObject(input: String): String? {
        val startIdx = input.indexOf('{')
        val endIdx = input.lastIndexOf('}')
        if (startIdx != -1 && endIdx != -1 && endIdx > startIdx) {
            return input.substring(startIdx, endIdx + 1)
        }
        return null
    }

    // Time utils
    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    private fun getOffsetDateString(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DATE, days)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(cal.time)
    }

    private fun getFormattedTimestamp(timeMs: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.US)
        return sdf.format(Date(timeMs))
    }
}

// Helper models
data class TodayMedicationSchedule(
    val medication: Medication,
    val status: String, // "TAKEN", "MISSED", "PENDING"
    val logId: Int? = null,
    val actionTime: Long? = null
)

data class AdherenceStats(
    val totalScheduled: Int,
    val takenCount: Int,
    val missedCount: Int,
    val adherencePercent: Int
)

class MediGuardViewModelFactory(
    private val application: Application,
    private val repository: MediGuardRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MediGuardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MediGuardViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
