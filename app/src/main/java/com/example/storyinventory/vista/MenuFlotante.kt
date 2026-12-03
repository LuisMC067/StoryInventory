package com.example.storyinventory.vista

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.storyinventory.R
import com.example.storyinventory.controlador.LoginController
import com.google.android.material.bottomsheet.BottomSheetDialog

// encabezado y boton flotante de menu que comparten todas las pantallas
//
// para usarlo en una pantalla:
//  1. en el xml incluir @layout/encabezado y @layout/boton_menu
//  2. en la activity, despues de setcontentview, llamar a la funcion configurar
object MenuFlotante {

    // cada opcion del menu: texto, icono y pantalla que abre (null = cerrar sesion)
    private class Opcion(val texto: Int, val icono: Int, val destino: Class<out Activity>?)

    private val opciones = listOf(
        Opcion(R.string.menu_inicio, R.drawable.ic_home, InicioActivity::class.java),
        Opcion(R.string.menu_inventario, R.drawable.ic_inventario, InventarioActivity::class.java),
        Opcion(R.string.menu_agregar_producto, R.drawable.ic_add, FormularioProductoActivity::class.java),
        Opcion(R.string.menu_agregar_usuario, R.drawable.ic_user_add, AgregarUsuarioActivity::class.java),
        Opcion(R.string.menu_cerrar_sesion, R.drawable.ic_cancel, null)
    )

    // pantallas principales: al ir a ellas se regresa a la que ya estaba abierta
    private val pantallasPrincipales: Set<Class<out Activity>> =
        setOf(InicioActivity::class.java, InventarioActivity::class.java)

    fun configurar(activity: Activity) {
        // el icono de casita del encabezado siempre regresa al inicio
        activity.findViewById<View?>(R.id.btnHome)?.setOnClickListener {
            irA(activity, InicioActivity::class.java)
        }

        val boton = activity.findViewById<View?>(R.id.btnMenuFlotante)
        boton?.setOnClickListener { mostrarMenu(activity) }

        // margenes para las barras del sistema; con el teclado abierto se esconde el boton
        Pantalla.ajustarBarrasSistema(activity) { tecladoAbierto ->
            if (boton != null) {
                if (tecladoAbierto) esconder(boton) else mostrar(boton)
            }
        }

        // para que no estorbe: se esconde al bajar y reaparece al subir o al llegar al final
        if (boton != null) {
            val raiz = activity.findViewById<ViewGroup>(android.R.id.content)
            buscarScroll(raiz)?.let { scroll ->
                scroll.setOnScrollChangeListener { _, _, y, _, yAnterior ->
                    when {
                        !scroll.canScrollVertically(1) -> mostrar(boton)
                        y > yAnterior + 8 -> esconder(boton)
                        y < yAnterior - 8 -> mostrar(boton)
                    }
                }
            }
        }
    }

    // abre una pantalla sin dejar que se amontonen ni que la app se cierre sola
    fun irA(activity: Activity, destino: Class<out Activity>) {
        // si ya estamos en esa pantalla no hacemos nada
        if (activity.javaClass == destino) return

        val intent = Intent(activity, destino)
        if (destino in pantallasPrincipales) {
            // si la pantalla ya esta abierta atras, regresamos a ella en lugar de crear otra
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        activity.startActivity(intent)

        // si salimos de un formulario lo cerramos para no amontonar pantallas
        // (los formularios siempre se abren desde inicio o inventario, asi que
        // siempre queda una de ellas atras y la app nunca se cierra sola)
        if (activity.javaClass !in pantallasPrincipales) activity.finish()
    }

    private fun mostrarMenu(activity: Activity) {
        val dialogo = BottomSheetDialog(activity)
        val vista = LayoutInflater.from(activity).inflate(R.layout.menu_flotante, null)
        val contenedor = vista.findViewById<LinearLayout>(R.id.contenedorOpciones)

        for (opcion in opciones) {
            val fila = crearFila(activity, contenedor, opcion)
            fila.setOnClickListener {
                dialogo.dismiss()
                if (opcion.destino == null) cerrarSesion(activity) else irA(activity, opcion.destino)
            }
            contenedor.addView(fila)
        }

        dialogo.setContentView(vista)
        dialogo.show()
    }

    // arma una fila del menu con su icono y su texto (diseno en item_menu.xml)
    private fun crearFila(activity: Activity, contenedor: ViewGroup, opcion: Opcion): View {
        val fila = LayoutInflater.from(activity).inflate(R.layout.item_menu, contenedor, false)
        fila.findViewById<ImageView>(R.id.ivIconoMenu).setImageResource(opcion.icono)

        val texto = fila.findViewById<TextView>(R.id.tvTextoMenu)
        texto.setText(opcion.texto)

        // cerrar sesion va en rojo
        if (opcion.destino == null) {
            texto.setTextColor(ContextCompat.getColor(activity, R.color.rojo))
        }
        // la pantalla en la que ya estamos se marca con un fondo suave
        if (activity.javaClass == opcion.destino) {
            fila.setBackgroundColor(ContextCompat.getColor(activity, R.color.fondo_seleccion))
        }
        return fila
    }

    // borra la sesion y regresa al login cerrando todas las pantallas abiertas
    private fun cerrarSesion(activity: Activity) {
        LoginController(activity).cerrarSesion()
        val intent = Intent(activity, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        activity.startActivity(intent)
    }

    private fun esconder(boton: View) {
        val distancia = (boton.height + Pantalla.dp(boton.context, 32)).toFloat()
        boton.animate().translationY(distancia).alpha(0f).setDuration(150).start()
    }

    private fun mostrar(boton: View) {
        boton.animate().translationY(0f).alpha(1f).setDuration(150).start()
    }

    // busca el primer scrollview vertical dentro de la pantalla
    private fun buscarScroll(vista: View): ScrollView? {
        if (vista is ScrollView) return vista
        if (vista is ViewGroup) {
            for (i in 0 until vista.childCount) {
                buscarScroll(vista.getChildAt(i))?.let { return it }
            }
        }
        return null
    }
}
