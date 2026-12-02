package com.example.storyinventory.vista

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.storyinventory.R

class InicioActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio) // <- Esta línea es vital para cargar la vista XML

        // botón flotante de menú abajo a la derecha
        MenuFlotante.configurar(this)
    }
}