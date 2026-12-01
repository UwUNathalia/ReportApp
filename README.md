# Report App

Aplicación Android (Kotlin + Jetpack Compose) para que los ciudadanos reporten problemas de
infraestructura urbana (huecos, basura, alumbrado dañado) con foto y ubicación GPS, ganen puntos e
insignias y sigan el estado de sus reportes.

**Equipo – Important People .\_.**
- Luna Natalia Ruiz Gonzalez
- Logan Alejandro Diaz Casas
- Nicolas Moreno Fonseca

## Requisitos del proyecto y dónde se cumplen

| Requisito | Implementación |
|---|---|
| Repositorio público + APK | Este repositorio; el APK está en `apk/ReportApp.apk` |
| Consumo de servicios | **Firebase** (Authentication + Cloud Firestore) y servicio **REST** con Retrofit a Nominatim/OpenStreetMap (`data/remote/NominatimApi.kt`) |
| Inglés y español | `res/values/` (inglés) y `res/values-es/` (español), según el idioma del celular |
| Dos formularios (o más) | Login, Registro y Crear reporte |
| Notificaciones internas | `notifications/NotificationHelper.kt`: reporte recibido y cambio de estado |
| Arquitectura MVVM | Pantallas Compose (Vista) → ViewModels con `StateFlow` → Repositorios (Modelo) |

## Pantallas
Login · Registro · Mapa (reportes en tiempo real + ubicación del usuario) · Opciones para agregar ·
Crear reporte · Mis reportes · Detalle del reporte · Perfil y recompensas (puntos, nivel, insignias, ranking).

## Tecnologías
- Kotlin, **Jetpack Compose** (Material 3) y **Navigation Compose**
- ViewModel + StateFlow + corrutinas
- Firebase Authentication y Cloud Firestore
- Retrofit + Gson (servicio REST de Nominatim)
- osmdroid (mapa de OpenStreetMap, sin API key)
- Google Play Services Location (GPS)

## Arquitectura (MVVM)
```
app/src/main/java/com/grupo3/reportapp/
├── MainActivity.kt / ReportApplication.kt
├── data/model        (Report, ReportCategory, ReportStatus, UserProfile, Rewards, Badge)
├── data/remote       (Retrofit + Nominatim, conversión a/desde Firestore)
├── data/repository   (interfaces + Firebase* + Fake* para pruebas)
├── di                (ServiceLocator: crea los repositorios)
├── notifications     (NotificationHelper)
├── ui/navigation     (rutas, barra superior, menú inferior, grafo de navegación)
├── ui/auth · ui/map · ui/report · ui/myreports · ui/detail · ui/profile
├── ui/components · ui/theme
└── util              (Validators, ImageUtils, Formatters, ErrorMessages, LocationHelper)
```

## Configurar Firebase (obligatorio para compilar)
1. Crear un proyecto en <https://console.firebase.google.com>.
2. Agregar una app Android con el paquete `com.grupo3.reportapp`.
3. Descargar `google-services.json` y copiarlo en la carpeta `app/`.
4. En **Authentication → Sign-in method**, activar **Correo electrónico/contraseña**.
5. En **Firestore Database**, crear la base de datos y en la pestaña **Reglas** pegar el contenido
   de `firestore.rules`.

### Probar las notificaciones de cambio de estado
En la consola de Firestore, abrir un reporte propio en la colección `reports` y cambiar el campo
`status` (por ejemplo a `IN_REVIEW`, `VALIDATED` o `FIXED`). Con la app abierta llega la notificación.

## Generar el APK
Android Studio → **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
El archivo queda en `app/build/outputs/apk/debug/app-debug.apk`; copiarlo a `apk/ReportApp.apk`.

## Pruebas unitarias
`./gradlew test` (validaciones, gamificación, ViewModels de login/registro y repositorio de ejemplo).

## Notas
- La foto se guarda comprimida (JPEG, máx. 800 px) en Base64 dentro de Firestore, porque Firebase
  Storage requiere el plan de pago.
- El mapa usa OpenStreetMap (osmdroid), que no necesita API key ni cuenta de facturación.
