package com.example.storyinventory.vista

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.storyinventory.R
import com.example.storyinventory.controlador.Formato
import com.example.storyinventory.controlador.ProductoController
import com.example.storyinventory.controlador.Validaciones
import com.example.storyinventory.modelo.Categoria
import com.example.storyinventory.modelo.Producto

// formulario para agregar un producto nuevo o editar uno existente
// si recibe el id de un producto funciona en modo editar, si no en modo agregar
class FormularioProductoActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PRODUCTO_ID = "producto_id"
        const val EXTRA_CATEGORIA = "categoria"
    }

    private lateinit var productoController: ProductoController

    private lateinit var spinnerCategoria: Spinner
    private lateinit var etNombre: EditText
    private lateinit var etPrecio: EditText
    private lateinit var etStock: EditText
    private lateinit var etColor: EditText
    private lateinit var spinnerTalla: Spinner
    private lateinit var etDescripcion: EditText

    private val categorias = Categoria.entries

    // producto que se esta editando (null = producto nuevo)
    private var productoEditado: Producto? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.formulario_producto)
        MenuFlotante.configurar(this)

        productoController = ProductoController(this)

        spinnerCategoria = findViewById(R.id.spinnerCategoria)
        etNombre = findViewById(R.id.etNombre)
        etPrecio = findViewById(R.id.etPrecio)
        etStock = findViewById(R.id.etStock)
        etColor = findViewById(R.id.etColor)
        spinnerTalla = findViewById(R.id.spinnerTalla)
        etDescripcion = findViewById(R.id.etDescripcion)

        // si nos mandaron un id buscamos el producto en la base de datos
        val id = intent.getIntExtra(EXTRA_PRODUCTO_ID, 0)
        if (id > 0) {
            productoEditado = productoController.obtenerPorId(id)
            if (productoEditado == null) {
                Pantalla.mensaje(this, R.string.producto_no_encontrado)
                finish()
                return
            }
        }

        configurarTitulo()
        configurarSelectores()
        llenarCampos()

        findViewById<View>(R.id.btnGuardar).setOnClickListener { guardar() }
        findViewById<View>(R.id.btnCancelar).setOnClickListener { finish() }
    }

    // titulo verde para agregar y amarillo para editar
    private fun configurarTitulo() {
        val tvTitulo = findViewById<TextView>(R.id.tvTituloFormulario)
        if (productoEditado == null) {
            tvTitulo.setText(R.string.form_agregar_titulo)
            tvTitulo.setTextColor(ContextCompat.getColor(this, R.color.verde))
        } else {
            tvTitulo.setText(R.string.form_editar_titulo)
            tvTitulo.setTextColor(ContextCompat.getColor(this, R.color.amarillo_oscuro))
        }
    }

    private fun configurarSelectores() {
        spinnerCategoria.adapter = CategoriaAdapter(this, CategoriaAdapter.soloCategorias())

        // las tallas cambian segun la categoria elegida
        spinnerCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val tallaAnterior = spinnerTalla.selectedItem?.toString() ?: productoEditado?.talla
                cargarTallas(categorias[position], tallaAnterior)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // llena el selector de tallas y deja elegida la talla indicada si existe
    private fun cargarTallas(categoria: Categoria, tallaElegida: String?) {
        val tallas = categoria.tallas
        spinnerTalla.adapter = ArrayAdapter(this, R.layout.item_talla, tallas).apply {
            setDropDownViewResource(R.layout.item_talla_desplegada)
        }
        val indice = tallas.indexOfFirst { it.equals(tallaElegida, ignoreCase = true) }
        if (indice >= 0) spinnerTalla.setSelection(indice)
    }

    // pone en las cajas los datos del producto (o la categoria sugerida si es nuevo)
    private fun llenarCampos() {
        val producto = productoEditado
        val categoria = Categoria.desdeNombre(producto?.categoria ?: intent.getStringExtra(EXTRA_CATEGORIA))
        spinnerCategoria.setSelection(categorias.indexOf(categoria))
        cargarTallas(categoria, producto?.talla)

        if (producto != null) {
            etNombre.setText(producto.nombre)
            etPrecio.setText(Formato.precioParaEditar(producto.precio))
            etStock.setText(producto.stock.toString())
            etColor.setText(producto.color)
            etDescripcion.setText(producto.descripcion)
        }
    }

    // revisa los datos y guarda el producto en la base de datos
    private fun guardar() {
        val nombre = etNombre.text.toString().trim()
        val precioTexto = etPrecio.text.toString()
        val stockTexto = etStock.text.toString()
        val color = etColor.text.toString().trim()
        val descripcion = etDescripcion.text.toString().trim()

        val datosCorrectos = Pantalla.validarCampos(
            etNombre to Validaciones.errorNombre(nombre),
            etPrecio to Validaciones.errorPrecio(precioTexto),
            etStock to Validaciones.errorStock(stockTexto),
            etColor to Validaciones.errorColor(color)
        )
        if (!datosCorrectos) return

        val producto = Producto(
            id = productoEditado?.id ?: 0,
            categoria = categorias[spinnerCategoria.selectedItemPosition].nombre,
            nombre = nombre,
            precio = Validaciones.leerPrecio(precioTexto) ?: 0.0,
            stock = Validaciones.leerStock(stockTexto) ?: 0,
            color = color,
            talla = spinnerTalla.selectedItem?.toString() ?: "",
            descripcion = descripcion.ifEmpty { getString(R.string.sin_descripcion) }
        )

        val error = productoController.guardar(producto)
        if (error != null) {
            // si el nombre esta repetido marcamos la caja del nombre
            if (error == R.string.error_nombre_repetido) etNombre.error = getString(error)
            Pantalla.mensaje(this, error)
            return
        }

        Pantalla.mensaje(this, if (productoEditado == null) R.string.producto_agregado else R.string.producto_actualizado)
        finish()
    }
}
