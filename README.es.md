# Maleta

[English](README.md) · **Español**

[![CI](https://github.com/feragusper/maleta-android/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/feragusper/maleta-android/actions/workflows/ci.yml?query=branch%3Amain)

App de Android que responde a una pregunta sencilla antes de un viaje: ¿qué meto en la maleta? Al
buscar un destino muestra el pronóstico de los próximos 7 días y qué llevar.

| Búsqueda | Detalle |
|---|---|
| <img src="docs/search.png" width="260" alt="Resultados de buscar Londres"> | <img src="docs/detail.png" width="260" alt="Lista de equipaje y pronóstico de Londres"> |

## API

[Open-Meteo](https://open-meteo.com/) ofrece tanto la búsqueda de destinos como el pronóstico. No
necesita clave para uso no comercial, así que el proyecto funciona nada más clonarlo, y devuelve los
nombres de los lugares en español.

Datos meteorológicos de [Open-Meteo.com](https://open-meteo.com/) y nombres de lugares de
[GeoNames](https://www.geonames.org/), ambos con licencia
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).

## Cómo ejecutarla

Requisitos:

- Android Studio compatible con Android Gradle Plugin 9.5
- Android SDK Platform 37.1
- JDK 17 o posterior
- Un dispositivo o emulador con Android 8.0 o posterior

Abre el proyecto en Android Studio y ejecuta `app`, o usa la línea de comandos:

```bash
./gradlew installDebug   # instala la app en el dispositivo conectado
./gradlew test           # ejecuta todos los tests
```

GitHub Actions ejecuta los tests y genera un APK en cada push. Para descargarlo, inicia sesión en
GitHub, abre la última
[ejecución de CI](https://github.com/feragusper/maleta-android/actions/workflows/ci.yml?query=branch%3Amain)
y busca `app-debug.apk` en *Artifacts*.

## Arquitectura

> **Esta app está sobrediseñada a propósito.** Dos pantallas no necesitan tantos módulos, plugins de
> convención ni un sistema de diseño: bastaría un solo módulo con un paquete por capa. La estructura
> muestra los cimientos de una app que podría crecer a muchas features y equipos.

Cada feature tiene sus propios módulos de presentation, domain y data, y las features no se conocen
entre sí. Lo que tienen en común está en `libraries`, con nombres que dicen lo que ofrece cada una.
Una librería solo se divide en capas cuando tiene más de una.

```
app                  Application, activity y la lista de pantallas
features
├── search           Buscar un destino
│   ├── presentation Pantalla de Compose y ViewModel
│   ├── domain       Caso de uso, modelos y contrato del repositorio
│   └── data         API, cache por búsqueda y repositorio
└── detail           Pronóstico y lista de equipaje
    ├── presentation
    ├── domain
    └── data
libraries
├── design           Sistema de diseño
├── navigation       Configuración de Navigation 3 y transiciones
├── network          Cliente HTTP y traducción de errores
├── cache            Cache en memoria con caducidad
├── destination      Lo que ambas features saben de un destino
│   ├── domain
│   └── data
├── outcome          Éxito o fallo de una operación, y cómo mostrar un fallo
│   ├── domain
│   └── presentation
└── testing          Utilidades para los tests de los demás módulos
build-logic          Plugins de convención de Gradle
```

- `presentation` y `data` dependen de `domain`, y nunca la una de la otra.
- Los módulos `domain` son Kotlin puro, así que las reglas de negocio no pueden usar Android.
- `app` solo conecta las features. Hilt encuentra las implementaciones en los módulos `data`.
- Los plugins de convención, como `maleta.feature.domain`, contienen la configuración de Gradle, así
  que el archivo de build de cada módulo solo tiene lo que le es propio.

### Decisiones

- **Cancelación.** `transformLatest` cancela la búsqueda anterior en cuanto cambia el texto. La espera
  de 300 ms es un `delay()` dentro de él: con un `debounce()` antes, la petición anterior seguiría
  viva durante la espera y aún podría mostrar sus resultados. Al cancelar se corta también la llamada
  HTTP.
- **Cache.** En memoria, durante 3 minutos, con un máximo de 50 entradas; al llenarse se descarta la
  que lleva más tiempo sin usarse. La clave es la búsqueda normalizada, así que "Madrid" y " madrid "
  comparten entrada. Los resultados vacíos se guardan, los errores no, y nunca se muestran datos
  caducados. El reloj se inyecta, así que los tests no esperan.
- **MVI sin framework.** Cada pantalla tiene un estado inmutable y un único punto de entrada,
  `onIntent()`. No hay eventos de un solo uso: todo resultado es estado.
- **Flow.** El estado de cada pantalla es un `StateFlow` construido a partir de sus entradas con
  `transformLatest` y `stateIn`. Las peticiones con una sola respuesta son funciones `suspend`, no
  flows.
- **Navigation 3** es la librería de navegación actual de Jetpack para Compose, y la sucesora de
  Navigation Compose. El back stack es una simple lista que pertenece a la app.
- **Navegación por id.** El detalle solo recibe el id del destino. La búsqueda también guarda sus
  resultados por id en `destination`, así que al abrir uno normalmente solo se pide el pronóstico.
- **Duplicados.** La API puede devolver el mismo lugar dos veces. Cuando coinciden nombre, región y
  país, solo se muestra el más poblado.
- **Sistema de diseño.** La librería `design` tiene los colores, formas, espacios y componentes que
  comparten ambas pantallas. `DesignSystemPreview` lo muestra todo en claro y oscuro.
- **Las animaciones** nunca retrasan el contenido. Cuando cambia la búsqueda, los resultados
  anteriores desaparecen al instante y solo se anima el estado nuevo.
- **Hilt** es lo que recomienda Android, y detecta los errores de inyección al compilar.
- **Retrofit** es suficiente para una app solo de Android. Ktor compensa al compartir código con iOS.
- **MockK** se usa en los límites de cada capa: repositorios, APIs y casos de uso. Todo lo demás en
  los tests es real.
- **Kotlin 2.4** en lugar de 2.5, porque Hilt 2.61 aún no puede leer los metadatos de Kotlin 2.5.

### Reglas de equipaje

| Objeto | Cuándo |
|---|---|
| Abrigo | Una mínima por debajo de 10 °C |
| Paraguas | 2 o más días con una probabilidad de lluvia del 50 % o más |
| Ropa ligera | Una máxima de 25 °C o más |
| Protector solar | Un índice UV de 6 o más |

## Limitación conocida

El pronóstico cubre los próximos 7 días, no las fechas del viaje.

## Con más tiempo

- Elegir las fechas del viaje
- Una cache en disco, para usar la app sin conexión
- Tests de interfaz del flujo principal
