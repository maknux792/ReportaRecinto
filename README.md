Informe de Desarrollo de Aplicación Móvil: ReportaRecinto 
1. Introducción y Objetivo del ProyectoReportaRecinto  es una aplicación móvil nativa para Android desarrollada en Kotlin y Jetpack Compose, orientada a la gestión y reporte de incidencias de infraestructura dentro de un establecimiento educacional. Su objetivo es centralizar los reportes realizados por estudiantes o funcionarios, asignarles prioridad automática según criticidad y permitir a los administradores dar seguimiento y solución trazable.

2. Arquitectura del Software (MVVM)
   El proyecto implementa el patrón arquitectónico MVVM (Model - View - ViewModel) con separación estricta de responsabilidades:

Capa Model (model/): Define las entidades de dominio (Reporte, Usuario, EventoCalendario) y encapsula las reglas de negocio puras (ReglasReporte), desacopladas del framework de Android para facilitar su verificación mediante pruebas unitarias.

Capa Data (data/): Implementa el patrón Repository (ReporteRepository) bajo una estrategia Offline-First. Coordina la comunicación remota mediante Retrofit hacia el backend REST propio en Spring Boot (ReporteApiService, UsuarioApiService) y hacia una API externa pública de calendario (CalendarioApiService), respaldando la información en una base de datos local SQLite (ReporteDatabaseHelper) con control de estado de sincronización (sincronizado = 0/1).

Capa ViewModel (viewmodel/): Gestiona el estado reactivo de la interfaz (ReporteViewModel) utilizando corrutinas de Kotlin (viewModelScope) y flujos de estado (StateFlow), evitando bloqueos en el hilo principal (UI Thread).

Capa View (ui/): Construida declarativamente con Jetpack Compose y Material Design 3, organizada por módulos funcionales (inicio, auth, reportes, admin, calendario).

3. Funcionalidades Principales y Control de Roles

Autenticación y Autorización por Roles: Diferencia entre perfiles USUARIO y ADMIN. El acceso al panel de administración y la gestión de estados de tickets se restringen visual y lógicamente según el rol autenticado.

Gestión de Tickets con Evidencia Fotográfica: Permite crear incidencias seleccionando recinto, descripción, prioridad calculada automáticamente y adjuntando fotografías desde la galería del dispositivo mediante ActivityResultContracts.GetContent().

Persistencia Offline-First: Ante pérdida de conectividad con el servidor, los tickets se almacenan localmente en SQLite y se sincronizan automáticamente al restablecerse la conexión.

Integración con API Externa: Consumo de servicio REST externo (date.nager.at) mediante Retrofit para obtener feriados oficiales y cruzarlos en una vista de agenda con las próximas evaluaciones del recinto.

4. Estrategia de Pruebas y Calidad

Pruebas Unitarias (src/test): Implementadas con JUnit 4 y MockK siguiendo el patrón AAA (Arrange, Act, Assert) para validar las reglas de negocio y el comportamiento del ViewModel sin depender de red ni emulador.

Pruebas Instrumentadas (src/androidTest): Ejecutadas sobre entorno Android para verificar las operaciones CRUD y de sincronización en SQLite.

Pruebas de API REST: Validación de endpoints (GET, POST, PUT, DELETE) y códigos de estado HTTP mediante Postman.