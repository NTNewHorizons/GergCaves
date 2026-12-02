# The caves of [GregCaves](https://github.com/TesseractLHY/GregCaves)

GergCaves is a Minecraft 1.7.10 Forge mod that reimplements GregCaves' cave generation with cleaner code and plain
Forge events, without depending on Mycelium.

## Features

- **Noise caves**: large open caves, wide caverns, winding tunnels and pillars, generated alongside vanilla's caves.
  - Uses the same cave shapes as GregCaves.
  - Caves stay below the surface and close off further down around oceans.
- **Lower lava level**: caves and ravines only have lava at the very bottom of the world (configurable).
- **No springs**: water and lava springs don't generate, so they don't flood the caves (configurable).
- **Smooth bedrock**: optionally generate a single flat layer of bedrock.

## Differences from GregCaves

- Caves depend only on the world seed. GregCaves picks new noise every time the game starts, which leaves cut-off caves
  between chunks generated in different sessions.
- Caves follow the actual terrain instead of unrelated noise.
- Noise caves don't remove water or lava.
- The lava level applies to noise caves even without smooth bedrock.
- Disabling springs can be turned off.
- Noise is only sampled at heights where caves can generate.
- Ore reduction is not included.

## Configuration

Everything can be changed in `config/gergcaves.cfg`, or in game via **Mods → GergCaves → Config**. Changes apply to
newly generated chunks.

| Option                     | Default | Description                                                                |
|----------------------------|---------|----------------------------------------------------------------------------|
| `smoothBedrock`            | `false` | Generate a single flat layer of bedrock, and stop noise caves above y=5.   |
| `caveLavaLevel`            | `2`     | Caves and ravines are filled with lava below this height (0–256). Vanilla is 11. |
| `disableUndergroundLiquid` | `true`  | Don't generate water and lava springs.                                     |

On servers, GergCaves only needs to be installed on the server.

Caves are designed around vanilla's terrain. They also generate in modded world types and dimensions that use Forge's
cave generation event, but may break through the surface there.

## Requirements

- Minecraft 1.7.10 with Forge 10.13.4.1614

## Building

```sh
./gradlew build
```

The mod jar is written to `build/libs/`. Use `./gradlew runClient` or `./gradlew runServer` to start a development
instance.

## License

[LGPL-3.0-or-later](LICENSE), the same license as GregCaves. Based on GregCaves by SuperCoder79, unix-supremacist and
Tesseract.
