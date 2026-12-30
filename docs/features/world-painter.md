# world-painter

A Rust desktop app for planning the overworld by hand: paint biomes and heights, place structures, draw the path south from spawn. It exports the result as the pack's overworld ([worldgen](worldgen.md)) and structure placements ([structures](structures.md)). How to use it: [tools/worldpainter/README.md](../../tools/worldpainter/README.md).

## Files

- `tools/worldpainter/Cargo.toml`, `tools/worldpainter/Cargo.lock`: crate `worldpainter` (deps `macroquad`, `serde`, `serde_json`).
- `tools/worldpainter/README.md`: user guide.
- `tools/worldpainter/.gitignore`: ignores the project file, its backups and `export/`.
- `tools/worldpainter/src/main.rs`: window, tools, tabs, command-line options.
- `tools/worldpainter/src/ui.rs`: panel widgets.
- `tools/worldpainter/src/model.rs`: the project (paint, structures, path, settings).
- `tools/worldpainter/src/sim.rs`, `tools/worldpainter/src/noise.rs`, `tools/worldpainter/src/biomes.rs`: turn paint into climate, heights and biomes.
- `tools/worldpainter/src/render.rs`: map pixels.
- `tools/worldpainter/src/export.rs`: saves and loads the project, writes the PNGs and `structures.json`.
- `tools/worldpainter/src/novoatlas.rs`: writes the NovoAtlas datapack.
- `tools/worldpainter/src/import.rs`: reads a NovoAtlas datapack's maps into a project.
- `tools/worldpainter/src/install.rs`: writes into the instance.

Not tracked: `tools/worldpainter/worldpainter_project.json` (the painted map) and `tools/worldpainter/export/`.

## How it works

Run it from `tools/worldpainter/` with `cargo run --release`. It finds the instance by walking up from the working directory to a folder with `mods/` and `config/`.

| Action | Writes |
| --- | --- |
| Save all | `worldpainter_project.json`; `export/biome_map.png`, `export/height_map.png` and `export/structures.json`; the spawn and starter structure position in `config/starterstructure.json5`; `datapacks/winterheart_structures/data/winterheart/fixed_structures/placements.json` |
| Export NovoAtlas datapack | `export/winterheart_novoatlas/` |
| Export to modpack (install) | Save all, then the export copied to `datapacks/winterheart_novoatlas/` |
| Uninstall from modpack | Removes `data/` and `pack.mcmeta` from `datapacks/winterheart_novoatlas/` |

- Install replaces the pack's `data/` folder. Install and uninstall both keep its `README.md`, `CHANGELOG.md` and `pack.properties`.
- Only structure types with **Place in game** on go into `placements.json`. `/reload` picks them up. The painted map applies only to new worlds.
- `starterstructure.json5` is edited in place: only the eight position keys change. If any is missing, the save stops there with an error, before `placements.json` is written.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `--png <file>` | command line | `out.png` | Render the map without a window |
| `--height` | command line, with `--png` | off | Render heights instead of biomes |
| `--export-novoatlas <dir>` | command line | none | Write the datapack to `<dir>/winterheart_novoatlas/` without a window |
| `--import-novoatlas <dir>` | command line | none | Read the maps of an exported datapack into the project file and save it. The old one is kept as `worldpainter_project.json.bak` |

Everything else is set in the app and saved in the project file.

## Changes

- 2026-12-29: Removed the old KubeJS overworld handling. Uninstall could put back a `kubejs/data/minecraft/dimension/overworld.json` that nothing reads, since KubeJS is gone from the pack. Install no longer moves that file aside, and its toggle is gone from the File tab. `cargo test`: 22 passed, including the install and uninstall round trip on a fake instance. Not tried in the app window.
- 2026-12-29: Wrote this doc. No change to the app. `cargo test`: 22 passed.

## Gotchas

- The project file isn't in git, and a clone starts without it. Back it up yourself.
- Uninstall leaves the pack without its overworld, so new worlds generate without the painted map until the next install.
- A `tools/worldpainter/backups/` folder is left over from older versions. Nothing reads it, so it can be deleted.
