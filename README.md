# EventShow

Android app for buying event tickets, written in Kotlin with Jetpack
Compose. Study project: events are mocked and the boleto payment is
simulated.

## Screens

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/splash.png" width="200" alt="Splash"><br>Splash</td>
    <td align="center"><img src="docs/screenshots/login.png" width="200" alt="Login"><br>Login</td>
    <td align="center"><img src="docs/screenshots/eventos.png" width="200" alt="Event list"><br>Events</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/evento-detalhe.png" width="200" alt="Event detail"><br>Detail</td>
    <td align="center"><img src="docs/screenshots/boleto.png" width="200" alt="Generated boleto"><br>Boleto</td>
    <td align="center"><img src="docs/screenshots/mapa.png" width="200" alt="Event map"><br>Map</td>
  </tr>
</table>

## Features

- Email/password and Google sign-in (Firebase Authentication)
- Real-time event list (Firebase Realtime Database)
- Event detail with simulated boleto generation
- Purchase history and event access code
- Event map with OpenStreetMap (no API key required); tapping a marker
  opens the corresponding event's detail screen

## Stack

- Kotlin, Jetpack Compose (Material 3), Navigation Compose
- ViewModel + StateFlow, coroutines
- Firebase Auth (Credential Manager for Google sign-in) and Realtime Database
- osmdroid (OpenStreetMap)
- Gradle with Kotlin DSL and version catalog

## Setup

The project builds with the current Android Studio (AGP 9.x, SDK 37).

### 1. Firebase

1. Create a project in the [Firebase console](https://console.firebase.google.com/).
2. Register the Android app with the package `br.com.valmir.eventshow` and
   add your debug keystore's SHA-1 (required for Google sign-in):

   ```
   ./gradlew signingReport
   ```

3. Download `google-services.json` and save it as `app/google-services.json`.
   The file is gitignored — each machine uses its own.
4. In **Authentication → Sign-in method**, enable **Email/Password** and
   **Google**.

### 2. Realtime Database

1. Create the database in the Firebase console.
2. Import [`firebase/events-seed.json`](firebase/events-seed.json) at the
   database root (⋮ → *Import JSON*).

### 3. Run

```
./gradlew installDebug
```

The map needs no configuration: tiles come from OpenStreetMap.

## Author

Valmir de Barros Pedro — valmirpsn@gmail.com
