package com.example.combateff4.model.combat

import com.example.combateff4.model.Dificultad
import com.example.combateff4.model.Enemigo
import com.example.combateff4.model.Jugador

/**
* Clase almacén para no romper la partida
*
* @constructor    CombateUiState: Todas las variables necesarias para ejecutar el juego
* jugadorActivo Conocer si la partida sigue en espera
 * hasta que se llene la barra de cada jugador
 * */

data class CombateUiState(
    val dificultad: Dificultad? = null,
    val jugadores : List<Jugador> = emptyList(),
    val enemigos : List<Enemigo> = emptyList(),
    val mensaje: String = "",
    val mostrarResultado: Boolean = false,
    val jugadorGana: Boolean = false,
    val barrasJugadores: List<Float> = emptyList(),
    val barrasEnemigos: List<Float> = emptyList(),
    val barrasCuras: List<Float?> = emptyList(),
    val objetivoCura: List<Int?> = emptyList(),
    val duracionesJugadores: List<Long> = emptyList(),
    val duracionesEnemigos: List<Long> = emptyList(),
) {
    val jugadorActivo: Int?
        get() = if (mostrarResultado) null
        else jugadores.indices.firstOrNull { i ->
            jugadores[i].vivo && barrasJugadores[i] >= 1f && barrasCuras[i] == null
        }
    val turnoJugador: Boolean
        get() = jugadorActivo != null
}