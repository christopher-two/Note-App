# Changelog

Todos los cambios notables de Notes se documentan en este archivo.

El formato está basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el proyecto sigue [Semantic Versioning](https://semver.org/lang/es/).

## [1.0.0] - 2026-12-28

**Versión final. El proyecto queda finalizado y sin desarrollo activo.**

### Added

- Aplicación completa de notas con CRUD y persistencia local mediante Room.
- Editor de texto enriquecido con negrita, cursiva, subrayado, tachado, código en línea, encabezados, alineación, listas, tareas, citas, divisores, colores, resaltado, enlaces, imágenes, tablas, bloques de código y fórmulas LaTeX.
- Hoja avanzada de formato y barra de formato rápida expandible.
- Dictado por voz nativo con `SpeechRecognizer`: reconocimiento en dispositivo en Android 12+, fallback de red, dictado continuo, resultados parciales, inserción en cursor, permisos y manejo de errores.
- Historial de Undo/Redo, incluyendo cada frase dictada como una sola acción.
- Búsqueda instantánea y filtros por fecha con rango personalizado.
- Vista previa en modo lectura, contadores de palabras/caracteres y tiempo de lectura.
- Autoguardado con estado visible y guardado manual/al salir.
- Tema Material 3 Expressive con color dinámico (`MaterialKolor`, `PaletteStyle.TonalSpot`), soporte edge-to-edge y diseño adaptable para tablets.
- Arquitectura Clean Architecture + MVI organizada por features, con una sola declaración por archivo.
- Pruebas unitarias para inserción, espaciado y Undo de texto dictado.
- Documentación del proyecto, licencia MIT, changelog, guía de contribución y política de seguridad.
- Capturas de pantalla de la aplicación en README y vista previa animada actualizada.

### Changed

- Migración de la base de datos Room a la versión 2 con columna `contentJson` para conservar el documento enriquecido sin pérdidas.
- Separación de repositorios en interfaces de dominio e implementaciones de datos.
- ViewModels dependientes exclusivamente de casos de uso.
- Reorganización completa del código por features y carpetas de responsabilidad.
- Actualización de AGP, Kotlin, Compose, Material 3 Expressive, Koin y Room.

### Fixed

- Navegación de la pantalla de notas desacoplada mediante efectos MVI.
- Restauración del comportamiento de filtros de fecha y búsqueda en pantallas estrechas.
- Integración estable del dictado con el historial de edición.

[1.0.0]: https://github.com/christopher-two/Note-App/releases/tag/v1.0.0
