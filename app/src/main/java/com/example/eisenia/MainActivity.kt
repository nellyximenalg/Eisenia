package com.example.eisenia

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.eisenia.navigation.AppNavigation
import com.example.eisenia.ui.screens.GuideProgress
import com.example.eisenia.ui.theme.AppSettings
import com.example.eisenia.ui.theme.EiseniaTheme
import com.example.eisenia.ui.theme.ProvideAppLocale


class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()          // <-- NUEVA (antes de super.onCreate)
        super.onCreate(savedInstanceState)
        GuideProgress.init(applicationContext)
        com.example.eisenia.ui.screens.AuthManager.init()                      // sesión de Firebase
        com.example.eisenia.ui.screens.AppLock.init(applicationContext)        // PIN y huella
        com.example.eisenia.ui.screens.AppNotifications.createChannels(applicationContext)   // canales de notificación
        com.example.eisenia.ui.screens.AlertStore.init(applicationContext)      // alertas calculadas con tus datos
        com.example.eisenia.ui.screens.AlertScheduler.schedule(applicationContext)   // revisión cada 6 h, aunque cierres la app
        com.example.eisenia.ui.screens.CompostStore.init(applicationContext)   // compostas que creas
        AppSettings.init(applicationContext)     // modo oscuro + idioma guardados
        com.example.eisenia.ui.screens.LogStore.init(applicationContext)   // notas de la bitácora
        com.example.eisenia.ui.screens.NetworkMonitor.init(applicationContext)   // detecta si te quedas sin internet
        setContent {
            ProvideAppLocale {                    // aplica el idioma elegido (es / en / pt)
                EiseniaTheme {                    // aplica modo claro / oscuro
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    EiseniaTheme {
        Greeting("Android")
    }
}