package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModelProvider
import com.example.data.TarotDatabase
import com.example.data.TarotRepository
import com.example.ui.MainViewModel
import com.example.ui.TarotApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Initialize local persistent database & repository layers
        val database = TarotDatabase.getDatabase(this)
        val repository = TarotRepository(database.historyDao())
        
        // 2. Instantiate MainViewModel through custom Factory
        val viewModel = ViewModelProvider(
            this, 
            MainViewModel.Factory(repository)
        )[MainViewModel::class.java]

        // 3. Support full screen immersive edge-to-edge drawing
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF04030A) // Cosmic dark slate canvas background
                ) {
                    TarotApp(viewModel = viewModel)
                }
            }
        }
    }
}
