# fishtramp

Underwater fishing traps for Minecraft Java **1.21.1** with **NeoForge 21.1.172 or later in the 21.1 branch**. Feed the traps wheat seeds and collect fish, junk and treasure in their inventory.

| Trap | Output inventory | Catch interval | Appearance |
|---|---|---|---|
| Basic | 6 slots, 2 rows × 3 columns | 90 seconds | Wooden cage |
| Diamond | 16 slots, 4 rows × 4 columns | 45 seconds | Wooden cage with eight diamond corners |

Each trap also has one dedicated wheat-seed slot. Times assume 20 server ticks per second.

## Installation

Install Java 21 and NeoForge for Minecraft 1.21.1, then place `fishtramp-1.21.1-1.2.1.jar` in your profile's `mods` folder. Install the same version on **both clients and the server**. Remove earlier FishTrap/Reinaldo utility's/fishtramp JARs before updating. No additional mods are required.

The creative tab is named **Reinaldo utility's** and contains both traps.

## Crafting

Basic trap:

| Left | Middle | Right |
|---|---|---|
| Planks | Stick | Planks |
| Log | String | Log |
| Planks | Stick | Planks |

Any ingredients in the vanilla `minecraft:planks` and `minecraft:logs` tags are accepted, including mixed wood types.

Diamond trap: place **one diamond, one basic trap and one chest** in a vertical column, in that order from top to bottom. Empty a placed trap before breaking it to use in the recipe. Inventory contents are not transferred through crafting.

## Using a trap

1. Place it inside a water source block, with water above it.
2. Right-click to open its inventory.
3. Put wheat seeds in the input slot.
4. Keep the area loaded and ticking, then collect the output.

One wheat seed is consumed per successfully stored catch. Missing water, missing seeds or insufficient output space pauses the trap. A catch that does not fit is retained until space is available. Output slots only accept generated catches; players cannot insert items into them.

The trap rolls the vanilla fishing fish, junk and treasure tables at **85% / 10% / 5%**. Catches may include all four fish types, sticks, boots, bows, fishing rods and enchanted books. It generates fishing loot rather than picking up nearby entities. Treasure does not require the open-water check used by a fishing rod. It does not grant fishing experience or simulate offline catches.

Progress and inventory are saved with the world. Breaking a trap drops its stored inventory. A pending catch that has not yet consumed a seed is discarded when the trap is broken.

## Development

Use **JDK 21**. The Gradle wrapper downloads Gradle 8.12; the first build also downloads Minecraft/NeoForge development dependencies.

Windows:

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
```

Linux/macOS:

```sh
chmod +x gradlew
./gradlew build
./gradlew runClient
```

The compiled mod is written to `build/libs/`. Alternatively, `COMPILAR.bat` bootstraps a portable JDK and Gradle on Windows and copies the finished JAR into `MOD_LISTO/`.

The internal namespace stays **`fishtrap`** for save compatibility. Block IDs are `fishtrap:fish_trap` and `fishtrap:diamond_fish_trap`.

## Verification status

Version 1.2.1 compiles against NeoForge 21.1.172. The basic trap was tested in-game by its creator. Tier capacity, menu ranges and 90/45-second timing were checked separately. The diamond trap, new creative tab and dedicated-server behavior still need a complete in-game test pass; this is not a claim of full multiplayer validation. See [TESTING.md](TESTING.md).

## Credits and license

Created for Reinaldo Monge, based on his design and testing feedback. Implementation, block models and documentation were generated with ChatGPT. The distributed mod has no generative-AI runtime features.

Project code and models: [MIT](LICENSE). Block models reference vanilla textures; Minecraft textures, binaries and development dependencies are not redistributed in this repository or mod JAR.

Spanish instructions: [README.es.md](README.es.md).
