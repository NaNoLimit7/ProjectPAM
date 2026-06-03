package com.example.projectpam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.projectpam.navigation.AppNavigation
import com.example.projectpam.ui.theme.ProjectPAMTheme
import com.example.projectpam.viewmodel.auth.AuthViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ProjectPAMTheme {
                AppNavigation()
            }
        }
    }
}
