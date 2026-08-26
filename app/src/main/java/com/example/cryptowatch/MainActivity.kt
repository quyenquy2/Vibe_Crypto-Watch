package com.example.cryptowatch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cryptowatch.di.DefaultAppContainer
import com.example.cryptowatch.presentation.navigation.AppNavigation
import com.example.cryptowatch.presentation.theme.CryptoWatchTheme

class MainActivity : ComponentActivity() {

    private val appContainer by lazy {
        DefaultAppContainer()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CryptoWatchTheme {
                AppNavigation(appContainer = appContainer)
            }
        }
    }
}
