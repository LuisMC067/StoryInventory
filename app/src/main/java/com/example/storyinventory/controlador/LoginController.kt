package com.example.storyinventory.controlador

import android.content.ContentValues
import android.content.Context
import com.example.storyinventory.database.ConexionSQLite
import com.example.storyinventory.modelo.Usuario

class LoginController(context: Context) {

    // creamos la conexion a la base de datos sqlite
    private val conexion = ConexionSQLite(context)

    // registrar un nuevo usuario en la base de datos
    fun registrarUsuario(usuario: Usuario): Boolean {
        val db = conexion.writableDatabase

        val registro = ContentValues().apply {
            put("nombre_usuario", usuario.nombreUsuario)
            put("contrasena", usuario.contrasena)
        }

        val resultado = db.insert("usuarios", null, registro)
        db.close()
        return resultado != -1L
    }

    // autenticar consultando la tabla usuarios en sqlite
    fun autenticar(usuario: Usuario): Boolean {
        val db = conexion.readableDatabase
        val fila = db.rawQuery(
            "SELECT nombre_usuario FROM usuarios WHERE nombre_usuario = ? AND contrasena = ?",
            arrayOf(usuario.nombreUsuario, usuario.contrasena)
        )

        val existe = fila.moveToFirst()
        fila.close()
        db.close()
        return existe
    }
}