package com.example.storyinventory.modelo.BD

import com.example.storyinventory.modelo.Producto
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// base de datos unica de la app con las tablas usuarios y productos
// se usa una sola instancia para toda la app (ver la funcion obtener)
class BaseDatos private constructor(private val contexto: Context) :
    SQLiteOpenHelper(contexto, NOMBRE, null, VERSION) {

    companion object {
        private const val NOMBRE = "storyinventory.db"

        // version 1: solo tenia la tabla usuarios con contrasenas en texto plano
        // version 2: usuarios con contrasena cifrada y tabla productos con precio y stock numericos
        private const val VERSION = 2

        // archivo viejo donde antes se guardaban los productos por separado
        private const val BASE_VIEJA_PRODUCTOS = "story_inventory.db"

        // nombres de tablas y columnas para no escribirlos a mano en cada consulta
        const val TABLA_USUARIOS = "usuarios"
        const val COL_USUARIO = "nombre_usuario"
        const val COL_CONTRASENA = "contrasena_cifrada"

        const val TABLA_PRODUCTOS = "productos"
        const val COL_ID = "id"
        const val COL_CATEGORIA = "categoria"
        const val COL_NOMBRE = "nombre"
        const val COL_PRECIO = "precio"
        const val COL_STOCK = "stock"
        const val COL_COLOR = "color"
        const val COL_TALLA = "talla"
        const val COL_DESCRIPCION = "descripcion"

        @Volatile
        private var instancia: BaseDatos? = null

        // regresa siempre la misma conexion para no abrir y cerrar la base a cada rato
        fun obtener(context: Context): BaseDatos =
            instancia ?: synchronized(this) {
                instancia ?: BaseDatos(context.applicationContext).also { instancia = it }
            }
    }

    // se ejecuta solo la primera vez que se instala la app
    override fun onCreate(db: SQLiteDatabase) {
        crearTablaUsuarios(db)
        crearTablaProductos(db)
        insertarUsuario(db, "admin", "1234")
        insertarProductosDeEjemplo(db)
    }

    // se ejecuta cuando alguien ya tenia instalada una version anterior
    // pasa los datos viejos a la nueva estructura sin borrar nada
    override fun onUpgrade(db: SQLiteDatabase, versionVieja: Int, versionNueva: Int) {
        if (versionVieja < 2) {
            migrarUsuariosAVersion2(db)
            crearTablaProductos(db)
            if (!copiarProductosDeBaseVieja(db)) {
                insertarProductosDeEjemplo(db)
            }
        }
    }

    // ---------- creacion de tablas ----------

    private fun crearTablaUsuarios(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLA_USUARIOS (" +
                "$COL_USUARIO TEXT PRIMARY KEY COLLATE NOCASE, " +
                "$COL_CONTRASENA TEXT NOT NULL)"
        )
    }

    private fun crearTablaProductos(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLA_PRODUCTOS (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_CATEGORIA TEXT NOT NULL, " +
                "$COL_NOMBRE TEXT NOT NULL, " +
                "$COL_PRECIO REAL NOT NULL, " +
                "$COL_STOCK INTEGER NOT NULL, " +
                "$COL_COLOR TEXT, " +
                "$COL_TALLA TEXT, " +
                "$COL_DESCRIPCION TEXT)"
        )
    }

    // ---------- datos iniciales ----------

    private fun insertarUsuario(db: SQLiteDatabase, usuario: String, contrasena: String) {
        val valores = ContentValues().apply {
            put(COL_USUARIO, usuario)
            put(COL_CONTRASENA, Seguridad.cifrarContrasena(usuario, contrasena))
        }
        db.insert(TABLA_USUARIOS, null, valores)
    }

    // productos para que la tabla no aparezca vacia al instalar la app
    private fun insertarProductosDeEjemplo(db: SQLiteDatabase) {
        listOf(
            Producto(0, "Camisas", "Polo", 230.0, 50, "Negro", "Grande", "Camisa con cuello"),
            Producto(0, "Camisas", "Casual Manga Larga", 320.0, 15, "Blanco", "Mediana", "Algodon ligero"),
            Producto(0, "Pantalones", "Mezclilla Slim", 450.0, 30, "Azul", "32", "Corte recto"),
            Producto(0, "Pantalones", "Cargo Gabardina", 490.0, 18, "Caqui", "34", "Bolsillos laterales"),
            Producto(0, "Tenis", "Deportivo Urbano", 850.0, 12, "Blanco", "27", "Suela antiderrapante"),
            Producto(0, "Tenis", "Running Pro", 1100.0, 4, "Negro/Rojo", "26.5", "Amortiguacion aire"),
            Producto(0, "Gorras", "Plana Bordada", 180.0, 40, "Negro", "Unitalla", "Broche ajustable"),
            Producto(0, "Gorras", "Trucker Malla", 150.0, 3, "Azul Marino", "Unitalla", "Visera curva")
        ).forEach { db.insert(TABLA_PRODUCTOS, null, valoresDeProducto(it)) }
    }

    // convierte un producto en los valores que entiende sqlite (se usa tambien en el dao de productos)
    fun valoresDeProducto(producto: Producto) = ContentValues().apply {
        put(COL_CATEGORIA, producto.categoria)
        put(COL_NOMBRE, producto.nombre)
        put(COL_PRECIO, producto.precio)
        put(COL_STOCK, producto.stock)
        put(COL_COLOR, producto.color)
        put(COL_TALLA, producto.talla)
        put(COL_DESCRIPCION, producto.descripcion)
    }

    // ---------- migracion desde la version 1 ----------

    // cambia la tabla usuarios vieja (contrasena en texto) por la nueva (contrasena cifrada)
    private fun migrarUsuariosAVersion2(db: SQLiteDatabase) {
        val usuariosViejos = mutableListOf<Pair<String, String>>()
        db.rawQuery("SELECT nombre_usuario, contrasena FROM $TABLA_USUARIOS", null).use { cursor ->
            while (cursor.moveToNext()) {
                usuariosViejos.add(cursor.getString(0) to (cursor.getString(1) ?: ""))
            }
        }

        db.execSQL("DROP TABLE IF EXISTS $TABLA_USUARIOS")
        crearTablaUsuarios(db)
        usuariosViejos.forEach { (usuario, contrasena) -> insertarUsuario(db, usuario, contrasena) }
    }

    // copia los productos del archivo viejo story_inventory.db si existe
    // regresa true si encontro el archivo y copio sus productos
    private fun copiarProductosDeBaseVieja(db: SQLiteDatabase): Boolean {
        val archivoViejo = contexto.getDatabasePath(BASE_VIEJA_PRODUCTOS)
        if (!archivoViejo.exists()) return false

        return try {
            SQLiteDatabase.openDatabase(archivoViejo.path, null, SQLiteDatabase.OPEN_READONLY).use { vieja ->
                vieja.rawQuery("SELECT * FROM productos", null).use { cursor ->
                    while (cursor.moveToNext()) {
                        val producto = Producto(
                            categoria = cursor.getString(cursor.getColumnIndexOrThrow("categoria")) ?: "Camisas",
                            nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")) ?: "",
                            precio = textoANumero(cursor.getString(cursor.getColumnIndexOrThrow("precio"))),
                            stock = textoANumero(cursor.getString(cursor.getColumnIndexOrThrow("stock"))).toInt(),
                            color = cursor.getString(cursor.getColumnIndexOrThrow("color")) ?: "",
                            talla = cursor.getString(cursor.getColumnIndexOrThrow("talla")) ?: "",
                            descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion")) ?: ""
                        )
                        db.insert(TABLA_PRODUCTOS, null, valoresDeProducto(producto))
                    }
                }
            }
            contexto.deleteDatabase(BASE_VIEJA_PRODUCTOS)
            true
        } catch (e: Exception) {
            // si el archivo viejo esta danado se borra lo que se alcanzo a copiar
            // y se empieza con los productos de ejemplo
            db.delete(TABLA_PRODUCTOS, null, null)
            false
        }
    }

    // convierte textos viejos como "$1,100" en el numero 1100.0
    private fun textoANumero(texto: String?): Double =
        texto?.replace("$", "")?.replace(",", "")?.trim()?.toDoubleOrNull() ?: 0.0
}
