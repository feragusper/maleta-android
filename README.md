# Maleta

**English** · [Español](README.es.md)

[![CI](https://github.com/feragusper/maleta-android/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/feragusper/maleta-android/actions/workflows/ci.yml?query=branch%3Amain)

Android app that answers a simple question before a trip: what should I pack? Search for a
destination to see its weather forecast for the next 7 days and what to put in the suitcase
(*maleta*, in Spanish). The app texts are in Spanish.

| Search | Detail |
|---|---|
| <img src="docs/search.png" width="260" alt="Search results for Londres"> | <img src="docs/detail.png" width="260" alt="Packing list and forecast for Londres"> |

## API

[Open-Meteo](https://open-meteo.com/) provides both the destination search and the forecast. It needs
no API key for non-commercial use, so the project runs right after cloning it, and it returns place
names in Spanish.

Weather data by [Open-Meteo.com](https://open-meteo.com/) and place names from
[GeoNames](https://www.geonames.org/), both under
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).

## Running it

Requirements:

- Android Studio with support for Android Gradle Plugin 9.5
- Android SDK Platform 37.1
- JDK 17 or newer
- A device or emulator with Android 8.0 or newer

Open the project in Android Studio and run `app`, or use the command line:

```bash
./gradlew installDebug   # install the app on the connected device
./gradlew test           # run all the tests
```

GitHub Actions runs the tests and builds an APK on every push. To download it, sign in to GitHub, open
the latest [CI run](https://github.com/feragusper/maleta-android/actions/workflows/ci.yml?query=branch%3Amain)
and look for `app-debug.apk` under *Artifacts*.

## Architecture

> **This app is over-engineered on purpose.** Two screens do not need this many modules, convention
> plugins or a design system: a single module with a package per layer would be enough. The structure
> is here to show the foundations of an app that could grow to many features and teams.

Each feature has its own presentation, domain and data modules, and features do not know about each
other. What they have in common is in `libraries`, named after what each one offers. A library is
only split into layers when it has more than one.

```
app                  Application, activity and the list of screens
features
├── search           Find a destination
│   ├── presentation Compose screen and ViewModel
│   ├── domain       Use case, models and repository contract
│   └── data         API, cache by query and repository
└── detail           Forecast and packing list
    ├── presentation
    ├── domain
    └── data
libraries
├── design           Design system
├── navigation       Navigation 3 setup and transitions
├── network          HTTP client and error translation
├── cache            Memory cache with expiration
├── destination      What both features know about a destination
│   ├── domain
│   └── data
├── outcome          Success or failure of an operation, and how to show a failure
│   ├── domain
│   └── presentation
└── testing          Helpers for the tests of the other modules
build-logic          Gradle convention plugins
```

- `presentation` and `data` depend on `domain`, and never on each other.
- The `domain` modules are plain Kotlin, so business rules cannot use Android.
- `app` only connects the features. Hilt finds the implementations in the `data` modules.
- The convention plugins, such as `maleta.feature.domain`, hold the Gradle configuration, so the
  build file of each module only has what is specific to it.

### Decisions

- **Cancellation.** `transformLatest` cancels the previous search as soon as the text changes. The
  300 ms wait is a `delay()` inside it: with `debounce()` before it, the old request would stay alive
  during the wait and could still show its results. Cancelling also cancels the HTTP call.
- **Cache.** In memory, for 3 minutes, with up to 50 entries and least-recently-used eviction. The key
  is the normalized query, so "Madrid" and " madrid " share an entry. Empty results are cached, errors
  are not, and expired data is never shown. The clock is injected, so tests do not wait.
- **MVI without a framework.** Each screen has one immutable state and a single `onIntent()` entry
  point. There are no one-off events: every result is state.
- **Flow.** The UI state of each screen is a `StateFlow` built from its inputs with `transformLatest`
  and `stateIn`. Requests with a single response are `suspend` functions, not flows.
- **Navigation 3** is the current Jetpack navigation library for Compose, and the successor of
  Navigation Compose. The back stack is a plain list owned by the app.
- **Navigation by id.** The detail only receives the destination id. A search also caches its results
  by id in `destination`, so opening one normally requests just the forecast.
- **Duplicates.** The API may return the same place twice. When name, region and country match, only
  the most populated one is shown.
- **Design system.** The `design` library has the colors, shapes, spacing and components that both
  screens share. `DesignSystemPreview` shows all of it in light and dark.
- **Animations** never delay the content. When the search changes, the old results go away at once
  and only the new state is animated.
- **Hilt** is what Android recommends, and it reports injection errors at compile time.
- **Retrofit** is enough for an Android-only app. Ktor pays off when sharing code with iOS.
- **MockK** is used at the boundaries of each layer: repositories, APIs and use cases. Everything
  else in the tests is real.
- **Kotlin 2.4** instead of 2.5, because Hilt 2.61 cannot read Kotlin 2.5 metadata yet.

### Packing rules

| Item | When |
|---|---|
| Coat | A minimum below 10 °C |
| Umbrella | 2 or more days with a chance of rain of 50% or higher |
| Light clothes | A maximum of 25 °C or higher |
| Sunscreen | A UV index of 6 or higher |

## Known limitation

The forecast covers the next 7 days, not the dates of the trip.

## With more time

- Choosing the dates of the trip
- A disk cache, to use the app offline
- UI tests for the main flow
