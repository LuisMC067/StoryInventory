package com.example.storyinventory.vista

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.storyinventory.R
import com.example.storyinventory.database.InventarioDatabaseHelper
import com.example.storyinventory.modelo.Producto

class AgregarProductoActivity : AppCompatActivity() {

    private lateinit var spinnerTipo: Spinner
    private lateinit var etNombre: EditText
    private lateinit var etPrecio: EditText
    private lateinit var etStock: EditText
    private lateinit var etColor: EditText
    private lateinit var spinnerTalla: Spinner
    private lateinit var etDescripcion: EditText
    private lateinit var dbHelper: InventarioDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.agregar_producto)

        // botón flotante de menú abajo a la derecha
        MenuFlotante.configurar(this)

        // inicializamos la conexion con la base de datos sqlite
        dbHelper = InventarioDatabaseHelper(this)

        // enlazamos los componentes de la interfaz xml
        spinnerTipo = findViewById(R.id.spinnerTipoProducto)
        etNombre = findViewById(R.id.etNombre)
        etPrecio = findViewById(R.id.etPrecio)
        etStock = findViewById(R.id.etStock)
        etColor = findViewById(R.id.etColor)
        spinnerTalla = findViewById(R.id.spinnerTalla)
        etDescripcion = findViewById(R.id.etDescripcion)

        val btnGuardar = findViewById<LinearLayout>(R.id.btnGuardar)
        val btnCancelar = findViewById<LinearLayout>(R.id.btnCancelar)
        val btnHome = findViewById<ImageView>(R.id.btnHome)

        // configuramos las opciones del selector de categoria
        // definimos las categorias y sus respectivos iconos
        val categorias = arrayOf("Camisas", "Pantalones", "Tenis", "Gorras")
        val iconosCategorias = intArrayOf(
            R.drawable.ic_camisa,
            R.drawable.ic_pantalon,
            R.drawable.ic_tenis,
            R.drawable.ic_gorra
        )

        // adaptador personalizado para mostrar icono y texto en el selector de categoria
        val adapterCategorias = object : ArrayAdapter<String>(this, 0, categorias) {
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                return crearFilaCategoria(position, false)
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                return crearFilaCategoria(position, true)
            }

            // metodo auxiliar para construir cada fila con su icono de 24dp y su nombre
            private fun crearFilaCategoria(position: Int, esDesplegable: Boolean): View {
                val densidad = resources.displayMetrics.density
                val paddingH = (if (esDesplegable) 16 * densidad else 4 * densidad).toInt()
                val paddingV = (if (esDesplegable) 12 * densidad else 8 * densidad).toInt()

                val fila = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    setPadding(paddingH, paddingV, paddingH, paddingV)
                }

                val icono = ImageView(context).apply {
                    layoutParams = LinearLayout.LayoutParams((24 * densidad).toInt(), (24 * densidad).toInt()).apply {
                        marginEnd = (12 * densidad).toInt()
                    }
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setImageResource(iconosCategorias[position])
                }

                val texto = android.widget.TextView(context).apply {
                    text = categorias[position]
                    textSize = 16f
                    setTextColor(android.graphics.Color.parseColor("#0F172A"))
                }

                fila.addView(icono)
                fila.addView(texto)
                return fila
            }
        }
        spinnerTipo.adapter = adapterCategorias

        // cambiamos las opciones de talla automaticamente segun el tipo de prenda elegida
        spinnerTipo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val tallas = when (categorias[position]) {
                    "Camisas" -> arrayOf("Chica", "Mediana", "Grande", "Extra Grande")
                    "Pantalones" -> arrayOf("28", "30", "32", "34", "36")
                    "Tenis" -> arrayOf("25", "25.5", "26", "26.5", "27", "27.5", "28")
                    "Gorras" -> arrayOf("Unitalla")
                    else -> arrayOf("Unitalla")
                }
                val adapterTallas = ArrayAdapter(this@AgregarProductoActivity, android.R.layout.simple_spinner_dropdown_item, tallas)
                spinnerTalla.adapter = adapterTallas
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // accion del boton verde para validar y guardar el producto en sqlite
        btnGuardar.setOnClickListener {
            guardarProducto()
        }

        // accion del boton cancelar para regresar sin guardar cambios
        btnCancelar.setOnClickListener {
            finish()
        }

        // accion del icono casita para cerrar esta pantalla y regresar
        btnHome.setOnClickListener {
            finish()
        }
    }

    // metodo que valida los campos e inserta el registro en la base de datos
    private fun guardarProducto() {
        val categoria = spinnerTipo.selectedItem.toString()
        val nombre = etNombre.text.toString().trim()
        val precioTexto = etPrecio.text.toString().trim()
        val stock = etStock.text.toString().trim()
        val color = etColor.text.toString().trim()
        val talla = spinnerTalla.selectedItem.toString()
        val descripcion = etDescripcion.text.toString().trim()

        // validamos que no existan campos vacios obligatorios
        if (nombre.isEmpty() || precioTexto.isEmpty() || stock.isEmpty() || color.isEmpty()) {
            Toast.makeText(this, "Por favor llena todos los campos obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        // agregamos el signo de pesos si el usuario solo escribio numeros
        val precioFormateado = if (precioTexto.startsWith("$")) precioTexto else "$$precioTexto"
        val descFinal = if (descripcion.isEmpty()) "Sin descripcion" else descripcion

        // creamos el objeto producto con los datos capturados
        val nuevoProducto = Producto(
            categoria = categoria,
            nombre = nombre,
            precio = precioFormateado,
            stock = stock,
            color = color,
            talla = talla,
            descripcion = descFinal
        )

        // insertamos en sqlite y verificamos el resultado
        val idInsertado = dbHelper.insertarProducto(nuevoProducto)
        if (idInsertado > 0) {
            Toast.makeText(this, "Producto agregado correctamente", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Error al guardar el producto", Toast.LENGTH_SHORT).show()
        }
    }
}