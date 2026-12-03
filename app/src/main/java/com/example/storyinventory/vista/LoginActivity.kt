package com.example.storyinventory.vista

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.example.storyinventory.R
import com.example.storyinventory.controlador.LoginController
import com.example.storyinventory.modelo.Usuario

// pantalla de inicio de sesion (primera pantalla de la app)
class LoginActivity : AppCompatActivity() {

    private lateinit var loginController: LoginController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loginController = LoginController(this)

        // si ya habia una sesion abierta pasamos directo al inicio
        if (loginController.haySesion()) {
            abrirInicio()
            return
        }

        setContentView(R.layout.login)
        Pantalla.ajustarBarrasSistema(this)

        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etContrasena = findViewById<EditText>(R.id.etContrasena)

        findViewById<Button>(R.id.btnIniciarSesion).setOnClickListener {
            val usuario = etUsuario.text.toString().trim()
            val contrasena = etContrasena.text.toString()

            // revisamos que ninguna caja este vacia
            if (usuario.isEmpty() || contrasena.isEmpty()) {
                Pantalla.mensaje(this, R.string.error_campos_vacios)
                return@setOnClickListener
            }

            if (loginController.iniciarSesion(Usuario(usuario, contrasena))) {
                Pantalla.mensaje(this, R.string.login_bienvenida, usuario)
                abrirInicio()
            } else {
                Pantalla.mensaje(this, R.string.login_incorrecto)
                etContrasena.text.clear()
            }
        }
    }

    // abre la pantalla de inicio y cierra el login para que "atras" no regrese aqui
    private fun abrirInicio() {
        startActivity(Intent(this, InicioActivity::class.java))
        finish()
    }
}
