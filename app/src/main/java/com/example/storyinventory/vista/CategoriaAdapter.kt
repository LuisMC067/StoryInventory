package com.example.storyinventory.vista

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.storyinventory.R
import com.example.storyinventory.modelo.Categoria

// una opcion de la lista: categoria null significa "todas las categorias"
data class OpcionCategoria(val texto: String, val icono: Int, val categoria: Categoria?)

// adaptador que dibuja cada categoria con su icono a la izquierda y su nombre
// se usa en el selector del inventario y en el formulario de producto
class CategoriaAdapter(context: Context, private val opciones: List<OpcionCategoria>) :
    ArrayAdapter<OpcionCategoria>(context, R.layout.item_categoria, opciones) {

    companion object {
        // lista con las categorias de categoria.kt
        fun soloCategorias() = Categoria.entries.map { OpcionCategoria(it.nombre, it.icono, it) }

        // misma lista pero con la opcion "todas" al inicio
        fun conOpcionTodas(context: Context) =
            listOf(OpcionCategoria(context.getString(R.string.inventario_todas), R.drawable.ic_inventario, null)) +
                soloCategorias()
    }

    // fila que se ve cuando la lista esta cerrada
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
        crearFila(position, convertView, parent, desplegada = false)

    // filas que se ven cuando la lista esta abierta
    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View =
        crearFila(position, convertView, parent, desplegada = true)

    private fun crearFila(position: Int, convertView: View?, parent: ViewGroup, desplegada: Boolean): View {
        // reutilizamos la fila si android ya nos dio una para ahorrar memoria
        val fila = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_categoria, parent, false)
        val opcion = opciones[position]

        fila.findViewById<ImageView>(R.id.ivIconoCategoria).setImageResource(opcion.icono)
        fila.findViewById<TextView>(R.id.tvNombreCategoria).text = opcion.texto

        // la lista abierta lleva mas espacio para tocar facil con el dedo
        val horizontal = Pantalla.dp(context, if (desplegada) 16 else 4)
        val vertical = Pantalla.dp(context, if (desplegada) 12 else 0)
        fila.setPadding(horizontal, vertical, horizontal, vertical)
        return fila
    }
}
