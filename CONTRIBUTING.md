# Contribuir a Térmica

Crea una rama a partir de `main`, realiza un cambio acotado y abre un pull request con el motivo, el comportamiento esperado y las comprobaciones realizadas.

Antes de solicitar revisión, ejecuta los comandos de validación desde la raíz del repositorio.

```sh
./gradlew :app:assembleDebug :app:assembleRelease :app:lintDebug
python3 scripts/check_docs.py
```

Las capturas de pantalla deben mostrar la interfaz de la versión correspondiente, con datos ficticios identificados como ejemplos. Documenta los cambios que alteren el permiso, la captura del sensor, el almacenamiento o la navegación.

## Revisión de main

`@merastarchaser` es el único CODEOWNER de todos los archivos. La regla **Main owner review** exige una aprobación del CODEOWNER e invalida aprobaciones cuando cambia el código. Tu usuario tiene una excepción de revisión limitada a fusiones mediante PR, que permite fusionar tus propios PR sin autoaprobarlos.

La protección general de `main` se aplica también al propietario. Todo cambio debe llegar mediante un PR, con la rama actualizada y **Android verification** y **Documentation verification** aprobados. También exige resolver conversaciones, mantiene historial lineal y bloquea force-push y eliminación.

GitHub aplica la excepción de revisión según la persona que fusiona. Por eso `@merastarchaser` también puede decidir omitir la revisión formal de un PR ajeno. Las demás cuentas necesitan la aprobación de `@merastarchaser`. La excepción cubre únicamente la revisión y el CI sigue siendo obligatorio para todos. [Reglas y excepciones de GitHub](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-rulesets/creating-rulesets-for-a-repository)

## CI

GitHub Actions ejecuta el CI al subir a `main`, abrir o actualizar un PR contra `main`, y solicitarlo manualmente. Las acciones están fijadas a revisiones concretas. El workflow usa permisos de lectura, valida el Wrapper de Gradle, compila debug y release, ejecuta Android Lint y verifica enlaces locales y screenshots.

Los informes de Lint se conservan 14 días. Los APK de verificación se conservan 7 días. El APK release es unsigned y el APK debug utiliza una firma efímera del runner. Para actualizar una instalación existente se necesita una compilación firmada con la misma clave. Las claves de firma se gestionan fuera del repositorio.
