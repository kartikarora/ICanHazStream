# Android in the Agentic Era — Live Demo Playbook (`android-agentic` branch)

## Demo 1: Android CLI (`scripts/demo-cli.sh`)
Run in terminal from repo root:
```bash
chmod +x scripts/demo-cli.sh
./scripts/demo-cli.sh
```
Or run individual steps:
1. `android preview list --module :core:ui`
2. `android preview render --preview "me.kartikarora.icanhazstream.ui.components.MovieCardPreview" --output ./build/preview_movie_card.png`
3. `android emulator start pixel_9_pro --headless --snapshot quickboot`

## Demo 2: Jetpack AppState (`Transform`)
Open `feature/explore/src/main/kotlin/me/kartikarora/icanhazstream/explore/ExploreTransformDemo.kt`:
- Walk through `combineLegacyDashboard(...)` (nested `combine()` Flow chain) vs `transformDashboardState(...)` (Compose reactive state model / `Transform { ... }`).
- Run unit tests:
  ```bash
  ./gradlew :feature:explore:testDebugUnitTest --tests "*ExploreTransformDemoTest*"
  ```

## Demo 3: App Security in the Agentic Era (`scripts/demo-security.sh`)
Run the local manifest & Play Policy audit:
```bash
chmod +x scripts/demo-security.sh
./scripts/demo-security.sh
```
Then open `feature/explore/src/main/kotlin/me/kartikarora/icanhazstream/explore/PlayIntegrityToolGate.kt`:
- Show `PlayIntegrityToolGate.executeGuarded(...)` rejecting `IntegrityVerdict.UNVERIFIED` callers with `SecurityException` before executing any tool action.
- Run unit tests:
  ```bash
  ./gradlew :feature:explore:testDebugUnitTest --tests "*PlayIntegrityToolGateTest*"
  ```
