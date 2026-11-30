package com.example.reportarecinto.ui.calendario

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.reportarecinto.viewmodel.ReporteViewModel

@Composable
fun PantallaCalendario(viewModel: ReporteViewModel) {
    val eventos by viewModel.eventosCalendario.collectAsState()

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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Agenda Escolar", style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = { viewModel.cargarCalendarioEscolar() }) {
                Text("🔄")
            }
        }

        Text(
            text = "Próximas evaluaciones y feriados oficiales (API externa)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn {
            items(eventos) { evento ->
                val esEvaluacion = evento.tipo == "Evaluación"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (esEvaluacion)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (esEvaluacion) "📚 ${evento.localName}" else "📅 ${evento.localName}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Fecha: ${evento.date}")
                        Text(
                            text = "Origen: ${evento.tipo}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}