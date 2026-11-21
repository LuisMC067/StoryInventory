package com.example.storyinventory.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.storyinventory.modelo.Producto

// clase que administra la creacion y conexion con la base de datos local sqlite
class InventarioDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "story_inventory.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_PRODUCTOS = "productos"
        private const val COLUMN_ID = "id"
        private const val COLUMN_CATEGORIA = "categoria"
        private const val COLUMN_NOMBRE = "nombre"
        private const val COLUMN_PRECIO = "precio"
        private const val COLUMN_STOCK = "stock"
        private const val COLUMN_COLOR = "color"
        private const val COLUMN_TALLA = "talla"
        private const val COLUMN_DESCRIPCION = "descripcion"
    }

    // se ejecuta la primera vez que se crea la base de datos en el telefono
    override fun onCreate(db: SQLiteDatabase?) {
        // sentencia sql para crear la tabla de productos con sus campos
        val createTableQuery = ("CREATE TABLE $TABLE_PRODUCTOS ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_CATEGORIA TEXT, "
                + "$COLUMN_NOMBRE TEXT, "
                + "$COLUMN_PRECIO TEXT, "
                + "$COLUMN_STOCK TEXT, "
                + "$COLUMN_COLOR TEXT, "
                + "$COLUMN_TALLA TEXT, "
                + "$COLUMN_DESCRIPCION TEXT)")
        db?.execSQL(createTableQuery)

        // precargamos datos iniciales para que la tabla no abra vacia al instalar la app
        insertarProductoInicial(db, "Camisas", "Polo", "$230", "50", "Negro", "Grande", "Camisa con cuello")
        insertarProductoInicial(db, "Camisas", "Casual Manga Larga", "$320", "15", "Blanco", "Mediana", "Algodon ligero")
        insertarProductoInicial(db, "Pantalones", "Mezclilla Slim", "$450", "30", "Azul", "32", "Corte recto")
        insertarProductoInicial(db, "Pantalones", "Cargo Gabardina", "$490", "18", "Caqui", "34", "Bolsillos laterales")
        insertarProductoInicial(db, "Tenis", "Deportivo Urbano", "$850", "12", "Blanco", "27", "Suela antiderrapante")
        insertarProductoInicial(db, "Tenis", "Running Pro", "$1,100", "8", "Negro/Rojo", "26.5", "Amortiguacion aire")
        insertarProductoInicial(db, "Gorras", "Plana Bordada", "$180", "40", "Negro", "Unitalla", "Broche ajustable")
        insertarProductoInicial(db, "Gorras", "Trucker Malla", "$150", "25", "Azul Marino", "Unitalla", "Visera curva")
    }

    // se ejecuta si cambia la version de la base de datos para actualizar la estructura
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTOS")
        onCreate(db)
    }

    // metodo auxiliar privado para insertar los registros iniciales de prueba
    private fun insertarProductoInicial(db: SQLiteDatabase?, cat: String, nom: String, pre: String, sto: String, col: String, tal: String, des: String) {
        val values = ContentValues().apply {
            put(COLUMN_CATEGORIA, cat)
            put(COLUMN_NOMBRE, nom)
            put(COLUMN_PRECIO, pre)
            put(COLUMN_STOCK, sto)
            put(COLUMN_COLOR, col)
            put(COLUMN_TALLA, tal)
            put(COLUMN_DESCRIPCION, des)
        }
        db?.insert(TABLE_PRODUCTOS, null, values)
    }

    // metodo para consultar los productos filtrados por categoria desde la base de datos
    fun obtenerProductosPorCategoria(categoriaBuscada: String): List<Producto> {
        val lista = mutableListOf<Producto>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUCTOS WHERE $COLUMN_CATEGORIA = ?", arrayOf(categoriaBuscada))

        // recorremos los resultados obtenidos de la consulta sql
        if (cursor.moveToFirst()) {
            do {
                val producto = Producto(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    categoria = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORIA)),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE)),
                    precio = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRECIO)),
                    stock = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STOCK)),
                    color = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COLOR)),
                    talla = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TALLA)),
                    descripcion = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPCION))
                )
                lista.add(producto)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }

    // metodo para insertar un nuevo producto en la tabla de sqlite desde la interfaz
    fun insertarProducto(producto: Producto): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CATEGORIA, producto.categoria)
            put(COLUMN_NOMBRE, producto.nombre)
            put(COLUMN_PRECIO, producto.precio)
            put(COLUMN_STOCK, producto.stock)
            put(COLUMN_COLOR, producto.color)
            put(COLUMN_TALLA, producto.talla)
            put(COLUMN_DESCRIPCION, producto.descripcion)
        }

        // insertamos el registro y cerramos la conexion
        val resultado = db.insert(TABLE_PRODUCTOS, null, values)
        db.close()
        return resultado
    }

    // metodo para actualizar los datos de un producto existente por su id en sqlite
    fun actualizarProducto(producto: Producto): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CATEGORIA, producto.categoria)
            put(COLUMN_NOMBRE, producto.nombre)
            put(COLUMN_PRECIO, producto.precio)
            put(COLUMN_STOCK, producto.stock)
            put(COLUMN_COLOR, producto.color)
            put(COLUMN_TALLA, producto.talla)
            put(COLUMN_DESCRIPCION, producto.descripcion)
        }

        // actualizamos el registro donde coincida el id del producto
        val filasAfectadas = db.update(
            TABLE_PRODUCTOS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(producto.id.toString())
        )
        db.close()
        return filasAfectadas
    }

    // elimina un producto de sqlite usando su id y devuelve cuantas filas se borraron
    fun eliminarProducto(idProducto: Int): Int {
        val db = this.writableDatabase
        val filasEliminadas = db.delete(
            TABLE_PRODUCTOS,
            "$COLUMN_ID = ?",
            arrayOf(idProducto.toString())
        )
        db.close()
        return filasEliminadas
    }

}