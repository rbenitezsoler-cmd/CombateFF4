package com.example.combateff4.model

import kotlin.Int
import kotlin.random.Random

class Guerrero (
    nombre: String,
    vida: Int,
    vidaActual: Int = vida,
): Jugador (nombre, vida, vidaActual ){
    override fun ataque(): Int = 26 + Random.nextInt(2)
    override fun duracionTrasAtaque(): Long = duracionBarraMs + Random.nextLong(400)
    override fun conVida(nueva: Int): Guerrero =
        Guerrero(nombre, vida, nueva.coerceIn(0, vida))
}

class Dragoon(
    nombre: String,
    vida: Int,
    vidaActual: Int = vida,
): Jugador (nombre, vida, vidaActual ){
    override fun ataque(): Int = 18 + Random.nextInt(10)
    override val puedeCurar: Boolean = true
    override fun curar(): Int = 20 + Random.nextInt(30)
    override fun conVida(nueva: Int): Dragoon =
        Dragoon (nombre, vida, nueva.coerceIn(0, vida))
}

class Curador (
    nombre: String,
    vida: Int,
    vidaActual: Int = vida,
) : Jugador (nombre, vida, vidaActual ) {
    override val puedeCurar: Boolean = true
    override fun ataque(): Int = 14 + Random.nextInt(6)
    override fun curar(): Int { return 70 + Random.nextInt(14) }
    override fun conVida(nueva: Int): Curador =
        Curador(nombre, vida, nueva.coerceIn(0, vida))
}

class Mago (
    nombre: String,
    vida: Int,
    vidaActual: Int = vida,
) : Jugador (nombre, vida, vidaActual ) {
    var carga: Int = 0
    override fun ataque(): Int {
        return if (carga == 3) {
            carga = 0
            50 + Random.nextInt(15)
        } else {
            carga++
            16 + Random.nextInt(12)
        }
    }
    fun bolaElemento(): Int = 50 + Random.nextInt(15)
    override fun conVida(nueva: Int): Mago =
        Mago(nombre, vida, nueva.coerceIn(0, vida))
}

class TimeMage (
    nombre: String,
    vida: Int,
    vidaActual: Int = vida,
) : Jugador (nombre, vida, vidaActual ) {
    override fun ataque(): Int = 6 + Random.nextInt(4)
    override fun conVida(nueva: Int): TimeMage =
        TimeMage(nombre, vida, nueva.coerceIn(0, vida))
    fun reducir(): Int = 100
}

class Bardo (
    nombre: String,
    vida: Int,
    vidaActual: Int = vida,
) : Jugador (nombre, vida, vidaActual ) {
    override val puedeCurar: Boolean = true
    override fun curar(): Int = 30 + Random.nextInt(8)
    override fun ataque(): Int = 8 + Random.nextInt(3)
    override fun conVida(nueva: Int): Bardo =
        Bardo(nombre, vida, nueva.coerceIn(0, vida))
    fun acelerar(): Int = 100
}