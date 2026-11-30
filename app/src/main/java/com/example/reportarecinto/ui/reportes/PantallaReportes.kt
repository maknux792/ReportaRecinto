package com.example.reportarecinto.ui.reportes

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.reportarecinto.model.Reporte
import com.example.reportarecinto.viewmodel.ReporteViewModel
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaReportes(
    viewModel: ReporteViewModel,
    correoUsuarioActual: String,
    onReporteGuardado: () -> Unit = {}
) {
    val contexto = LocalContext.current
    val cargando by viewModel.cargando.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()

    LaunchedEffect(mensajeError) {
        mensajeError?.let { error ->
            Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
        }
    }

    val lugaresDisponibles = listOf(
        "Enfermería", "Sala PIE", "Sala Sensorial", "Salas de Clases", "Pasillos",
        "Salas de Computación", "Centro de Innovación Escolar", "Casino",
        "Biblioteca", "Sala de Profesores", "Invernadero", "Cancha"
    )

    fun calcularPrioridad(lugar: String): String {
        return when (lugar) {
            "Enfermería", "Sala PIE", "Sala Sensorial", "Salas de Clases", "Pasillos" -> "Alta"
            "Salas de Computación", "Centro de Innovación Escolar", "Casino" -> "Media"
            else -> "Baja"
        }
    }

    var titulo by remember { mutableStateOf("") }
    var nombreUsuario by remember { mutableStateOf("") }
    var lugarSeleccionado by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var uriImagenSeleccionada by remember { mutableStateOf<Uri?>(null) }
    var fotoCamara by remember { mutableStateOf<Bitmap?>(null) }
    var menuLugarExpandido by remember { mutableStateOf(false) }

    // Recurso Nativo 1: Galería
    val selectorImagenLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            uriImagenSeleccionada = uri
            fotoCamara = null
            Toast.makeText(contexto, "Imagen adjuntada desde galería", Toast.LENGTH_SHORT).show()
        }
    }

    // Recurso Nativo 2: Cámara
    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            fotoCamara = bitmap
            try {
                val archivoTemporal = File(contexto.cacheDir, "foto_reporte_${System.currentTimeMillis()}.jpg")
                FileOutputStream(archivoTemporal).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                uriImagenSeleccionada = Uri.fromFile(archivoTemporal)
                Toast.makeText(contexto, "Foto capturada con cámara", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(contexto, "Error al guardar la foto", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Solicitud segura de permiso de Cámara en tiempo de ejecución
    val launcherPermisoCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            launcherCamara.launch(null)
        } else {
            Toast.makeText(contexto, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    // Animación funcional: color dinámico del botón según si el formulario está completo
    val formularioCompleto = titulo.isNotBlank() &&
            nombreUsuario.isNotBlank() &&
            lugarSeleccionado.isNotBlank() &&
            descripcion.isNotBlank() &&
            uriImagenSeleccionada != null

    val colorBotonGuardar by animateColorAsState(
        targetValue = if (formularioCompleto) MaterialTheme.colorScheme.primary else Color.Gray,
        label = "colorBotonGuardar"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Crear reporte", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título del reporte") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = nombreUsuario,
            onValueChange = { nombreUsuario = it },
            label = { Text("Nombre de quien registra") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        ExposedDropdownMenuBox(
            expanded = menuLugarExpandido,
            onExpandedChange = { menuLugarExpandido = !menuLugarExpandido }
        ) {
            OutlinedTextField(
                value = if (lugarSeleccionado.isEmpty()) "Seleccione un lugar..." else lugarSeleccionado,
                onValueChange = {},
                readOnly = true,
                label = { Text("Lugar del recinto") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuLugarExpandido) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
            )
            ExposedDropdownMenu(
                expanded = menuLugarExpandido,
                onDismissRequest = { menuLugarExpandido = false }
            ) {
                lugaresDisponibles.forEach { lugar ->
                    DropdownMenuItem(
                        text = { Text(lugar) },
                        onClick = {
                            lugarSeleccionado = lugar
                            menuLugarExpandido = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción de la problemática") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Botón Recurso Nativo 1: Galería
        OutlinedButton(
            onClick = { selectorImagenLauncher.launch("image/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (uriImagenSeleccionada != null && fotoCamara == null)
                    "✓ Foto Adjuntada (Galería)"
                else
                    "🖼️ Galería"
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Botón Recurso Nativo 2: Cámara
        OutlinedButton(
            onClick = {
                val tienePermiso = ContextCompat.checkSelfPermission(
                    contexto,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED

                if (tienePermiso) {
                    launcherCamara.launch(null)
                } else {
                    launcherPermisoCamara.launch(Manifest.permission.CAMERA)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (fotoCamara != null)
                    "✓ Foto Capturada (Cámara)"
                else
                    "📸 Tomar Foto "
            )
        }

        // Animación funcional: vista previa de la foto tomada con cámara
        AnimatedVisibility(
            visible = fotoCamara != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            fotoCamara?.let { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Evidencia capturada con cámara",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (titulo.isBlank() || nombreUsuario.isBlank() || descripcion.isBlank() || lugarSeleccionado.isBlank()) {
                    Toast.makeText(contexto, "Complete todos los campos y seleccione un lugar", Toast.LENGTH_SHORT).show()
                } else if (uriImagenSeleccionada == null) {
                    Toast.makeText(contexto, "Debe adjuntar o tomar una foto", Toast.LENGTH_SHORT).show()
                } else {
                    val prioridadOculta = calcularPrioridad(lugarSeleccionado)
                    val nuevoReporte = Reporte(
                        titulo = titulo,
                        nombreUsuario = nombreUsuario,
                        correoUsuario = correoUsuarioActual,
                        lugar = lugarSeleccionado,
                        descripcion = descripcion,
                        prioridad = prioridadOculta,
                        fotoUri = uriImagenSeleccionada.toString(),
                        estado = "Recibido"
                    )
                    viewModel.crearReporte(nuevoReporte) {
                        Toast.makeText(contexto, "Reporte enviado al servidor", Toast.LENGTH_SHORT).show()
                        onReporteGuardado()
                    }
                }
            },
            enabled = !cargando,
            colors = ButtonDefaults.buttonColors(containerColor = colorBotonGuardar),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (cargando) "Enviando..." else "Guardar reporte")
        }
    }
}