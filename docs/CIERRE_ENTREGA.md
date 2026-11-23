# Revisión final de MMConecta

Fecha de revisión: 22 de noviembre de 2026.

## Versión revisada

- Repositorio individual: `guevara22/MMConecta_Individual_Michel`.
- Rama de entrega: `main`.
- Proyecto Android: Kotlin, Jetpack Compose y arquitectura MVVM.
- Compilación: JDK 21, SDK 35 y emulador API 37.

`local.properties` pertenece a cada computador y no se comparte en el repositorio.

## Funcionalidades verificadas

1. Catálogo de contenidos de panadería, pastelería y chocolatería, con filtro por categoría, detalle y favoritos.
2. Formulario de perfil con validación de nombre, correo, tipo de negocio e intereses.
3. Persistencia local de perfil, favoritos e imagen de prueba; el perfil puede reiniciarse desde la aplicación.
4. Cámara para tomar una imagen de prueba y mostrarla en el perfil.
5. Notificación local, con solicitud de permiso en Android 13 o superior.
6. Navegación entre catálogo, detalle, perfil y novedades, con transiciones visuales.
7. Consumo de API REST mediante Retrofit en **Novedades desde API**. Se probó carga correcta, error sin conexión y reintento.
8. CRUD de talleres desde **Gestionar talleres**, conectado al microservicio propio Spring Boot con H2.

## Pruebas ejecutadas

```sh
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew -p backend test
```

Resultado de la última ejecución en emulador API 37: **13 pruebas instrumentadas, 0 errores y 0 fallas**. Las pruebas unitarias Android y la prueba CRUD del backend también finalizaron correctamente. El reporte JaCoCo de la lógica evaluada alcanzó **81,6% de cobertura de líneas**.

## APK

- `app/build/outputs/apk/debug/app-debug.apk`: APK firmada con la clave de depuración y utilizable para instalar en un teléfono o emulador.
- `app/build/outputs/apk/release/app-release.apk`: APK release firmada y verificada con `apksigner` (RSA 2048 y esquema v2).

## Pendientes manuales antes de enviar

1. Grabar o tomar capturas finales de catálogo, perfil, cámara, notificación, novedades API y CRUD como respaldo.
2. Instalar la APK release en el dispositivo que se usará para la demostración.
3. Subir al AVA el código fuente, APK firmada y llave según el formato solicitado por el docente.
