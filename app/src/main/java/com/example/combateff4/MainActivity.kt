package com.example.combateff4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.combateff4.model.Dificultad
import com.example.combateff4.ui.batalla.CombateScreen
import com.example.combateff4.ui.DificultadScreen
import com.example.combateff4.ui.theme.CombateFF4Theme
import androidx.compose.foundation.layout.Box
import com.example.combateff4.model.TrabajoJugador
import com.example.combateff4.ui.SeleccionPersonajes

/**
* Clase principal del proyecto
*
* @author   Rubén Benítez Soler
* @author   Claude
* @version  0
*
* */

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CombateFF4Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    Box(Modifier.padding(padding)) { AppNav() }
                }
            }
        }
    }
}

@Composable
fun AppNav() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "selector") {
        composable("selector") {
            SeleccionPersonajes { elegidos ->
                nav.navigate("dificultad/${elegidos.joinToString("-") {it.name}}")
            }
        }
        composable(
            route = "dificultad/{personajes}",
            arguments = listOf(navArgument("personajes") {type = NavType.StringType})
        ) { entry ->
            val personajes = entry.arguments?.getString("personajes") ?: "GUERRERO"
            DificultadScreen{d -> nav.navigate("combate/${d.name}/${personajes}")}
        }

        composable(
            route = "combate/{dificultad}/{personajes}",
            arguments = listOf(
                navArgument("dificultad") {type = NavType.StringType},
                navArgument("personajes") {type = NavType.StringType}
            )
        ) { entry ->
            val d = Dificultad.valueOf(entry.arguments?.getString("dificultad") ?: "FACIL")
            val personajes = (entry.arguments?.getString("personajes") ?: "GUERRERO")
                .split("-")
                .map{TrabajoJugador.valueOf(it)}
            CombateScreen(dificultad = d, personajes = personajes)
        }

    }
}