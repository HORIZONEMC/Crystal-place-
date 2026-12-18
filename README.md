# ZENX Crystal Assist

Client-side Fabric helper for Minecraft **1.21.11**.

## Commands
- `/crystalplace on` enables the helper (enabled by default).
- `/crystalplace off` disables the helper.

## Current features
- Detects when you left-click another player.
- Selects the first End Crystal found in the hotbar.
- Finds and reports a nearby replaceable block position with solid support as a suggested Obsidian placement spot.
- Lightweight client-only implementation.

## Build
Requires Java 21 and Gradle 9.2.1:

```bash
gradle build
```

The mod JAR is generated in `build/libs/`.

## Notes
This starter version does not automatically place blocks or move the camera. You place Obsidian manually at the suggested position.
