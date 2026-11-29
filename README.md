# Andosik Client (starter)

Starter project for a client-side Fabric mod for Minecraft Java 1.21.4 (Java 21).

## Current prototype
- Shift + P opens the starter GUI (hold Shift while pressing P).
- A small HUD displays client name and FPS.
- The GUI lists planned modules; those entries are not implemented yet.

## Build locally
Install Java 21 and Gradle, then run `gradle build`. The JAR is created in `build/libs`.

## Build on GitHub
The included GitHub Actions workflow builds on pushes and manual runs. Open the repository's **Actions** tab, choose **Build Andosik Client**, and use **Run workflow**. When the run finishes, download the `AndosikClient-JAR` artifact.

## Planned, not implemented
Voice chat, client badge/nametag detection, health indicator, combo counter, damage indicator, hit color, CPS/keystrokes, HUD editor, and the final crowned A logo. These need additional code and some features need server support. This starter is not yet a full Feather-like client.
