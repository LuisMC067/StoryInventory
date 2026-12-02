package com.example.storyinventory.vista

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.storyinventory.R
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * Lógica del botón flotante de menú (abajo a la derecha) que comparten todas las vistas.
 *
 * Para usarlo en una vista:
 *  1. En el XML, poner el botón con id "btnMenuFlotante" (o "btnMenu") abajo a la derecha.
 *  2. En la Activity, después de setContentView: MenuFlotante.configurar(this)
 */
object MenuFlotante {

    // opciones del menú: texto, icono y pantalla que abre (null = cerrar sesión)
    private class Opcion(val texto: String, val icono: Int, val destino: Class<out Activity>?)

    private val opciones = listOf(
        Opcion("Inicio", R.drawable.ic_home, InicioActivity::class.java),
        Opcion("Inventario", R.drawable.ic_inventario, InventarioActivity::class.java),
        Opcion("Agregar producto", R.drawable.ic_add, AgregarProductoActivity::class.java),
        Opcion("Agregar usuario", R.drawable.ic_user_add, AgregarUsuarioActivity::class.java),
        Opcion("Cerrar sesión", R.drawable.ic_cancel, null)
    )

    fun configurar(activity: Activity) {
        val boton = activity.findViewById<View?>(R.id.btnMenuFlotante)
            ?: activity.findViewById<View?>(R.id.btnMenu)
            ?: return

        boton.setOnClickListener { mostrarMenu(activity) }

        val raiz = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)

        // para que no estorbe: se esconde al bajar y reaparece al subir o al llegar al final
        buscarScroll(raiz)?.let { scroll ->
            scroll.setOnScrollChangeListener { _, _, y, _, yAnterior ->
                when {
                    !scroll.canScrollVertically(1) -> mostrar(boton)
                    y > yAnterior + 8 -> esconder(boton)
                    y < yAnterior - 8 -> mostrar(boton)
                }
            }
        }

        // evita que el contenido y el botón queden debajo de la barra de estado,
        // la barra de navegación o el teclado; con el teclado abierto se oculta el botón
        ViewCompat.setOnApplyWindowInsetsListener(raiz) { vista, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            vista.setPadding(barras.left, barras.top, barras.right, barras.bottom)

            if (insets.isVisible(WindowInsetsCompat.Type.ime())) esconder(boton) else mostrar(boton)
            insets
        }
    }

    private fun mostrarMenu(activity: Activity) {
        val dialogo = BottomSheetDialog(activity)
        val vista = activity.layoutInflater.inflate(R.layout.menu_flotante, null)
        val contenedor = vista.findViewById<LinearLayout>(R.id.contenedorOpciones)

        for (opcion in opciones) {
            val fila = crearFila(activity, opcion)
            fila.setOnClickListener {
                dialogo.dismiss()
                if (opcion.destino == null) cerrarSesion(activity) else irA(activity, opcion.destino)
            }
            contenedor.addView(fila)
        }

        dialogo.setContentView(vista)
        dialogo.show()
    }

    // arma una fila grande (56dp) con icono y texto, cómoda para tocar con el pulgar
    private fun crearFila(activity: Activity, opcion: Opcion): LinearLayout {
        val esActual = activity.javaClass == opcion.destino

        val fila = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(activity, 56)
            setPadding(dp(activity, 24), 0, dp(activity, 24), 0)
            isClickable = true
            isFocusable = true
            val fondo = TypedValue()
            activity.theme.resolveAttribute(android.R.attr.selectableItemBackground, fondo, true)
            setBackgroundResource(fondo.resourceId)
            // la pantalla en la que ya estamos se marca con un fondo suave
            if (esActual) setBackgroundColor(Color.parseColor("#EEF2F8"))
        }

        val icono = ImageView(activity).apply {
            layoutParams = LinearLayout.LayoutParams(dp(activity, 24), dp(activity, 24)).apply {
                marginEnd = dp(activity, 20)
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
            setImageResource(opcion.icono)
        }

        val texto = TextView(activity).apply {
            text = opcion.texto
            textSize = 16f
            setTextColor(Color.parseColor(if (opcion.destino == null) "#D32F2F" else "#0F172A"))
        }

        fila.addView(icono)
        fila.addView(texto)
        return fila
    }

    private fun irA(activity: Activity, destino: Class<out Activity>) {
        // si ya estamos en esa vista no hacemos nada
        if (activity.javaClass == destino) return

        activity.startActivity(Intent(activity, destino))
        // cerramos la vista actual para no ir acumulando pantallas al navegar
        activity.finish()
    }

    private fun cerrarSesion(activity: Activity) {
        val intent = Intent(activity, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        activity.startActivity(intent)
    }

    private fun esconder(boton: View) {
        val distancia = (boton.height + dp(boton.context, 32)).toFloat()
        boton.animate().translationY(distancia).alpha(0f).setDuration(150).start()
    }

    private fun mostrar(boton: View) {
        boton.animate().translationY(0f).alpha(1f).setDuration(150).start()
    }

    // busca el primer ScrollView dentro de la vista
    private fun buscarScroll(vista: View): ScrollView? {
        if (vista is ScrollView) return vista
        if (vista is ViewGroup) {
            for (i in 0 until vista.childCount) {
                buscarScroll(vista.getChildAt(i))?.let { return it }
            }
        }
        return null
    }

    private fun dp(contexto: Context, valor: Int): Int =
        (valor * contexto.resources.displayMetrics.density).toInt()
}
