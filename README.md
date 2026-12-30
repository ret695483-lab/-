# CS2 AWP (Forge 1.20.1)

Controls with the AWP in the main hand: LMB fire, RMB cycle scope (off, level 1, level 2), R reload.
Ammo item: `cs2awp:awp_ammo`. Creative players reload for free.

## Build (Windows 11, JDK 17, x64)

1. Copy `gradlew`, `gradlew.bat` and the `gradle/wrapper/` folder from the official Forge 1.20.1 MDK
   (47.x) into this folder. The wrapper jar is binary and is not shipped here.
2. Set `forge_version` in `gradle.properties` to the Forge 47.x build your OptiFine jar supports.
3. Build:

       .\gradlew.bat build

   Output: `build\libs\cs2awp-1.0.0.jar`. Dev client: `.\gradlew.bat runClient`.

## Install

Put the jar into `mods/` next to Forge 1.20.1 and your OptiFine jar. The mod uses no mixins, no custom
shaders and no direct GL calls. It only uses vanilla item models, GUI fills and Forge events.

## Config

`config/cs2awp-common.toml` (damage, magazine, reload, spread) and `config/cs2awp-client.toml`
(zoom magnification, recoil, unscope on fire). Keep the common file identical on client and server.
