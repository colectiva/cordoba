package com.colectiva.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.colectiva.app.views.core.MainMapScreen
import dagger.hilt.android.AndroidEntryPoint
import androidx.activity.compose.setContent
import com.colectiva.app.ui.theme.AppTheme
import com.colectiva.app.views.core.CoreScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                CoreScreen()
            }
        }
    }
}