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
import com.combateff4.ui.batalla.CombateScreen
import com.example.combateff4.ui.DificultadScreen
import com.example.combateff4.ui.theme.CombateFF4Theme
import androidx.compose.foundation.layout.Box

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
    NavHost(navController = nav, startDestination = "dificultad") {
        composable("dificultad") {
            DificultadScreen { d -> nav.navigate("combate/${d.name}") }
        }
        composable(
            route = "combate/{dificultad}",
            arguments = listOf(navArgument("dificultad") { type = NavType.StringType })
        ) { entry ->
            val d = Dificultad.valueOf(entry.arguments?.getString("dificultad") ?: "FACIL")
            CombateScreen(dificultad = d)
        }
    }
}