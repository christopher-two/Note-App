# Contributing

## Estado del proyecto

**Notes está finalizado y ya no se lleva a desarrollo activo.** No se aceptan nuevas funcionalidades ni se garantiza la revisión de issues o pull requests. El repositorio se mantiene público como referencia y para permitir forks bajo la licencia MIT.

## Cómo contribuir en un fork

Si deseas continuar el proyecto por tu cuenta:

1. Haz un fork del repositorio.
2. Crea una rama para tus cambios.
3. Mantén el estilo y la arquitectura existentes:
   - Clean Architecture + MVI por features.
   - Interfaces de repositorio en `domain` e implementaciones en `data`.
   - ViewModels dependientes solo de casos de uso.
   - Una sola clase, interfaz, objeto o composable por archivo.
   - Componentes UI en carpetas `components/`.
4. Ejecuta las verificaciones antes de enviar cambios:

```bash
./gradlew build
./gradlew testDebugUnitTest
./gradlew lintDebug
```

5. Documenta claramente tus cambios en un `CHANGELOG.md` propio si publicas nuevas versiones.

## Reporte de problemas

Dado que el proyecto está finalizado, los issues pueden permanecer sin respuesta. Si encuentras un problema de seguridad, sigue las instrucciones de [SECURITY.md](SECURITY.md).

## Licencia

Al contribuir aceptas que tus aportaciones se publiquen bajo la licencia MIT del proyecto.
