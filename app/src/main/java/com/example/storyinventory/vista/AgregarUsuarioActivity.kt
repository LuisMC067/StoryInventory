package com.example.storyinventory.vista

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.example.storyinventory.R
import com.example.storyinventory.controlador.LoginController
import com.example.storyinventory.controlador.Validaciones
import com.example.storyinventory.modelo.Usuario

// formulario para registrar un usuario nuevo que pueda iniciar sesion
class AgregarUsuarioActivity : AppCompatActivity() {

    private lateinit var etNombreUsuario: EditText
    private lateinit var etContrasena: EditText
    private lateinit var etConfirmar: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.agregar_usuario)
        MenuFlotante.configurar(this)

        etNombreUsuario = findViewById(R.id.etNombreUsuario)
        etContrasena = findViewById(R.id.etContrasena)
        etConfirmar = findViewById(R.id.etConfirmarContrasena)

        findViewById<View>(R.id.btnGuardar).setOnClickListener { guardar() }
        findViewById<View>(R.id.btnCancelar).setOnClickListener { finish() }
    }

    // revisa los datos y guarda el usuario
    private fun guardar() {
        val nombre = etNombreUsuario.text.toString().trim()
        val contrasena = etContrasena.text.toString()
        val confirmacion = etConfirmar.text.toString()

        val datosCorrectos = Pantalla.validarCampos(
            etNombreUsuario to Validaciones.errorUsuario(nombre),
            etContrasena to Validaciones.errorContrasena(contrasena),
            etConfirmar to Validaciones.errorConfirmacion(contrasena, confirmacion)
        )
        if (!datosCorrectos) return

        val error = LoginController(this).registrarUsuario(Usuario(nombre, contrasena))
        if (error != null) {
            if (error == R.string.error_usuario_existe) etNombreUsuario.error = getString(error)
            Pantalla.mensaje(this, error)
            return
        }

        Pantalla.mensaje(this, R.string.usuario_creado, nombre)
        finish()
    }
}
