package com.example.reportarecinto.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reportarecinto.data.ReporteRepository
import com.example.reportarecinto.data.RetrofitClient
import com.example.reportarecinto.model.EventoCalendario
import com.example.reportarecinto.model.Reporte
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ReporteViewModel(
    private val repository: ReporteRepository
) : ViewModel() {

    private val _reportes = MutableStateFlow<List<Reporte>>(emptyList())
    val reportes: StateFlow<List<Reporte>> = _reportes.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    private val _conectadoApi = MutableStateFlow(true)
    val conectadoApi: StateFlow<Boolean> = _conectadoApi.asStateFlow()

    private val _eventosCalendario = MutableStateFlow<List<EventoCalendario>>(emptyList())
    val eventosCalendario: StateFlow<List<EventoCalendario>> = _eventosCalendario.asStateFlow()

    // Lista en memoria de días festivos y actividades creadas por el administrador
    private val eventosManuales = mutableListOf<EventoCalendario>()

    init {
        cargarReportes()
        cargarCalendarioEscolar()
    }

    fun cargarReportes() {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeError.value = null
            try {
                val (lista, enLinea) = repository.obtenerReportes()
                _reportes.value = lista
                _conectadoApi.value = enLinea
                if (!enLinea) {
                    _mensajeError.value = "Sin conexión con la API: mostrando datos de SQLite"
                }
            } catch (e: Exception) {
                _mensajeError.value = "Error al cargar reportes: ${e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun crearReporte(nuevoReporte: Reporte, onExito: () -> Unit = {}) {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeError.value = null
            try {
                val sincronizadoConApi = repository.crearReporte(nuevoReporte)
                _conectadoApi.value = sincronizadoConApi
                val (lista, _) = repository.obtenerReportes()
                _reportes.value = lista
                if (!sincronizadoConApi) {
                    _mensajeError.value = "Guardado en SQLite (se enviará al volver la señal)"
                }
                onExito()
            } catch (e: Exception) {
                _mensajeError.value = "Error al guardar reporte: ${e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun actualizarReporte(id: String, reporteActualizado: Reporte, onExito: () -> Unit = {}) {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeError.value = null
            try {
                val sincronizadoConApi = repository.actualizarReporte(id, reporteActualizado)
                _conectadoApi.value = sincronizadoConApi
                val (lista, _) = repository.obtenerReportes()
                _reportes.value = lista
                if (!sincronizadoConApi) {
                    _mensajeError.value = "Actualizado en SQLite (pendiente de sincronizar con API)"
                }
                onExito()
            } catch (e: Exception) {
                _mensajeError.value = "Error al actualizar reporte: ${e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    // Validación desacoplada de la UI para el formulario de Agenda
    fun validarNuevoEvento(fecha: String, titulo: String): Pair<String?, String?> {
        val regexFecha = Regex("""^\d{4}-\d{2}-\d{2}$""")
        val errorFecha = when {
            fecha.isBlank() -> "La fecha es obligatoria"
            !regexFecha.matches(fecha.trim()) -> "Use el formato AAAA-MM-DD (ej: 2026-12-20)"
            else -> null
        }
        val errorTitulo = when {
            titulo.isBlank() -> "El nombre del evento es obligatorio"
            titulo.trim().length < 4 -> "Debe tener al menos 4 caracteres"
            else -> null
        }
        return Pair(errorFecha, errorTitulo)
    }

    fun agregarEventoCalendario(fecha: String, titulo: String, tipo: String) {
        val nuevoEvento = EventoCalendario(
            id = UUID.randomUUID().toString(),
            date = fecha.trim(),
            localName = titulo.trim(),
            name = titulo.trim(),
            tipo = tipo,
            esManual = true
        )
        eventosManuales.add(nuevoEvento)
        cargarCalendarioEscolar()
    }

    fun eliminarEventoCalendario(id: String) {
        eventosManuales.removeAll { it.id == id }
        cargarCalendarioEscolar()
    }

    fun cargarCalendarioEscolar() {
        viewModelScope.launch {
            val evaluaciones = listOf(
                EventoCalendario(
                    date = "2026-12-03",
                    localName = "Evaluación Desarrollo Aplicaciones Móviles",
                    tipo = "Evaluación"
                ),
                EventoCalendario(
                    date = "2026-12-10",
                    localName = "Entrega Final Proyecto Integrado",
                    tipo = "Evaluación"
                ),
                EventoCalendario(
                    date = "2026-12-15",
                    localName = "Examen Transversal de Especialidad",
                    tipo = "Evaluación"
                )
            )

            try {
                val feriadosApi = RetrofitClient.calendarioApi.obtenerFeriados(2026, "CL")
                    .filter { it.date >= "2026-11-30" }
                    .map { it.copy(tipo = "Feriado API Externa") }

                _eventosCalendario.value = (evaluaciones + feriadosApi + eventosManuales)
                    .sortedBy { it.date }
            } catch (_: Exception) {
                _eventosCalendario.value = (evaluaciones + eventosManuales)
                    .sortedBy { it.date }
            }
        }
    }
}