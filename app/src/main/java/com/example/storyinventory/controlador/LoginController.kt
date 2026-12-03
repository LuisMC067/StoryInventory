package com.example.storyinventory.controlador

import android.content.Context
import androidx.annotation.StringRes
import androidx.core.content.edit
import com.example.storyinventory.R
import com.example.storyinventory.modelo.Usuario
import com.example.storyinventory.modelo.BD.UsuarioDao

// maneja el inicio de sesion, el registro de usuarios y la sesion guardada
class LoginController(context: Context) {

    private val dao = UsuarioDao(context)

    // aqui se recuerda quien inicio sesion para no pedir login cada vez que se abre la app
    private val preferencias = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    // revisa usuario y contrasena, si son correctos guarda la sesion
    fun iniciarSesion(usuario: Usuario): Boolean {
        val correcto = dao.autenticar(usuario)
        if (correcto) {
            preferencias.edit { putString("usuario", usuario.nombreUsuario) }
        }
        return correcto
    }

    // registra un usuario nuevo
    // regresa null si se guardo, o el id del mensaje de error
    @StringRes
    fun registrarUsuario(usuario: Usuario): Int? {
        if (dao.existe(usuario.nombreUsuario)) return R.string.error_usuario_existe
        return if (dao.registrar(usuario)) null else R.string.usuario_error
    }

    // nombre del usuario con sesion abierta, o null si nadie ha iniciado sesion
    fun usuarioActual(): String? = preferencias.getString("usuario", null)

    fun haySesion(): Boolean = usuarioActual() != null

    // borra la sesion guardada
    fun cerrarSesion() {
        preferencias.edit { remove("usuario") }
    }
}
