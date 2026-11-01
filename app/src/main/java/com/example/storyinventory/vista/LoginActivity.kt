package com.example.storyinventory.vista

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.storyinventory.R
import com.example.storyinventory.controlador.LoginController
import com.example.storyinventory.modelo.Usuario

class LoginActivity : AppCompatActivity() {

    private lateinit var etUsuario: EditText
    private lateinit var etContrasena: EditText
    private lateinit var btnIniciarSesion: Button
    private lateinit var loginController: LoginController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login)

        // conectar componentes del layout XML (login.xml)
        etUsuario = findViewById(R.id.etUsuario)
        etContrasena = findViewById(R.id.etContrasena)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)

        // inicializar el controlador pasándole la vista actual como contexto
        loginController = LoginController(this)

        // evento del boton Iniciar Sesion
        btnIniciarSesion.setOnClickListener {
            val userTexto = etUsuario.text.toString()
            val passTexto = etContrasena.text.toString()

            val usuarioInput = Usuario(nombreUsuario = userTexto, contrasena = passTexto)

            if (loginController.autenticar(usuarioInput)) {
                Toast.makeText(this, "¡Bienvenido a StoryInventory!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
            }
        }
    }
}