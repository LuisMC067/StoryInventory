package com.example.storyinventory.vista

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.storyinventory.R
import com.example.storyinventory.database.InventarioDatabaseHelper
import com.example.storyinventory.modelo.Producto

class EditarProductoActivity : AppCompatActivity() {

    private lateinit var dbHelper: InventarioDatabaseHelper
    private var productoId: Int = -1
    private var tallaInicial: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.editar_producto)

        // botón flotante de menú abajo a la derecha
        MenuFlotante.configurar(this)

        dbHelper = InventarioDatabaseHelper(this)

        // recuperamos los datos enviados desde InventarioActivity
        productoId = intent.getIntExtra("producto_id", -1)
        val categoriaInicial = intent.getStringExtra("producto_categoria") ?: "Camisas"
        val nombreInicial = intent.getStringExtra("producto_nombre") ?: ""
        val precioInicial = intent.getStringExtra("producto_precio") ?: ""
        val stockInicial = intent.getStringExtra("producto_stock") ?: ""
        val colorInicial = intent.getStringExtra("producto_color") ?: ""
        tallaInicial = intent.getStringExtra("producto_talla") ?: ""
        val descripcionInicial = intent.getStringExtra("producto_descripcion") ?: ""

        val btnHome = findViewById<ImageView>(R.id.btnHome)
        val spinnerTipo = findViewById<Spinner>(R.id.spinnerTipoProducto)
        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etPrecio = findViewById<EditText>(R.id.etPrecio)
        val etStock = findViewById<EditText>(R.id.etStock)
        val etColor = findViewById<EditText>(R.id.etColor)
        val spinnerTalla = findViewById<Spinner>(R.id.spinnerTalla)
        val etDescripcion = findViewById<EditText>(R.id.etDescripcion)
        val btnGuardar = findViewById<LinearLayout>(R.id.btnGuardar)
        val btnCancelar = findViewById<LinearLayout>(R.id.btnCancelar)

        // boton home para volver al inicio
        btnHome.setOnClickListener {
            startActivity(Intent(this, InicioActivity::class.java))
            finish()
        }

        // configuramos categorias con iconos
        val categorias = arrayOf("Camisas", "Pantalones", "Tenis", "Gorras")
        val iconosCategorias = intArrayOf(
            R.drawable.ic_camisa,
            R.drawable.ic_pantalon,
            R.drawable.ic_tenis,
            R.drawable.ic_gorra
        )

        val adapterCategorias = object : ArrayAdapter<String>(this, 0, categorias) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                return crearFilaCategoria(position, false)
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                return crearFilaCategoria(position, true)
            }

            private fun crearFilaCategoria(position: Int, esDesplegable: Boolean): View {
                val densidad = resources.displayMetrics.density
                val paddingH = (if (esDesplegable) 16 * densidad else 4 * densidad).toInt()
                val paddingV = (if (esDesplegable) 12 * densidad else 8 * densidad).toInt()

                val fila = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(paddingH, paddingV, paddingH, paddingV)
                }

                val icono = ImageView(context).apply {
                    layoutParams = LinearLayout.LayoutParams((24 * densidad).toInt(), (24 * densidad).toInt()).apply {
                        marginEnd = (12 * densidad).toInt()
                    }
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setImageResource(iconosCategorias[position])
                }

                val texto = TextView(context).apply {
                    text = categorias[position]
                    textSize = 16f
                    setTextColor(Color.parseColor("#0F172A"))
                }

                fila.addView(icono)
                fila.addView(texto)
                return fila
            }
        }
        spinnerTipo.adapter = adapterCategorias

        // cargamos las tallas segun la categoria elegida y seleccionamos la talla actual
        spinnerTipo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val tallas = when (categorias[position]) {
                    "Camisas" -> arrayOf("Chica", "Mediana", "Grande", "Extra Grande")
                    "Pantalones" -> arrayOf("28", "30", "32", "34", "36")
                    "Tenis" -> arrayOf("25", "25.5", "26", "26.5", "27", "27.5", "28")
                    "Gorras" -> arrayOf("Unitalla")
                    else -> arrayOf("Unitalla")
                }
                val adapterTallas = ArrayAdapter(
                    this@EditarProductoActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    tallas
                )
                spinnerTalla.adapter = adapterTallas

                val indiceTalla = tallas.indexOfFirst { it.equals(tallaInicial, ignoreCase = true) }
                if (indiceTalla >= 0) {
                    spinnerTalla.setSelection(indiceTalla)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // precargamos los valores actuales del producto
        val indiceCategoria = categorias.indexOfFirst { it.equals(categoriaInicial, ignoreCase = true) }
        if (indiceCategoria >= 0) {
            spinnerTipo.setSelection(indiceCategoria)
        }
        etNombre.setText(nombreInicial)
        etPrecio.setText(precioInicial.removePrefix("$").trim())
        etStock.setText(stockInicial)
        etColor.setText(colorInicial)
        etDescripcion.setText(descripcionInicial)

        // guardamos los cambios en sqlite
        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val precioRaw = etPrecio.text.toString().trim()
            val stock = etStock.text.toString().trim()
            val color = etColor.text.toString().trim()
            val descripcion = etDescripcion.text.toString().trim()
            val categoriaElegida = categorias[spinnerTipo.selectedItemPosition]
            val tallaElegida = spinnerTalla.selectedItem?.toString() ?: ""

            if (nombre.isEmpty() || precioRaw.isEmpty() || stock.isEmpty() || color.isEmpty()) {
                Toast.makeText(this, "Completa nombre, precio, stock y color", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (productoId <= 0) {
                Toast.makeText(this, "No se encontro el ID del producto", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val precioFormateado = if (precioRaw.startsWith("$")) precioRaw else "$$precioRaw"

            val productoActualizado = Producto(
                id = productoId,
                categoria = categoriaElegida,
                nombre = nombre,
                precio = precioFormateado,
                stock = stock,
                color = color,
                talla = tallaElegida,
                descripcion = descripcion
            )

            val resultado = dbHelper.actualizarProducto(productoActualizado)
            if (resultado > 0) {
                Toast.makeText(this, "Producto actualizado correctamente", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "No se pudo actualizar el producto", Toast.LENGTH_SHORT).show()
            }
        }

        // cancelar regresa a la pantalla anterior sin guardar cambios
        btnCancelar.setOnClickListener {
            finish()
        }
    }
}