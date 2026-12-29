# Security Policy

## Versiones soportadas

| Versión | Soportada | Notas |
| --- | --- | --- |
| 1.0.0 | Final | Última versión publicada. El proyecto no tiene mantenimiento activo. |

## Reportar una vulnerabilidad

El proyecto está finalizado y no cuenta con mantenimiento continuo, pero si detectas una vulnerabilidad de seguridad puedes reportarla de forma privada a través de GitHub:

- [Reportar una vulnerabilidad (GitHub Security Advisory)](https://github.com/christopher-two/Note-App/security/advisories/new)

Incluye, si es posible:

- Versión de la aplicación y versión de Android afectadas.
- Descripción del problema y pasos para reproducirlo.
- Impacto potencial.
- Cualquier propuesta de mitigación.

No publiques vulnerabilidades sin corregir como issues públicos.

## Alcance y modelo de seguridad

- **Datos locales:** las notas se guardan únicamente en el dispositivo mediante Room y almacenamiento privado de la aplicación. No hay backend, cuentas ni sincronización en la nube.
- **Micrófono:** el permiso `RECORD_AUDIO` se solicita en tiempo de ejecución y solo se usa durante el dictado iniciado por el usuario.
- **Reconocimiento de voz:** el audio se procesa mediante el servicio de reconocimiento de Android del dispositivo; en Android 12+ se intenta primero el reconocimiento en el dispositivo, con posible fallback de red según el sistema y el fabricante.
- **Imágenes:** las imágenes seleccionadas se copian al almacenamiento privado de la app.
- **Red:** la aplicación no incorpora analíticas, anuncios ni conexiones propias a servidores; el fallback de reconocimiento de voz depende del servicio del sistema.

## Buenas prácticas para usuarios

- Descarga el APK únicamente desde la página oficial de [GitHub Releases](https://github.com/christopher-two/Note-App/releases).
- Verifica el hash SHA-256 publicado en las notas de la versión.
- Mantén actualizado el servicio de reconocimiento de voz y el sistema operativo del dispositivo.
