BLOCK COUNTER (Fabric, Minecraft 1.21.11)

BUILD
  1. Install JDK 21.
  2. In this folder run:   gradle wrapper --gradle-version 9.2.1
     (or copy gradlew/gradlew.bat + gradle/ from the official Fabric example mod for 1.21.11)
  3. Run:   ./gradlew build        (Windows: gradlew build)
  4. Your mod is build/libs/blockcounter-1.0.0.jar
  5. Put it in .minecraft/mods with Fabric Loader 0.18+ and Fabric API for 1.21.11.

USE
  - A panel appears top-left showing the tracked block (OBSIDIAN by default) and how many you've placed.
  - Press K to open settings:
      * drag the panel anywhere with the left mouse button
      * type any block id (e.g. minecraft:tnt, or just "stone") to track a different block
      * toggle the HUD on/off, reset the count
  - Counts for every block are saved in config/blockcounter.json.
  - Rebind the key in Controls > Block Counter.

If the build fails, check https://fabricmc.net/develop for the current yarn_mappings,
loader_version and fabric_version for 1.21.11 and update gradle.properties.
