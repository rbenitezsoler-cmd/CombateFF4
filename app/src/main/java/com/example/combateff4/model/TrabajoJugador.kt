package com.example.combateff4.model

/**
 * Invocador de personajes
 */

enum class TrabajoJugador (
    val nombre: String,
    val vida: Int
){
    WARRIOR("Guerrero", 450),
    DRAGOON("Caballero", 390),
    HEALER("Curador", 340),
    MAGE("Mago", 300),
    TIME_MAGE("Temporal", 330),
    BARD("Bardo", 370);

    fun crear(): Jugador = when (this) {
        WARRIOR -> Guerrero(nombre, vida)
        DRAGOON -> Dragoon(nombre, vida)
        HEALER -> Curador(nombre, vida)
        MAGE -> Mago(nombre, vida)
        TIME_MAGE -> TimeMage(nombre, vida)
        BARD -> Bardo(nombre, vida)
    }
}