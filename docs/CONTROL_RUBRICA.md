# Control de requisitos verificables

Este documento registra evidencias técnicas de la versión individual. No reemplaza la rúbrica oficial ni supone requisitos que no aparezcan en la instrucción del docente.

| Área | Estado actual | Evidencia |
|---|---|---|
| Arquitectura | Implementada | Paquetes separados para `ui`, `viewmodel`, `model`, `repository` y `data`. |
| Interfaz | Implementada | Jetpack Compose y Material 3 en catálogo, detalle, perfil y novedades. |
| Adaptabilidad | Implementada | Catálogo adaptado con Window Size Classes y ancho de lectura limitado en otras pantallas. |
| Navegación | Implementada | Navigation Compose para catálogo, detalle, perfil y novedades REST. |
| Formularios | Implementada | Perfil con mensajes de error y validación mediante `ProfileViewModel`. |
| Estado | Implementado | `StateFlow` para catálogo, perfil y novedades. |
| Persistencia | Implementada | Perfil y favoritos en preferencias; foto de perfil en almacenamiento interno. |
| Recursos nativos | Implementados | Cámara y notificación local con permisos correspondientes. |
| Animaciones | Implementadas | Transiciones de destinos, mensajes de estado y respuesta visual de favoritos. |
| API REST | Implementada | Retrofit consulta JSONPlaceholder; existen estados de carga, error y reintento. |
| Microservicio propio | Implementado | Spring Boot, H2 y endpoints CRUD en `backend/`; validado con prueba CRUD y desde la pantalla Android. |
| Integración CRUD | Implementada | `WorkshopsViewModel`, `RemoteWorkshopsRepository` y pantalla **Gestionar talleres** consumen el backend local. |
| Pruebas unitarias | Ejecutadas | Incluyen perfil, foto, notificaciones, publicaciones REST y talleres. JaCoCo informa 81,6% de líneas de la lógica evaluada. |
| Pruebas instrumentadas | Ejecutadas | 13 pruebas ejecutadas en API 37, sin errores ni fallas. |
| APK release firmada | Implementada | `assembleRelease` genera `app-release.apk`, verificada con firma RSA de 2048 bits y esquema v2. |
| Git | Actualizado | Repositorio individual con commits de implementación, pruebas y documentación. |

## Validación manual recomendada

- Ingresar datos inválidos y válidos en el perfil.
- Marcar y desmarcar favoritos; reiniciar la app y verificar que persisten.
- Tomar una foto y verificar que se muestra en el perfil.
- Permitir notificaciones y probar el aviso local.
- Abrir Novedades desde API con conexión; luego sin conexión y usar **Reintentar**.
- Iniciar el backend, crear, editar y eliminar un taller desde **Gestionar talleres**.
- Revisar el catálogo en orientación vertical y horizontal.
