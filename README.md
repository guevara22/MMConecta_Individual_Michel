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

## Consumo de API REST

La sección **Novedades desde API** consulta publicaciones de demostración desde
[JSONPlaceholder](https://jsonplaceholder.typicode.com/posts). La conexión se realiza con Retrofit y sigue la misma separación MVVM:

- `PostsApiService` define la consulta HTTP.
- `RemotePostsRepository` obtiene las publicaciones.
- `PostsViewModel` controla carga, error y reintento.
- `PostsScreen` muestra el resultado, el estado de carga o un mensaje para reintentar.

La app muestra hasta 20 publicaciones para mantener la lista clara durante la demostración.

## Verificación local

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

Las pruebas unitarias incluyen validación de perfil, favoritos, notificaciones y carga de publicaciones desde API, incluyendo el caso de error y reintento. Las pruebas instrumentadas verifican navegación, accesibilidad, catálogo y persistencia local en el emulador.
