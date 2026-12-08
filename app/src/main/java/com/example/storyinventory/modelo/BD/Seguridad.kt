package com.example.storyinventory.modelo.BD

import java.security.MessageDigest

// funciones para no guardar las contrasenas en texto plano
object Seguridad {

    // convierte la contrasena en un codigo sha-256 que no se puede regresar al texto original
    // se mezcla con el nombre de usuario para que dos usuarios con la misma contrasena
    // no queden con el mismo codigo
    fun cifrarContrasena(nombreUsuario: String, contrasena: String): String {
        val texto = "storyinventory:${nombreUsuario.lowercase()}:$contrasena"
        val bytes = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
