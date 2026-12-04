package com.example.combateff4.model

import android.R
import androidx.annotation.DrawableRes
import kotlin.random.Random

abstract class Personaje(
    open val nombre: String,
    open val vida: Int,
    open val vidaActual: Int = vida,
    val turno: Long = 0,
    //@DrawableRes open val imagenFrame: Int,

){
    open fun ataque(): Int { return 0 }
}

class Jugador(
    override val nombre: String,
    override val vida: Int,
    //override val imagenFrame: Int
): Personaje(nombre, vida) {
    override fun ataque(): Int = 14 + Random.nextInt(4)
    fun curar(): Int { return 30 + Random.nextInt(8) }
}

class Enemigo(
    override val nombre: String,
    override val vida: Int,
    //override val imagenFrame: Int
): Personaje(nombre, vida) {
    override fun ataque(): Int = 6 + Random.nextInt(3)
}