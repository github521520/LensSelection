package com.mindvision.lensapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mindvision.lensapp.ui.navigation.AppNavigation
import com.mindvision.lensapp.ui.theme.LensAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            LensAppTheme {
                AppNavigation()
            }
        }
    }
}
