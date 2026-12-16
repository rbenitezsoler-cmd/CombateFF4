package com.example.combateff4.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.combateff4.model.Dificultad

/**
 * Pantalla post elegir grupo y define a cuantos enemigos te enfrentas.
 */

@Composable
fun DificultadScreen(onElegir: (Dificultad) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Elige dificultad", style = MaterialTheme.typography.headlineMedium)
        Dificultad.entries.forEach { d ->
            Button(onClick = { onElegir(d) }, modifier = Modifier.fillMaxWidth()) {
                Text("${d.nombre} (${d.unidades} enemigo/s)")
            }
        }
    }
}