# Report App

Aplicación Android (Kotlin + Jetpack Compose) para que los ciudadanos reporten problemas de
infraestructura urbana (huecos, basura, alumbrado dañado) con foto y ubicación GPS, y sigan el
estado de sus reportes.

**Equipo – Important People .\_.**
- Luna Natalia Ruiz Gonzalez
- Logan Alejandro Diaz Casas
- Nicolas Moreno Fonseca

## Estado
- Todas las pantallas en Jetpack Compose con Navigation Compose.
- Arquitectura MVVM: pantallas (Vista) → ViewModels (StateFlow) → repositorios.
- Inicio de sesión y registro con **Firebase Authentication**.
- Reportes, puntos y ranking en **Cloud Firestore** (en tiempo real).
- Dirección del reporte con el servicio **REST de Nominatim** (Retrofit).
- **GPS** para centrar el mapa en el usuario.
- **Notificaciones internas**: reporte recibido y cambio de estado.
- Reglas de seguridad de Firestore en `firestore.rules`.

## Configurar Firebase (obligatorio para compilar)
1. Crear un proyecto en <https://console.firebase.google.com>.
2. Agregar una app Android con el paquete `com.importantpeople.reportapp`.
3. Descargar `google-services.json` y copiarlo en la carpeta `app/`.
4. En **Authentication → Sign-in method**, activar **Correo electrónico/contraseña**.
5. En **Firestore Database**, crear la base de datos y en la pestaña **Reglas** pegar el contenido
   de `firestore.rules` (solo usuarios con sesión leen; cada uno crea reportes a su nombre).

Sin `google-services.json` el proyecto no compila. Se puede subir al repositorio para que el
profesor pueda compilar la app.

## Idiomas
Inglés (`values/`) y español (`values-es/`); se escoge según el idioma del celular.

## Cómo abrirlo
1. Abrir la carpeta en Android Studio (Koala o superior).
2. Esperar la sincronización de Gradle.
3. Ejecutar en un emulador o celular con Android 8.0 (API 26) o superior.
