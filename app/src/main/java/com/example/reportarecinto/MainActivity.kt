package com.example.reportarecinto

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.reportarecinto.data.ReporteDatabaseHelper
import com.example.reportarecinto.data.ReporteRepository
import com.example.reportarecinto.ui.admin.PantallaAdmin
import com.example.reportarecinto.ui.auth.PantallaLogin
import com.example.reportarecinto.ui.calendario.PantallaCalendario
import com.example.reportarecinto.ui.inicio.PantallaInicio
import com.example.reportarecinto.ui.reportes.ListaReportes
import com.example.reportarecinto.ui.reportes.PantallaReportes
import com.example.reportarecinto.ui.theme.ReportaRecintoTheme
import com.example.reportarecinto.viewmodel.ReporteViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val reporteViewModel: ReporteViewModel by lazy {
        val dbHelper = ReporteDatabaseHelper(applicationContext)
        val repository = ReporteRepository(dbHelper)
        ReporteViewModel(repository)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ReportaRecintoTheme {
                var enBienvenida by remember { mutableStateOf(true) }
                var sesionIniciada by remember { mutableStateOf(false) }
                var pantallaActual by remember { mutableIntStateOf(0) }
                var correoActual by remember { mutableStateOf("") }
                var esAdminActual by remember { mutableStateOf(false) }

                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                fun cerrarSesion() {
                    Toast.makeText(applicationContext, "Sesión cerrada", Toast.LENGTH_SHORT).show()
                    correoActual = ""
                    esAdminActual = false
                    pantallaActual = 0
                    sesionIniciada = false
                    enBienvenida = true
                }

                when {
                    // 1. BIENVENIDA
                    enBienvenida -> {
                        PantallaInicio(onComenzarClick = { enBienvenida = false })
                    }

                    // 2. INICIO DE SESIÓN
                    !sesionIniciada -> {
                        PantallaLogin(
                            onLoginExitoso = { esAdmin, correo ->
                                sesionIniciada = true
                                esAdminActual = esAdmin
                                correoActual = correo
                                pantallaActual = if (esAdmin) 2 else 0
                                reporteViewModel.cargarReportes()
                            }
                        )
                    }

                    // 3. APLICACIÓN PRINCIPAL
                    else -> {
                        ModalNavigationDrawer(
                            drawerState = drawerState,
                            drawerContent = {
                                ModalDrawerSheet {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = if (esAdminActual) "reportEdu - Admin" else "reportEdu - Menú",
                                        style = MaterialTheme.typography.titleLarge,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                    HorizontalDivider()
                                    NavigationDrawerItem(
                                        label = { Text("Mis Tickets") },
                                        selected = pantallaActual == 0,
                                        onClick = {
                                            pantallaActual = 0
                                            scope.launch { drawerState.close() }
                                        }
                                    )
                                    NavigationDrawerItem(
                                        label = { Text("Crear Ticket") },
                                        selected = pantallaActual == 1,
                                        onClick = {
                                            pantallaActual = 1
                                            scope.launch { drawerState.close() }
                                        }
                                    )

                                    // SOLO SE MUESTRA SI ES ADMINISTRADOR
                                    if (esAdminActual) {
                                        NavigationDrawerItem(
                                            label = { Text("Panel Admin") },
                                            selected = pantallaActual == 2,
                                            onClick = {
                                                pantallaActual = 2
                                                scope.launch { drawerState.close() }
                                            }
                                        )
                                    }

                                    NavigationDrawerItem(
                                        label = { Text("Agenda y Evaluaciones") },
                                        selected = pantallaActual == 3,
                                        onClick = {
                                            pantallaActual = 3
                                            scope.launch { drawerState.close() }
                                        }
                                    )
                                    Spacer(modifier = Modifier.weight(1f))

                                    NavigationDrawerItem(
                                        label = { Text("🚪 Cerrar Sesión") },
                                        selected = false,
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            cerrarSesion()
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        ) {
                            Scaffold(
                                topBar = {
                                    TopAppBar(
                                        title = { Text("reportEdu") },
                                        navigationIcon = {
                                            IconButton(onClick = {
                                                scope.launch { drawerState.open() }
                                            }) {
                                                Text("☰", style = MaterialTheme.typography.headlineMedium)
                                            }
                                        },
                                        actions = {
                                            TextButton(onClick = { cerrarSesion() }) {
                                                Text("Salir")
                                            }
                                        }
                                    )
                                },
                                bottomBar = {
                                    NavigationBar {
                                        NavigationBarItem(
                                            icon = { Text("📋") },
                                            label = { Text("Tickets") },
                                            selected = pantallaActual == 0,
                                            onClick = { pantallaActual = 0 }
                                        )
                                        NavigationBarItem(
                                            icon = { Text("➕") },
                                            label = { Text("Crear") },
                                            selected = pantallaActual == 1,
                                            onClick = { pantallaActual = 1 }
                                        )

                                        // SOLO SE MUESTRA SI ES ADMINISTRADOR
                                        if (esAdminActual) {
                                            NavigationBarItem(
                                                icon = { Text("⚙️") },
                                                label = { Text("Admin") },
                                                selected = pantallaActual == 2,
                                                onClick = { pantallaActual = 2 }
                                            )
                                        }

                                        NavigationBarItem(
                                            icon = { Text("📅") },
                                            label = { Text("Agenda") },
                                            selected = pantallaActual == 3,
                                            onClick = { pantallaActual = 3 }
                                        )
                                    }
                                }
                            ) { innerPadding ->
                                Surface(modifier = Modifier.padding(innerPadding)) {
                                    when (pantallaActual) {
                                        0 -> ListaReportes(
                                            viewModel = reporteViewModel,
                                            correoUsuarioActual = correoActual
                                        )
                                        1 -> PantallaReportes(
                                            viewModel = reporteViewModel,
                                            correoUsuarioActual = correoActual,
                                            onReporteGuardado = { pantallaActual = 0 }
                                        )
                                        2 -> {
                                            if (esAdminActual) {
                                                PantallaAdmin(viewModel = reporteViewModel)
                                            } else {
                                                ListaReportes(
                                                    viewModel = reporteViewModel,
                                                    correoUsuarioActual = correoActual
                                                )
                                            }
                                        }
                                        3 -> PantallaCalendario(
                                            viewModel = reporteViewModel,
                                            esAdmin = esAdminActual
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}