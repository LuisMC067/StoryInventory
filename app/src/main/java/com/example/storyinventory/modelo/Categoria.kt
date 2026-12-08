package com.example.storyinventory.modelo

import androidx.annotation.DrawableRes
import com.example.storyinventory.R

// lista unica de categorias de la tienda
// si se agrega una categoria nueva solo hay que ponerla aqui
enum class Categoria(
    val nombre: String,
    @param:DrawableRes val icono: Int,
    val tallas: List<String>
) {
    CAMISAS("Camisas", R.drawable.ic_camisa, listOf("Chica", "Mediana", "Grande", "Extra Grande")),
    PANTALONES("Pantalones", R.drawable.ic_pantalon, listOf("28", "30", "32", "34", "36")),
    TENIS("Tenis", R.drawable.ic_tenis, listOf("25", "25.5", "26", "26.5", "27", "27.5", "28")),
    GORRAS("Gorras", R.drawable.ic_gorra, listOf("Unitalla"));

    companion object {
        // busca una categoria por su nombre, si no existe regresa la primera
        fun desdeNombre(nombre: String?): Categoria =
            entries.firstOrNull { it.nombre.equals(nombre, ignoreCase = true) } ?: CAMISAS
    }
}
