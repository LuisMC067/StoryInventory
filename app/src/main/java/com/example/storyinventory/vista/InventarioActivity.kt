package com.example.storyinventory.vista

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import com.example.storyinventory.R

class InventarioActivity : AppCompatActivity() {

    data class ItemPrueba(
        val categoria: String,
        val nombre: String,
        val precio: String,
        val stock: String,
        val color: String,
        val talla: String,
        val descripcion: String
    )

    private lateinit var contenedorSelector: LinearLayout
    private lateinit var ivCategoria: ImageView
    private lateinit var tvCategoria: TextView
    private lateinit var tablaInventario: TableLayout

    private val categorias = listOf("Camisas", "Pantalones", "Tenis", "Gorras")

    private val listaProductosPrueba = listOf(
        ItemPrueba("Camisas", "Polo", "$230", "50", "Negro", "Grande", "Camisa con cuello"),
        ItemPrueba("Camisas", "Casual Manga Larga", "$320", "15", "Blanco", "Mediana", "Algodón ligero"),
        ItemPrueba("Pantalones", "Mezclilla Slim", "$450", "30", "Azul", "32", "Corte recto"),
        ItemPrueba("Pantalones", "Cargo Gabardina", "$490", "18", "Caqui", "34", "Bolsillos laterales"),
        ItemPrueba("Tenis", "Deportivo Urbano", "$850", "12", "Blanco", "27", "Suela antiderrapante"),
        ItemPrueba("Tenis", "Running Pro", "$1,100", "8", "Negro/Rojo", "26.5", "Amortiguación aire"),
        ItemPrueba("Gorras", "Plana Bordada", "$180", "40", "Negro", "Unitalla", "Broche ajustable"),
        ItemPrueba("Gorras", "Trucker Malla", "$150", "25", "Azul Marino", "Unitalla", "Visera curva")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.inventario)

        contenedorSelector = findViewById(R.id.contenedorSelector)
        ivCategoria = findViewById(R.id.ivCategoriaSeleccionada)
        tvCategoria = findViewById(R.id.tvCategoriaSeleccionada)
        tablaInventario = findViewById(R.id.tablaInventario)
        val ivFlecha = findViewById<ImageView>(R.id.ivFlechaSelector)
        val btnHome = findViewById<ImageView>(R.id.btnHome)

        btnHome.setOnClickListener {
            startActivity(Intent(this, InicioActivity::class.java))
            finish()
        }

        // Llena la tabla inicial con Camisas al abrir la pantalla
        actualizarTabla("Camisas")

        // Despliega el menú debajo del selector
        val abrirMenuCategorias = View.OnClickListener {
            val popup = PopupMenu(this, contenedorSelector)
            categorias.forEachIndexed { index, nombreCategoria ->
                popup.menu.add(0, index, index, nombreCategoria)
            }

            popup.setOnMenuItemClickListener { item ->
                val categoriaElegida = categorias[item.itemId]
                tvCategoria.text = categoriaElegida

                when (categoriaElegida) {
                    "Camisas" -> ivCategoria.setImageResource(R.drawable.ic_camisa)
                    "Pantalones" -> ivCategoria.setImageResource(R.drawable.ic_pantalon)
                    "Tenis" -> ivCategoria.setImageResource(R.drawable.ic_tenis)
                    "Gorras" -> ivCategoria.setImageResource(R.drawable.ic_gorra)
                }

                actualizarTabla(categoriaElegida)
                true
            }
            popup.show()
        }

        contenedorSelector.setOnClickListener(abrirMenuCategorias)
        tvCategoria.setOnClickListener(abrirMenuCategorias)
        ivCategoria.setOnClickListener(abrirMenuCategorias)
        ivFlecha.setOnClickListener(abrirMenuCategorias)
    }

    private fun actualizarTabla(categoria: String) {
        if (tablaInventario.childCount > 1) {
            tablaInventario.removeViews(1, tablaInventario.childCount - 1)
        }

        val filtrados = listaProductosPrueba.filter { it.categoria == categoria }

        for (producto in filtrados) {
            val fila = TableRow(this)
            fila.addView(crearCelda(producto.nombre, 110))
            fila.addView(crearCelda(producto.precio, 85))
            fila.addView(crearCelda(producto.stock, 75))
            fila.addView(crearCelda(producto.color, 90))
            fila.addView(crearCelda(producto.talla, 90))
            fila.addView(crearCelda(producto.descripcion, 160))
            tablaInventario.addView(fila)
        }
    }

    private fun crearCelda(texto: String, anchoDp: Int): TextView {
        val tv = TextView(this)
        tv.layoutParams = TableRow.LayoutParams(dpToPx(anchoDp), dpToPx(48))
        tv.text = texto
        tv.setTextColor(Color.parseColor("#0F172A"))
        tv.gravity = Gravity.CENTER
        tv.setPadding(dpToPx(6), 0, dpToPx(6), 0)
        tv.setBackgroundResource(R.drawable.bg_celda_tabla)
        return tv
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}