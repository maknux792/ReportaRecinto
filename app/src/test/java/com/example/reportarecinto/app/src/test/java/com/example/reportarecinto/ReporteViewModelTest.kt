package com.example.reportarecinto

import com.example.reportarecinto.data.CalendarioApiService
import com.example.reportarecinto.data.ReporteRepository
import com.example.reportarecinto.data.RetrofitClient
import com.example.reportarecinto.model.EventoCalendario
import com.example.reportarecinto.model.Reporte
import com.example.reportarecinto.viewmodel.ReporteViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReporteViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: ReporteRepository
    private lateinit var calendarioApiMock: CalendarioApiService

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        calendarioApiMock = mockk()

        mockkObject(RetrofitClient)
        every { RetrofitClient.calendarioApi } returns calendarioApiMock

        coEvery { repository.obtenerReportes() } returns Pair(emptyList(), true)
        coEvery { calendarioApiMock.obtenerFeriados(2026, "CL") } returns emptyList()
    }

    @After
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    @Test
    fun cargarReportes_enLinea_actualizaListaSinError() = runTest {
        val reporte = Reporte(
            id = "1",
            titulo = "Enchufe suelto",
            nombreUsuario = "Camila",
            correoUsuario = "camila@colegio.cl",
            lugar = "Salas de Clases",
            descripcion = "Toma corriente dañado",
            prioridad = "Alta"
        )
        coEvery { repository.obtenerReportes() } returns Pair(listOf(reporte), true)

        val viewModel = ReporteViewModel(repository)
        advanceUntilIdle()

        assertEquals(1, viewModel.reportes.value.size)
        assertTrue(viewModel.conectadoApi.value)
        assertNull(viewModel.mensajeError.value)
        assertFalse(viewModel.cargando.value)
    }

    @Test
    fun cargarReportes_sinConexion_muestraMensajeRespaldoSqlite() = runTest {
        coEvery { repository.obtenerReportes() } returns Pair(emptyList(), false)

        val viewModel = ReporteViewModel(repository)
        advanceUntilIdle()

        assertFalse(viewModel.conectadoApi.value)
        assertEquals(
            "Sin conexión con la API: mostrando datos de SQLite",
            viewModel.mensajeError.value
        )
    }

    @Test
    fun crearReporte_sincronizado_ejecutaOnExitoYRecargaLista() = runTest {
        val nuevo = Reporte(titulo = "Vidrio roto", lugar = "Pasillos")
        coEvery { repository.crearReporte(nuevo) } returns true
        coEvery { repository.obtenerReportes() } returns Pair(listOf(nuevo), true)

        val viewModel = ReporteViewModel(repository)
        advanceUntilIdle()

        var exitoLlamado = false
        viewModel.crearReporte(nuevo) { exitoLlamado = true }
        advanceUntilIdle()

        assertTrue(exitoLlamado)
        assertTrue(viewModel.conectadoApi.value)
        assertNull(viewModel.mensajeError.value)
        coVerify { repository.crearReporte(nuevo) }
    }

    @Test
    fun crearReporte_offline_guardaEnSqliteYNotificaMensaje() = runTest {
        val nuevo = Reporte(titulo = "Puerta trabada", lugar = "Casino")
        coEvery { repository.crearReporte(nuevo) } returns false

        val viewModel = ReporteViewModel(repository)
        advanceUntilIdle()

        viewModel.crearReporte(nuevo)
        advanceUntilIdle()

        assertFalse(viewModel.conectadoApi.value)
        assertEquals(
            "Guardado en SQLite (se enviará al volver la señal)",
            viewModel.mensajeError.value
        )
    }

    @Test
    fun actualizarReporte_offline_notificaPendienteSincronizar() = runTest {
        val editado = Reporte(id = "10", titulo = "Actualizado", estado = "Solucionado")
        coEvery { repository.actualizarReporte("10", editado) } returns false

        val viewModel = ReporteViewModel(repository)
        advanceUntilIdle()

        var exito = false
        viewModel.actualizarReporte("10", editado) { exito = true }
        advanceUntilIdle()

        assertTrue(exito)
        assertEquals(
            "Actualizado en SQLite (pendiente de sincronizar con API)",
            viewModel.mensajeError.value
        )
    }

    @Test
    fun cargarCalendarioEscolar_combinaEvaluacionesYFeriadosExternos() = runTest {
        val feriados = listOf(
            EventoCalendario(date = "2026-12-08", localName = "Inmaculada Concepción"),
            EventoCalendario(date = "2026-09-18", localName = "Fiestas Patrias")
        )
        coEvery { calendarioApiMock.obtenerFeriados(2026, "CL") } returns feriados

        val viewModel = ReporteViewModel(repository)
        advanceUntilIdle()

        val eventos = viewModel.eventosCalendario.value
        assertEquals(4, eventos.size) // 3 evaluaciones + 1 feriado >= 2026-11-30
        assertTrue(eventos.any { it.tipo == "Feriado API Externa" && it.date == "2026-12-08" })
    }

    @Test
    fun cargarCalendarioEscolar_siFallaApiMantieneEvaluacionesLocales() = runTest {
        coEvery { calendarioApiMock.obtenerFeriados(2026, "CL") } throws RuntimeException("Sin internet")

        val viewModel = ReporteViewModel(repository)
        advanceUntilIdle()

        assertEquals(3, viewModel.eventosCalendario.value.size)
        assertTrue(viewModel.eventosCalendario.value.all { it.tipo == "Evaluación" })
    }
    @Test
    fun actualizarReporte_enLinea_sincronizaSinError() = runTest {
        val editado = Reporte(id = "10", titulo = "Actualizado", estado = "Solucionado")
        coEvery { repository.actualizarReporte("10", editado) } returns true
        coEvery { repository.obtenerReportes() } returns Pair(listOf(editado), true)

        val viewModel = ReporteViewModel(repository)
        advanceUntilIdle()

        var exito = false
        viewModel.actualizarReporte("10", editado) { exito = true }
        advanceUntilIdle()

        assertTrue(exito)
        assertTrue(viewModel.conectadoApi.value)
        assertNull(viewModel.mensajeError.value)
        coVerify { repository.actualizarReporte("10", editado) }
    }

    @Test
    fun cargarReportes_recargaManual_actualizaEstadoCorrectamente() = runTest {
        val reporte1 = Reporte(id = "1", titulo = "Foco quemado", lugar = "Pasillos")
        val reporte2 = Reporte(id = "2", titulo = "Gotera", lugar = "Biblioteca")
        coEvery { repository.obtenerReportes() } returns Pair(listOf(reporte1, reporte2), true)

        val viewModel = ReporteViewModel(repository)
        advanceUntilIdle()

        viewModel.cargarReportes()
        advanceUntilIdle()

        assertEquals(2, viewModel.reportes.value.size)
        assertFalse(viewModel.cargando.value)
    }
}