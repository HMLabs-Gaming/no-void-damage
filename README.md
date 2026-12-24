# No Void Damage

Server-side void damage protection for Minecraft 26.4.1. Protection starts disabled and applies to all players in every game mode. Other damage, including `/kill`, remains active.

## Installation and test status

Use Java 25. Select one server JAR from the GitHub release assets. The table shows the stable aliases for the proposed multi-platform release.

| Server   | File                          | Installation                                                    | Local verification                            |
| -------- | ----------------------------- | --------------------------------------------------------------- | --------------------------------------------- |
| Fabric   | `no-void-damage-fabric.jar`   | `mods/` with Fabric Loader 0.20.1 and Fabric API 0.170.1+26.4.1 | Server test passed                            |
| NeoForge | `no-void-damage-neoforge.jar` | `mods/` with NeoForge 26.4.1.5-beta                             | Server test passed                            |
| Spigot   | `no-void-damage-bukkit.jar`   | `plugins/`                                                      | Server test passed, BuildTools 4680           |
| Paper    | `no-void-damage-bukkit.jar`   | `plugins/`                                                      | Server test passed, build 88 (beta)           |
| Purpur   | `no-void-damage-bukkit.jar`   | `plugins/`                                                      | Server test passed, build 2668 (experimental) |

Local tests on all five servers covered the four commands, operator access, void damage with protection on and off, fall damage, `/kill`, all four game modes and persistence across a restart.

[Folia](https://fill.papermc.io/v3/projects/folia) has no 26.4.1 build in the official catalog. The plugin omits `folia-supported` pending region tests.

## Commands

All four commands require Minecraft permission level 2 or higher on Fabric and NeoForge. Bukkit uses `novoiddamage.admin`, granted to operators by default.

- `/novoiddamage on` enables protection.
- `/novoiddamage off` disables protection.
- `/novoiddamage toggle` switches the setting.
- `/novoiddamage status` reports the current setting.

Fabric and NeoForge store the setting in `<world>/no_void_damage.json`. The Bukkit plugin stores it in `plugins/NoVoidDamage/config.yml` for the whole server. A successful change survives restart.

## Build

Run `./gradlew build` or `.\gradlew.bat build` with Java 25. The three installable files are:

- `fabric/build/libs/no-void-damage-fabric-26.4.1-1.2.0.jar`
- `neoforge/build/libs/no-void-damage-neoforge-26.4.1-1.2.0.jar`
- `bukkit/build/libs/no-void-damage-bukkit-26.4.1-1.2.0.jar`

The two mod builds compile the same commands and world storage from `minecraft/src/main/java`. Use the version in `gradle.properties` as the release tag.

## Release activation

CI uses the shared Java workflow for all three artifacts. The release caller requires the shared helper with loader array support. Before a multi-platform release, deploy the reviewed `release-workflows` changes to the reusable workflow and its helper together. Confirm the target projects accept NeoForge. Keep the workflow ref and helper ref aligned. For a pinned release, set both `uses` and `workflow-ref` to the same tested ref.

The release caller prepares all three GitHub downloads. Modrinth gets separate Fabric, NeoForge and Bukkit versions. The Bukkit version lists Bukkit, Spigot, Paper and Purpur. CurseForge gets Fabric and NeoForge. Hangar links to the versioned Bukkit JAR on GitHub for Paper 26.4.1 on the Release channel of [No-Void-Damage](https://hangar.papermc.io/HMLabs-Gaming/No-Void-Damage). The workflow requires access to `HANGAR_API_TOKEN`.
