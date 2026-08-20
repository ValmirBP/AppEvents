# EventShow

Event ticketing app for Android. Browse upcoming events, buy tickets with a
mock boleto payment and get an access code for the venue entrance. Events are
served in real time from Firebase and nearby ones are shown on a map.

## Features

- Sign in with email/password or Google (Credential Manager)
- Live event list backed by Firebase Realtime Database
- Ticket purchase flow with boleto generation (mock)
- Purchase history with per-event access codes
- Map of nearby events

## Tech stack

- Kotlin, single-activity architecture
- Jetpack Compose with Material 3
- Type-safe Navigation Compose
- ViewModel + StateFlow
- Firebase Authentication and Realtime Database
- Maps Compose

## Getting started

1. Clone the repository and open it in Android Studio.
2. Add your Firebase config: place `google-services.json` under `app/`
   (a project with Authentication and Realtime Database enabled).
3. Add a Maps API key to `local.properties`:

   ```properties
   MAPS_API_KEY=your_key_here
   ```

4. Run the `app` configuration on a device or emulator (minSdk 24).

## Project structure

```
app/src/main/kotlin/br/com/valmir/eventshow/
├── MainActivity.kt        # Single activity, edge-to-edge Compose host
├── data/                  # Firebase repositories and domain model
└── ui/                    # Screens, view models and theme
```

## Author

Valmir de Barros Pedro — valmirpsn@gmail.com
