package com.example.storyinventory.modelo.BD

import com.example.storyinventory.modelo.Producto
import android.content.Context
import android.database.Cursor
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.COL_CATEGORIA
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.COL_COLOR
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.COL_DESCRIPCION
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.COL_ID
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.COL_NOMBRE
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.COL_PRECIO
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.COL_STOCK
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.COL_TALLA
import com.example.storyinventory.modelo.BD.BaseDatos.Companion.TABLA_PRODUCTOS

// todas las consultas sql de la tabla productos
class ProductoDao(context: Context) {

    private val baseDatos = BaseDatos.obtener(context)

    // busca productos por categoria y por nombre
    // categoria null = todas las categorias, texto vacio = sin filtrar por nombre
    fun buscar(categoria: String?, texto: String = ""): List<Producto> {
        val condiciones = mutableListOf<String>()
        val argumentos = mutableListOf<String>()

        if (categoria != null) {
            condiciones.add("$COL_CATEGORIA = ?")
            argumentos.add(categoria)
        }
        if (texto.isNotBlank()) {
            condiciones.add("$COL_NOMBRE LIKE ?")
            argumentos.add("%${texto.trim()}%")
        }

        val where = if (condiciones.isEmpty()) "" else "WHERE " + condiciones.joinToString(" AND ")
        val sql = "SELECT * FROM $TABLA_PRODUCTOS $where ORDER BY $COL_CATEGORIA, $COL_NOMBRE COLLATE NOCASE"

        return baseDatos.readableDatabase.rawQuery(sql, argumentos.toTypedArray()).use { cursor ->
            val lista = mutableListOf<Producto>()
            while (cursor.moveToNext()) lista.add(leerProducto(cursor))
            lista
        }
    }

    // regresa un producto por su id o null si no existe
    fun obtenerPorId(id: Int): Producto? =
        baseDatos.readableDatabase.rawQuery(
            "SELECT * FROM $TABLA_PRODUCTOS WHERE $COL_ID = ?",
            arrayOf(id.toString())
        ).use { cursor -> if (cursor.moveToFirst()) leerProducto(cursor) else null }

    // revisa si ya hay otro producto con el mismo nombre en la misma categoria
    // el id ignorado sirve para no compararse consigo mismo al editar
    fun existeNombre(categoria: String, nombre: String, idIgnorado: Int): Boolean =
        baseDatos.readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLA_PRODUCTOS WHERE $COL_CATEGORIA = ? AND $COL_NOMBRE = ? COLLATE NOCASE AND $COL_ID != ?",
            arrayOf(categoria, nombre.trim(), idIgnorado.toString())
        ).use { it.moveToFirst() }

    // inserta un producto nuevo y regresa su id (-1 si fallo)
    fun insertar(producto: Producto): Long =
        baseDatos.writableDatabase.insert(TABLA_PRODUCTOS, null, baseDatos.valoresDeProducto(producto))

    // actualiza un producto existente y regresa cuantas filas cambiaron
    fun actualizar(producto: Producto): Int =
        baseDatos.writableDatabase.update(
            TABLA_PRODUCTOS,
            baseDatos.valoresDeProducto(producto),
            "$COL_ID = ?",
            arrayOf(producto.id.toString())
        )

    // elimina un producto por su id y regresa cuantas filas se borraron
    fun eliminar(id: Int): Int =
        baseDatos.writableDatabase.delete(TABLA_PRODUCTOS, "$COL_ID = ?", arrayOf(id.toString()))

    // convierte la fila actual del cursor en un objeto producto
    private fun leerProducto(cursor: Cursor) = Producto(
        id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
        categoria = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORIA)),
        nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)),
        precio = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRECIO)),
        stock = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STOCK)),
        color = cursor.getString(cursor.getColumnIndexOrThrow(COL_COLOR)) ?: "",
        talla = cursor.getString(cursor.getColumnIndexOrThrow(COL_TALLA)) ?: "",
        descripcion = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPCION)) ?: ""
    )
}
