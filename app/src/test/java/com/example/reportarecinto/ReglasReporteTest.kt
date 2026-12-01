package com.example.reportarecinto

import com.example.reportarecinto.model.ReglasReporte
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasReporteTest {

    @Test
    fun calcularPrioridadPorLugar_cubreTodasLasPrioridades() {
        assertEquals("Alta", ReglasReporte.calcularPrioridadPorLugar("Enfermería"))
        assertEquals("Alta", ReglasReporte.calcularPrioridadPorLugar("Sala PIE"))
        assertEquals("Alta", ReglasReporte.calcularPrioridadPorLugar("Sala Sensorial"))
        assertEquals("Alta", ReglasReporte.calcularPrioridadPorLugar("Salas de Clases"))
        assertEquals("Alta", ReglasReporte.calcularPrioridadPorLugar("Pasillos"))

        assertEquals("Media", ReglasReporte.calcularPrioridadPorLugar("Salas de Computación"))
        assertEquals("Media", ReglasReporte.calcularPrioridadPorLugar("Centro de Innovación Escolar"))
        assertEquals("Media", ReglasReporte.calcularPrioridadPorLugar("Casino"))

        assertEquals("Baja", ReglasReporte.calcularPrioridadPorLugar("Patio Central"))
        assertEquals("Baja", ReglasReporte.calcularPrioridadPorLugar(""))
    }

    @Test
    fun esFormularioReporteValido_validaCamposYFoto() {
        assertTrue(
            ReglasReporte.esFormularioReporteValido(
                titulo = "Fuga de agua",
                nombreUsuario = "Ana",
                lugar = "Casino",
                descripcion = "Gotera en el techo",
                tieneFoto = true
            )
        )
        assertFalse(
            ReglasReporte.esFormularioReporteValido(
                titulo = "   ",
                nombreUsuario = "Ana",
                lugar = "Casino",
                descripcion = "Gotera",
                tieneFoto = true
            )
        )
        assertFalse(
            ReglasReporte.esFormularioReporteValido(
                titulo = "Fuga",
                nombreUsuario = "",
                lugar = "Casino",
                descripcion = "Gotera",
                tieneFoto = true
            )
        )
        assertFalse(
            ReglasReporte.esFormularioReporteValido(
                titulo = "Fuga",
                nombreUsuario = "Ana",
                lugar = "",
                descripcion = "Gotera",
                tieneFoto = true
            )
        )
        assertFalse(
            ReglasReporte.esFormularioReporteValido(
                titulo = "Fuga",
                nombreUsuario = "Ana",
                lugar = "Casino",
                descripcion = "",
                tieneFoto = true
            )
        )
        assertFalse(
            ReglasReporte.esFormularioReporteValido(
                titulo = "Fuga",
                nombreUsuario = "Ana",
                lugar = "Casino",
                descripcion = "Gotera",
                tieneFoto = false
            )
        )
    }

    @Test
    fun esRolAdmin_validaMayusculasMinusculasYNulos() {
        assertTrue(ReglasReporte.esRolAdmin("ADMIN"))
        assertTrue(ReglasReporte.esRolAdmin("admin"))
        assertFalse(ReglasReporte.esRolAdmin("USUARIO"))
        assertFalse(ReglasReporte.esRolAdmin(null))
    }
}