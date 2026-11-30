# Belmonte Backend — Microservicios Spring Boot (MVC) + MySQL/XAMPP

## Arquitectura de Microservicios
| Módulo | Puerto | Base de datos MySQL (3306) | Función |
|---|---|---|---|
| `api-gateway` | `8080` | — | Puerta de enlace MVC única para Android (`http://10.0.2.2:8080/api/v1/`) |
| `auth-users-service` | `8081` | `belmonte_auth_db` | Registro, Login, JWT (HS256), BCrypt, perfiles y conductores |
| `viajes-service` | `8082` | `belmonte_viajes_db` | Viajes georreferenciados, vuelo, estados, reasignación, modificaciones, QR y ubicaciones |
| `notificaciones-service` | `8083` | `belmonte_notificaciones_db` | Bandeja de notificaciones por usuario y contador de no leídas |
| `common-lib` | — | — | Seguridad JWT stateless, roles y manejo global de excepciones |

## Requisitos previos
- MySQL / XAMPP encendido en `localhost:3306` (por defecto `root` sin contraseña; configurable con `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`).
- Las bases de datos se crean automáticamente al iniciar (`createDatabaseIfNotExist=true`). También se incluye `schema_mysql.sql` como referencia DDL.

## Ejecutar todas las pruebas (Unitarias + MockMvc + MySQL real)
```powershell
cd belmonte-backend
.\gradlew.bat test
```

## Arrancar los 4 microservicios con un solo comando (Recomendado)
```powershell
cd belmonte-backend
.\start-all.ps1          # Compila y levanta 8081, 8083, 8082 y 8080 verificando /api/v1/health
.\start-all.ps1 -Stop    # Detiene todos los microservicios activos
```

O individualmente con Gradle:
```powershell
cd belmonte-backend
.\gradlew.bat :auth-users-service:bootRun
.\gradlew.bat :notificaciones-service:bootRun
.\gradlew.bat :viajes-service:bootRun
.\gradlew.bat :api-gateway:bootRun
```

## Cuentas precargadas (BCrypt en MySQL)
- **Administrador:** `admin@belmonte.com` / `admin123`
- **Conductores:** `sebastianolivares@belmonte.com` (`seb123`), `veronicaespinosa@belmonte.com` (`ver123`), `alexisparra@belmonte.com` (`ale123`), `tomasolivares@belmonte.com` (`tom123`), `danielaleon@belmonte.com` (`Dan123`)
- **Solicitantes:** `pasajero@belmonte.com` (`pasajero123`), `ejecutivo@belmonte.com` (`ejecutivo123`)
