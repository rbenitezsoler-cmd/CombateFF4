package com.combateff4.ui.batalla

import androidx.lifecycle.ViewModel
import com.example.combateff4.model.Dificultad
import com.example.combateff4.model.combat.CombateUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CombateViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(CombateUiState())
    private var jobAtaque: Job? = null
    val uiState: StateFlow<CombateUiState> = _uiState.asStateFlow()

    private val frames listOf(
        R.drawable.enemigo, R.drawable.jugador
    )

    fun onAtaque(personajeId: Int){
        // Seleccionar un boton para que el jugador elija a quien golpea
        // En caso de enemigo, que golpee al jugador
    }

    fun onReiniciar(){
        jobAtaque?.cancel()
        val dificultadActual = uiState.value.dificultad
        _uiState.value = CombateUiState(
            dificultad = dificultadActual,
        )
    }

    fun onDificultadElegida(dificultad: Dificultad){
        _uiState.value = CombateUiState(
            dificultad = dificultad,
        )
    }
}