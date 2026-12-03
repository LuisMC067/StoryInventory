package com.example.storyinventory.vista

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListPopupWindow
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import com.example.storyinventory.R
import com.example.storyinventory.controlador.Formato
import com.example.storyinventory.controlador.ProductoController
import com.example.storyinventory.modelo.Categoria
import com.example.storyinventory.modelo.Producto

// pantalla con la tabla de productos: buscar, filtrar, agregar, editar y eliminar
class InventarioActivity : AppCompatActivity() {

    companion object {
        // dato opcional para abrir la pantalla con una categoria ya elegida
        const val EXTRA_CATEGORIA = "categoria"
    }

    // columnas de la tabla: titulo y ancho en dp
    private val columnas = listOf(
        R.string.col_nombre to 120,
        R.string.col_precio to 95,
        R.string.col_stock to 70,
        R.string.col_color to 90,
        R.string.col_talla to 90,
        R.string.col_descripcion to 160
    )

    private lateinit var productoController: ProductoController

    private lateinit var contenedorSelector: LinearLayout
    private lateinit var ivCategoria: ImageView
    private lateinit var tvCategoria: TextView
    private lateinit var etBuscar: EditText
    private lateinit var tablaInventario: TableLayout
    private lateinit var tvSinProductos: TextView
    private lateinit var btnEditar: View
    private lateinit var btnEliminar: View

    // categoria que se esta mostrando (null = todas)
    private var categoriaActual: Categoria? = null

