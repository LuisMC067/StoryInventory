package com.example.storyinventory.modelo

data class Producto(
    val id: Int = 0,
    val categoria: String,
    val nombre: String,
    val precio: String,
    val stock: String,
    val color: String,
    val talla: String,
    val descripcion: String
)