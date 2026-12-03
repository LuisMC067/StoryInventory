package com.example.storyinventory.modelo

// representa un producto del inventario tal como se guarda en la base de datos
data class Producto(
    val id: Int = 0,          // 0 significa que todavia no existe en la base de datos
    val categoria: String,    // nombre de la categoria (ver categoria.kt)
    val nombre: String,
    val precio: Double,       // se guarda como numero para poder sumar y ordenar
    val stock: Int,           // piezas disponibles
    val color: String,
    val talla: String,
    val descripcion: String
)
