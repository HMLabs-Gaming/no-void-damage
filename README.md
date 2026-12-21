# No Void Damage

A server-side Fabric mod for Minecraft 26.3 that lets server operators prevent players from taking void damage.

## Commands

All commands require permission level 2 or higher, including the status query:

- `/novoiddamage on`
- `/novoiddamage off`
- `/novoiddamage toggle`
- `/novoiddamage status`

The setting is shared by all players and is stored in
`<world>/no_void_damage.json`. It defaults to disabled.

## Build

Run `.\gradlew.bat build` with Java 25. The installable server mod is
`build/libs/no-void-damage-26.3-1.0.0.jar`.
