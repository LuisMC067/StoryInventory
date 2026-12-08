package com.example.storyinventory.controlador

import java.text.NumberFormat
import java.util.Locale

// funciones para mostrar numeros de forma bonita en pantalla
object Formato {

    private val formatoPesos = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))

    // convierte 1100.0 en "$1,100.00"
    fun precio(valor: Double): String = formatoPesos.format(valor)

    // convierte el precio en texto para la caja de edicion: 450.0 -> "450", 99.5 -> "99.5"
    fun precioParaEditar(valor: Double): String =
        if (valor % 1.0 == 0.0) valor.toLong().toString() else valor.toString()
}
