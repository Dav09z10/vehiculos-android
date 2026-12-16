# 🚘 Vehículos — Android

Aplicación Android nativa para registrar usuarios, consultar rangos de consumo de combustible por marca y modelo, y evaluar un tanqueo a partir de la distancia recorrida. Proyecto académico desarrollado en Java con Android Studio.

> **Propósito:** demostrar fundamentos de desarrollo móvil Android: navegación entre pantallas, formularios, validación de datos, persistencia local en JSON y control básico de acceso por tipo de usuario.

## ✨ Funcionalidades

- 🔐 **Acceso de usuarios:** valida las credenciales guardadas localmente; las contraseñas se comparan usando SHA-256.
- 👥 **Registro de usuarios:** captura nombres, apellidos, login y tipo de usuario; valida campos, confirmación de contraseña y login duplicado.
- 🚗 **Catálogo de consumo:** registra un rango mínimo y máximo de kilómetros para una combinación de marca y modelo, evitando duplicados.
- ⛽ **Evaluación de tanqueo:** calcula kilómetros recorridos desde las lecturas del odómetro y compara el resultado con el rango configurado.
- 🧭 **Menú con control de acceso:** muestra el usuario conectado y habilita módulos según su tipo; permite cerrar sesión con confirmación.
- 📱 **Interfaz Android:** pantallas nativas con layouts XML, recursos gráficos y componentes de AndroidX/Material.

## 🔄 Flujo de la aplicación

1. La pantalla **Splash** presenta la aplicación y conduce al acceso.
2. En **Login**, se validan usuario y contraseña contra el catálogo local de usuarios.
3. El **menú principal** conserva el nombre y tipo del usuario activo durante la sesión.
4. Desde el menú se puede abrir el registro de usuarios (administrador), consultar el catálogo de consumos o evaluar un tanqueo (usuario regular).
5. En **Catálogo de consumo** se define el intervalo permitido para una marca y modelo.
6. En **Tanqueo**, se ingresan kilometraje anterior y actual. La aplicación calcula la distancia y muestra si está dentro del intervalo registrado.
7. Al salir, se solicita confirmación y se limpia la sesión activa.

## 🧱 Arquitectura y tecnologías

- **Plataforma:** Android nativo.
- **Lenguaje:** Java 11.
- **Interfaz:** Android Views y layouts XML; AppCompat, AndroidX Activity/Core, ConstraintLayout y Material Components.
- **Arquitectura:** aplicación organizada por pantallas/Activities (enfoque monolítico sencillo, apropiado para el alcance académico); cada Activity gestiona su interfaz y flujo. No implementa MVVM ni una capa de repositorios.
- **Persistencia:** `SharedPreferences` privadas del dispositivo con datos serializados como JSON (`org.json`). No requiere servidor ni conexión a Internet.
- **Contraseñas:** hash SHA-256. **Nota de seguridad:** SHA-256 simple y sin sal es solo una demostración académica; para producción se recomienda autenticación en servidor y un algoritmo de derivación de claves con sal (Argon2id, scrypt, bcrypt o PBKDF2).
- **Build:** Gradle Wrapper, Android Gradle Plugin y catálogo central de dependencias (`gradle/libs.versions.toml`).
- **Pruebas:** JUnit local y AndroidX Instrumentation Test.

### Estructura principal

```text
.
├── app/
│   ├── src/main/java/com/miempresaxyz/vehiculos/  # Activities y lógica
│   ├── src/main/res/                              # Layouts, textos, temas e imágenes
│   └── src/test/                                  # Pruebas unitarias
├── gradle/                                        # Wrapper y catálogo de versiones
├── app/build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew / gradlew.bat
```

## ▶️ Requisitos y ejecución

- Android Studio compatible con **Android Gradle Plugin 9.0.1**.
- **JDK 17** para ejecutar Gradle/AGP.
- Android SDK **API 36** (la aplicación configura `compileSdk = 36` y `targetSdk = 36`); `minSdk = 26` (Android 8.0).
- Git para clonar el repositorio.

1. Clona el repositorio y ábrelo en Android Studio:

   ```bash
   git clone <URL_DEL_REPOSITORIO>
   cd Vehiculos
   ```

2. En Android Studio, espera a que termine **Gradle Sync**. Instala el SDK API 36 si el IDE lo solicita y configura un emulador Android 8.0 o posterior, o conecta un dispositivo con depuración USB.
3. Ejecuta la configuración **app** desde Android Studio.

También se puede compilar y probar desde una terminal con JDK 17 y Android SDK configurados:

```bash
# Windows PowerShell
.\gradlew.bat testDebugUnitTest assembleDebug

# Linux / macOS
./gradlew testDebugUnitTest assembleDebug
```

El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`. Los directorios `build/`, `.gradle/` y archivos locales del IDE/SDK se excluyen deliberadamente del control de versiones; Gradle vuelve a generarlos al compilar.

## 🧪 Pruebas

```bash
# Pruebas unitarias locales
.\gradlew.bat testDebugUnitTest

# Pruebas instrumentadas (requiere emulador o dispositivo conectado)
.\gradlew.bat connectedDebugAndroidTest
```

> El repositorio incluye pruebas de ejemplo de plantilla. Se recomienda ampliarlas para cubrir validaciones de rangos, acceso por rol y autenticación.

## 🗃️ Datos y privacidad

Los registros se almacenan localmente en `SharedPreferences` de la aplicación y no se sincronizan con servicios externos. Desinstalar la aplicación puede borrar esos datos. No incluyas información personal real en capturas, issues o commits.

## 🛠️ Alcance y mejoras posibles

Este proyecto es una base didáctica, no un sistema de gestión vehicular de producción. Como siguientes pasos se pueden añadir edición/eliminación de registros, persistencia con Room, pruebas de lógica, arquitectura MVVM, accesibilidad y una estrategia de autenticación más robusta.

## 🤝 Contribuciones

Las sugerencias y mejoras son bienvenidas mediante **Issues** o **Pull Requests**. Para cambios grandes, abre primero un Issue describiendo la propuesta.

## 📄 Licencia

No se ha definido una licencia de distribución. Consulta con el autor antes de reutilizar, modificar o redistribuir el código fuera de los usos permitidos por GitHub.

---

Hecho con ☕, Java y Android Studio.

