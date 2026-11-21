package com.example.storyinventory.vista

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.storyinventory.R
import com.example.storyinventory.controlador.LoginController
import com.example.storyinventory.modelo.Usuario

class LoginActivity : AppCompatActivity() {

    private lateinit var loginController: LoginController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login)

        // Inicializar controlador pasándole el contexto de la actividad
        loginController = LoginController(this)

        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etContrasena = findViewById<EditText>(R.id.etContrasena)
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)

        btnIniciarSesion.setOnClickListener {
            val userTexto = etUsuario.text.toString().trim()
            val passTexto = etContrasena.text.toString().trim()

            if (userTexto.isEmpty() || passTexto.isEmpty()) {
                Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val usuarioInput = Usuario(nombreUsuario = userTexto, contrasena = passTexto)

            try {
                if (loginController.autenticar(usuarioInput)) {
                    Toast.makeText(this, "¡Bienvenido a StoryInventory!", Toast.LENGTH_SHORT).show()


                    // Redirección directa a InventarioActivity

                    val intent = Intent(this, InventarioActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error de autenticación: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}