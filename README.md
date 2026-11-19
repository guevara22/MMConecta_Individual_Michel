# MMConecta - continuación individual

Prototipo Android para el caso académico Master Martini Chile. Permite explorar contenidos técnicos de panadería, pastelería y chocolatería, administrar un perfil y conservar información localmente.

## Contexto de esta versión

Este repositorio inicia una continuación individual autorizada del trabajo grupal previo. La instantánea inicial conserva componentes ya existentes como base de trabajo; los avances posteriores se registrarán en commits propios y se documentarán según su aporte.

## Funcionalidades demostrables

- Catálogo filtrable por categoría, vista de detalle y favoritos persistentes.
- Sección de novedades con publicaciones de prueba consumidas desde JSONPlaceholder mediante Retrofit.
- Perfil con validación de nombre, correo, tipo de negocio e intereses.
- Persistencia local de perfil, favoritos e imagen de prueba, incluyendo reinicio del perfil guardado.
- Cámara mediante el recurso nativo del dispositivo y notificación local con permiso en Android 13 o superior.
- Navegación entre catálogo, detalle y perfil con transiciones; mensajes de estado y cambios de favorito animados.

## Organización

La aplicación sigue MVVM: las pantallas muestran la interfaz y envían acciones, los `ViewModel` mantienen el estado y la lógica, y los `Repository` guardan o recuperan los datos locales.

## Verificación local

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```
