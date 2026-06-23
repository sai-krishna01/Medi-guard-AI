package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.database.MediGuardDatabase
import com.example.data.repository.MediGuardRepository
import com.example.ui.screens.MediGuardAppScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MediGuardViewModel
import com.example.viewmodel.MediGuardViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize Room database and DAO repository
        val database = MediGuardDatabase.getDatabase(applicationContext)
        val repository = MediGuardRepository(database.mediGuardDao())

        // 2. Instantiate ViewModel using Custom Factory
        val factory = MediGuardViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, factory)[MediGuardViewModel::class.java]

        setContent {
            MyApplicationTheme {
                MediGuardAppScreen(viewModel = viewModel)
            }
        }
    }
}

