package com.project71.salecentral

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.project71.salecentral.ui.screen.home.HomeScreen
import com.project71.salecentral.ui.theme.SalecentralTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SalecentralTheme {
                HomeScreen()
            }
        }
    }
}