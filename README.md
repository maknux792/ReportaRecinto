# ReportaRecinto (reportEdu)

Aplicación móvil nativa para Android desarrollada en **Kotlin** y **Jetpack Compose** para la gestión, reporte y seguimiento de incidencias de infraestructura y equipamiento en establecimientos educacionales. Integra persistencia híbrida (API REST en Spring Boot + respaldo local en SQLite), autenticación de usuarios, consumo de API externa de feriados oficiales y firma digital para distribución.

## 1. Integrantes del Equipo
* Tiare Canning
* Giordano Rojas

**Asignatura:** DSY1105 – Desarrollo de Aplicaciones Móviles (Evaluación Final Transversal)  
**Institución:** Duoc UC

---

## 2. Funcionalidades Principales
* **Autenticación y Control de Roles:** Inicio de sesión con validación contra backend (`UsuarioApiService`) y respaldo local, diferenciando entre perfil **Usuario** (creación y seguimiento de reportes) y **Administrador** (gestión de estados, edición/resolución de incidencias y administración de eventos en la agenda).
* **Gestión de Reportes (CRUD completo):**
  * **Crear:** Registro de incidencias con título, ubicación dentro del recinto, descripción detallada, fotografía capturada con cámara nativa y cálculo automático de prioridad (`Alta`, `Media`, `Baja`) según criticidad del espacio.
  * **Leer:** Listado dinámico con estado de conexión en tiempo real e indicadores visuales de sincronización.
  * **Actualizar y Eliminar:** Modificación de estado (`Pendiente`, `En Proceso`, `Solucionado`) y administración de registros.
* **Validación Visual de Formularios:** Retroalimentación inmediata por campo (`isError`, íconos de alerta y mensajes `supportingText`) desacoplada en la capa `ViewModel` y `ReglasReporte`.
* **Arquitectura Offline-First (Spring Boot + SQLite):** Sincronización automática contra backend REST en Spring Boot con respaldo transparente en base de datos local SQLite cuando no hay conectividad, garantizando la continuidad operativa sin pérdida de datos.
* **Agenda Escolar y Feriados Oficiales:** Pantalla de calendario que combina evaluaciones académicas internas, feriados nacionales obtenidos dinámicamente desde una API externa y un módulo administrativo para registrar o eliminar manualmente días festivos y próximas actividades.
* **Calidad y Seguridad:** Suite de pruebas unitarias con JUnit 4, MockK y Kotlinx Coroutines Test con cobertura superior al 80% (**94% en `ReporteViewModel`**) y compilación de APK de producción firmado digitalmente (`app-release.apk`).

---

## 3. Endpoints Utilizados

### A. Backend Propio (Spring Boot REST API)
* **Base URL:** `"https://backendreportedu.onrender.com/"` (configurado en `RetrofitClient.kt` con OkHttp + `GsonConverterFactory` y timeout de 20s; en dispositivo físico mediante `adb reverse tcp:8080 tcp:8080`)

**Servicio de Reportes (`ReporteApiService`)**

| Método HTTP | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/reportes` | Obtiene el listado completo de reportes registrados. |
| `POST` | `/api/reportes` | Crea y almacena un nuevo reporte de incidencia. |
| `PUT` | `/api/reportes/{id}` | Actualiza los datos o el estado de un reporte existente. |
| `DELETE` | `/api/reportes/{id}` | Elimina un reporte por su identificador. |

**Servicio de Usuarios (`UsuarioApiService`)**

| Método HTTP | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/usuarios` | Obtiene los usuarios registrados para validación de acceso y roles. |
| `POST` | `/api/usuarios/login` | Autentica credenciales de usuario (`Usuario` / `Admin`). |

### B. API Externa (Nager.Date Public Holidays API)
* **Base URL:** `https://date.nager.at/` (configurado en `RetrofitClient.calendarioApi`)

| Método HTTP | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/v3/PublicHolidays/{year}/{countryCode}` | Consulta los feriados oficiales de Chile (`2026/CL`) para integrarlos junto a las evaluaciones y eventos institucionales en la Agenda Escolar. |

---

## 4. Pasos para Ejecutar el Proyecto

### Requisitos Previos
* Android Studio (Ladybug / Meerkat o superior) con Android SDK 26+ (compilado con `compileSdk = 37`).
* JDK 11 o superior (compatible con JDK 25 mediante configuración Gradle).
* Servidor backend Spring Boot ejecutándose en `"https://backendreportedu.onrender.com/"` (opcional para operación offline, ya que la app funciona con respaldo SQLite).

### Ejecución de la Aplicación
1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/maknux792/ReportaRecinto.git](https://github.com/maknux792/ReportaRecinto.git)
   cd ReportaRecinto