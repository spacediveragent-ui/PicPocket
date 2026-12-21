# PicPocket

PicPocket is a native Android **AI camera director**. Pick a photography vertical agent and the app coaches you
live through the viewfinder — camera angle, stability, exposure and focus — then scores your shot, polishes it,
and generates ready-to-publish listing copy.

## Vertical agents

| Agent | Focus |
|---|---|
| Everyday & Casual | Point-and-shoot for anything — streets, objects, people, travel |
| Food & Culinary | Appetizing depth, zero glare, clean tables |
| Personal Portrait | Flattering optics, natural light, eye-level framing |
| Real Estate & Interiors | Dead-straight verticals, bright balanced rooms |
| Product & E-Commerce | True colors, crisp edges, glare control |
| Apparel & Fashion | Crisp silhouettes, honest fabric tone, clean plumb |

Each agent ships with sub-archetypes, clutter checks, a 5-criterion audit rubric, export crop presets,
a restrained color grade, and a specialist AI system prompt. Shot mission packs guide multi-photo deliverables.

## Tech stack

- **Kotlin + Jetpack Compose + Material 3**, single `:app` module
- **CameraX** for preview, capture and frame analysis
- **Room** for the shot log, **DataStore** for preferences
- **Coil** for image loading
- **Firebase AI Logic + App Check** for cloud AI (structured JSON output, primary/fallback models with timeouts)
- **Gradle Kotlin DSL** with a version catalog

## Architecture

```
MainActivity (Compose navigation)
 └── PicPocketViewModel (central UI state)
       ├── domain/          Pure Kotlin, zero Android imports (DirectorEngine, VerticalCatalog, models)
       ├── data/            AI repository, Room + DataStore, image pipeline
       └── hardware/        IMU level monitor, frame quality analyzer, voice coach, leveling tones
```

The `domain` package is deliberately Android-free so the coaching state machine can be unit-tested on the JVM
and ported to other platforms.

## Getting started

1. Install **JDK 17** and open the project in **Android Studio** (or clone and use `./gradlew`).
2. The app builds without Firebase. To enable AI features, add `app/google-services.json` from your Firebase project
   and set up **App Check** (reCAPTCHA site key in `app/src/main/res/values/firebase_applet_config.xml`).
   Without it, AI calls fail fast with a clear configuration error.
3. Run with `./gradlew assembleDebug` or from Android Studio.

### Signing a release build

Release builds are **unsigned** unless credentials are provided via environment variables:

```bash
export KEYSTORE_PATH=/path/to/upload-key.jks   # defaults to app/my-upload-key.jks
export STORE_PASSWORD=...
export KEY_PASSWORD=...
./gradlew assembleRelease
```

Keystores and `google-services.json` are gitignored — never commit them.

## Testing

```bash
./gradlew testDebugUnitTest   # JVM unit tests (DirectorEngine, VerticalCatalog) + Robolectric resource test
./gradlew assembleDebug       # debug build
```

GitHub Actions runs the unit tests and a debug build on every push and pull request.

## License

MIT — see [LICENSE](LICENSE).
