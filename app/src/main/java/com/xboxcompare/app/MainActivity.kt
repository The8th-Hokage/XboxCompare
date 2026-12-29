package com.xboxcompare.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.xboxcompare.app.ui.screen.ComparisonScreen
import com.xboxcompare.app.ui.theme.XboxCompareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#14191F")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#0C0F12"))
        )
        setContent {
            XboxCompareTheme {
                ComparisonScreen()
            }
        }
    }
}
