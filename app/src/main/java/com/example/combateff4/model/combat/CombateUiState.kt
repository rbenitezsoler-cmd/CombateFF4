package com.example.combateff4.model.combat

import com.example.combateff4.model.Dificultad
import com.example.combateff4.model.Enemigo
import com.example.combateff4.model.Jugador

data class CombateUiState(
    val dificultad: Dificultad? = null,
    val jugador : Jugador? = null,
    val enemigos : List<Enemigo>? = emptyList(),
    val mostrarResultado: Boolean = false
) {

}