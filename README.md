# Shooting Star (Fabric 1.20.1)

Status: not yet compiled or tested in game.

## Build
Needs JDK 17 and Gradle 8.7. In this folder run `gradle build`.
The mod is `build/libs/shootingstar-1.0.0.jar` (not the -sources one).
No local setup: put the project in a GitHub repo and the included workflow builds the jar
(download it from the Actions tab). Keep the hidden .github folder when uploading.

## Install
Install Fabric Loader for 1.20.1, then put Fabric API and the jar in the mods folder.

## Test
With cheats on: /shootingstar small | medium | big

## Config
config/shootingstar.json: chances and `craters` (false protects your world).
Craters can damage builds. Back up your world first.
