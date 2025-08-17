package it.daniele.affitti.lite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import it.daniele.affitti.lite.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    val nav = rememberNavController()
                    NavHost(navController = nav, startDestination = "home") {
                        composable("home") { HomeScreen(onOpenImmobili = { nav.navigate("immobili") }, onOpenInquilini = { nav.navigate("inquilini") }, onOpenContratto = { nav.navigate("contratto") }) }
                        composable("immobili") { ImmobiliListScreen(onBack = { nav.popBackStack() }) }
                        composable("inquilini") { InquiliniListScreen(onBack = { nav.popBackStack() }) }
                        composable("contratto") { ContrattoFormScreen(onBack = { nav.popBackStack() }) }
                    }
                }
            }
        }
    }
}