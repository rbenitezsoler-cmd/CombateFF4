package com.example.combateff4.model.combat

import androidx.lifecycle.ViewModel
import com.example.combateff4.model.Dificultad
import com.example.combateff4.model.Enemigo
import com.example.combateff4.model.Jugador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CombatViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CombateUiState())
    val uiState: StateFlow<CombateUiState> = _uiState.asStateFlow()

    fun iniciarCombate(dificultad: Dificultad) {
        // Si ya hay combate de esta dificultad (p. ej. al rotar), no lo reinicies
        if (_uiState.value.dificultad == dificultad) return

        _uiState.value = CombateUiState(
            dificultad = dificultad,
            jugador = Jugador("Héroe", 100),
            enemigos = List(dificultad.unidades) { i -> Enemigo("Enemigo ${i + 1}", 40) }
        )
    }
}