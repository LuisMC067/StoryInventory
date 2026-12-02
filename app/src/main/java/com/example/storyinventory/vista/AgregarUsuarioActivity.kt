package com.example.storyinventory.vista

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.storyinventory.R

// vista "Agregar usuario" (layout agregar_usuario.xml)
class AgregarUsuarioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.agregar_usuario)

        // boton home para volver al inicio
        findViewById<ImageView?>(R.id.btnHome)?.setOnClickListener {
            startActivity(Intent(this, InicioActivity::class.java))
            finish()
        }

        // botón flotante de menú abajo a la derecha
        MenuFlotante.configurar(this)
    }
}
