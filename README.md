# ExtraAbilities

Client-side Fabric mod for Minecraft 1.21.11. Menus stay vanilla. A few buttons are removed, the server list is fixed, one resource pack is forced, and the Ultra performance profile is applied automatically.

## Play

1. Install Minecraft 1.21.11.
2. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for 1.21.11. The game runs on Java 21.
3. Install Fabric API for 1.21.11 in the `mods` folder.
4. Copy `dist/ExtraAbilities.jar` into the same `mods` folder.
5. Launch the Fabric profile.

The first launch downloads the resource pack on a background thread. If the download fails, the client keeps running and retries.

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

- Screens, buttons, and fonts are Minecraft's own. Remaining buttons are realigned in even rows. Singleplayer, Minecraft Realms, Add Server, Direct Connection, Edit, Delete, and Resource Packs are removed.
- ExtraAbilities is a working extras menu (title, pause, options, multiplayer, or Right Shift). Checkboxes change HUD, fullbright, zoom, overlay hides, hitboxes, sprint, and video options. Action buttons take screenshots, copy IP/coords, mute, disconnect, cycle camera/FOV/GUI scale, and apply profiles. C zooms, G toggles fullbright, H toggles the HUD.
- Multiplayer uses the vanilla server list and the vanilla connect screen. The list is only TOP #1 (`mc.blazemc.ro`), Hypixel, Fullwin, HoneySMP, donutsmp, Minemen, and PvP Club, in that order. Double-click a server or press Join Server. Server resource packs are accepted so the connection can finish.
- The Ultra profile is applied on startup: minimum render distance, minimum simulation distance, no clouds, no shadows, no VSync, minimal particles, and shorter entity and animation work. Players are still rendered. The frame rate is Minecraft's own counter and depends on the computer.
- `https://files.catbox.moe/9srj73.zip` is checked against SHA-256 `a136d9101a4748558587980dace3cd7447b758fb72c4684d15fb805d0a812dac`, installed as `ExtraAbilities.zip`, and kept as the highest file pack. Other file packs are removed. A server's own resource pack can still load so you can join. High contrast stays available and is ordered after the forced pack when that accessibility option is on.
- Sound volume, controls, chat, narrator, high contrast, and the other accessibility options stay editable. The Ultra video settings are locked.

Sodium, Lithium, FerriteCore, ImmediatelyFast, Entity Culling, More Culling, Enhanced Block Entities, and ModernFix are detected when they are installed. They are separate mods and are not bundled. If Entity Culling, More Culling, or Enhanced Block Entities is present, ExtraAbilities leaves that part of rendering to it.
