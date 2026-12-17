# Pulse Reborn

Client-side Fabric mod project targeting Minecraft 1.21.11 and Java 21.

## Build

GitHub Actions runs `gradle build` on pushes and pull requests. A successful build uploads JAR files as the `pulse-reborn-build` artifact.

## Current project status

This repository is an early development scaffold. The ClickGUI, module registry, basic HUD display, configuration persistence, and FullBright option are present in the current source tree. Most other listed module names are placeholders and are not implemented yet.

## Controls

- Right Shift: open the ClickGUI
- Escape: close the ClickGUI

Do not treat this development build as a finished 1.0.0 release.

CI uses the current Gradle setup action and Gradle 9.2.

Build runner pins Gradle 9.2.1 to match the Loom 1.14 minimum.

## Client notifications

When the Notifications module is enabled, Pulse Reborn displays a short on-screen message whenever a module is enabled or disabled.
