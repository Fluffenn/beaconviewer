# Beacon Viewer

A client-side [Fabric](https://fabricmc.net/) mod for Minecraft 1.21.11 that scans the area around the player for active beacons and draws the outline of each beacon's effect-radius bounding box in the world, so you can see exactly how far a beacon's effects reach.

## Features

- **Beacon scanning** — finds active beacons in loaded chunks within 64 blocks of the player
- **Effect radius boxes** — box size scales with the beacon's pyramid tier:
  - Tier 1 (3x3): 20 block radius
  - Tier 2 (5x5): 30 block radius
  - Tier 3 (7x7): 40 block radius
  - Tier 4 (9x9): 50 block radius
- **X-ray toggle** — see borders through terrain, or show only the directly visible parts
- **Wireframe grid** — optional 5x5-block square grid on every face of the border to make it easier to read

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.19.3+
- Fabric API 0.141.6+1.21.11

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft 1.21.11
2. Download the mod jar and the Fabric API jar
3. Drop both jars into your `mods` folder
4. Launch the game

## Usage

All controls are commands:

| Command | Description |
| --- | --- |
| `/beaconviewer on` | Turn the border lines on |
| `/beaconviewer off` | Turn the border lines off |
| `/beaconviewer linescolor <r> <g> <b>` | Set the line color, each value 0–255. Example: `/beaconviewer linescolor 255 0 0` makes the lines red |
| `/beaconviewer xraylines on` | Show borders through terrain (default) |
| `/beaconviewer xraylines off` | Show only the parts of the border you can see directly — lines under the ground stay hidden |
| `/beaconviewer addwireframe on` | Draw a 5x5-block square wireframe grid on the border sides |
| `/beaconviewer addwireframe off` | Remove the wireframe grid |

Settings are saved to `config/beaconviewer.json` in your game directory.

## Building from source

Requires JDK 21.

```
./gradlew build
```

The built jar will be in `build/libs/`.

## License

MIT — see [LICENSE](LICENSE).