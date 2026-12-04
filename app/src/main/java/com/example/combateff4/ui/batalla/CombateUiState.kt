package com.combateff4.ui.batalla

import com.example.combateff4.model.Dificultad
import com.example.combateff4.model.Enemigo
import com.example.combateff4.model.Personaje

class CombateUiState (
    val dificultad: Dificultad,
    val personaje: Personaje? = null,
    val enemigos: List<Enemigo> = emptyList(),
){
    val onAtaque: Personaje?
        get() = personaje?:enemigos.firstOrNull()
    val terminada: Boolean
        get() = enemigos.isEmpty()
}