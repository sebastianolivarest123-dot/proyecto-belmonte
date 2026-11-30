# Reglas del Proyecto Belmonte

## Fuente de Verdad
- Requisitos en `docs/Proyecto_Belmonte.pdf`.
- IGNORAR por completo la sección "Cronograma".

## Alcance
- **Frontend (`belmonte-android/`):** Prototipo funcional existente. Modernizar su apariencia visual (estética actual, amigable, Material 3 / jerarquía visual limpia, animaciones fluidas) y conectarlo al backend real.
- **Backend (`belmonte-backend/`):** Spring Boot (arquitectura modular o microservicios según requisitos), MySQL, capas separadas (controller, service, repository, exceptions, DTOs).

## Pruebas Obligatorias
- Ninguna fase termina sin tests reales ejecutados y en verde (JUnit/MockMvc + persistencia real en MySQL para el back; tests de UI, botones, animaciones y notificaciones en Android).

## Seguridad y Git (INQUEBRANTABLE)
- Trabaja EXCLUSIVAMENTE dentro de este directorio.
- PROHIBIDO ejecutar `git commit`, `git push` o `git reset`. Al terminar cada fase, detente y resume los cambios para que el desarrollador haga el commit manualmente.
