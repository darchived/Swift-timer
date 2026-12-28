# SWIFT Timer

A fresh native Android speedcubing timer project built with Kotlin and Jetpack Compose.

## Included
- SWIFT monochrome branding and clean timer screen
- Manual touch timer
- Move-sequence scramble generator (not yet a uniform random-state/WCA scramble)
- Local solve history persisted on-device
- Dark/light appearance and accent-color personalization persisted on-device
- History, best time, and recent-five average

## Build an APK
Push to `main` or manually run the **Android APK** workflow from the GitHub Actions tab. The workflow builds a debug APK and uploads it as an artifact.

## Current limitations
- This is an early development build, not a signed release.
- Timer controls are touch-first; external keyboard/spacebar and inspection are not implemented yet.
- The AR screen is a placeholder. No camera tracking, cube-face recognition, or physical cube turn detection is implemented.
- Scramble generation is a basic legal-looking move sequence and must be replaced/validated against a proper random-state scramble implementation before competition use.
- Real-device testing is still required.

## Next milestones
1. Reliable timer input, inspection option, penalties, and scramble validation.
2. Real camera pipeline and physical cube-state recognition.
3. 3D cube visualization synchronized to verified physical cube state.
4. Device testing, accessibility, and signed release packaging.