# Professional Dexter Client

A client-side Fabric mod for Minecraft Java 1.21.11.

## Features in the initial build
- Right Shift opens the Dexter Click GUI.
- Custom HUD with watermark, FPS and coordinates.
- In-game toggles for each HUD element.
- Lightweight client-side implementation; no server mod required.

## Build
Use Java 21 and Gradle:

```bash
gradle build
```

The distributable JAR is created in `build/libs/`.

GitHub Actions builds the mod automatically on every push to `main`.

## Compatibility
The GUI uses Minecraft 1.21.11's current widget-based input handling.
