# ExtraAbilities

Client-side Fabric mod for Minecraft 1.21.11. It replaces the title, multiplayer, pause, and options screens, keeps a fixed server list, installs one resource pack, and applies real video and rendering settings.

## Play

1. Install Minecraft 1.21.11.
2. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for 1.21.11. The game runs on Java 21.
3. Install Fabric API for 1.21.11 in the `mods` folder.
4. Copy `dist/ExtraAbilities.jar` into the same `mods` folder.
5. Launch the Fabric profile.

The first launch downloads the menu background and the resource pack. Downloads run off the game thread. If a download fails, the client keeps running and retries.

## Compile

Compiling with Fabric Loom 1.19 needs Java 25 or newer. The mod itself targets Java 21.

Windows:

```bat
build.bat
```

The script checks Java, runs Gradle, and copies the mod to `dist/ExtraAbilities.jar`.

Other systems:

```sh
./gradlew test build
```

## What the client does

- The title screen has Multiplayer, Optimization, Options, and Quit. There is no singleplayer button.
- The menu background is always `https://files.catbox.moe/eg1z53.png`. It cannot be changed in the client. If that file is empty or invalid, the menu uses a dark backdrop and retries.
- Multiplayer lists only these servers, in this order: TOP #1 (`mc.blazemc.ro`), Hypixel, Fullwin, HoneySMP, donutsmp, Minemen, PvP Club. Cards show the favicon, MOTD, player count, ping, and online state when the server answers. Click a card to join. The list cannot be edited, imported, or replaced.
- Optimization writes Minecraft's own video options: render distance, simulation distance, particles, clouds, mipmaps, VSync, shadows, biome blend, weather radius, and related settings. Presets are Low-end PC, Balanced, High FPS, and Extreme FPS. Entity distance culling, a per-tick particle budget, and sprite animation stride are applied in game. Players are not distance-culled.
- Motion blur blends the previous world frame while the camera moves. F7 toggles it. Standing still skips the blend.
- The HUD shows Minecraft's FPS counter, ping, coordinates, process CPU, and RAM. F8 hides it. F6 opens optimization. FPS is the game's counter, so it depends on the computer.
- `https://files.catbox.moe/9srj73.zip` is checked against SHA-256 `a136d9101a4748558587980dace3cd7447b758fb72c4684d15fb805d0a812dac`, installed as `ExtraAbilities.zip`, and kept as the highest file pack. Other file packs and server packs are removed from the selected set. High contrast stays available and is ordered after the forced pack when that accessibility option is on. The resource pack button is not part of Options.
- Sound volume, controls, chat, narrator, high contrast, and the other accessibility options stay editable. Performance options are locked outside the optimization screen.

Sodium, Lithium, FerriteCore, ImmediatelyFast, Entity Culling, More Culling, Enhanced Block Entities, and ModernFix are detected when they are installed. They are separate mods and are not bundled. If Entity Culling, More Culling, or Enhanced Block Entities is present, ExtraAbilities leaves that part of rendering to it.

The bundled UI font is Inter, licensed under the SIL Open Font License. The license is in `assets/extraabilities/font/OFL.txt`.
