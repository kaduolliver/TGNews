package com.example.techglobalnews

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.techglobalnews.navigation.NavGraph
import com.example.techglobalnews.ui.theme.TechGlobalNewsTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        setContent {
            TechGlobalNewsTheme {
                NavGraph()
            }
        }
    }
}