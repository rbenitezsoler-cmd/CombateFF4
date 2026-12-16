package com.example.combateff4.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.combateff4.model.TrabajoJugador

private const val MAX_PERSONAJES = 2

/**
 * La aplicación empieza aquí a mostrarse.
 *
 * Puedes elegir 1 o 2 clases diferentes para llevar al combate.
 * @param onContinuar Lista de TrabajosJugador disponibles
 */

@Composable
fun SeleccionPersonajes(
    onContinuar: (List<TrabajoJugador>) -> Unit
){
    val elegidos = remember {mutableStateListOf<TrabajoJugador>()}
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        Text("Personajes para llevar", style = MaterialTheme.typography.headlineMedium)
        Text("Elegidos: ${elegidos.size}/$MAX_PERSONAJES")

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ){
            items(TrabajoJugador.entries){ clase ->
                val posicion = elegidos.indexOf(clase)
                val seleccionado = posicion >= 0

                Card(
                    onClick = {
                        if (seleccionado){
                            elegidos.remove(clase)
                        } else if (elegidos.size < MAX_PERSONAJES){
                            elegidos.add(clase)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (seleccionado)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ){
                    Column(Modifier.padding(16.dp)){
                        Text(
                            if (seleccionado) "${posicion+1}. ${clase.nombre}"
                            else clase.nombre,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
        }
        Button(
            onClick = {onContinuar(elegidos.toList())},
            enabled = elegidos.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ){
            Text("Adelante")
        }
    }
}