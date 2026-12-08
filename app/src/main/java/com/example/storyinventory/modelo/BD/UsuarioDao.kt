package com.example.storyinventory.modelo.BD

import com.example.storyinventory.modelo.Usuario
import android.content.ContentValues
import android.content.Context
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.COL_CONTRASENA
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.COL_USUARIO
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.TABLA_USUARIOS

// todas las consultas sql de la tabla usuarios
class UsuarioDao(context: Context) {

    private val baseDatos = BaseDatos.obtener(context)

    // revisa si el usuario existe y si la contrasena coincide con la guardada
    fun autenticar(usuario: Usuario): Boolean {
        val cifrada = Seguridad.cifrarContrasena(usuario.nombreUsuario, usuario.contrasena)
        return baseDatos.readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLA_USUARIOS WHERE $COL_USUARIO = ? AND $COL_CONTRASENA = ?",
            arrayOf(usuario.nombreUsuario, cifrada)
        ).use { it.moveToFirst() }
    }

    // revisa si ya hay un usuario con ese nombre (sin importar mayusculas)
    fun existe(nombreUsuario: String): Boolean =
        baseDatos.readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLA_USUARIOS WHERE $COL_USUARIO = ?",
            arrayOf(nombreUsuario)
        ).use { it.moveToFirst() }

    // guarda un usuario nuevo con su contrasena cifrada, regresa true si se guardo
    fun registrar(usuario: Usuario): Boolean {
        val valores = ContentValues().apply {
            put(COL_USUARIO, usuario.nombreUsuario)
            put(COL_CONTRASENA, Seguridad.cifrarContrasena(usuario.nombreUsuario, usuario.contrasena))
        }
        return baseDatos.writableDatabase.insert(TABLA_USUARIOS, null, valores) != -1L
    }
}
