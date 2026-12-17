package com.example.tripsplit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.tripsplit.ui.TripSplitScreen
import com.example.tripsplit.ui.theme.Canvas
import com.example.tripsplit.ui.theme.Green
import com.example.tripsplit.ui.theme.Ink

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Green,
                    onPrimary = Color.White,
                    secondary = Color(0xFF537D6B),
                    background = Canvas,
                    surface = Color.White,
                    onSurface = Ink,
                    onBackground = Ink
                )
            ) {
                TripSplitScreen()
            }
        }
    }
}
