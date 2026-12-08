package com.example.storyinventory.controlador

import android.content.Context
import androidx.annotation.StringRes
import com.example.storyinventory.R
import com.example.storyinventory.modelo.Categoria
import com.example.storyinventory.modelo.Producto
import com.example.storyinventory.modelo.BD.ProductoDao

// une las vistas con la base de datos de productos
// aqui van las reglas del negocio (nombres repetidos, stock bajo, resumenes)
class ProductoController(context: Context) {

    companion object {
        // a partir de esta cantidad o menos se considera que hay poco stock
        const val STOCK_BAJO = 5
    }

    // resumen que se muestra en cada tarjeta de la pantalla de inicio
    data class ResumenCategoria(
        val categoria: Categoria,
        val cantidadProductos: Int,
        val stockTotal: Int,
        val productosConStockBajo: Int
    )

    private val dao = ProductoDao(context)

    // categoria null = todas
    fun buscar(categoria: Categoria?, texto: String = ""): List<Producto> =
        dao.buscar(categoria?.nombre, texto)

    fun obtenerPorId(id: Int): Producto? = dao.obtenerPorId(id)

    // guarda un producto nuevo (id 0) o actualiza uno existente
    // regresa null si todo salio bien, o el id del mensaje de error
    @StringRes
    fun guardar(producto: Producto): Int? {
        if (dao.existeNombre(producto.categoria, producto.nombre, producto.id)) {
            return R.string.error_nombre_repetido
        }

        val guardado = if (producto.id == 0) {
            dao.insertar(producto) > 0
        } else {
            dao.actualizar(producto) > 0
        }
        return if (guardado) null else R.string.producto_error_guardar
    }

    fun eliminar(id: Int): Boolean = dao.eliminar(id) > 0

    fun tieneStockBajo(producto: Producto): Boolean = producto.stock <= STOCK_BAJO

    // arma el resumen de cada categoria para la pantalla de inicio
    fun resumenPorCategoria(): List<ResumenCategoria> {
        val todos = dao.buscar(null)
        return Categoria.entries.map { categoria ->
            val productos = todos.filter { it.categoria == categoria.nombre }
            ResumenCategoria(
                categoria = categoria,
                cantidadProductos = productos.size,
                stockTotal = productos.sumOf { it.stock },
                productosConStockBajo = productos.count { tieneStockBajo(it) }
            )
        }
    }

    // suma precio por stock de todos los productos
    fun valorTotalInventario(): Double = dao.buscar(null).sumOf { it.precio * it.stock }
}
