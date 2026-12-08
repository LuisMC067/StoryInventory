package com.example.storyinventory.vista

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// funciones pequenas que usan todas las pantallas
object Pantalla {

    // convierte dp a pixeles segun la pantalla del telefono
    fun dp(contexto: Context, valor: Int): Int =
        (valor * contexto.resources.displayMetrics.density).toInt()

    // muestra un mensaje corto abajo de la pantalla
    fun mensaje(contexto: Context, @StringRes texto: Int, vararg datos: Any) {
        Toast.makeText(contexto, contexto.getString(texto, *datos), Toast.LENGTH_SHORT).show()
    }

    // pone el error en cada caja de texto que lo tenga y enfoca la primera con error
    // regresa true si todas las cajas estan bien
    fun validarCampos(vararg campos: Pair<EditText, Int?>): Boolean {
        var primeraConError: EditText? = null
        for ((caja, error) in campos) {
            caja.error = error?.let { caja.context.getString(it) }
            if (error != null && primeraConError == null) primeraConError = caja
        }
        primeraConError?.requestFocus()
        return primeraConError == null
    }

    // evita que el contenido quede debajo de la barra de estado, la barra de navegacion
    // o el teclado (android 15 o mas dibuja la app detras de esas barras)
    // la funcion del final avisa si el teclado se abrio (true) o se cerro (false)
    fun ajustarBarrasSistema(activity: Activity, alCambiarTeclado: ((Boolean) -> Unit)? = null) {
        val raiz = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) ?: return

        // guardamos el padding original para sumarle el de las barras y no perderlo
        val inicioOriginal = raiz.paddingStart
        val arribaOriginal = raiz.paddingTop
        val finOriginal = raiz.paddingEnd
        val abajoOriginal = raiz.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(raiz) { vista: View, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            vista.setPaddingRelative(
                inicioOriginal + barras.left,
                arribaOriginal + barras.top,
                finOriginal + barras.right,
                abajoOriginal + barras.bottom
            )
            alCambiarTeclado?.invoke(insets.isVisible(WindowInsetsCompat.Type.ime()))
            insets
        }
    }
}
