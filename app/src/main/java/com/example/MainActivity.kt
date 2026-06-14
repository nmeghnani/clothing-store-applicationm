package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.AppViewModel
import com.example.ui.AppViewModelFactory
import com.example.ui.screens.ShopApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    
    // Inject our main AppViewModel with our custom factory
    private val appViewModel: AppViewModel by viewModels {
        AppViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Immerse screen under status bars
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                ShopApp(viewModel = appViewModel)
            }
        }
    }
}
