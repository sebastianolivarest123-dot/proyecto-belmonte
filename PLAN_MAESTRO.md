# Plan Maestro — Proyecto Belmonte

> **Fuente de verdad:** `docs/Proyecto_Belmonte.pdf` (sección "Cronograma" excluida por regla del proyecto) y auditoría integral del código existente en `belmonte-android/`.  
> **Decisiones confirmadas por el desarrollador:**
> 1. Mantener `minSdk = 36` en `belmonte-android/`.
> 2. Base de datos **MySQL / XAMPP** local activa en el puerto **`3306`**.
> 3. Backend en **`belmonte-backend/`** con enfoque de **Microservicios bajo arquitectura MVC** (`Controller` → `Service` → `Repository` → `Model` + `DTO` + `Exception`).

---

## Tabla de Contenidos
1. [Auditoría Visual y de UX/UI de `belmonte-android/`](#1-auditoría-visual-y-de-uxui-de-belmonte-android)
2. [Brechas Funcionales entre el Prototipo Actual y `Proyecto_Belmonte.pdf`](#2-brechas-funcionales-entre-el-prototipo-actual-y-proyecto_belmontepdf)
3. [Diseño del Backend en `belmonte-backend/` (Spring Boot + MySQL)](#3-diseño-del-backend-en-belmonte-backend-spring-boot--mysql)
4. [Plan de Conexión Front–Back y Batería de Pruebas Automatizadas](#4-plan-de-conexión-frontback-y-batería-de-pruebas-automatizadas)
5. [Fases de Ejecución y Puntos a Confirmar](#5-fases-de-ejecución-y-puntos-a-confirmar)

---

## 1. Auditoría Visual y de UX/UI de `belmonte-android/`

### 1.1 Hallazgos de la auditoría del prototipo actual

Se inspeccionaron las 14 vistas Compose, el sistema de tema (`Color.kt`, `Theme.kt`, `Type.kt`), `MainActivity.kt` y `AppNavigation.kt`. El prototipo es funcional localmente, pero presenta problemas claros de consistencia visual, legibilidad en modo oscuro, ergonomía y feedback al usuario:

| Área | Hallazgo concreto en el código actual | Impacto en UX/UI |
|---|---|---|
| **Tema y Modo Oscuro** | `MainActivity.kt` y `AppNavigation.kt` anidan dos `Belmonte_appTheme` distintos. Múltiples vistas hardcodean colores claros (`DarkBlueText`, `LightGrayInput`, `Color.White`, `Color.Black`, `Color.Gray`) en `usuario_menuprincipal.kt`, `usuario_listaviajes.kt`, `conductor_listacarreras.kt`, `compartido_login.kt`, `usuario_registro.kt` y `compartido_BandejaNotificaciones.kt`. | En modo oscuro hay textos oscuros sobre fondos oscuros (ilegibles) y paneles blancos brillantes que rompen la armonía visual. |
| **TopBar / BottomBar y Edge-to-Edge** | `MainActivity` activa `enableEdgeToEdge()`, pero `usuario_registro.kt` dibuja un `Box(height = 64.dp)` sin `statusBarsPadding()`, `compartido_BottomBar.kt` muestra solo el texto `"DuocUC"` sin `navigationBarsPadding()`, y `usuario_BottomBar.kt` tiene un `Row` de altura **`0.dp`** con un FAB flotando sin barra real. | Solapamiento con la barra de estado/gestos en Android moderno y navegación inferior confusa o sin utilidad real. |
| **Tipografía** | `Type.kt` solo define `bodyLarge`; el resto está comentado. Todos los tamaños (`10.sp` a `22.sp`) están escritos manualmente en cada `Text`. | Falta de jerarquía visual coherente y dificultad de mantenimiento/escalado accesible. |
| **Overflow y Layouts** | `usuario_listaviajes.kt` y `administrador_estadoviajes.kt` colocan 6 `FilterChip` dentro de un `Row` fijo **sin scroll horizontal**. `conductor_listacarreras.kt` fija la línea del timeline a `height(180.dp)`. `conductor_detalleviaje.kt` apila 3 botones con ícono + texto en una fila estrecha. | Chips recortados o ilegibles en pantallas estándar (<400dp), conectores desalineados y botones sobrecargados. |
| **Formularios y Errores de Flujo** | `usuario_formularioviaje.kt` pide fecha y hora como texto libre (sin selectores), no valida campos vacíos, y al pulsar "Enviar" activa `solicitudEnviada = true` e inmediatamente llama `onEnviarSolicitud()` (navegando fuera de la pantalla antes de mostrar el diálogo). `compartido_login.kt` y `usuario_registro.kt` no tienen botón para mostrar/ocultar contraseña ni estado de carga. | Alta fricción al ingresar datos, riesgo de formatos inválidos y confirmación invisible. |
| **Jerarquía y Semántica Visual** | El botón principal de Login usa `ButtonGray` (`#7B8A9E`) con borde duro de `2.dp` (parece deshabilitado). En `conductor_detalleviaje.kt`, las tarjetas activas mezclan fondo azul marino con botones verde intenso + rojo intenso + outline blanco, habilitando `Iniciar` y `Finalizar` simultáneamente. En `administrador_estadoviajes.kt`, los viajes `PENDIENTE`/`ACEPTADO` se etiquetan en rojo como `"INACTIVO"`. | Confusión sobre la acción principal disponible y semántica engañosa de estados. |
| **Micro-interacciones y Feedback** | Solo existen 2 `AnimatedVisibility` básicos. Sin transiciones en `NavHost`, sin `PullToRefresh`, sin estados vacíos ilustrados, sin `ModalBottomSheet` para notificaciones (actualmente un `Card` superpuesto sin scrim), y uso inconsistente de `Toast` vs `Snackbar`. | Sensación estática de prototipo temprano y poca claridad tras acciones asíncronas. |

---

### 1.2 Plan de modernización visual y UX/UI (Material Design 3)

Todos los cambios preservarán intactos los flujos existentes de Pasajero/Solicitante, Conductor y Administrador, elevando la calidad a una aplicación corporativa moderna de movilidad.

#### A. Paleta de colores corporativa (Light & Dark M3)
Se unificará un único `Belmonte_appTheme` en `AppNavigation` (sincronizando `statusBar` y `navigationBar` con `enableEdgeToEdge`) y se eliminará el 100% de los colores hardcodeados:

- **Marca (Primarios):**
  - `BelmonteNavy` (`#0B2E52`) — identidad corporativa en headers, acentos principales en modo claro.
  - `BelmonteRoyal` (`#1D63DC`) — acento interactivo principal (CTAs en modo oscuro, indicadores activos, FAB).
  - `BelmonteSkyContainer` (`#DCE8FF` claro / `#133463` oscuro) — contenedores tonales suaves (`primaryContainer`).
- **Superficies y Neutros (Slate moderno):**
  - **Modo Claro:** `background = #F6F8FB`, `surface = #FFFFFF`, `surfaceVariant / surfaceContainer = #EDF1F7`, `outlineVariant = #D5DDE8`, `onSurface = #0F172A`, `onSurfaceVariant = #475569`.
  - **Modo Oscuro:** `background = #08121E`, `surface = #0F1D2E`, `surfaceVariant / surfaceContainer = #172A40`, `outlineVariant = #29405B`, `onSurface = #F1F5F9`, `onSurfaceVariant = #94A3B8`.
- **Paleta semántica de estados (accesible en Light y Dark):**
  - `PENDIENTE`: Ámbar (`#D97706` / contenedor suave `#FEF3C7` claro, `#452B06` oscuro).
  - `ASIGNADO`: Azul Índigo (`#2563EB` / `#DBEAFE` claro, `#172E5C` oscuro).
  - `EN_CURSO`: Esmeralda/Teal (`#059669` / `#D1FAE5` claro, `#063B2C` oscuro).
  - `FINALIZADO`: Slate/Verde neutro (`#475569` / `#E2E8F0` claro, `#1E293B` oscuro).
  - `RECHAZADO`: Rojo Coral (`#DC2626` / `#FEE2E2` claro, `#4C1111` oscuro).

#### B. Tipografía y Espaciado
- Definir escala tipográfica completa en `Type.kt` (`headlineMedium` 24sp Bold, `titleLarge` 20sp SemiBold, `titleMedium` 16sp SemiBold, `bodyLarge` 15sp Normal, `bodyMedium` 14sp Normal, `labelLarge` 14sp SemiBold, `labelMedium` 12sp Medium, `labelSmall` 11sp SemiBold con `letterSpacing` cuidado).
- Sistema de espaciado base **4dp / 8dp**: márgenes laterales `16.dp`–`20.dp`, separación entre tarjetas `12.dp`, padding interno de tarjetas `16.dp`, radios consistentes (`20.dp` tarjetas principales, `14.dp` botones/campos, `999.dp` chips/badges/pills).
- Áreas táctiles mínimas garantizadas de `48.dp` y respeto estricto de `WindowInsets` (`statusBars`, `navigationBars`, `imePadding` en formularios).

#### C. Renovación de Componentes Material 3 por Pantalla
1. **Componentes Compartidos:**
   - `BelmonteTopBar`: `CenterAlignedTopAppBar` limpio con logo, título contextual, toggle animado de tema claro/oscuro, campana con `BadgedBox` animado y botón de cierre de sesión con diálogo de confirmación.
   - `BelmonteBottomBar`: `NavigationBar` real de Material 3 adaptada a cada rol (Solicitante: *Inicio*, *Solicitar*, *Mis Viajes* + FAB/acceso QR; Conductor: *Hoy*, *Todos*; Admin: *Inicio*, *Solicitudes*, *Modificaciones*, *Flota*), reemplazando la barra estática `"DuocUC"` y el `Row(0.dp)`.
   - `BandejaNotificacionesSheet`: migrada a **`ModalBottomSheet`** con scrim translúcido, botón "Marcar todas como leídas", ícono semántico según tipo de notificación, indicador visual de no leída (punto azul + fondo tonal) y estado vacío ilustrado.
   - `RouteTimelinePreview`: componente visual reutilizable de ruta (punto verde Origen → línea vertical punteada → pin azul Destino + pill opcional de número de vuelo ✈).
2. **Login y Registro (`compartido_login`, `usuario_registro`):**
   - Tarjeta/superficie limpia con `OutlinedTextField` nativos de M3, íconos iniciales, botón de visibilidad de contraseña, validación en línea (`supportingText` + `isError`), botón `FilledButton` de alto contraste con `CircularProgressIndicator` embebido durante autenticación y `DatePickerDialog` para fecha de nacimiento en registro.
3. **Flujo Solicitante (`usuario_menuprincipal`, `usuario_formularioviaje`, `usuario_listaviajes`):**
   - **Menú Principal:** saludo personalizado + resumen del viaje activo/próximo con estado, chofer asignado (nombre real) y acceso rápido a QR cuando el viaje esté `ASIGNADO`; tarjetas de acción modernas (`ElevatedCard` tonales).
   - **Formulario de Viaje:** selector rápido de ubicaciones corporativas georreferenciadas (con coordenadas) + edición libre de dirección/coordenadas, `DatePickerDialog` y `TimePickerDialog` de M3, campo opcional **Número de vuelo** con ícono de avión, stepper `[- 1 +]` para cantidad de pasajeros, campo de observaciones persistido, validación completa antes de enviar y `Snackbar` de éxito al navegar.
   - **Mis Viajes:** `LazyRow` desplazable de `FilterChip` con contador, `PullToRefreshBox`, tarjetas con `RouteTimelinePreview`, nombre real del chofer asignado, botón "Solicitar modificación" en `ModalBottomSheet` con pickers de fecha/hora.
4. **Flujo Conductor (`conductor_listacarreras`, `conductor_detalleviaje`):**
   - Pensado para **uso intensivo en terreno** (botones grandes, alto contraste, mínima distracción).
   - Pestañas/chips superiores: **"Hoy"** (por defecto) y **"Todos mis viajes"**, con `PullToRefreshBox`.
   - Timeline vertical con altura dinámica real (sin `180.dp` fijo).
   - Tarjeta y vista de detalle clara: hora destacada, badge de estado, pasajero con nombre real y teléfono, número de vuelo (si aplica), `RouteTimelinePreview`, y **acciones contextuales por estado**:
     - Si `ASIGNADO`: botón primario **"Iniciar viaje"** + opción secundaria **"Mostrar QR"** + botones explícitos **"Navegar al Origen"** y **"Navegar al Destino"** (abren selector Google Maps / Waze).
     - Si `EN_CURSO`: badge animado pulsante `"EN CURSO"`, botón destacado **"Finalizar viaje"** + botones **"Navegar al Origen"** / **"Navegar al Destino"**.
     - Si `FINALIZADO`: tarjeta compacta en tono neutro de solo lectura.
5. **Flujo Administrador (`administrador_menuprincipal`, `administrador_solicitudes`, `administrador_modificaciones`, `administrador_estadoviajes`):**
   - **Menú Principal:** tarjetas con badges numéricos en vivo (cantidad de solicitudes pendientes y modificaciones por revisar).
   - **Solicitudes:** tarjetas desplegables con `animateContentSize`, `FilterChip` de conductores disponibles (dinámicos desde backend, con avatar de iniciales y check animado), visualización del nombre real del pasajero, número de vuelo y observaciones, y `Snackbar` de confirmación al aprobar/rechazar.
   - **Modificaciones:** comparativa visual clara "Actual → Propuesto" con resaltado de diferencias.
   - **Estado de Viajes (Flota):** filtro de **fecha** (`DatePickerDialog` + chips rápidos "Hoy" / "Todas las fechas"), `LazyRow` de chips por estado, tarjetas de métricas limpias (corrigiendo la etiqueta `"Inactivos"` por `"Pendientes"` y `"Asignados"`), y acción **"Modificar asignación / Reasignar conductor"** en viajes en estado `ASIGNADO`.

#### D. Micro-interacciones y Animaciones
- Transiciones en `NavHost`: `fadeIn(220ms) + slideInHorizontally` y `fadeOut(180ms)`.
- Expansión/colapso suave en tarjetas desplegables (`animateContentSize(spring())` + rotación `animateFloatAsState` del ícono chevron).
- `AnimatedContent` para cambios de estado de viaje, contadores de métricas y badge de notificaciones.
- Pulso sutil (`rememberInfiniteTransition`) en el indicador de estado `EN_CURSO`.
- `SnackbarHost` centralizado para feedback inmediato de operaciones exitosas y errores de red/validación.

---

## 2. Brechas Funcionales entre el Prototipo Actual y `Proyecto_Belmonte.pdf`

Comparativa exhaustiva frente a los requisitos de `docs/Proyecto_Belmonte.pdf` (ignorando "Cronograma"):

| # | Requisito en `Proyecto_Belmonte.pdf` | Estado en `belmonte-android/` actual | Severidad | Acción planificada |
|---|---|---|---|---|
| **B1** | **Backend propio en Spring Boot + API REST + BD relacional** (todo creado por el equipo con datos ficticios). | **No existe** (`belmonte-backend/` vacío). Todo corre offline en SQLite local. | Crítica | Construir `belmonte-backend/` completo en Spring Boot + MySQL + Flyway + DataSeeder ficticio. |
| **B2** | **Cliente HTTP Retrofit** conectado a la API REST. | **No existe**. Sin Retrofit/OkHttp ni permiso `INTERNET` en `AndroidManifest.xml`. | Crítica | Integrar Retrofit + OkHttp + interceptores JWT + `network_security_config` para dev. |
| **B3** | **Autenticación segura: Spring Security + JWT + BCrypt + autorización por rol + sesión/token en Room.** | Contraseñas en texto plano en Room, sin JWT, sin sesión persistente entre reinicios, `fechaNacimiento` ignorada en registro, y `AppDatabase` borra y reinserta conductores en cada arranque. | Crítica | Implementar Spring Security stateless + JWT + BCrypt + `@PreAuthorize` en backend; guardar sesión/JWT en `SesionEntity` (Room) en Android; eliminar precarga destructiva local. |
| **B4** | **Modelo de viaje con georreferenciación y vuelo:** ID, pasajero, fecha/hora, origen + **coordenadas origen**, destino + **coordenadas destino**, **número de vuelo opcional**, estado. | `ViajeEntity` carece de `numeroVuelo`, `origenLat`, `origenLng`, `destinoLat`, `destinoLng`, `observaciones` (el formulario lo pide pero se descarta) y nombres reales de pasajero/conductor. | Alta | Extender entidad en MySQL, DTOs REST y `ViajeEntity` de Room con todos los campos exigidos + catálogo de ubicaciones georreferenciadas de prueba. |
| **B5** | **Ciclo de estados canónico:** `PENDIENTE` → `ASIGNADO` → `EN_CURSO` → `FINALIZADO`. | Usa `EN_CONFIRMACION`, `ACEPTADO`, `RECHAZADO`, `EN_CURSO`, `CONCLUIDO` (e incluso una referencia rota `"ASIGNADO"` en `conductor_listacarreras.kt`). | Alta | Alinear el dominio a `PENDIENTE`, `ASIGNADO`, `EN_CURSO`, `FINALIZADO` (manteniendo `RECHAZADO` para rechazos administrativos) con validación estricta de transiciones en backend. |
| **B6** | **Navegación externa Google Maps / Waze con coordenadas:** botones **"Navegar al Origen"** y **"Navegar al Destino"** mediante Android `Intent`. | `abrirMapa()` solo abre el destino por texto en Google Maps; no soporta origen, ni coordenadas `lat,lng`, ni Waze, ni `<queries>` en Manifest para Android 11+. | Alta | Implementar `NavigationIntentHelper` con acciones separadas **Navegar al Origen** y **Navegar al Destino** usando coordenadas hacia Google Maps o Waze + `<queries>` en Manifest. |
| **B7** | **Funciones del Administrador faltantes:** **modificar asignación de conductor** y **consultar viajes por fecha** + ver detalle completo. | Solo asigna inicialmente; no permite reasignar conductor ni filtrar viajes por fecha; lista de choferes filtrada por 5 nombres hardcodeados en UI. | Media-Alta | Añadir endpoint `PUT /viajes/{id}/asignar` (soporta asignación y reasignación), filtro `fecha` en backend y UI (`DatePicker`), y lista dinámica de conductores. |
| **B8** | **Funciones del Conductor faltantes:** **consultar viajes del día**, ver detalle (origen, destino, vuelo, pasajero), iniciar traslado directo y finalizar traslado controlado. | No filtra viajes del día; "Iniciar" depende únicamente de un QR estático local; permite pulsar "Finalizar" antes de iniciar; muestra `"Usuario 2 ()"`. | Media-Alta | Añadir filtro "Hoy" / "Todos", vista de detalle completa con vuelo y pasajero real, botón directo "Iniciar viaje" (`ASIGNADO → EN_CURSO`) + QR respaldado por token real del backend, y habilitar "Finalizar" solo en `EN_CURSO`. |
| **B9** | **Arquitectura MVVM limpia, validaciones y manejo de errores.** | `UsuarioViewModel`, `ConductorViewModel` y `AdministradorViewModel` existen pero **no se usan**; todo vive en `LoginViewModel` (373 líneas) sin sobrevivir rotación. Formularios permiten envíos vacíos. | Media | Desacoplar en ViewModels por rol con `ViewModelProvider.Factory`, eliminar clases `*Dummy` muertas, agregar validaciones de formulario y manejo centralizado de errores HTTP/red. |
| **B10** | **Pruebas automatizadas reales y entregable APK firmado.** | Solo existen `ExampleUnitTest` y `ExampleInstrumentedTest` por defecto. Se mantiene `minSdk = 36` por decisión del proyecto. | Media | Construir suite completa (Backend JUnit/MockMvc/MySQL por microservicio + Android Unit/Compose UI/Animaciones/Notificaciones/Room) y configurar signing config para APK firmado. |

> **Valor existente que se preserva y mejora:** flujo de solicitudes de modificación de viaje (pasajero → aprobación/rechazo admin manteniendo viaje original si se rechaza), validación de disponibilidad de chofer por horario, bandeja de notificaciones con contador de no leídas, modo claro/oscuro en DataStore y flujo complementario de inicio por QR.

---

## 3. Diseño del Backend en `belmonte-backend/` (Microservicios MVC + Spring Boot + MySQL/XAMPP)

### 3.1 Decisión Arquitectónica: Microservicios con Arquitectura MVC

Siguiendo los requisitos de `docs/Proyecto_Belmonte.pdf` y la decisión confirmada del desarrollador, `belmonte-backend/` se estructura como un **ecosistema de Microservicios Spring Boot con arquitectura MVC** (proyecto multi-módulo Gradle), donde cada microservicio posee sus propias capas estrictas (`controller`, `service`, `repository`, `model`, `dto`, `exception`, `security`) y su propia base de datos en **MySQL/XAMPP (`localhost:3306`)** siguiendo el principio *Database-per-Service*:

| Microservicio / Módulo | Puerto | Base de datos MySQL (3306) | Responsabilidad principal |
|---|---|---|---|
| **`api-gateway`** | `8080` | — (stateless) | Puerta de enlace MVC única para `belmonte-android/` (`http://10.0.2.2:8080/api/v1/**`). Enruta hacia los 3 microservicios de dominio, propaga `Authorization: Bearer` y consolida health check. |
| **`auth-users-service`** | `8081` | `belmonte_auth_db` | Registro, Login, **Spring Security + JWT (HS256) + BCrypt**, perfiles de usuario y catálogo de conductores. |
| **`viajes-service`** | `8082` | `belmonte_viajes_db` | Ciclo de traslados (`PENDIENTE → ASIGNADO → EN_CURSO → FINALIZADO`, `RECHAZADO`), georreferenciación (`lat`/`lng`), `numero_vuelo`, asignación/reasignación de conductores, modificaciones de viaje, QR de inicio, resumen de flota y catálogo de ubicaciones de prueba. |
| **`notificaciones-service`** | `8083` | `belmonte_notificaciones_db` | Bandeja de notificaciones por usuario, contador de no leídas, marcado individual/masivo y recepción de eventos emitidos desde `viajes-service`. |
| **`common-lib`** | librería | — | Componentes transversales sin estado: `JwtService`, `JwtAuthenticationFilter`, `RolUsuario`, excepciones de dominio y `GlobalExceptionHandler` (`ApiErrorResponse`). |

**Stack técnico:**
- **Java 21/25** + **Spring Boot 3.5.x** + **Gradle Multi-Proyecto con Wrapper** (autocontenido).
- **Spring Web MVC**, **Spring Data JPA (Hibernate)**, **Spring Security 6**, **Bean Validation**, **JJWT (HS256)**, **MySQL Connector/J** conectado a **XAMPP (`localhost:3306`, auto-creación de esquemas con `createDatabaseIfNotExist=true`)**.
- **Comunicación síncrona entre microservicios:** Spring `RestClient` (MVC) con header de autenticación interno + propagación de JWT y tolerancia a fallos en el despacho de notificaciones.
- **DTOs con Java `record`** inmutables y validados con `jakarta.validation`.

### 3.2 Estructura de Capas y Módulos

```text
belmonte-backend/
├── settings.gradle.kts / build.gradle.kts / gradlew / gradlew.bat
├── README.md                              # Guía de arranque con MySQL/XAMPP y puertos
├── common-lib/                            # JWT, filtro de seguridad, RolUsuario, excepciones y ApiErrorResponse
├── api-gateway/                           # Puerto 8080 — Proxy MVC único hacia 8081/8082/8083
├── auth-users-service/                    # Puerto 8081 — MVC (controller, service, repository, model, dto, config)
├── viajes-service/                        # Puerto 8082 — MVC (controller, service, repository, model, dto, client, config)
└── notificaciones-service/                # Puerto 8083 — MVC (controller, service, repository, model, dto, config)
```

### 3.3 Esquema de Base de Datos MySQL (MER y Tablas)

```mermaid
erDiagram
    USUARIOS ||--o{ VIAJES : "solicita (solicitante_id)"
    USUARIOS ||--o{ VIAJES : "conduce (conductor_id)"
    USUARIOS ||--o{ NOTIFICACIONES : "recibe (usuario_destino_id)"
    USUARIOS ||--o{ MODIFICACIONES_VIAJE : "solicita / revisa"
    VIAJES ||--o{ MODIFICACIONES_VIAJE : "tiene"
    VIAJES ||--o{ NOTIFICACIONES : "genera"

    USUARIOS {
        bigint id PK
        varchar nombre
        varchar apellido
        varchar correo UK
        varchar telefono
        date fecha_nacimiento
        varchar password_hash
        varchar rol
        boolean activo
        timestamp creado_en
    }

    VIAJES {
        bigint id PK
        varchar codigo UK
        bigint solicitante_id FK
        bigint conductor_id FK
        varchar nombre_pasajero
        varchar telefono_pasajero
        date fecha_viaje
        time hora_partida
        varchar origen_direccion
        decimal origen_lat
        decimal origen_lng
        varchar destino_direccion
        decimal destino_lat
        decimal destino_lng
        varchar numero_vuelo
        int cantidad_pasajeros
        text observaciones
        varchar estado
        varchar qr_token UK
        datetime iniciado_en
        datetime finalizado_en
        timestamp creado_en
        timestamp actualizado_en
    }

    MODIFICACIONES_VIAJE {
        bigint id PK
        bigint viaje_id FK
        bigint solicitada_por_id FK
        bigint revisada_por_id FK
        varchar nuevo_destino_direccion
        decimal nuevo_destino_lat
        decimal nuevo_destino_lng
        date nueva_fecha_viaje
        time nueva_hora_partida
        varchar nuevo_numero_vuelo
        varchar motivo
        varchar estado
        timestamp creada_en
        datetime resuelta_en
    }

    NOTIFICACIONES {
        bigint id PK
        bigint usuario_destino_id FK
        bigint viaje_id FK
        varchar titulo
        varchar mensaje
        varchar tipo
        boolean leida
        timestamp creada_en
    }

    UBICACIONES_REFERENCIA {
        bigint id PK
        varchar nombre
        varchar direccion
        decimal latitud
        decimal longitud
        varchar categoria
    }
```

**Detalles clave del esquema:**
- **Índices:** `idx_viajes_estado_fecha (estado, fecha_viaje)`, `idx_viajes_conductor_fecha (conductor_id, fecha_viaje, hora_partida)`, `idx_viajes_solicitante (solicitante_id, fecha_viaje)`, `idx_notif_usuario_leida (usuario_destino_id, leida, creada_en)`.
- **Integridad:** Foreign keys estrictas, `correo` y `codigo` y `qr_token` con restricción `UNIQUE`, coordenadas en `DECIMAL(10,7)` para precisión de GPS sin errores de punto flotante.
- **Datos ficticios iniciales (idempotentes, sin borrar datos previos):**
  - 1 Administrador (`admin@belmonte.com` / `admin123` hasheado con BCrypt).
  - Los 5 conductores oficiales del prototipo (Sebastián Olivares, Verónica Espinosa, Alexis Parra, Tomás Olivares, Daniela León) con correos, contraseñas BCrypt y teléfonos ficticios.
  - 2 solicitantes corporativos de prueba (`pasajero@belmonte.com`, `ejecutivo@belmonte.com`).
  - Catálogo `ubicaciones_referencia` con 8–10 puntos corporativos/aeropuerto georreferenciados reales de prueba (ej. Aeropuerto AMB `-33.3929000, -70.7858000`, DuocUC San Joaquín `-33.5001000, -70.6166000`, Costanera Center `-33.4172000, -70.6067000`, Plaza de Maipú `-33.5106000, -70.7573000`, Hotel W Santiago `-33.4146000, -70.6000000`, Estación Central `-33.4519000, -70.6791000`).
  - Viajes de demostración en distintos estados (`PENDIENTE`, `ASIGNADO`, `EN_CURSO`, `FINALIZADO`).

### 3.4 Autenticación, Seguridad y Control de Acceso (RBAC)

- **Spring Security 6** en modo `STATELESS` (sin sesiones HTTP, CSRF deshabilitado para API REST con Bearer token).
- **BCryptPasswordEncoder** (factor 10) para todas las contraseñas.
- **JWT (HS256):** generado al hacer login/registro, con claims `sub` (correo), `uid` (id usuario), `rol` (`SOLICITANTE` | `CONDUCTOR` | `ADMINISTRADOR`), `nombre`, `iat`, `exp` (24h configurable).
- **Doble capa de autorización:**
  1. Nivel de endpoint (`@PreAuthorize("hasRole('...')")`).
  2. Nivel de recurso en `Service` (validación de ownership: un `SOLICITANTE` solo accede/modifica sus propios viajes; un `CONDUCTOR` solo inicia/finaliza viajes asignados a su `id`).
- **Máquina de estados validada en servidor:**
  - `PENDIENTE` → `ASIGNADO` (Admin asigna conductor) o `RECHAZADO` (Admin rechaza).
  - `ASIGNADO` → `ASIGNADO` (Admin reasigna otro conductor disponible) o `EN_CURSO` (Conductor inicia / QR válido del pasajero).
  - `EN_CURSO` → `FINALIZADO` (Conductor finaliza).
  - Cualquier otra transición retorna `409 Conflict` con mensaje descriptivo.

### 3.5 Endpoints REST y Contratos JSON

Base URL: `/api/v1`

| Módulo | Método y Ruta | Roles permitidos | Propósito |
|---|---|---|---|
| **Auth** | `POST /auth/register` | Público | Registrar cuenta `SOLICITANTE` y retornar JWT. |
| **Auth** | `POST /auth/login` | Público | Autenticar usuario y emitir JWT. |
| **Auth** | `GET /auth/me` | Autenticado | Obtener perfil vigente del token. |
| **Usuarios** | `GET /usuarios/conductores` | `ADMINISTRADOR` | Listar todos los conductores activos. |
| **Usuarios** | `GET /usuarios/conductores/disponibles?fecha=&hora=&excluirViajeId=` | `ADMINISTRADOR` | Conductores disponibles para fecha y hora dadas. |
| **Ubicaciones** | `GET /ubicaciones` | Autenticado | Listar ubicaciones de referencia con lat/lng de prueba. |
| **Viajes** | `POST /viajes` | `SOLICITANTE` | Crear solicitud de traslado (`PENDIENTE`) + notificar admin. |
| **Viajes** | `GET /viajes/mios?estado=` | `SOLICITANTE` | Consultar viajes propios con filtro opcional por estado. |
| **Viajes** | `GET /viajes/conductor?soloHoy=&fecha=&estado=` | `CONDUCTOR` | Consultar viajes asignados (todos o del día). |
| **Viajes** | `GET /viajes?estado=&fecha=&conductorId=` | `ADMINISTRADOR` | Listar todos los viajes con filtros (incluye **por fecha**). |
| **Viajes** | `GET /viajes/resumen?fecha=` | `ADMINISTRADOR` | Contadores de flota por estado. |
| **Viajes** | `GET /viajes/{id}` | Dueño / Conductor asignado / Admin | Ver detalle completo del viaje (incluye vuelo y coordenadas). |
| **Viajes** | `PUT /viajes/{id}/asignar` | `ADMINISTRADOR` | Asignar conductor (`PENDIENTE → ASIGNADO`) o **reasignar** (`ASIGNADO → ASIGNADO`). |
| **Viajes** | `PUT /viajes/{id}/rechazar` | `ADMINISTRADOR` | Rechazar solicitud (`PENDIENTE → RECHAZADO`). |
| **Viajes** | `PATCH /viajes/{id}/iniciar` | `CONDUCTOR` asignado | Iniciar traslado (`ASIGNADO → EN_CURSO`). |
| **Viajes** | `PATCH /viajes/{id}/finalizar` | `CONDUCTOR` asignado | Finalizar traslado (`EN_CURSO → FINALIZADO`). |
| **Viajes** | `POST /viajes/iniciar-qr` | `SOLICITANTE` | Iniciar viaje `ASIGNADO` escaneando `qrToken` único del viaje. |
| **Modificaciones** | `POST /viajes/{id}/modificaciones` | `SOLICITANTE` dueño | Solicitar cambio de destino/fecha/hora/vuelo. |
| **Modificaciones** | `GET /modificaciones/pendientes` | `ADMINISTRADOR` | Listar modificaciones pendientes por revisar. |
| **Modificaciones** | `PUT /modificaciones/{id}/aprobar` | `ADMINISTRADOR` | Aprobar y aplicar cambios al viaje + notificar. |
| **Modificaciones** | `PUT /modificaciones/{id}/rechazar` | `ADMINISTRADOR` | Rechazar modificación manteniendo el viaje intacto + notificar. |
| **Notificaciones** | `GET /notificaciones` | Autenticado | Obtener bandeja de notificaciones y conteo de no leídas. |
| **Notificaciones** | `PATCH /notificaciones/{id}/leer` | Autenticado (dueño) | Marcar una notificación como leída. |
| **Notificaciones** | `PATCH /notificaciones/leer-todas` | Autenticado | Marcar todas las notificaciones del usuario como leídas. |

#### Contratos JSON principales

**1. `POST /api/v1/auth/login` → `200 OK`**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "expiraEnMs": 86400000,
  "usuario": {
    "id": 2,
    "nombre": "Sebastián",
    "apellido": "Olivares",
    "nombreCompleto": "Sebastián Olivares",
    "correo": "sebastianolivares@belmonte.com",
    "telefono": "+56 9 8111 2233",
    "rol": "CONDUCTOR"
  }
}
```

**2. `POST /api/v1/viajes` (Request)**
```json
{
  "nombrePasajero": "Camila Soto",
  "telefonoPasajero": "+56 9 9123 4567",
  "fechaViaje": "2026-12-05",
  "horaPartida": "09:30",
  "origenDireccion": "Aeropuerto Arturo Merino Benítez, Pudahuel",
  "origenLat": -33.3929000,
  "origenLng": -70.7858000,
  "destinoDireccion": "Hotel W Santiago, Isidora Goyenechea 3000",
  "destinoLat": -33.4146000,
  "destinoLng": -70.6000000,
  "numeroVuelo": "LA 531",
  "cantidadPasajeros": 2,
  "observaciones": "Dos maletas grandes"
}
```

**3. `ViajeResponse` (`200 OK` / `201 Created`)**
```json
{
  "id": 14,
  "codigo": "V-0014",
  "solicitanteId": 7,
  "nombrePasajero": "Camila Soto",
  "telefonoPasajero": "+56 9 9123 4567",
  "conductor": {
    "id": 2,
    "nombreCompleto": "Sebastián Olivares",
    "telefono": "+56 9 8111 2233"
  },
  "fechaViaje": "2026-12-05",
  "horaPartida": "09:30",
  "origen": {
    "direccion": "Aeropuerto Arturo Merino Benítez, Pudahuel",
    "lat": -33.3929,
    "lng": -70.7858
  },
  "destino": {
    "direccion": "Hotel W Santiago, Isidora Goyenechea 3000",
    "lat": -33.4146,
    "lng": -70.6
  },
  "numeroVuelo": "LA 531",
  "cantidadPasajeros": 2,
  "observaciones": "Dos maletas grandes",
  "estado": "ASIGNADO",
  "qrToken": "belmonte://viaje/7f9b2c1a-4e20-4812-8b42-9c3d1e5f0a11",
  "tieneModificacionPendiente": false,
  "iniciadoEn": null,
  "finalizadoEn": null
}
```

**4. `PUT /api/v1/viajes/{id}/asignar` (Request)**
```json
{
  "conductorId": 2
}
```

**5. `ApiErrorResponse` estándar (`400`, `401`, `403`, `404`, `409`)**
```json
{
  "timestamp": "2026-12-01T14:20:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "El conductor seleccionado ya tiene un viaje asignado en ese horario",
  "path": "/api/v1/viajes/14/asignar",
  "fieldErrors": {}
}
```

---

## 4. Plan de Conexión Front–Back y Batería de Pruebas Automatizadas

### 4.1 Estrategia de Integración Front–Back en `belmonte-android/`

1. **Capa de Red (`data/remote/`):**
   - Dependencias: Retrofit 2, OkHttp 4, Gson/Kotlinx Serialization converter y `HttpLoggingInterceptor` (solo debug).
   - `BelmonteApiService`: interfaz Retrofit tipada para todos los endpoints de `/api/v1`.
   - `AuthInterceptor`: lee el JWT activo desde el repositorio/sesión y agrega `Authorization: Bearer <token>`. En respuestas `401`, dispara cierre de sesión controlado y navegación a Login.
   - `NetworkResult<T>` / `ErrorParser`: traduce `ApiErrorResponse` del backend y errores de conectividad (`IOException`, timeout) a mensajes claros en UI.
   - Configuración `BuildConfig.BASE_URL` (`http://10.0.2.2:8080/api/v1/` para emulador, sobrescribible en `local.properties` para pruebas en teléfono físico), permiso `android.permission.INTERNET` y `network_security_config.xml` para entorno de desarrollo local.

2. **Persistencia Local Room + Sincronización (`data/local/`):**
   - **`SesionEntity` + `SesionDao` (Room):** persiste `tokenJwt`, `userId`, `nombreCompleto`, `correo`, `telefono`, `rol` y `expiraEnMs`, cumpliendo explícitamente el diagrama del PDF (`Sesión / token → Room`). Al abrir la app, valida la sesión y redirige directo al menú del rol correspondiente.
   - **`ViajeEntity` + `ViajeDao` (Room):** actúa como caché local reactiva (`Flow`). Al entrar o hacer pull-to-refresh, el repositorio consulta Retrofit (`Viajes Asignados → API REST`), actualiza Room y la UI reacciona automáticamente, permitiendo incluso visualizar los viajes ya cargados si se pierde momentáneamente la señal en terreno.
   - **`NotificacionEntity` + `NotificacionDao` (Room):** sincroniza `/api/v1/notificaciones` y, al detectar notificaciones nuevas no leídas, dispara una notificación del sistema Android mediante `NotificationManagerCompat` (canal `belmonte_traslados`, respetando permiso `POST_NOTIFICATIONS` en Android 13+).
   - **DataStore (`PreferenciasLocalStore`):** se mantiene para la preferencia de tema claro/oscuro.

3. **Refactorización MVVM limpia (`viewmodel/` + `di/AppContainer.kt`):**
   - Descomponer el "God ViewModel" actual (`LoginViewModel`) en ViewModels especializados, provistos mediante `AppContainer` + `ViewModelProvider.Factory` (sobreviven a rotaciones):
     - `AuthViewModel` (login, registro, restauración de sesión, logout, modo oscuro).
     - `UsuarioViewModel` (solicitar viaje, mis viajes, solicitar modificación, escaneo QR).
     - `ConductorViewModel` (viajes del día / todos, detalle, iniciar, finalizar, navegación externa).
     - `AdministradorViewModel` (solicitudes, asignar/reasignar conductor, rechazar, modificaciones, estado de flota con filtro de fecha).
     - `NotificacionesViewModel` (bandeja compartida, contador no leídas, marcar leída/todas).

4. **Integración Google Maps / Waze (`util/NavigationIntentHelper.kt`):**
   - Agregar `<queries>` en `AndroidManifest.xml` para `com.google.android.apps.maps` y `com.waze`.
   - Dos acciones claras en el detalle del viaje del conductor: **"Navegar al Origen"** y **"Navegar al Destino"**.
   - Selector `ModalBottomSheet` para elegir app de navegación:
     - **Google Maps:** `google.navigation:q=$lat,$lng` (fallback `geo:$lat,$lng?q=$lat,$lng($label)`).
     - **Waze:** `https://waze.com/ul?ll=$lat,$lng&navigate=yes` (paquete `com.waze`, fallback navegador).

---

### 4.2 Batería de Pruebas Automatizadas (Obligatorias y en Verde por Fase)

Ninguna fase se considerará cerrada sin ejecutar y confirmar en verde su batería correspondiente:

#### A. Backend (`belmonte-backend/`)
| Tipo | Herramientas | Casos cubiertos |
|---|---|---|
| **Unitarias de Servicio y Seguridad** | JUnit 5 + Mockito | Registro con BCrypt y correo duplicado (`409`); Login válido/inválido; generación/validación/expiración de JWT; máquina de estados completa (`PENDIENTE → ASIGNADO → EN_CURSO → FINALIZADO` y rechazo de saltos ilegales); conflicto horario de conductores; reasignación de conductor; rechazo de modificación conservando el viaje intacto; inicio por `qrToken` válido e inválido; generación automática de notificaciones. |
| **API REST y Seguridad HTTP** | Spring MockMvc + Spring Security Test | Todos los endpoints `/api/v1/**`: códigos `200/201/400/401/403/404/409`, validación de payloads con `@Valid` (`fieldErrors`), aislamiento por rol (`SOLICITANTE` no puede asignar; `CONDUCTOR` no puede iniciar viajes ajenos), filtros por fecha y estado. |
| **Persistencia Real en MySQL** | `@SpringBootTest` + MySQL real (Docker/instancia local) + Flyway | Ejecución real de migraciones Flyway `V1..Vn`, verificación de constraints `UNIQUE`/`FK`, persistencia y consulta real en MySQL para `usuarios`, `viajes` (incluyendo precisión `DECIMAL(10,7)` de coordenadas y `numero_vuelo`), `modificaciones_viaje` y `notificaciones`, atomicidad de transacciones y consultas de disponibilidad de conductores. |

#### B. Frontend (`belmonte-android/`)
| Tipo | Herramientas | Casos cubiertos |
|---|---|---|
| **Unitarias JVM (`src/test/`)** | JUnit 4/5 + `kotlinx-coroutines-test` + `MockWebServer` (OkHttp) | Serialización/deserialización de contratos JSON Retrofit; `AuthInterceptor` agregando Bearer token y manejando `401`; lógica de los 5 ViewModels (`Auth`, `Usuario`, `Conductor`, `Administrador`, `Notificaciones`); validaciones de formularios; generación de URIs de `NavigationIntentHelper` para Google Maps y Waze (origen y destino). |
| **UI, Botones y Flujos (`src/androidTest/`)** | Compose UI Test (`createComposeRule` / `createAndroidComposeRule`) + Espresso Intents | Renderizado sin recortes en Modo Claro y Modo Oscuro; interacción de botones y formularios en Login, Registro y Solicitud de Viaje (vuelo, coordenadas, validaciones); habilitación condicional del botón "Aprobar" en Admin al elegir chofer y flujo de reasignación; filtro por fecha; flujo Conductor (pestaña "Hoy", botones `Iniciar` → `EN_CURSO` → `Finalizar`, bloqueo correcto según estado) y verificación con `Intents` de la apertura de Google Maps / Waze hacia origen y destino. |
| **Animaciones (`src/androidTest/`)** | Compose UI Test con `mainClock.autoAdvance = false` | Expansión y colapso animado de tarjetas desplegables (`AnimatedVisibility` / `animateContentSize`) avanzando el reloj con `advanceTimeBy()`; apertura y cierre del `ModalBottomSheet` de notificaciones; actualización animada del badge de notificaciones y transiciones de estado. |
| **Notificaciones y Persistencia Local (`src/androidTest/`)** | Compose UI Test + Room In-Memory DB + `NotificationManager` | Persistencia y lectura de `SesionEntity` (token JWT), `ViajeEntity` y `NotificacionEntity` en Room; incremento del badge en `TopBar` al recibir notificación, lectura en bandeja, marcado como leída (badge → 0) y verificación del canal y despacho de notificación local en Android. |

---

## 5. Fases de Ejecución y Puntos a Confirmar

### Orden de ejecución propuesto (sin `git commit` automático)
1. **Fase 1 — Backend (`belmonte-backend/`):** estructura Spring Boot modular, Flyway + MySQL, Spring Security + JWT + BCrypt, endpoints REST completos, DataSeeder ficticio y suite completa de pruebas (JUnit + MockMvc + persistencia real en MySQL) en verde.
2. **Fase 2 — Modernización UI/UX y Dominio en `belmonte-android/`:** sistema Material 3 (Light/Dark), rediseño limpio de pantallas, micro-interacciones/animaciones, nuevos campos (vuelo, coordenadas, filtro fecha, reasignación, Maps/Waze dual) y refactorización MVVM.
3. **Fase 3 — Integración Front–Back, Notificaciones y Pruebas Android:** Retrofit + AuthInterceptor + Room (`SesionEntity` + caché de viajes/notificaciones) + notificaciones locales + suite completa de pruebas Android (unitarias, UI/botones, animaciones, notificaciones y Room) + verificación end-to-end y configuración de APK firmado.

### Decisiones Confirmadas
1. **`minSdk = 36`** mantenido en `belmonte-android/app/build.gradle.kts`.
2. **MySQL / XAMPP local** activo en `localhost:3306` (esquemas independientes por microservicio + esquemas `*_test_db` aislados para pruebas de persistencia real).
3. **Microservicios con arquitectura MVC** en `belmonte-backend/` (`api-gateway`, `auth-users-service`, `viajes-service`, `notificaciones-service` + `common-lib`).
