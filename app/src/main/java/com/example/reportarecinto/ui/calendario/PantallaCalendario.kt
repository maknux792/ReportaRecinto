package com.example.reportarecinto.ui.calendario

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.reportarecinto.viewmodel.ReporteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCalendario(
    viewModel: ReporteViewModel,
    esAdmin: Boolean = false
) {
    val contexto = LocalContext.current
    val eventos by viewModel.eventosCalendario.collectAsState()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var fechaInput by remember { mutableStateOf("") }
    var tituloInput by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf("Día Festivo") }
    var menuTipoExpandido by remember { mutableStateOf(false) }

    var errorFecha by remember { mutableStateOf<String?>(null) }
    var errorTitulo by remember { mutableStateOf<String?>(null) }

    val tiposDisponibles = listOf("Día Festivo", "Próxima Actividad")

    LaunchedEffect(Unit) {
        viewModel.cargarCalendarioEscolar()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Agenda Escolar", style = MaterialTheme.typography.headlineMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (esAdmin) {
                    FilledTonalButton(
                        onClick = {
                            mostrarFormulario = !mostrarFormulario
                            errorFecha = null
                            errorTitulo = null
                        }
                    ) {
                        Text(if (mostrarFormulario) "✕ Cerrar" else "+ Nuevo")
                    }
                }
                TextButton(onClick = { viewModel.cargarCalendarioEscolar() }) {
                    Text("🔄")
                }
            }
        }

        Text(
            text = "Próximas evaluaciones, actividades y feriados oficiales",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )

        // Formulario exclusivo para Administrador con retroalimentación visual por campo
        AnimatedVisibility(visible = esAdmin && mostrarFormulario) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Registrar evento en Agenda",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Selector de Tipo: Día Festivo o Próxima Actividad
                    ExposedDropdownMenuBox(
                        expanded = menuTipoExpandido,
                        onExpandedChange = { menuTipoExpandido = !menuTipoExpandido }
                    ) {
                        OutlinedTextField(
                            value = tipoSeleccionado,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipo de evento") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuTipoExpandido)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                        )
                        ExposedDropdownMenu(
                            expanded = menuTipoExpandido,
                            onDismissRequest = { menuTipoExpandido = false }
                        ) {
                            tiposDisponibles.forEach { tipo ->
                                DropdownMenuItem(
                                    text = { Text(tipo) },
                                    onClick = {
                                        tipoSeleccionado = tipo
                                        menuTipoExpandido = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Campo Fecha con validación visual por campo
                    OutlinedTextField(
                        value = fechaInput,
                        onValueChange = {
                            fechaInput = it
                            if (errorFecha != null) errorFecha = null
                        },
                        label = { Text("Fecha (AAAA-MM-DD)") },
                        placeholder = { Text("Ej: 2026-12-20") },
                        isError = errorFecha != null,
                        trailingIcon = {
                            if (errorFecha != null) {
                                Text("⚠️")
                            }
                        },
                        supportingText = {
                            errorFecha?.let {
                                Text(text = it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Campo Nombre con validación visual por campo
                    OutlinedTextField(
                        value = tituloInput,
                        onValueChange = {
                            tituloInput = it
                            if (errorTitulo != null) errorTitulo = null
                        },
                        label = { Text("Nombre del festivo o actividad") },
                        placeholder = { Text("Ej: Ceremonia de Cierre") },
                        isError = errorTitulo != null,
                        trailingIcon = {
                            if (errorTitulo != null) {
                                Text("⚠️")
                            }
                        },
                        supportingText = {
                            errorTitulo?.let {
                                Text(text = it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val (errF, errT) = viewModel.validarNuevoEvento(fechaInput, tituloInput)
                            errorFecha = errF
                            errorTitulo = errT

                            if (errF == null && errT == null) {
                                viewModel.agregarEventoCalendario(
                                    fecha = fechaInput,
                                    titulo = tituloInput,
                                    tipo = tipoSeleccionado
                                )
                                Toast.makeText(contexto, "$tipoSeleccionado agregado a la agenda", Toast.LENGTH_SHORT).show()
                                fechaInput = ""
                                tituloInput = ""
                                mostrarFormulario = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar en Agenda")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            items(eventos) { evento ->
                val icono = when (evento.tipo) {
                    "Evaluación" -> "📚"
                    "Próxima Actividad" -> "🎯"
                    "Día Festivo" -> "🎉"
                    else -> "📅"
                }
                val colorTarjeta = when (evento.tipo) {
                    "Evaluación" -> MaterialTheme.colorScheme.primaryContainer
                    "Próxima Actividad" -> MaterialTheme.colorScheme.tertiaryContainer
                    "Día Festivo" -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = colorTarjeta)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$icono ${evento.localName}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Fecha: ${evento.date}")
                            Text(
                                text = "Categoría: ${evento.tipo}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (esAdmin && evento.esManual) {
                            TextButton(
                                onClick = {
                                    viewModel.eliminarEventoCalendario(evento.id)
                                    Toast.makeText(contexto, "Evento eliminado", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Text("Eliminado")
                            }
                        }
                    }
                }
            }
        }
    }
}