package com.example.storyinventory

import com.example.storyinventory.controlador.Formato
import com.example.storyinventory.controlador.Validaciones
import com.example.storyinventory.modelo.Categoria
import com.example.storyinventory.modelo.BD.Seguridad
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

// pruebas de las reglas que no necesitan un telefono para correr
class ValidacionesTest {

    // ---------- precio ----------

    @Test
    fun leerPrecio_aceptaFormatosComunes() {
        assertEquals(450.0, Validaciones.leerPrecio("450")!!, 0.0)
        assertEquals(450.5, Validaciones.leerPrecio("450.50")!!, 0.0)
        assertEquals(1100.0, Validaciones.leerPrecio("$1,100")!!, 0.0)
        assertNull(Validaciones.leerPrecio("abc"))
    }

    @Test
    fun errorPrecio_rechazaVacioCeroYNegativo() {
        assertEquals(R.string.error_precio_invalido, Validaciones.errorPrecio(""))
        assertEquals(R.string.error_precio_invalido, Validaciones.errorPrecio("0"))
        assertEquals(R.string.error_precio_invalido, Validaciones.errorPrecio("-5"))
        assertNull(Validaciones.errorPrecio("99.90"))
    }

    // ---------- stock ----------

    @Test
    fun errorStock_soloEnterosDeCeroOMas() {
        assertNull(Validaciones.errorStock("0"))
        assertNull(Validaciones.errorStock("25"))
        assertEquals(R.string.error_stock_invalido, Validaciones.errorStock("-1"))
        assertEquals(R.string.error_stock_invalido, Validaciones.errorStock("2.5"))
        assertEquals(R.string.error_stock_invalido, Validaciones.errorStock(""))
    }

    // ---------- textos obligatorios ----------

    @Test
    fun errorNombreYColor_rechazanTextoVacio() {
        assertEquals(R.string.error_nombre_vacio, Validaciones.errorNombre("   "))
        assertNull(Validaciones.errorNombre("Polo"))
        assertEquals(R.string.error_color_vacio, Validaciones.errorColor(""))
        assertNull(Validaciones.errorColor("Negro"))
    }

    // ---------- usuarios ----------

    @Test
    fun errorUsuario_revisaLargoYEspacios() {
        assertEquals(R.string.error_usuario_corto, Validaciones.errorUsuario("ab"))
        assertEquals(R.string.error_usuario_espacios, Validaciones.errorUsuario("juan perez"))
        assertNull(Validaciones.errorUsuario("juan"))
    }

    @Test
    fun contrasena_revisaLargoYConfirmacion() {
        assertEquals(R.string.error_contrasena_corta, Validaciones.errorContrasena("123"))
        assertNull(Validaciones.errorContrasena("1234"))
        assertEquals(R.string.error_contrasenas_distintas, Validaciones.errorConfirmacion("1234", "1235"))
        assertNull(Validaciones.errorConfirmacion("1234", "1234"))
    }

    // ---------- cifrado de contrasenas ----------

    @Test
    fun cifrarContrasena_esIgualParaLosMismosDatos() {
        val primera = Seguridad.cifrarContrasena("admin", "1234")
        val segunda = Seguridad.cifrarContrasena("ADMIN", "1234")
        assertEquals(primera, segunda)
        assertEquals(64, primera.length)
        assertNotEquals("1234", primera)
    }

    @Test
    fun cifrarContrasena_cambiaSiCambiaElUsuario() {
        assertNotEquals(
            Seguridad.cifrarContrasena("admin", "1234"),
            Seguridad.cifrarContrasena("juan", "1234")
        )
    }

    // ---------- formato y categorias ----------

    @Test
    fun precioParaEditar_quitaDecimalesInnecesarios() {
        assertEquals("450", Formato.precioParaEditar(450.0))
        assertEquals("99.5", Formato.precioParaEditar(99.5))
    }

    @Test
    fun categoriaDesdeNombre_ignoraMayusculasYTieneValorPorDefecto() {
        assertEquals(Categoria.TENIS, Categoria.desdeNombre("tenis"))
        assertEquals(Categoria.CAMISAS, Categoria.desdeNombre("no existe"))
        assertEquals(Categoria.CAMISAS, Categoria.desdeNombre(null))
    }
}
