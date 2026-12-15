# Contribuir a Térmica

Crea una rama a partir de `main`, realiza un cambio acotado y abre un pull request con el motivo, el comportamiento esperado y las comprobaciones realizadas.

Antes de solicitar revisión, ejecuta los comandos de validación desde la raíz del repositorio.

```sh
./gradlew :app:assembleDebug :app:assembleRelease :app:lintDebug
python3 scripts/check_docs.py
```

Las capturas de pantalla deben mostrar la interfaz de la versión correspondiente, con datos ficticios identificados como ejemplos. Documenta los cambios que alteren el permiso, la captura del sensor, el almacenamiento o la navegación.

## Revisión de main

`@merastarchaser` es el único CODEOWNER de todos los archivos. La protección de `main` exige una aprobación de CODEOWNER, invalida aprobaciones si cambia el código y exige que pasen **Android verification** y **Documentation verification** con la rama actualizada. También exige resolver las conversaciones, mantiene historial lineal y bloquea force-push y eliminación. Las reglas se aplican al administrador.

GitHub permite que otras personas comenten o revisen un PR, pero sus aprobaciones no sustituyen la aprobación obligatoria de `@merastarchaser`. GitHub impide aprobar un PR propio. Un PR creado por el único CODEOWNER quedará bloqueado por esta política hasta que el propietario ajuste explícitamente la regla o el flujo de contribución. [Documentación de revisión de GitHub](https://docs.github.com/en/pull-requests/collaborating-with-pull-requests/reviewing-changes-in-pull-requests/approving-a-pull-request-with-required-reviews)

## CI

GitHub Actions ejecuta el CI al subir a `main`, abrir o actualizar un PR contra `main`, y solicitarlo manualmente. Las acciones están fijadas a revisiones concretas. El workflow usa permisos de lectura, valida el Wrapper de Gradle, compila debug y release, ejecuta Android Lint y verifica enlaces locales y screenshots.

Los informes de Lint se conservan 14 días. Los APK de verificación se conservan 7 días. El APK release es unsigned y el APK debug utiliza una firma efímera del runner. Para actualizar una instalación existente se necesita una compilación firmada con la misma clave. Las claves de firma se gestionan fuera del repositorio.
