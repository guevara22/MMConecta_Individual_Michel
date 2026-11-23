# MMConecta - continuación individual

Prototipo Android para el caso académico Master Martini Chile. Permite explorar contenidos técnicos de panadería, pastelería y chocolatería, administrar un perfil y conservar información localmente.

## Contexto de esta versión

Este repositorio inicia una continuación individual autorizada del trabajo grupal previo. La instantánea inicial conserva componentes ya existentes como base de trabajo; los avances posteriores se registrarán en commits propios y se documentarán según su aporte.

## Funcionalidades demostrables

- Catálogo filtrable por categoría, vista de detalle y favoritos persistentes.
- Sección de novedades con publicaciones de prueba consumidas desde JSONPlaceholder mediante Retrofit.
- Gestión de talleres con CRUD conectado a un microservicio propio en Spring Boot y base H2.
- Perfil con validación de nombre, correo, tipo de negocio e intereses.
- Persistencia local de perfil, favoritos e imagen de prueba, incluyendo reinicio del perfil guardado.
- Cámara mediante el recurso nativo del dispositivo y notificación local con permiso en Android 13 o superior.
- Navegación entre catálogo, detalle y perfil con transiciones; mensajes de estado y cambios de favorito animados.

## Organización

La aplicación sigue MVVM: las pantallas muestran la interfaz y envían acciones, los `ViewModel` mantienen el estado y la lógica, y los `Repository` guardan o recuperan datos locales y remotos.

El directorio `backend/` contiene el microservicio Spring Boot. Utiliza H2 en memoria para la demostración y expone el CRUD de talleres.

## Consumo de API REST

La sección **Novedades desde API** consulta publicaciones de demostración desde
[JSONPlaceholder](https://jsonplaceholder.typicode.com/posts). La conexión se realiza con Retrofit y sigue la misma separación MVVM:

- `PostsApiService` define la consulta HTTP.
- `RemotePostsRepository` obtiene las publicaciones.
- `PostsViewModel` controla carga, error y reintento.
- `PostsScreen` muestra el resultado, el estado de carga o un mensaje para reintentar.

La app muestra hasta 20 publicaciones para mantener la lista clara durante la demostración.

## Microservicio propio

El backend se inicia desde la raíz del repositorio:

```bash
./gradlew -p backend bootRun
```

En el emulador Android, la app se conecta a `http://10.0.2.2:8080/`, que apunta al backend ejecutado en el computador local.

| Método | Endpoint | Uso |
|---|---|---|
| GET | `/api/workshops` | Lista los talleres. |
| GET | `/api/workshops/{id}` | Obtiene un taller. |
| POST | `/api/workshops` | Crea un taller. |
| PUT | `/api/workshops/{id}` | Actualiza un taller. |
| DELETE | `/api/workshops/{id}` | Elimina un taller. |

La pantalla **Gestionar talleres** permite ejecutar estas operaciones desde la app. JSONPlaceholder se conserva como API externa, separada de este microservicio.

## Verificación local

```bash
./gradlew testDebugUnitTest
./gradlew jacocoDebugUnitTestReport
./gradlew connectedDebugAndroidTest
./gradlew -p backend test
```

Las pruebas unitarias incluyen validación de perfil, favoritos, notificaciones, publicaciones REST y talleres. El reporte JaCoCo se genera en `app/build/reports/jacoco/jacocoDebugUnitTestReport/html/index.html`; la última ejecución cubrió **81,6%** de las líneas de la lógica evaluada. Las pruebas del backend verifican el flujo CRUD. Las pruebas instrumentadas verifican navegación, accesibilidad, catálogo y persistencia local en el emulador.

## APK release firmada

La APK release se genera con:

```bash
./gradlew assembleRelease
```

La configuración de firma se encuentra en `app/build.gradle.kts` y lee una clave local desde `keystore.properties`. Se incluye `keystore.properties.example` como plantilla; las claves y contraseñas reales no se suben al repositorio público.
