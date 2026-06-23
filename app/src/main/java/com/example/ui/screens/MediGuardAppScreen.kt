package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DoctorAppointment
import com.example.data.model.EmergencyProfile
import com.example.data.model.Medication
import com.example.ui.theme.ProfessionalSuccess
import com.example.ui.theme.ProfessionalTextSecondary
import com.example.viewmodel.AdherenceStats
import com.example.viewmodel.MediGuardViewModel
import com.example.viewmodel.TodayMedicationSchedule
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediGuardAppScreen(viewModel: MediGuardViewModel) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf("today") }

    // Observe StateFlows
    val medications by viewModel.medications.collectAsStateWithLifecycle()
    val adherenceLogs by viewModel.adherenceLogs.collectAsStateWithLifecycle()
    val appointments by viewModel.appointments.collectAsStateWithLifecycle()
    val emergencyProfile by viewModel.emergencyProfile.collectAsStateWithLifecycle()
    val todaySchedules by viewModel.todaySchedules.collectAsStateWithLifecycle(emptyList())
    val stats by viewModel.adherenceStats.collectAsStateWithLifecycle(AdherenceStats(0, 0, 0, 100))
    val streak by viewModel.medicationStreak.collectAsStateWithLifecycle(0)
    val aiResponse by viewModel.aiResponse.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "MEDIGUARD AI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 2.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Good morning, ${emergencyProfile.fullName.split(" ").firstOrNull() ?: "James"}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    
                    // Profile dot
                    val initials = emergencyProfile.fullName.split(" ")
                        .mapNotNull { it.firstOrNull() }
                        .joinToString("")
                        .uppercase()
                        .take(2)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Streak badge next to avatar
                        if (streak > 0) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = Color(0xFFE65100),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "$streak Days",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                                .border(2.dp, Color.White, CircleShape)
                        ) {
                            Text(
                                text = if (initials.isNotEmpty()) initials else "JS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                NavigationBarItem(
                    selected = currentTab == "today",
                    onClick = { currentTab = "today" },
                    label = { Text("Today's Meds") },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == "today") Icons.Default.Today else Icons.Outlined.Today,
                            contentDescription = "Today Tab"
                        )
                    }
                )
                NavigationBarItem(
                    selected = currentTab == "voice",
                    onClick = { currentTab = "voice" },
                    label = { Text("AI Caregiver") },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == "voice") Icons.Default.RecordVoiceOver else Icons.Outlined.RecordVoiceOver,
                            contentDescription = "Voice Assistant Tab"
                        )
                    }
                )
                NavigationBarItem(
                    selected = currentTab == "cabinet",
                    onClick = { currentTab = "cabinet" },
                    label = { Text("Meds & Refills") },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == "cabinet") Icons.Default.FolderSpecial else Icons.Outlined.FolderSpecial,
                            contentDescription = "Cabinet Tab"
                        )
                    }
                )
                NavigationBarItem(
                    selected = currentTab == "emergency",
                    onClick = {
                        currentTab = "emergency"
                        // Auto speak emergency profile overview, helpful for elderly
                        viewModel.speakAloud("Viewing emergency details for ${emergencyProfile.fullName}. Blood group is ${emergencyProfile.bloodGroup}.")
                    },
                    label = { Text("Emergency") },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == "emergency") Icons.Default.HealthAndSafety else Icons.Outlined.HealthAndSafety,
                            contentDescription = "Emergency Tab",
                            tint = if (currentTab == "emergency") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentTab) {
                "today" -> TodayDashboardScreen(viewModel, todaySchedules, stats, streak)
                "voice" -> VoiceAssistantScreen(viewModel, aiResponse, isAiLoading, selectedLanguage)
                "cabinet" -> CabinetScreen(viewModel, medications, appointments)
                "emergency" -> EmergencyProfileScreen(viewModel, emergencyProfile)
            }
        }
    }
}

