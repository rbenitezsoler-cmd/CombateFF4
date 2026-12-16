package com.example.combateff4.model.combat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.combateff4.model.Dificultad
import com.example.combateff4.model.Enemigo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.example.combateff4.model.TrabajoJugador

class CombatViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CombateUiState())
    val uiState: StateFlow<CombateUiState> = _uiState.asStateFlow()

    private var bucle: Job? = null
    private var personajes: List<TrabajoJugador> = emptyList()

    /**
     * Tras elegir los personajes y la dificultad, se pasa al combate
     * Se crea con la función a la que llama
     */

    fun iniciarCombate(dificultad: Dificultad, personajes: List<TrabajoJugador>) {
        if (_uiState.value.dificultad == dificultad) return
        this.personajes = personajes
        crearCombate(dificultad)
    }

    /**
     * Tras terminar el combate lo genera de nuevo
     */

    fun onReiniciar() {
        _uiState.value.dificultad?.let { crearCombate(it) }
    }

    /**
     * Inicia el combate
     *
     * @param dificultad Dependiendo de la dificultad cambia la cantidad de enemigos.
     * Jugadores Lista de personajes para controlar.
     * Enemigos Lista variable que cambia con la dificultad.
     */

    private fun crearCombate(dificultad: Dificultad) {
        val jugadores = personajes.map {it.crear()}
        val enemigos = List(dificultad.unidades) {
            i -> Enemigo("Enemigo ${i + 1}", 210)
        }
        _uiState.value = CombateUiState(
            dificultad = dificultad,
            jugadores = jugadores,
            enemigos = enemigos,
            barrasJugadores = List(jugadores.size) {0f},
            barrasCuras = List<Float?>(jugadores.size) {null},
            objetivoCura = List<Int?>(jugadores.size) {null},
            barrasEnemigos = List(dificultad.unidades) { i -> i * 0.2f },
            duracionesJugadores = jugadores.map { it.duracionBarraMs },
            mensaje = "¡Combate!"
        )
        iniciarBucle()
    }

    /**
     * Mira todas las barras de turno cada 50 milisegundos.
     * Tras ese tiempo añade una cantidad a cada barra.
     *
     */

    private fun iniciarBucle() {
        bucle?.cancel()
        bucle = viewModelScope.launch {
            var ultimo = System.nanoTime()
            while (isActive) {
                delay(50)
                val ahora = System.nanoTime()
                val dtMs = ((ahora - ultimo) / 1_000_000).coerceAtMost(100)
                ultimo = ahora
                tick(dtMs)
            }
        }
    }

    /**
     * Añade a cada barra de turno una cantidad.
     * Cuando una barra de personaje se llena detiene el resto.
     * Si un jugador muere detiene la carga de las curas.
     *
     * @param dtMs Cantidad a añadir a cada barra de turno
     */

    private fun tick(dtMs: Long) {
        val estado = _uiState.value
        val duracionesJ = estado.duracionesJugadores.toMutableList()
        if (estado.jugadores.isEmpty()) return
        if (estado.mostrarResultado || estado.turnoJugador) return

        val jugadores = estado.jugadores.toMutableList()
        val barrasJ = estado.barrasJugadores.toMutableList()
        val barrasCura = estado.barrasCuras.toMutableList()
        val objetivoCura = estado.objetivoCura.toMutableList()
        val eventos = mutableListOf<String>()

        for (i in jugadores.indices){
            val j = jugadores[i]
            if (j.muerto) continue

            val cura = barrasCura[i]
            if (cura == null){
                barrasJ[i] = (barrasJ[i] + dtMs / duracionesJ[i].toFloat()).coerceAtMost(1f)
            } else {
                val nueva = cura + dtMs / j.duracionCuraMs.toFloat()
                if (nueva >= 1f){
                    val t = objetivoCura[i]
                    val destino = t?.let {jugadores[it]}
                    if (t != null && destino != null && destino.vivo){
                        val curado = destino.conVida(destino.vidaActual + j.curar())
                        val recuperada = curado.vidaActual - destino.vidaActual
                        eventos += if (t == 1) "${j.nombre} se cura: +$recuperada"
                                else "${j.nombre} cura a ${destino.nombre}: -$recuperada"
                        jugadores[t] = curado
                    } else {
                        eventos += "${j.nombre} no ha podido curar"
                    }
                    barrasJ[i] = 0f
                    barrasCura[i] = null
                    objetivoCura[i] = null
                } else {
                    barrasCura[i] = nueva
                }
            }
        }

        val barrasE = estado.barrasEnemigos.toMutableList()
        for (i in estado.enemigos.indices){
            val enemigo = estado.enemigos[i]
            if (enemigo.muerto) continue

            barrasE[i] += dtMs / enemigo.duracionBarraMs.toFloat()
            if (barrasE[i] >= 1f){
                barrasE[i] = 0f
                val vivos = jugadores.indices.filter { jugadores[it].vivo }
                if (vivos.isEmpty()) break

                val objetivo = vivos.random()
                val damage = enemigo.ataque()
                val victima = jugadores[objetivo].conVida(jugadores[objetivo].vidaActual - damage)
                jugadores[objetivo] = victima
                eventos += "${enemigo.nombre} ataca a ${victima.nombre}: -$damage"
                if (victima.muerto) {
                    barrasCura[objetivo] = null
                    objetivoCura[objetivo] = null
                }
            }
        }

        val derrota = jugadores.all{it.muerto}
        _uiState.value = estado.copy(
            jugadores = jugadores,
            barrasJugadores = barrasJ,
            barrasCuras = barrasCura,
            objetivoCura = objetivoCura,
            barrasEnemigos = barrasE,
            mensaje = if (eventos.isEmpty()) estado.mensaje else eventos.joinToString ("\n"),
            mostrarResultado = derrota,
            jugadorGana = false
        )
        if (derrota) bucle?.cancel()
    }

    /**
     * Sirve para jugadores y enemigos. Realiza un golpe (la cifra viene de cada personaje)
     *
     * @param indiceEnemigo Dentro de una lista de enemigos indica su posicion
     */

    fun onAtaque(indiceEnemigo: Int) {
        val estado = _uiState.value
        val i = estado.jugadorActivo ?: return
        val atacante = estado.jugadores[i]
        val objetivo = estado.enemigos.getOrNull(indiceEnemigo) ?: return
        if (objetivo.muerto) { return }

        val dano = atacante.ataque()
        val enemigos = estado.enemigos.toMutableList()
        enemigos[indiceEnemigo] = objetivo.conVida(objetivo.vidaActual - dano)
        val gana = enemigos.all { it.muerto }
        val barras = estado.barrasJugadores.toMutableList()
        barras[i] = 0f
        val duraciones = estado.duracionesJugadores.toMutableList()
        duraciones[i] = atacante.duracionTrasAtaque()

        _uiState.value = estado.copy(
            enemigos = enemigos,
            barrasJugadores = barras,
            duracionesJugadores = duraciones,
            mensaje = "${atacante.nombre} ataca a ${objetivo.nombre}: -$dano",
            mostrarResultado = gana,
            jugadorGana = gana
        )
        if (gana) bucle?.cancel()
    }

    /**
     * Aumenta la vida del objetivo.
     *
     * @param indiceObjetivo Posicion del jugador en la lista
     */

   fun onCurar(indiceObjetivo: Int) {
       val estado = _uiState.value
       val i = estado.jugadorActivo ?: return
       val jugador = estado.jugadores[i]
       val objetivo = estado.jugadores.getOrNull(indiceObjetivo)?: return
       if (
           !jugador.puedeCurar ||
           objetivo.muerto ||
           objetivo.vidaActual >= objetivo.vida)
           return

       val barras = estado.barrasJugadores.toMutableList()
       barras[i] = 0f
       val curas = estado.barrasCuras.toMutableList()
       curas[i] = 0f
       val objetivos = estado.objetivoCura.toMutableList()
       objetivos[i] = indiceObjetivo

       _uiState.value = estado.copy(
           barrasJugadores = barras,
           barrasCuras = curas,
           objetivoCura = objetivos,
           mensaje = "${jugador.nombre} se prepara para curarse..."
       )
    }
}