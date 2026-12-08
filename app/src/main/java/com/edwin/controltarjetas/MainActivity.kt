package com.edwin.controltarjetas

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edwin.controltarjetas.ui.auth.AuthScreen
import com.edwin.controltarjetas.ui.navigation.AppNavHost
import com.edwin.controltarjetas.ui.theme.ControlTarjetasTheme

class MainActivity : ComponentActivity() {

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            ControlTarjetasTheme {
                val session by (application as ControlTarjetasApp).container.authRepository.session
                    .collectAsStateWithLifecycle()
                if (session == null) AuthScreen() else AppNavHost()
            }
        }
    }
}