// ======================== TODAY DASHBOARD SCREEN ========================
@Composable
fun TodayDashboardScreen(
    viewModel: MediGuardViewModel,
    schedules: List<TodayMedicationSchedule>,
    stats: AdherenceStats,
    streak: Int
) {
    val nextPending = schedules.firstOrNull { it.status == "PENDING" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Next Dose Hero Card styled like top design
        if (nextPending != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(32.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(Color.White)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "NEXT DOSE • ${nextPending.medication.scheduledTime}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 1.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = nextPending.medication.name,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    lineHeight = 34.sp
                                )
                                Text(
                                    text = "${nextPending.medication.strength} • ${nextPending.medication.doctorNotes.ifEmpty { "Clinical Schedule" }}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            
                            // Visual pill/cross emblem
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(Color.White, RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MedicalServices,
                                    contentDescription = "Pill icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.markAsTaken(nextPending) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text(
                                text = "Confirm Taken",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }
        }

        // 2. Adherence Circular Progress Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(64.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { stats.adherencePercent / 100f },
                            strokeWidth = 6.dp,
                            color = ProfessionalSuccess,
                            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = "${stats.adherencePercent}%",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Progress",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ProfessionalTextSecondary
                        )
                        Text(
                            text = "${stats.takenCount} of ${stats.totalScheduled} doses taken today",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (streak > 0) {
                            Text(
                                text = "$streak-day streak! 🔥",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProfessionalSuccess,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scheduled Medicines",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Today",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (schedules.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Empty",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(60.dp)
                        )
                        Text(
                            text = "No medications scheduled yet",
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "Add them in the 'Meds & Refills' tab.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        } else {
            items(schedules) { schedule ->
                MedicationScheduleCard(schedule, viewModel)
            }
        }

        // Clinical disclaimer at the bottom of today's screen
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Disclaimer",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Medical Disclaimer: Always consult clinical health professionals before altering medication plans or schedules.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun MedicationScheduleCard(
    schedule: TodayMedicationSchedule,
    viewModel: MediGuardViewModel
) {
    val med = schedule.medication
    val isTaken = schedule.status == "TAKEN"
    val isMissed = schedule.status == "MISSED"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isTaken -> Color(0xFFE8F5E9) // soft green hint
                isMissed -> Color(0xFFFFEBEE) // soft red hint
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isTaken -> Color(0xFF81C784)
                isMissed -> Color(0xFFE57373)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Time and Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = "Time",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = med.scheduledTime,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (schedule.status) {
                        "TAKEN" -> Color(0xFF2E7D32)
                        "MISSED" -> Color(0xFFC62828)
                        else -> MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = schedule.status,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Body: Medicine name and Strength
            Text(
                text = med.name,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (med.brandName.isNotEmpty() || med.strength.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    if (med.strength.isNotEmpty()) {
                        Text(
                            text = med.strength,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (med.brandName.isNotEmpty()) {
                        Text(
                            text = "(${med.brandName})",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            if (med.purpose.isNotEmpty()) {
                Text(
                    text = "Purpose: ${med.purpose}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (med.doctorNotes.isNotEmpty()) {
                Text(
                    text = "Instruction: ${med.doctorNotes}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFBF360C),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Large, accessibility friendly action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (schedule.status == "PENDING") {
                    Button(
                        onClick = { viewModel.markAsTaken(schedule) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Take")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Take Now", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    OutlinedButton(
                        onClick = { viewModel.markAsMissed(schedule) },
                        border = BorderStroke(1.dp, Color(0xFFC62828)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Miss")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mark Missed", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                } else {
                    OutlinedButton(
                        onClick = { viewModel.undoLog(schedule) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Undo, contentDescription = "Undo")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Change Log (Undo)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// ======================== VOICE ASSISTANT SCREEN ========================
@Composable
fun VoiceAssistantScreen(
    viewModel: MediGuardViewModel,
    aiResponse: String,
    isLoading: Boolean,
    language: String
) {
    var voiceInputText by remember { mutableStateOf("") }
    val presetWakeWords = listOf("Did I take my blood pressure medicine?", "What is my next drug?", "What is Metformin for?", "Help Me!")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Language Selector
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Caregiver Language", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(language, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }

                    // Simple high visibility dropdown
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("English", "Hindi", "Telugu", "Tamil").forEach { lang ->
                            Button(
                                onClick = { viewModel.setLanguage(lang) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (language == lang) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (language == lang) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(lang, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Active conversation screen
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Box(modifier = Modifier.padding(20.dp)) {
                    if (isLoading) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text("Thinking...", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SupportAgent,
                                    contentDescription = "Voice Assistant",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text("MediGuard Response", fontWeight = FontWeight.Black, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(
                                text = aiResponse,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }
            }
        }

        // Microphone Button section
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Outer Pulsing Ring
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), CircleShape)
                    )
                    // Inner Pulsing Ring
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape)
                    )
                    
                    // Main Mic Button
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .clickable {
                                if (voiceInputText.isNotEmpty()) {
                                    viewModel.processVoiceCommand(voiceInputText)
                                    voiceInputText = ""
                                } else {
                                    viewModel.speakAloud("Listening now. Please choose a preset wake word query below or type your query.")
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Microphone",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "\"Hey MediGuard...\"",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tap to ask about your medicine",
                        fontSize = 14.sp,
                        color = ProfessionalTextSecondary
                    )
                }
            }
        }

        // Text input to key question directly (Great fallback)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = voiceInputText,
                        onValueChange = { voiceInputText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ask anything about your medicine...") },
                        maxLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            IconButton(onClick = {
                                if (voiceInputText.isNotBlank()) {
                                    viewModel.processVoiceCommand(voiceInputText)
                                    voiceInputText = ""
                                }
                            }) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = "Send")
                            }
                        }
                    )
                }
            }
        }

        // Preset commands for user to Tap as simulated voice keywords
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Tap to Ask Common Elderly Queries:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )

                presetWakeWords.forEach { query ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.processVoiceCommand(query)
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = query,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if(query.contains("Help")) Icons.Default.Emergency else Icons.Default.ArrowForward,
                                contentDescription = "Select",
                                tint = if (query.contains("Help")) Color.Red else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}


// ======================== REFILLS & CABINET SCREEN ========================
@Composable
fun CabinetScreen(
    viewModel: MediGuardViewModel,
    medications: List<Medication>,
    appointments: List<DoctorAppointment>
) {
    var showAddMedDialog by remember { mutableStateOf(false) }
    var showScanDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quick Actions block
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showAddMedDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Med", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { showScanDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(imageVector = Icons.Default.DocumentScanner, contentDescription = "OCR")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Scan RX", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Section: Refill Tracker Highlight
        item {
            Text(
                text = "Medication Stock & Refills",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        val lowStockMeds = medications.filter { it.remainingDoses <= it.refillThreshold }
        if (lowStockMeds.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                    border = BorderStroke(1.dp, Color(0xFFFFB74D)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = Color(0xFFE65100),
                            modifier = Modifier.size(32.dp)
                        )
                        Column {
                            Text("Refill Required Alert", fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                            Text("${lowStockMeds.size} of your medications are running low. Tap on them to log a refill.", fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        if (medications.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No medications added. Tap 'Add Med' or 'Scan RX' above.", color = MaterialTheme.colorScheme.secondary)
                }
            }
        } else {
            items(medications) { med ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(med.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Dose: ${med.dosage} (${med.strength})", fontSize = 14.sp)
                            Text("Purpose: ${med.purpose}", fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))

                            // stock bar
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val isLow = med.remainingDoses <= med.refillThreshold
                                Text(
                                    "Stock remaining: ${med.remainingDoses} doses",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLow) Color.Red else Color.Unspecified
                                )
                                if (isLow) {
                                    Text("⚠️ Low stock", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.End) {
                            Button(
                                onClick = {
                                    // Log quick refill click
                                    viewModel.addMedication(med.copy(remainingDoses = med.remainingDoses + 30))
                                    viewModel.speakAloud("Refilled 30 doses for ${med.name}.")
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Refill (+30)", fontSize = 11.sp)
                            }

                            Row {
                                IconButton(
                                    onClick = { viewModel.deleteMedication(med) }
                                ) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section: Doctors appointments
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Doctor Visits & Follow-Ups",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        if (appointments.isEmpty()) {
            item {
                Text("No doctor appointments scheduled.", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
            }
        } else {
            items(appointments) { appt ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(appt.doctorName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(appt.specialty, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                            Text("Scheduled: ${appt.date} at ${appt.time}", fontSize = 13.sp)
                            if (appt.notes.isNotEmpty()) {
                                Text("Notes: ${appt.notes}", fontSize = 12.sp, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        IconButton(onClick = { viewModel.deleteDoctorAppointment(appt) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Cancel Appointment", tint = Color.Gray)
                        }
                    }
                }
            }
        }

        // Quick add doctor appointment helper
        item {
            var doctorNameInput by remember { mutableStateOf("") }
            var dateInput by remember { mutableStateOf(getUpcomingDateString(3)) }

            if (doctorNameInput.isNotEmpty() || dateInput.isNotEmpty()) {
                // UI panel
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Schedule Doctor Appointment Quickly", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = doctorNameInput,
                            onValueChange = { doctorNameInput = it },
                            placeholder = { Text("Doctor's Name") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Button(
                            onClick = {
                                if (doctorNameInput.isNotBlank()) {
                                    viewModel.addDoctorAppointment(
                                        DoctorAppointment(
                                            doctorName = doctorNameInput,
                                            specialty = "General Practitioner",
                                            date = dateInput,
                                            time = "09:00 AM",
                                            notes = "Routine medication review"
                                        )
                                    )
                                    doctorNameInput = ""
                                }
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }

    // Modal dialogs
    if (showAddMedDialog) {
        AddMedicationDialog(
            onDismiss = { showAddMedDialog = false },
            onSave = { med ->
                viewModel.addMedication(med)
                showAddMedDialog = false
            }
        )
    }

    if (showScanDialog) {
        ScanPrescriptionDialog(
            viewModel = viewModel,
            onDismiss = { showScanDialog = false }
        )
    }
}

// Dialog Composable to Add Medication
@Composable
fun AddMedicationDialog(onDismiss: () -> Unit, onSave: (Medication) -> Unit) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("1 tablet") }
    var strength by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("08:00 AM") }
    var notes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add New Medication", fontWeight = FontWeight.Black, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name (e.g. Paracetamol)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = strength, onValueChange = { strength = it }, label = { Text("Strength (e.g. 650mg)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dosage, onValueChange = { dosage = it }, label = { Text("Dosage (e.g. 1 tablet)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = purpose, onValueChange = { purpose = it }, label = { Text("Purpose (e.g. Headache)") }, modifier = Modifier.fillMaxWidth())

                // Simple high accessibility schedule times
                Text("Scheduled Time (HH:MM AM/PM)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("08:00 AM", "02:00 PM", "08:00 PM").forEach { t ->
                        FilterChip(
                            selected = time == t,
                            onClick = { time = t },
                            label = { Text(t) }
                        )
                    }
                }

                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Clinical Instructions (e.g. after lunch)") }, modifier = Modifier.fillMaxWidth())

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(
                                    Medication(
                                        name = name,
                                        strength = strength,
                                        dosage = dosage,
                                        purpose = purpose,
                                        scheduledTime = time,
                                        doctorNotes = notes,
                                        remainingDoses = 30
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add to Cabinet")
                    }
                }
            }
        }
    }
}

// Prescription scan simulation dialog
@Composable
fun ScanPrescriptionDialog(viewModel: MediGuardViewModel, onDismiss: () -> Unit) {
    var descText by remember { mutableStateOf("") }
    val presets = listOf(
        "Prescription:\n- Paracetamol 650mg twice daily at 08:00 AM for headache.\n- Cetirizine 10mg once daily at 08:00 PM for allergies.",
        "Clinical Record:\nPatient Sarah requires Losartan 50mg daily in the morning at 08:00 AM for high blood pressure control."
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Smart Prescription Scanner", fontWeight = FontWeight.Black, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                Text("Upload receipt or input medical instructions. Click SCAN to extract medications instantly.", fontSize = 13.sp)

                OutlinedTextField(
                    value = descText,
                    onValueChange = { descText = it },
                    placeholder = { Text("Paste prescription contents or type a photo description here...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    presets.forEachIndexed { idx, p ->
                        OutlinedButton(
                            onClick = { descText = p },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text("Example ${idx + 1}", fontSize = 11.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Dismiss")
                    }
                    Button(
                        onClick = {
                            if (descText.isNotBlank()) {
                                viewModel.scanPrescription(descText) {
                                    onDismiss()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("SCAN (AI)")
                    }
                }
            }
        }
    }
}


// ======================== EMERGENCY PROFILE SCREEN ========================
@Composable
fun EmergencyProfileScreen(
    viewModel: MediGuardViewModel,
    profile: EmergencyProfile
) {
    var isEditing by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf(profile.fullName) }
    var age by remember { mutableStateOf(profile.age.toString()) }
    var bloodGroup by remember { mutableStateOf(profile.bloodGroup) }
    var allergies by remember { mutableStateOf(profile.allergies) }
    val localCtx = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Red flashing SOS title
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContactPhone,
                        contentDescription = "Alert",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(36.dp)
                    )
                    Column {
                        Text(
                            text = "EMERGENCY MEDIC ACCESS",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "All medical records are available completely offline in case of crisis.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Profile Cards
        item {
            Text(text = "Patient Medical Profile", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        if (isEditing) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") })
                        OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") })
                        OutlinedTextField(value = bloodGroup, onValueChange = { bloodGroup = it }, label = { Text("Blood Group") })
                        OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies") })

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { isEditing = false }, modifier = Modifier.weight(1f)) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    viewModel.updateEmergencyProfile(
                                        profile.copy(
                                            fullName = name,
                                            age = age.toIntOrNull() ?: profile.age,
                                            bloodGroup = bloodGroup,
                                            allergies = allergies
                                        )
                                    )
                                    isEditing = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(profile.fullName, fontWeight = FontWeight.Black, fontSize = 24.sp, color = MaterialTheme.colorScheme.error)
                            IconButton(onClick = { isEditing = true }) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Profile")
                            }
                        }

                        Divider()

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("AGE", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                                Text("${profile.age} Years", fontWeight = FontWeight.Black, fontSize = 16.sp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("BLOOD GROUP", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                                Text(profile.bloodGroup, fontWeight = FontWeight.Black, fontSize = 16.sp, color = MaterialTheme.colorScheme.error)
                            }
                        }

                        Column {
                            Text("DRUG ALLERGIES", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                            Text(
                                text = profile.allergies.ifEmpty { "None Reported" },
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (profile.allergies.isNotEmpty()) Color.Red else Color.Unspecified
                            )
                        }

                        Column {
                            Text("CHRONIC DISEASES", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                            Text(profile.chronicConditions, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                        }

                        Divider()

                        Column {
                            Text("EMERGENCY RELATIVE CONSTAT DETAILS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                            Text(profile.emergencyContactName, fontWeight = FontWeight.Black, fontSize = 18.sp)
                            Text("Phone: ${profile.emergencyContactPhone}", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        }

                        Column {
                            Text("PRIMARY DOCTOR CLINIC CONTACT", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                            Text("Dr. Robert Chen", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Rescue Contact: ${profile.doctorContact}", fontSize = 15.sp)
                        }
                    }
                }
            }
        }

        // SOS Big Voice trigger Action
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    val alertMessage = "SOS Triggered! Dispatching medication guidelines for Sarah Jenkins. Quick relative contact: ${profile.emergencyContactPhone}."
                    viewModel.speakAloud(alertMessage)
                    Toast.makeText(localCtx, "Alerting care relative via virtual WhatsApp Integration!", Toast.LENGTH_LONG).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                Icon(imageVector = Icons.Default.NotificationImportant, contentDescription = "SOS", modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("TRIGGER CARE CALL (SOS / WHATSAPP)", fontWeight = FontWeight.Black, fontSize = 16.sp)
            }
        }
    }
}


// --- Utility Helpers ---
private fun getUpcomingDateString(daysAhead: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DATE, daysAhead)
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(cal.time)
}
