<div align="center">

# Térmica

**La temperatura de tu muñeca, con cada lectura a su hora.**

App independiente para OnePlus Watch 4 · Wear OS 6 · Interfaz en español

[![CI](https://github.com/merastarchaser/Termica/actions/workflows/ci.yml/badge.svg)](https://github.com/merastarchaser/Termica/actions/workflows/ci.yml)
![Android API 36](https://img.shields.io/badge/Android-API%2036-3DDC84)
![Version 1.2.1](https://img.shields.io/badge/versión-1.2.1-FFC393)

<img src="docs/screenshots/02-inicio.png" width="260" alt="Inicio de Térmica con el círculo de última temperatura y los botones Medir e Historial">

**[Funciones](#funciones) · [Cómo usarla](#cómo-usarla) · [Compilación](#compilación) · [CI y contribuciones](CONTRIBUTING.md)**

</div>

Térmica toma muestras del sensor de temperatura de la muñeca del OnePlus Watch 4, resume una captura manual en °C y guarda cada resultado localmente. El historial permite revisar la fecha, la hora al segundo y el desfase UTC que tenía el reloj al finalizar cada captura.

## Funciones

| Función | Qué puedes hacer |
| --- | --- |
| **Última medición de un vistazo** | Consultar el último valor dentro de un círculo con marcas y acento de color. El título y el icono de información están centrados. Medir e Historial caben completos en el inicio. |
| **Captura guiada** | Preparar la muñeca, conceder el permiso de temperatura e iniciar una toma manual. |
| **Progreso animado** | Seguir el anillo y la cuenta atrás de una tanda de 10 segundos. Las indicaciones cambian según el contacto y la señal recibida. |
| **Control de la toma** | Cancelar con un botón o regresar mediante el gesto del sistema. El sensor se libera cuando la app pasa a segundo plano. |
| **Guardado automático** | Obtener el resultado y su fecha al completar una captura válida. Una toma cancelada o fallida queda fuera del historial. |
| **Historial persistente** | Consultar lecturas de más reciente a más antigua, con páginas de 20 registros y acceso a los anteriores. |
| **Tendencia reciente** | Ver una gráfica de las últimas siete tomas manuales cuando existen al menos dos. Los puntos siguen el orden temporal de los registros. |
| **Detalle de cada lectura** | Abrir el valor en °C con fecha, hora al segundo y desfase UTC original. |
| **Uso autónomo** | Medir y consultar registros desde el reloj, incluso sin conexión. La app funciona sin complemento en el teléfono. |
| **Navegación en el reloj** | Usar botones de al menos 48 dp de altura y desplazarse por el historial con la pantalla o la corona. Las animaciones respetan la configuración del sistema. |

## Así se ve

Las ocho capturas muestran la interfaz real en un emulador Wear OS 6 de **466 × 466 px**. Las temperaturas y fechas son **datos ficticios de demostración**. La captura de progreso utiliza una entrega controlada de muestras en una copia temporal de documentación. El APK de producción recibe las muestras del sensor del reloj.

| Inicio sin lecturas | Última lectura |
| :---: | :---: |
| <img src="docs/screenshots/01-inicio-sin-lecturas.png" width="210" alt="Inicio de Térmica antes de guardar la primera lectura"> | <img src="docs/screenshots/02-inicio.png" width="210" alt="Última temperatura y accesos a Medir, Historial e información"> |
| El icono central da la bienvenida antes de la primera captura. | El círculo presenta la última temperatura. El icono ⓘ abre Acerca de. |

| Preparación | En medición |
| :---: | :---: |
| <img src="docs/screenshots/03-preparacion.png" width="210" alt="Captura manual con instrucciones y botones Iniciar y Volver"> | <img src="docs/screenshots/04-medicion.png" width="210" alt="Anillo de progreso con segundos restantes y botón Cancelar"> |
| Ajusta la correa y mantén la muñeca quieta. Iniciar y Volver quedan completos en la pantalla. | El anillo avanza mientras llega señal. Cancelar detiene la toma y vuelve a la guía. |

| Resultado guardado | Historial y tendencia |
| :---: | :---: |
| <img src="docs/screenshots/05-resultado.png" width="210" alt="Resultado guardado en grados Celsius con fecha y hora"> | <img src="docs/screenshots/06-historial.png" width="210" alt="Gráfica de las siete lecturas recientes y lista de registros"> |
| El resultado se guarda antes de mostrar la confirmación. Desde aquí puedes abrir el historial. | Revisa la gráfica y pulsa una toma para abrir su detalle. Desliza para consultar registros anteriores. |

| Detalle de la toma | Acerca de |
| :---: | :---: |
| <img src="docs/screenshots/07-detalle.png" width="210" alt="Detalle de una lectura con fecha y desfase horario UTC"> | <img src="docs/screenshots/08-acerca-de.png" width="210" alt="Información de la lectura superficial de piel y almacenamiento local"> |
| Cada registro conserva su hora original con segundos y desfase UTC. | Consulta qué representa la temperatura de piel y cómo se conservan los datos. |

## Cómo usarla

1. Abre **Térmica → Medir**.
2. Ajusta la correa con la parte posterior del reloj en contacto con la piel y apoya el brazo.
3. Pulsa **Iniciar**. La primera vez, concede el permiso de lectura de temperatura de la piel.
4. Mantén la muñeca quieta durante la cuenta atrás. La app espera una tanda continua de 10 segundos de muestras aceptadas.
5. Al terminar, consulta el resultado guardado o abre **Historial**. Pulsa cualquier lectura para revisar su fecha y hora.

Si se pierde el contacto, la app descarta las muestras de la tanda y vuelve a esperar. El intento termina si transcurren 32 segundos sin completar una tanda suficiente. Un error de guardado se muestra expresamente en pantalla.

## Compatibilidad y alcance

- **Verificado en el reloj** — OnePlus Watch 4, modelo OPWWE261, con Android 16 / Wear OS 6. El firmware expone `WRIST_TEMPERATURE`, tipo `69815`, con el identificador `com.google.wear.sensor.w_temperature`.
- **Requisitos de ejecución** — Android API 36, ese sensor de muñeca, un sensor de contacto con la piel y el permiso `android.permission.health.READ_SKIN_TEMPERATURE`.
- **Otros relojes y versiones** — La compatibilidad depende del sensor que exponga el fabricante. La app indica cuando falta un sensor compatible.
- **Alcance del dato** — La lectura representa temperatura superficial de la piel. La correa, el ambiente y el contacto influyen en ella. El procesamiento de Térmica carece de validación clínica y se ofrece para observar tendencias personales.

La disponibilidad del sensor de muñeca está documentada por OnePlus. Los permisos de acceso se rigen por Wear OS 6. [Especificaciones del Watch 4](https://www.oneplus.com/global/oneplus-watch-4/specs) · [Permisos de Wear OS 6](https://developer.android.com/training/wearables/versions/6/changes)

## Captura y almacenamiento

Térmica usa `SensorManager` en primer plano. Acepta muestras finitas entre 10 y 50 °C con precisión reportada superior a «unreliable», y comprueba que el reloj detecta contacto. Un hueco de más de dos segundos entre muestras reinicia la tanda. Estos filtros controlan la entrada de la app, sin establecer rangos clínicos.

Al completar 10 segundos con al menos 15 muestras, calcula su mediana. La fecha se obtiene del reloj del dispositivo y se corrige con la antigüedad del último evento del sensor. Su exactitud depende del reloj y la zona horaria configurados en el dispositivo.

La base SQLite guarda los campos siguientes.

| Campo | Contenido |
| --- | --- |
| `id` | Identificador local del registro. |
| `celsius` | Mediana de la tanda en °C. |
| `captured_at` | Instante de la última muestra, en milisegundos Unix. |
| `offset_seconds` | Desfase UTC del reloj al finalizar la captura. |

La interfaz presenta el valor con un decimal y conserva el valor original calculado en la base de datos.

## Privacidad

Los registros se almacenan en el espacio privado de la app dentro del reloj. El manifiesto solicita únicamente el permiso de temperatura de la piel. La app funciona sin acceso a Internet ni servicios de analítica.

La base de mediciones se excluye del respaldo en la nube y de la transferencia entre dispositivos. Desinstalar la app o borrar sus datos elimina el historial local. Una actualización firmada con la misma clave conserva los registros.

## Compilación

Requisitos para reproducir el entorno de compilación del proyecto.

| Herramienta | Versión |
| --- | --- |
| JDK | 21 |
| Gradle Wrapper | 9.8.2, con SHA-256 de distribución fijado |
| Android Gradle Plugin | 9.5.0 |
| Android SDK | API 36 |
| Android Build Tools | 36.0.0 |

```sh
git clone https://github.com/merastarchaser/Termica.git
cd Termica

# Configura ANDROID_HOME o crea local.properties con sdk.dir.
./gradlew :app:assembleDebug :app:assembleRelease :app:lintDebug
python3 scripts/check_docs.py
```

En Windows puedes usar `gradlew.bat`. Android Studio también puede importar la carpeta raíz del proyecto.

El APK debug queda en `app/build/outputs/apk/debug/app-debug.apk`. El APK release sin firmar queda en `app/build/outputs/apk/release/app-release-unsigned.apk`.

## Instalación en el reloj

Activa las opciones de desarrollador y la depuración inalámbrica de Wear OS. Empareja el reloj con ADB, conecta su dirección de depuración y selecciona su identificador.

```sh
adb pair IP_DEL_RELOJ:PUERTO_DE_EMPAREJAMIENTO
adb connect IP_DEL_RELOJ:PUERTO_DE_DEPURACION
adb devices -l
adb -s IDENTIFICADOR_DEL_RELOJ install -r app/build/outputs/apk/debug/app-debug.apk
```

Para actualizar una instalación existente, utiliza un APK firmado con su misma clave. Una compilación debug hecha en otra máquina suele tener una clave diferente. El repositorio excluye APK, claves y archivos de configuración local. [Depuración de Wear OS](https://developer.android.com/training/wearables/get-started/debugging)

## Estructura del código

| Archivo | Responsabilidad |
| --- | --- |
| [MainActivity.java](app/src/main/java/local/termica/wear/MainActivity.java) | Navegación, permisos y presentación de los resultados. |
| [WristCapture.java](app/src/main/java/local/termica/wear/WristCapture.java) | Contacto, lectura del sensor, filtros, tiempo límite y cálculo de la mediana. |
| [ThermalStore.java](app/src/main/java/local/termica/wear/ThermalStore.java) | Persistencia SQLite y paginación del historial. |
| [ThermalUi.java](app/src/main/java/local/termica/wear/ThermalUi.java) | Colores, texto, botones, desplazamiento y transiciones. |
| [ThermalDial.java](app/src/main/java/local/termica/wear/ThermalDial.java) | Círculo decorativo y progreso animado. |
| [TrendChart.java](app/src/main/java/local/termica/wear/TrendChart.java) | Gráfica de las lecturas recientes. |

## CI y revisión

[GitHub Actions](https://github.com/merastarchaser/Termica/actions) compila debug y release, ejecuta Android Lint y valida los enlaces y las ocho screenshots. Todos los PR contra `main`, incluidos los del propietario, deben pasar **Android verification** y **Documentation verification** con la rama actualizada.

**@merastarchaser** es el único CODEOWNER. Las demás cuentas necesitan su aprobación. El propietario tiene una excepción de revisión limitada a fusiones mediante PR y puede fusionar sus propios PR sin autoaprobarlos. GitHub aplica esa excepción a quien fusiona, por lo que el propietario también puede decidir omitir la revisión formal de un PR ajeno. El CI sigue siendo obligatorio para todos.

La protección bloquea los cambios directos a `main`, el force-push y la eliminación, y exige resolver las conversaciones e historial lineal.

Consulta [CONTRIBUTING.md](CONTRIBUTING.md) para el flujo de contribución, la política de revisión y los artefactos del CI.
