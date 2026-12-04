package com.combateff4.ui.batalla

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.combateff4.model.Dificultad
import com.example.combateff4.model.Personaje
import com.example.combateff4.model.combat.CombatViewModel
import com.example.combateff4.model.combat.CombateUiState

@Composable
fun CombateScreen(
    modifier: Modifier = Modifier,
    vm: CombatViewModel = viewModel())
{
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    when {
        uiState.dificultad == null -> SelectorDificultad(
            modifier = modifier,
            onElegido = vm:onDificultadElegida,
        )
        uiState.mostrarResultado -> Resultado(
            uiState = uiState,
            modifier = modifier,
            onReiniciar = vm::onReiniciar,
        )
        else -> Tablero(
            uiState = uiState,
            onReiniciar = vm::onReiniciar,
            modifier = modifier,
        )
    }
}

@Composable
private fun SelectorDificultad(
    onElegida: (Dificultad) -> Unit,
    modifier: Modifier = Modifier,
) {
    Colum(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text("Cantidad de enemigos", style = MaterialTheme.typography.headlineMedium)
        Dificultad.entries.forEach { dificultad ->
            Button(
                onClick = { onElegida(dificultad) },
                modifier = Modifier.width(100.dp),
            ){
                Text("${dificultad.nombre}")
            }
        }
    }
}

@Composable
private fun Resultado(
    uiState: CombateUiState,
    onReiniciar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Ganador", style = MaterialTheme.typography.headlineMedium)
        Button(onClick = onReiniciar) {
            Text("Siguiente combate")
        }
    }
}

@Composable
private fun Combate(
    uiState: CombateUiState,
    onAccionPulsada: (Int) -> Unit,
    onReiniciar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ){
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Enemigo")
        }
    }
}

@Composable
fun PersonajeCard(p: Personaje, onClick:() -> Unit) {
    Card {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(p.nombre, style = MaterialTheme.typography.titleMedium)
            Text("${p.vidaActual} / ${p.vida}")
        }
    }
}