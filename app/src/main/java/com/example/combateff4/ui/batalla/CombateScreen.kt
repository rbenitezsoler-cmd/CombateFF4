package com.example.combateff4.ui.batalla

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.combateff4.model.Dificultad
import com.example.combateff4.model.Jugador
import com.example.combateff4.model.Personaje
import com.example.combateff4.model.combat.CombatViewModel
import com.example.combateff4.model.combat.CombateUiState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.res.painterResource
import com.example.combateff4.R
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.draw.alpha
import com.example.combateff4.model.Enemigo
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.Surface
import com.example.combateff4.model.TrabajoJugador
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.widthIn
import androidx.annotation.DrawableRes
import com.example.combateff4.model.Guerrero
import com.example.combateff4.model.Dragoon
import com.example.combateff4.model.Curador
import com.example.combateff4.model.Mago
import com.example.combateff4.model.TimeMage
import com.example.combateff4.model.Bardo
import androidx.compose.ui.text.style.TextOverflow

/**
 * Donde se encuentra toda la accion
 */

@Composable
fun CombateScreen(
    dificultad: Dificultad,
    personajes: List<TrabajoJugador>,
    modifier: Modifier = Modifier,
    vm: CombatViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(dificultad) { vm.iniciarCombate(dificultad, personajes) }

    when {
        uiState.jugadores.isEmpty() -> Unit // primer frame, antes de iniciar el combate
        uiState.mostrarResultado -> Resultado(
            uiState = uiState,
            onReiniciar = vm::onReiniciar,
            modifier = modifier
        )
        else -> Combate(
            uiState = uiState,
            onAtacar = vm::onAtaque,
            onCurar = vm::onCurar,
            modifier = modifier
        )
    }
}

/**
 * Pantalla donde colocar los personajes. Izquierda para enemigos y los personajes a la derecha.
 */

@Composable
private fun Combate(
    uiState: CombateUiState,
    onAtacar: (Int) -> Unit,
    onCurar: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val imageSize = if (uiState.jugadores.size > 1) 72.dp else 90.dp

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ColumnaEnemigos(
                enemigos = uiState.enemigos,
                barras = uiState.barrasEnemigos,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )

            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
            ) {
                Text(uiState.mensaje, textAlign = TextAlign.Center)

                uiState.jugadores.forEachIndexed { i, jugador ->
                    PersonajeCard(
                        p = jugador,
                        barra = uiState.barrasJugadores[i],
                        modifier = Modifier.alpha(if (jugador.muerto) 0.3f else 1f),
                        imageSize = imageSize,
                        resaltado = uiState.jugadorActivo == i
                    )
                    uiState.barrasCuras[i]?.let{cura ->
                        val destino = uiState.objetivoCura[i]?.let {
                            uiState.jugadores[it].nombre
                        }
                        Text(
                            if (destino != null) "Curando a $destino" else "Curando",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        LinearProgressIndicator(
                            progress = {cura},
                            modifier = Modifier.width(imageSize)
                        )
                    }
                }
            }
        }

        PanelAcciones(
            uiState = uiState,
            onAtacar = onAtacar,
            onCurar = onCurar
        )
    }
}

/**
 * Espacio inferior de la pantalla para colocar todos los botones del combate
 */

@Composable
private fun PanelAcciones(
    uiState: CombateUiState,
    onAtacar: (Int) -> Unit,
    onCurar: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val jugador = uiState.jugadorActivo?.let { uiState.jugadores[it] }

    Surface(
        modifier = modifier.fillMaxWidth().height(150.dp),
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.medium
    ) {
        Box(Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
            if (jugador != null) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Turno de ${jugador.nombre}", style = MaterialTheme.typography.bodyMedium)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.enemigos.forEachIndexed { i, enemigo ->
                            Button(
                                onClick = {onAtacar(i)},
                                enabled = !enemigo.muerto,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                            ){
                                Text("Enemigo ${i +1}")
                            }
                        }
                    }
                    if (jugador.puedeCurar){
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ){
                            uiState.jugadores.forEachIndexed { i, objetivo ->
                                Button(
                                    onClick = { onCurar(i) },
                                    enabled = !objetivo.muerto && objetivo.vidaActual < objetivo.vida,
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 4.dp),
                                ) {
                                    Text("Curar ${objetivo.nombre}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            } else {
                Text("Esperando turno...")
            }
        }
    }
}

/**
 * Espacio a la izquierda para colocar los enemigos en una columna
 */

@Composable
private fun ColumnaEnemigos(
    enemigos: List<Enemigo>,
    barras: List<Float>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        enemigos.forEachIndexed { i, enemigo ->
            Box(
                Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                PersonajeCard(
                    p = enemigo,
                    barra = barras.getOrElse(i) { 0f },
                    modifier = Modifier.alpha(if (enemigo.muerto) 0.3f else 1f),
                    imageSize = 72.dp
                )
            }
        }
    }
}

/**
 * Pantalla que salta si has acabado con los enemigos dándote la victoria.
 * Si caen los personajes es derrota.
 */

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
        Text(
            if (uiState.jugadorGana) "¡Has ganado!" else "Has perdido",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(uiState.mensaje, textAlign = TextAlign.Center)
        Button(onClick = onReiniciar) {
            Text(if (uiState.jugadorGana) "Siguiente combate" else "Reintentar")
        }
    }
}

/**
 * Objeto de la pantalla que muestra la ilustración de cada personaje y su barra de acción.
 * Sus botones correspondientes están en PanelAcciones.
 */

@Composable
fun PersonajeCard(
    p: Personaje,
    barra: Float,
    modifier: Modifier = Modifier,
    imageSize: Dp = 90.dp,
    resaltado: Boolean = false,
) {
    val imagen = imagenDe(p)

    Card(
        modifier = modifier,
        border = if (resaltado) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(
            Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(imagen),
                contentDescription = p.nombre,
                modifier = Modifier.size(imageSize)
            )
            Text(p.nombre, style = MaterialTheme.typography.titleMedium)
            Text("${p.vidaActual} / ${p.vida}")
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(progress = { barra }, modifier = Modifier.width(imageSize))
        }
    }
}

/**
 * Según la clase del jugador pinta una ilustración diferente.
 */

@DrawableRes
private fun imagenDe(p: Personaje): Int = when (p){
    is Guerrero -> R.drawable.warrior
    is Dragoon -> R.drawable.dragoon
    is Curador -> R.drawable.whitemage
    is Mago -> R.drawable.blackma
    is TimeMage -> R.drawable.timer
    is Bardo -> R.drawable.bardo
    else -> R.drawable.enemigo1
}