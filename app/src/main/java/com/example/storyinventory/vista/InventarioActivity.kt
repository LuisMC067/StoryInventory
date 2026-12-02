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
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.storyinventory.R
import com.example.storyinventory.database.InventarioDatabaseHelper
import com.example.storyinventory.modelo.Producto
import androidx.appcompat.app.AlertDialog

class InventarioActivity : AppCompatActivity() {

    private lateinit var contenedorSelector: LinearLayout
    private lateinit var ivCategoria: ImageView
    private lateinit var tvCategoria: TextView
    private lateinit var tablaInventario: TableLayout
    private lateinit var btnEditarInventario: LinearLayout
    private lateinit var btnEliminarInventario: LinearLayout

    // declaramos la instancia de nuestra base de datos sqlite
    private lateinit var dbHelper: InventarioDatabaseHelper

    // variables para controlar la fila y el producto seleccionado en la tabla
    private var productoSeleccionado: Producto? = null
    private var filaSeleccionada: TableRow? = null

    private val categorias = listOf("Camisas", "Pantalones", "Tenis", "Gorras")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.inventario)

        // botón flotante de menú abajo a la derecha
        MenuFlotante.configurar(this)

        // inicializamos el helper de la base de datos
        dbHelper = InventarioDatabaseHelper(this)

        contenedorSelector = findViewById(R.id.contenedorSelector)
        ivCategoria = findViewById(R.id.ivCategoriaSeleccionada)
        tvCategoria = findViewById(R.id.tvCategoriaSeleccionada)
        tablaInventario = findViewById(R.id.tablaInventario)
        btnEditarInventario = findViewById(R.id.btnEditarInventario)
        btnEliminarInventario = findViewById(R.id.btnCancelarInventario)

        val ivFlecha = findViewById<ImageView>(R.id.ivFlechaSelector)
        val btnHome = findViewById<ImageView>(R.id.btnHome)

        // al iniciar no hay ninguna fila seleccionada, asi que los botones inician apagados
        actualizarEstadoBotonesAccion()

        // boton para regresar a la pantalla de inicio
        btnHome.setOnClickListener {
            startActivity(Intent(this, InicioActivity::class.java))
            finish()
        }

        // boton verde agregar para abrir el formulario de nuevo producto
        val btnAgregar = findViewById<LinearLayout>(R.id.btnGuardarInventario)
        btnAgregar.setOnClickListener {
            startActivity(Intent(this, AgregarProductoActivity::class.java))
        }

        // boton amarillo editar para abrir la vista de edicion con los datos de la fila elegida
        btnEditarInventario.setOnClickListener {
            val producto = productoSeleccionado
            if (producto == null) {
                Toast.makeText(this, "Selecciona una fila de la tabla para editar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, EditarProductoActivity::class.java).apply {
                putExtra("producto_id", producto.id)
                putExtra("producto_categoria", producto.categoria)
                putExtra("producto_nombre", producto.nombre)
                putExtra("producto_precio", producto.precio)
                putExtra("producto_stock", producto.stock)
                putExtra("producto_color", producto.color)
                putExtra("producto_talla", producto.talla)
                putExtra("producto_descripcion", producto.descripcion)
            }
            startActivity(intent)
        }

        // boton rojo eliminar: pide confirmacion antes de borrar el producto de sqlite
        btnEliminarInventario.setOnClickListener {
            val producto = productoSeleccionado
            if (producto == null) {
                Toast.makeText(this, "Selecciona una fila de la tabla para eliminar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // mostramos cuadro de confirmacion para evitar borrados por error
            AlertDialog.Builder(this)
                .setTitle("Eliminar producto")
                .setMessage("¿Estas seguro de eliminar \"${producto.nombre}\"?")
                .setPositiveButton("Eliminar") { _, _ ->
                    val resultado = dbHelper.eliminarProducto(producto.id)
                    if (resultado > 0) {
                        Toast.makeText(this, "Producto eliminado correctamente", Toast.LENGTH_SHORT).show()
                        val categoriaActual = tvCategoria.text.toString()
                        actualizarTablaDesdeDb(categoriaActual)
                    } else {
                        Toast.makeText(this, "No se pudo eliminar el producto", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        // configuramos el menu desplegable con icono de tamano controlado y texto alineado
        val abrirMenuCategorias = View.OnClickListener {
            val items = arrayOf("Camisas", "Pantalones", "Tenis", "Gorras")
            val iconos = intArrayOf(
                R.drawable.ic_camisa,
                R.drawable.ic_pantalon,
                R.drawable.ic_tenis,
                R.drawable.ic_gorra
            )

            // creamos un adaptador personalizado armando una fila con imagen y texto
            val adapter = object : android.widget.ArrayAdapter<String>(this, 0, items) {
                override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                    // creamos un contenedor horizontal para alinear el icono y el nombre
                    val filaMenu = LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12))
                    }

                    // creamos la imagen con un tamano fijo de 24dp para evitar que se desborde
                    val iconoView = ImageView(context).apply {
                        layoutParams = LinearLayout.LayoutParams(dpToPx(24), dpToPx(24)).apply {
                            marginEnd = dpToPx(14)
                        }
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        setImageResource(iconos[position])
                    }

                    // creamos el texto con el nombre de la categoria
                    val textoView = TextView(context).apply {
                        text = items[position]
                        textSize = 16f
                        setTextColor(Color.parseColor("#0F172A"))
                    }

                    // agregamos el icono y el texto dentro de la fila del menu
                    filaMenu.addView(iconoView)
                    filaMenu.addView(textoView)
                    return filaMenu
                }
            }

            // configuramos la ventana desplegable ajustada al ancho del selector
            val listPopupWindow = android.widget.ListPopupWindow(this)
            listPopupWindow.setAdapter(adapter)
            listPopupWindow.anchorView = contenedorSelector
            listPopupWindow.width = contenedorSelector.width
            listPopupWindow.isModal = true

            // accion al elegir una categoria de la lista
            listPopupWindow.setOnItemClickListener { _, _, position, _ ->
                val categoriaElegida = items[position]
                tvCategoria.text = categoriaElegida

                // actualizamos el icono principal del recuadro superior
                ivCategoria.setImageResource(iconos[position])

                // consultamos sqlite para cargar los productos de la categoria elegida
                actualizarTablaDesdeDb(categoriaElegida)
                listPopupWindow.dismiss()
            }
            listPopupWindow.show()
        }

        // asignamos el evento de clic a todo el contenedor y sus elementos internos
        contenedorSelector.setOnClickListener(abrirMenuCategorias)
        tvCategoria.setOnClickListener(abrirMenuCategorias)
        ivCategoria.setOnClickListener(abrirMenuCategorias)
        ivFlecha.setOnClickListener(abrirMenuCategorias)
    }

    // metodo para consultar sqlite y dibujar las filas dinamicamente en la tabla
    private fun actualizarTablaDesdeDb(categoria: String) {
        // limpiamos cualquier seleccion previa antes de volver a dibujar las filas
        limpiarSeleccionFila()

        // limpiamos las filas anteriores de la tabla (dejando intactos los encabezados)
        if (tablaInventario.childCount > 1) {
            tablaInventario.removeViews(1, tablaInventario.childCount - 1)
        }

        // obtenemos la lista directamente desde la base de datos local
        val listaProductos = dbHelper.obtenerProductosPorCategoria(categoria)

        // recorremos cada producto para agregarlo como fila en la interfaz
        for (producto in listaProductos) {
            // desactivamos la alineacion por linea base para evitar saltos verticales entre celdas
            val fila = TableRow(this).apply {
                isBaselineAligned = false
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    alternarSeleccionFila(this, producto)
                }
            }
            fila.addView(crearCelda(producto.nombre, 110))
            fila.addView(crearCelda(producto.precio, 85))
            fila.addView(crearCelda(producto.stock, 75))
            fila.addView(crearCelda(producto.color, 90))
            fila.addView(crearCelda(producto.talla, 90))
            fila.addView(crearCelda(producto.descripcion, 160))
            tablaInventario.addView(fila)
        }
    }

    // limpia la seleccion actual y apaga visualmente los botones editar y eliminar
    private fun limpiarSeleccionFila() {
        filaSeleccionada?.let { filaAnterior ->
            aplicarEstiloFila(filaAnterior, seleccionada = false)
        }
        filaSeleccionada = null
        productoSeleccionado = null
        actualizarEstadoBotonesAccion()
    }

    // si toca la misma fila se desmarca, si toca otra distinta cambia la seleccion
    private fun alternarSeleccionFila(fila: TableRow, producto: Producto) {
        if (filaSeleccionada == fila) {
            limpiarSeleccionFila()
            return
        }

        filaSeleccionada?.let { filaAnterior ->
            aplicarEstiloFila(filaAnterior, seleccionada = false)
        }

        filaSeleccionada = fila
        productoSeleccionado = producto
        aplicarEstiloFila(fila, seleccionada = true)
        actualizarEstadoBotonesAccion()
    }

    // pinta la fila seleccionada en negro fuerte con texto blanco o restaura su borde normal
    private fun aplicarEstiloFila(fila: TableRow, seleccionada: Boolean) {
        val fondoFila = if (seleccionada) Color.parseColor("#0F172A") else Color.TRANSPARENT
        val colorTexto = if (seleccionada) Color.WHITE else Color.parseColor("#0F172A")

        fila.setBackgroundColor(fondoFila)
        for (i in 0 until fila.childCount) {
            val celda = fila.getChildAt(i)
            if (celda is TextView) {
                celda.setTextColor(colorTexto)
                if (seleccionada) {
                    celda.setBackgroundColor(Color.parseColor("#0F172A"))
                } else {
                    celda.setBackgroundResource(R.drawable.bg_celda_tabla)
                }
            }
        }
    }

    // apaga en gris (opacidad reducida) los botones cuando no hay ninguna fila seleccionada
    private fun actualizarEstadoBotonesAccion() {
        val haySeleccion = productoSeleccionado != null
        val alphaBoton = if (haySeleccion) 1f else 0.4f

        btnEditarInventario.alpha = alphaBoton
        btnEliminarInventario.alpha = alphaBoton
    }

    // metodo auxiliar para dar formato y diseno visual a cada celda de la tabla
    private fun crearCelda(texto: String, anchoDp: Int): TextView {
        val tv = TextView(this)
        // usamos match_parent en el alto para que todas las celdas de la fila crezcan parejas
        tv.layoutParams = TableRow.LayoutParams(dpToPx(anchoDp), TableRow.LayoutParams.MATCH_PARENT)
        // altura minima de 48dp cuando el texto es corto
        tv.minHeight = dpToPx(48)
        tv.text = texto
        tv.setTextColor(Color.parseColor("#0F172A"))
        tv.gravity = Gravity.CENTER
        // espacio interno arriba y abajo para que el texto largo no toque los bordes
        tv.setPadding(dpToPx(6), dpToPx(8), dpToPx(6), dpToPx(8))
        tv.setBackgroundResource(R.drawable.bg_celda_tabla)
        return tv
    }

    // se ejecuta al volver a esta pantalla para refrescar la tabla con los nuevos registros
    override fun onResume() {
        super.onResume()
        val categoriaActual = tvCategoria.text.toString()
        if (categoriaActual.isNotEmpty()) {
            actualizarTablaDesdeDb(categoriaActual)
        }
    }

    // convierte valores en dp a pixeles fisicos de la pantalla del dispositivo
    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}