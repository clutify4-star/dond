# Gambler Better (Fabric, Minecraft 26.3)
Build: install JDK 25, then `./gradlew wrapper --gradle-version 9.6.0` and `./gradlew build`.
Jar: build/libs/gambler-better-1.0.0.jar -> mods folder (needs Fabric Loader 0.19.5+ and Fabric API 0.163.0+26.3).

Commands: /gb stats | top | reset | export | limit <n> | confirm <n> | hud | yes | no | reload
Edit config/gambler-better.json: set receivedRegex / sentRegex to match the server's real /pay chat lines.