    // producto y fila que la persona toco en la tabla
    private var productoSeleccionado: Producto? = null
    private var filaSeleccionada: TableRow? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.inventario)
        MenuFlotante.configurar(this)

        productoController = ProductoController(this)

        contenedorSelector = findViewById(R.id.contenedorSelector)
        ivCategoria = findViewById(R.id.ivCategoriaSeleccionada)
        tvCategoria = findViewById(R.id.tvCategoriaSeleccionada)
        etBuscar = findViewById(R.id.etBuscar)
        tablaInventario = findViewById(R.id.tablaInventario)
        tvSinProductos = findViewById(R.id.tvSinProductos)
        btnEditar = findViewById(R.id.btnEditarInventario)
        btnEliminar = findViewById(R.id.btnEliminarInventario)

        crearEncabezadoTabla()
        configurarBotones()

        // al tocar el selector se abre la lista de categorias
        contenedorSelector.setOnClickListener { mostrarListaCategorias() }

        // cada vez que se escribe en el buscador se filtra la tabla
        etBuscar.doAfterTextChanged { cargarTabla() }

        // si venimos desde una tarjeta del inicio mostramos esa categoria
        elegirCategoria(leerCategoriaDelIntent(intent) ?: Categoria.CAMISAS)
    }

    // si la pantalla ya estaba abierta y la vuelven a llamar desde el inicio
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        leerCategoriaDelIntent(intent)?.let { elegirCategoria(it) }
    }

    // al regresar de agregar o editar recargamos la tabla para ver los cambios
    override fun onResume() {
        super.onResume()
        cargarTabla()
    }

    private fun leerCategoriaDelIntent(intent: Intent): Categoria? =
        intent.getStringExtra(EXTRA_CATEGORIA)?.let { Categoria.desdeNombre(it) }

    // ---------- botones ----------

    private fun configurarBotones() {
        // agregar: abre el formulario vacio con la categoria actual ya elegida
        findViewById<View>(R.id.btnAgregarInventario).setOnClickListener {
            val intent = Intent(this, FormularioProductoActivity::class.java)
            categoriaActual?.let { intent.putExtra(FormularioProductoActivity.EXTRA_CATEGORIA, it.nombre) }
            startActivity(intent)
        }

        // editar: abre el formulario con el producto elegido
        btnEditar.setOnClickListener {
            val producto = productoSeleccionado
            if (producto == null) {
                Pantalla.mensaje(this, R.string.inventario_elige_editar)
                return@setOnClickListener
            }
            startActivity(
                Intent(this, FormularioProductoActivity::class.java)
                    .putExtra(FormularioProductoActivity.EXTRA_PRODUCTO_ID, producto.id)
            )
        }

        // eliminar: pide confirmacion antes de borrar
        btnEliminar.setOnClickListener {
            val producto = productoSeleccionado
            if (producto == null) {
                Pantalla.mensaje(this, R.string.inventario_elige_eliminar)
                return@setOnClickListener
            }
            confirmarEliminar(producto)
        }

        actualizarBotones()
    }

    private fun confirmarEliminar(producto: Producto) {
        AlertDialog.Builder(this)
            .setTitle(R.string.eliminar_titulo)
            .setMessage(getString(R.string.eliminar_mensaje, producto.nombre))
            .setPositiveButton(R.string.eliminar) { _, _ ->
                if (productoController.eliminar(producto.id)) {
                    Pantalla.mensaje(this, R.string.eliminado_ok)
                    cargarTabla()
                } else {
                    Pantalla.mensaje(this, R.string.eliminado_error)
                }
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    // editar y eliminar se ven apagados mientras no hay una fila elegida
    private fun actualizarBotones() {
        val alpha = if (productoSeleccionado != null) 1f else 0.4f
        btnEditar.alpha = alpha
        btnEliminar.alpha = alpha
    }

    // ---------- selector de categoria ----------

    private fun mostrarListaCategorias() {
        val opciones = CategoriaAdapter.conOpcionTodas(this)
        val lista = ListPopupWindow(this).apply {
            setAdapter(CategoriaAdapter(this@InventarioActivity, opciones))
            anchorView = contenedorSelector
            width = contenedorSelector.width
            isModal = true
        }
        lista.setOnItemClickListener { _, _, posicion, _ ->
            elegirCategoria(opciones[posicion].categoria)
            lista.dismiss()
        }
        lista.show()
    }

    // cambia el icono y el texto del selector y recarga la tabla
    private fun elegirCategoria(categoria: Categoria?) {
        categoriaActual = categoria
        if (categoria == null) {
            ivCategoria.setImageResource(R.drawable.ic_inventario)
            tvCategoria.setText(R.string.inventario_todas)
        } else {
            ivCategoria.setImageResource(categoria.icono)
            tvCategoria.text = categoria.nombre
        }
        cargarTabla()
    }

    // ---------- tabla ----------

    // fila de titulos (no se borra al recargar)
    private fun crearEncabezadoTabla() {
        val encabezado = TableRow(this).apply { isBaselineAligned = false }
        for ((titulo, ancho) in columnas) {
            encabezado.addView(crearCelda(getString(titulo), ancho).apply {
                setTypeface(typeface, Typeface.BOLD)
                setBackgroundResource(R.drawable.bg_celda_encabezado)
            })
        }
        tablaInventario.addView(encabezado)
    }

    // consulta la base de datos y dibuja una fila por producto
    private fun cargarTabla() {
        limpiarSeleccion()

        // borramos las filas viejas dejando solo el encabezado
        if (tablaInventario.childCount > 1) {
            tablaInventario.removeViews(1, tablaInventario.childCount - 1)
        }

        val productos = productoController.buscar(categoriaActual, etBuscar.text.toString())
        tvSinProductos.visibility = if (productos.isEmpty()) View.VISIBLE else View.GONE

        for (producto in productos) {
            val valores = listOf(
                producto.nombre,
                Formato.precio(producto.precio),
                producto.stock.toString(),
                producto.color,
                producto.talla,
                producto.descripcion
            )

            val fila = TableRow(this).apply {
                isBaselineAligned = false
                isClickable = true
                isFocusable = true
                setOnClickListener { alternarSeleccion(this, producto) }
            }
            valores.forEachIndexed { i, texto -> fila.addView(crearCelda(texto, columnas[i].second)) }
            tablaInventario.addView(fila)
            pintarFila(fila, producto, seleccionada = false)
        }
    }

    // crea una celda de la tabla con su ancho fijo
    private fun crearCelda(texto: String, anchoDp: Int) = TextView(this).apply {
        layoutParams = TableRow.LayoutParams(Pantalla.dp(context, anchoDp), TableRow.LayoutParams.MATCH_PARENT)
        minHeight = Pantalla.dp(context, 48)
        gravity = Gravity.CENTER
        setPadding(Pantalla.dp(context, 6), Pantalla.dp(context, 8), Pantalla.dp(context, 6), Pantalla.dp(context, 8))
        setTextColor(ContextCompat.getColor(context, R.color.texto_principal))
        setBackgroundResource(R.drawable.bg_celda_tabla)
        this.text = texto
    }

    // ---------- seleccion de filas ----------

    // tocar la misma fila la desmarca, tocar otra cambia la seleccion
    private fun alternarSeleccion(fila: TableRow, producto: Producto) {
        if (filaSeleccionada == fila) {
            limpiarSeleccion()
            return
        }
        limpiarSeleccion()
        filaSeleccionada = fila
        productoSeleccionado = producto
        pintarFila(fila, producto, seleccionada = true)
        actualizarBotones()
    }

    private fun limpiarSeleccion() {
        val fila = filaSeleccionada
        val producto = productoSeleccionado
        if (fila != null && producto != null) pintarFila(fila, producto, seleccionada = false)
        filaSeleccionada = null
        productoSeleccionado = null
        actualizarBotones()
    }

    // fila elegida: fondo oscuro y texto blanco
    // fila normal: fondo blanco, y el stock en rojo si queda poco
    private fun pintarFila(fila: TableRow, producto: Producto, seleccionada: Boolean) {
        val colorTexto = ContextCompat.getColor(this, if (seleccionada) R.color.blanco else R.color.texto_principal)
        val colorStockBajo = ContextCompat.getColor(this, R.color.rojo)
        val indiceStock = columnas.indexOfFirst { it.first == R.string.col_stock }

        for (i in 0 until fila.childCount) {
            val celda = fila.getChildAt(i) as TextView
            if (seleccionada) {
                celda.setBackgroundColor(ContextCompat.getColor(this, R.color.texto_principal))
            } else {
                celda.setBackgroundResource(R.drawable.bg_celda_tabla)
            }

            val esStockBajo = i == indiceStock && productoController.tieneStockBajo(producto)
            celda.setTextColor(if (esStockBajo && !seleccionada) colorStockBajo else colorTexto)
            celda.setTypeface(null, if (esStockBajo) Typeface.BOLD else Typeface.NORMAL)
        }
    }
}
