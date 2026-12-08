package com.example.storyinventory.controlador

import androidx.annotation.StringRes
import com.example.storyinventory.R

// reglas para revisar lo que escribe la persona en los formularios
// cada funcion regresa el id del mensaje de error, o null si el dato esta bien
object Validaciones {

    // largo minimo para usuario y contrasena
    const val LARGO_MINIMO_USUARIO = 3
    const val LARGO_MINIMO_CONTRASENA = 4

    // ---------- conversion de textos a numeros ----------

    // acepta "450", "450.50", "$450" o "1,100" y regresa el numero, o null si no es valido
    fun leerPrecio(texto: String): Double? =
        texto.replace("$", "").replace(",", "").trim().toDoubleOrNull()

    // acepta solo numeros enteros, o null si no es valido
    fun leerStock(texto: String): Int? = texto.trim().toIntOrNull()

    // ---------- productos ----------

    @StringRes
    fun errorNombre(nombre: String): Int? =
        if (nombre.isBlank()) R.string.error_nombre_vacio else null

    @StringRes
    fun errorPrecio(texto: String): Int? {
        val precio = leerPrecio(texto)
        return if (precio == null || precio <= 0) R.string.error_precio_invalido else null
    }

    @StringRes
    fun errorStock(texto: String): Int? {
        val stock = leerStock(texto)
        return if (stock == null || stock < 0) R.string.error_stock_invalido else null
    }

    @StringRes
    fun errorColor(color: String): Int? =
        if (color.isBlank()) R.string.error_color_vacio else null

    // ---------- usuarios ----------

    @StringRes
    fun errorUsuario(nombre: String): Int? = when {
        nombre.trim().length < LARGO_MINIMO_USUARIO -> R.string.error_usuario_corto
        nombre.trim().contains(" ") -> R.string.error_usuario_espacios
        else -> null
    }

    @StringRes
    fun errorContrasena(contrasena: String): Int? =
        if (contrasena.length < LARGO_MINIMO_CONTRASENA) R.string.error_contrasena_corta else null

    @StringRes
    fun errorConfirmacion(contrasena: String, confirmacion: String): Int? =
        if (contrasena != confirmacion) R.string.error_contrasenas_distintas else null
}
