package com.example.storyinventory.vista

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.storyinventory.R
import com.example.storyinventory.controlador.Formato
import com.example.storyinventory.controlador.LoginController
import com.example.storyinventory.controlador.ProductoController

// pantalla principal: muestra un resumen real del inventario por categoria
class InicioActivity : AppCompatActivity() {

    private lateinit var productoController: ProductoController
    private lateinit var contenedorTarjetas: LinearLayout
    private lateinit var tvValorTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio)
        MenuFlotante.configurar(this)

        productoController = ProductoController(this)
        contenedorTarjetas = findViewById(R.id.contenedorTarjetas)
        tvValorTotal = findViewById(R.id.tvValorTotal)

        // saludo con el nombre del usuario que inicio sesion
        val usuario = LoginController(this).usuarioActual() ?: ""
        findViewById<TextView>(R.id.tvSaludo).text = getString(R.string.inicio_saludo, usuario)
    }

    // se vuelve a cargar cada vez que regresamos a esta pantalla para ver los cambios
    override fun onResume() {
        super.onResume()
        cargarResumen()
    }

    private fun cargarResumen() {
        tvValorTotal.text = Formato.precio(productoController.valorTotalInventario())

        contenedorTarjetas.removeAllViews()
        for (resumen in productoController.resumenPorCategoria()) {
            val tarjeta = LayoutInflater.from(this)
                .inflate(R.layout.item_tarjeta_categoria, contenedorTarjetas, false)

            tarjeta.findViewById<ImageView>(R.id.ivIconoTarjeta).setImageResource(resumen.categoria.icono)
            tarjeta.findViewById<TextView>(R.id.tvNombreTarjeta).text = resumen.categoria.nombre
            tarjeta.findViewById<TextView>(R.id.tvProductosTarjeta).text =
                resources.getQuantityString(R.plurals.inicio_productos, resumen.cantidadProductos, resumen.cantidadProductos)
            tarjeta.findViewById<TextView>(R.id.tvStockTarjeta).text = resumen.stockTotal.toString()

            // aviso en rojo si hay productos con poco stock, en verde si todo esta bien
            val tvAviso = tarjeta.findViewById<TextView>(R.id.tvAvisoTarjeta)
            if (resumen.productosConStockBajo > 0) {
                tvAviso.text = resources.getQuantityString(
                    R.plurals.inicio_stock_bajo, resumen.productosConStockBajo, resumen.productosConStockBajo
                )
                tvAviso.setTextColor(ContextCompat.getColor(this, R.color.rojo))
            } else {
                tvAviso.setText(R.string.inicio_stock_ok)
                tvAviso.setTextColor(ContextCompat.getColor(this, R.color.verde))
            }

            // al tocar la tarjeta abrimos el inventario de esa categoria
            tarjeta.setOnClickListener {
                val intent = Intent(this, InventarioActivity::class.java)
                    .putExtra(InventarioActivity.EXTRA_CATEGORIA, resumen.categoria.nombre)
                startActivity(intent)
            }

            contenedorTarjetas.addView(tarjeta)
        }
    }
}
