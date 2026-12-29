# Notes App

![Estado](https://img.shields.io/badge/estado-finalizado-brightgreen)
![Versión](https://img.shields.io/badge/versi%C3%B3n-1.0.0-blue)
![Android](https://img.shields.io/badge/Android-11%2B%20(API%2030%2B)-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203%20Expressive-4285F4?logo=jetpackcompose&logoColor=white)
![Licencia](https://img.shields.io/badge/licencia-MIT-yellow)

> [!IMPORTANT]
> **Proyecto finalizado — sin desarrollo activo.**  
> **Notes v1.0.0** es la versión final de este proyecto. El desarrollo activo ha concluido y el repositorio se conserva como referencia y para descargar la aplicación. No se planean nuevas funcionalidades, correcciones ni mantenimiento continuo.

Aplicación nativa de notas para Android con editor de texto enriquecido, persistencia local, diseño Material 3 Expressive y dictado por voz usando `SpeechRecognizer` de Android. Desarrollada con Kotlin, Jetpack Compose y una arquitectura limpia orientada a features y MVI.

## Vista previa

![Vista previa de Notes](docs/app_gif.gif)

### Capturas de pantalla

<p align="center">
  <img src="docs/screenshots/01-notes-list.png" width="250" alt="Listado de notas con búsqueda y filtros por fecha" />
  <img src="docs/screenshots/02-note-editor.png" width="250" alt="Editor de notas con texto enriquecido, listas, citas, código y tareas" />
  <img src="docs/screenshots/04-preview.png" width="250" alt="Vista previa en modo lectura" />
</p>
<p align="center">
  <img src="docs/screenshots/03-formatting-sheet.png" width="250" alt="Hoja de formato con estilos, alineación y colores" />
  <img src="docs/screenshots/05-voice-dictation.png" width="250" alt="Dictado por voz activo con SpeechRecognizer" />
</p>

> Capturas tomadas en un emulador Android 17 (1080×2400).

## Características principales

- **Gestión completa de notas (CRUD):** creación, visualización, edición, guardado y eliminación con confirmación.
- **Editor de texto enriquecido:**
  - Negrita, cursiva, tachado, subrayado y código en línea.
  - Estilos de párrafo `P`, `H1`, `H2` y `H3`.
  - Alineación izquierda, centro, derecha y justificada.
  - Listas con viñetas, numeradas y de tareas; citas y divisores.
  - Colores de texto y resaltado basados en el tema.
  - Enlaces editables, imágenes locales, tablas de 2×2 a 4×4, bloques de código con resaltado de sintaxis y fórmulas LaTeX.
  - Atajos de Markdown al escribir, autodetección de enlaces y portapapeles enriquecido.
  - Barra de formato rápida expandible y hoja avanzada de formato.
- **Dictado por voz nativo:**
  - Basado en `android.speech.SpeechRecognizer`, sin SDK de voz de terceros.
  - Prefiere reconocimiento en el dispositivo en Android 12+ y usa el servicio estándar como fallback.
  - Dictado continuo con reinicio automático entre frases.
  - Vista previa animada de resultados parciales e inserción en la posición del cursor.
  - Manejo de permisos de micrófono, errores y ciclo de vida.
  - Cada frase dictada se integra al historial de Undo/Redo en un solo paso.
- **Organización y productividad:**
  - Búsqueda instantánea por título o contenido.
  - Filtros por fecha: cualquier fecha, hoy, últimos 7 días, últimos 30 días y rango personalizado.
  - Vista previa de la nota en modo lectura.
  - Autoguardado con estado (`Nuevo`, `Sin guardar`, `Guardando…`, `Guardado`, `Error`), guardado manual y guardado al salir.
  - Deshacer y rehacer.
  - Contador de palabras, caracteres y tiempo estimado de lectura.
- **Diseño y experiencia:**
  - Material 3 Expressive con tema dinámico y paleta `TonalSpot`.
  - Soporte *edge-to-edge*, diseño adaptable y límites de ancho para teléfonos y tablets.
  - Tarjetas de notas con vista previa del contenido y etiqueta de fecha.
- **Persistencia local robusta:**
  - Base de datos Room (`user_database`) con migración versionada.
  - Almacenamiento del documento enriquecido en JSON sin pérdidas y Markdown como respaldo.
  - Imágenes copiadas al almacenamiento privado de la aplicación.

## Tecnologías y versiones

| Área | Tecnología | Versión |
| --- | --- | --- |
| Lenguaje | [Kotlin](https://kotlinlang.org/) | 2.5.0 |
| UI | [Jetpack Compose](https://developer.android.com/jetpack/compose) + Material 3 Expressive | Compose BOM 2026.12.00 |
| Navegación | Navigation Compose | 2.10.2 |
| Arquitectura | Clean Architecture + MVI por features | — |
| Inyección de dependencias | [Koin](https://insert-koin.io/) | 4.2.2 |
| Persistencia | [Room](https://developer.android.com/training/data-storage/room) | 2.8.5 |
| Editor enriquecido | RichEditor Compose | 1.4.0 |
| Tema dinámico | MaterialKolor | 5.0.1 |
| Iconos | Material Icons Filled CMP | 2.2.1 |
| Procesador de símbolos | KSP | 2.3.16 |
| Android Gradle Plugin | AGP | 9.5.3 |
| SDK | `compileSdk` / `targetSdk` / `minSdk` | 37 / 37 / 30 |
| Java | JDK | 17 |
| Pruebas | JUnit 4 + Compose UI Test + Espresso | Ver `gradle/libs.versions.toml` |

## Arquitectura

El proyecto sigue los principios de **Clean Architecture**, **MVI** y **Clean Code**, organizado por features:

```text
app/src/main/java/org/christophertwo/notes/
├── Application.kt
├── MainActivity.kt
├── di/                              # Módulos Koin: Data, Domain, Presentation
├── presentation/
│   ├── navigation/                  # NavHost y rutas
│   └── theme/                       # Tema Material 3 Expressive y tipografía
└── feature/notes/
    ├── data/
    │   ├── local/room/              # Room: base de datos, DAO, entidades y migración
    │   ├── mapper/                  # Mapeo Entity ↔ Domain
    │   └── repository/              # Implementaciones de repositorios
    ├── domain/
    │   ├── model/                   # Modelos de dominio y eventos de voz
    │   ├── repository/              # Interfaces de repositorios
    │   └── usecase/                 # Casos de uso (notas, imágenes y voz)
    └── presentation/
        ├── notes/                   # Listado: Route, Screen, ViewModel, state/intent/effect, components
        └── note/                    # Editor: Route, Screen, ViewModel, state/intent/effect, components
```

Principios aplicados:

- **Una sola declaración por archivo:** cada archivo contiene una clase, interfaz, objeto o composable.
- **MVI en presentación:** cada pantalla separa `state`, `intent`, `effect`, `ViewModel`, `Route`, `Screen` y `components`.
- **ViewModels desacoplados:** dependen únicamente de casos de uso, nunca de repositorios.
- **Inversión de dependencias:** las interfaces de repositorio viven en `domain` y sus implementaciones en `data`.
- **Dominio independiente de Android:** los modelos y casos de uso no dependen de framework ni de Room.
- **Componentes UI organizados:** carpeta `components` con un componente por archivo y subcarpetas por responsabilidad.

## Requisitos

### Para usar la aplicación

- Android 11 (API 30) o superior.
- Un servicio de reconocimiento de voz instalado para el dictado (el sistema suele incluirlo). El reconocimiento en el dispositivo requiere Android 12+ y el paquete de idioma correspondiente; el fallback de red requiere conexión a internet.
- Permiso de micrófono (`RECORD_AUDIO`), solicitado en tiempo de ejecución solo al iniciar el dictado.

### Para compilar desde código fuente

- Android Studio actualizado con soporte para AGP 9.5.3.
- JDK 17.
- Android SDK Platform 37 y Build-Tools 37.0.0.
- Gradle Wrapper incluido en el repositorio (no requiere instalación aparte).

## Instalación y uso

### Descargar la versión final

1. Descarga el APK desde **[GitHub Releases v1.0.0](https://github.com/christopher-two/Note-App/releases/tag/v1.0.0)**:
   - [Notes-v1.0.0.apk](https://github.com/christopher-two/Note-App/releases/download/v1.0.0/Notes-v1.0.0.apk)
2. Activa la instalación de aplicaciones desde fuentes desconocidas cuando el sistema lo solicite.
3. Instala el APK en un dispositivo Android 11 o superior.

**SHA-256 del APK `Notes-v1.0.0.apk`:**

```text
8844f07759fa92b11d0491e767abe41cfb4a4559805b1d1087d91171795ffe58
```

### Uso básico

1. Pulsa **New note** para crear una nota.
2. Escribe el título y el contenido. Los cambios se guardan automáticamente y también puedes usar el botón de guardar.
3. Usa la barra inferior para dar formato rápido o **More formatting options** para abrir la hoja completa de formato.
4. Pulsa el icono de micrófono para iniciar el dictado por voz; vuelve a pulsarlo para detenerlo.
5. Desde el listado, usa la barra de búsqueda y los filtros de fecha para encontrar notas.

## Compilación y pruebas

```bash
# Compilar todo (debug + release, pruebas y lint)
./gradlew build

# Ejecutar pruebas unitarias
./gradlew testDebugUnitTest

# Ejecutar lint
./gradlew lintDebug

# Generar APK de depuración
./gradlew assembleDebug
# Salida: app/build/outputs/apk/debug/app-debug.apk

# Generar APK de release sin firmar
./gradlew assembleRelease
# Salida: app/build/outputs/apk/release/app-release-unsigned.apk
```

El APK de release publicado en GitHub está firmado y alineado. Para firmar una compilación propia:

```bash
zipalign -p -f 4 app-release-unsigned.apk Notes-v1.0.0-aligned.apk
apksigner sign --ks ruta/a/tu-release.jks --out Notes-v1.0.0.apk Notes-v1.0.0-aligned.apk
```

## Permisos y privacidad

- **`RECORD_AUDIO`:** se utiliza exclusivamente para el dictado por voz mientras el usuario lo inicia. Se solicita en tiempo de ejecución.
- **Datos locales:** las notas, documentos JSON, Markdown e imágenes se almacenan en el dispositivo (Room y almacenamiento privado de la app). La aplicación no tiene backend, cuentas, anuncios ni analíticas.
- **Reconocimiento de voz:** el audio es procesado por el servicio de reconocimiento del sistema Android. En Android 12+ se intenta primero el reconocimiento en el dispositivo; si no está disponible o falla, puede usarse el servicio de red del sistema, sujeto a la política de privacidad del proveedor del dispositivo.

## Estructura de datos

- Base de datos Room: `user_database`, versión **2**.
- Tabla `NoteEntity`: `id`, `title`, `content` (Markdown), `timestamp` (`LocalDate`), `contentJson` (documento enriquecido serializado).
- Migración `1 → 2`: agrega la columna `contentJson`.
- Esquemas exportados en `app/schemas/org.christophertwo.notes.feature.notes.data.local.room.NoteDatabase/`.
- Imágenes: carpeta privada `note_images` dentro de `filesDir`.

## Releases

| Versión | Fecha | Estado | Notas |
| --- | --- | --- | --- |
| [v1.0.0](https://github.com/christopher-two/Note-App/releases/tag/v1.0.0) | 2026-12-28 | **Final** | Primera y última versión estable. Incluye editor enriquecido, filtros, Material 3 Expressive, dictado por voz y arquitectura por features. |

Consulta [CHANGELOG.md](CHANGELOG.md) para el detalle de la versión.

## Estado del proyecto y soporte

- **Desarrollo finalizado:** no se agregarán nuevas funcionalidades ni se garantiza mantenimiento, soporte o revisión de issues/pull requests.
- El código se comparte como referencia y para permitir forks bajo los términos de la licencia.
- Consulta [CONTRIBUTING.md](CONTRIBUTING.md) para las pautas de forks y contribuciones.
- Para reportar una vulnerabilidad, sigue [SECURITY.md](SECURITY.md).

## Limitaciones conocidas

- El dictado depende del servicio de reconocimiento disponible en el dispositivo y del idioma configurado; la disponibilidad y calidad pueden variar entre fabricantes.
- Solo disponible para Android 11+.
- No incluye sincronización en la nube, cuentas de usuario ni exportación a otros formatos.
- Al ser un proyecto finalizado, no habrá correcciones ni nuevas versiones.

## Licencia

Este proyecto está bajo la licencia **MIT**. Consulta el archivo [LICENSE](LICENSE) para más información.

---

Desarrollado por [christopher-two](https://github.com/christopher-two).
