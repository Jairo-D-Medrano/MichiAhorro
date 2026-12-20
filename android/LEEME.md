# MichiAhorro — proyecto Android

## Compilar el APK en tu PC (Windows 11)

1. Abre Android Studio → **Open** → elige esta carpeta `android`. Si pregunta «Trust project?», toca **Trust**.
2. Espera a que termine «Gradle sync» (la primera vez necesita internet). Si sugiere actualizar el Android Gradle Plugin, toca **Remind me later**.
3. **Build → Generate Bundle(s) / APK(s) → Generate APK(s)**. El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

Lo más fácil es no compilar: descarga el APK de la página de Releases del repo, que GitHub arma solo.

## Actualizar

Instala siempre encima, nunca desinstales (se borran tus datos). Antes de actualizar, haz **⋯ → Guardar copia**.
Si tienes una versión compilada en Android Studio y quieres pasar a la de Releases (o al revés), guarda copia primero: Android puede pedir desinstalar.
