package com.example.combateff4.model

import kotlin.random.Random

/**
 * Los personajes incluyen todos las unidades del combate.
 *
 * Juagador son los personajes controlables. En Trabajo.kt se definen por clase.
 */

abstract class Personaje(
    val nombre: String,
    val vida: Int,
    val vidaActual: Int = vida,
){
    val muerto: Boolean get() = vidaActual <= 0
    val vivo: Boolean get() = !muerto
    abstract val duracionBarraMs: Long
    abstract fun ataque(): Int

    /**
     * Para saber si siguen con vida
     * @param nueva posicion en su lista
     */
    abstract fun conVida(nueva: Int): Personaje
}

abstract class Jugador(
    nombre: String,
    vida: Int,
    vidaActual: Int = vida,
): Personaje(nombre, vida, vidaActual) {

    override val duracionBarraMs: Long = 1800
    val duracionCuraMs: Long = 1600
    open val puedeCurar: Boolean = false
    open fun duracionTrasAtaque(): Long = duracionBarraMs
    override fun ataque(): Int = 0
    open fun curar(): Int = 0
    abstract override fun conVida(nueva: Int): Jugador
}

class Enemigo(
    nombre: String,
    vida: Int,
    vidaActual: Int = vida,
): Personaje(nombre, vida, vidaActual) {
    override val duracionBarraMs: Long = 3500
    override fun ataque(): Int = 26 + Random.nextInt(11)
    override fun conVida(nueva: Int): Enemigo = Enemigo(
        nombre, vida, nueva.coerceIn(0, vida))
}