# instance-file

`./generate-instance.sh` writes `minecraftinstance.json`, the CurseForge app's instance file, for a clone that has none. The file is untracked because it holds local paths and per-player state. Without it the app skips the folder, and [run-pack](run-pack.md) and `./fetch.sh --generate` lack their launcher data.

## Files

- `generate-instance.sh`: wrapper. Builds the tool with cargo and sets `GENERATE_INSTANCE_GAME_DIR` to the instance root.
- `tools/generate_instance/Cargo.toml`, `tools/generate_instance/Cargo.lock`: Rust crate.
- `tools/generate_instance/src/main.rs`: options, the instance block, writing the file.
- `tools/generate_instance/src/loader.rs`: `baseModLoader`.
- `tools/generate_instance/src/addons.rs`: `installedAddons`, fingerprints.

## How it works

```
./fetch.sh                # the files must be in place first
./generate-instance.sh    # then restart the CurseForge app
```

1. An existing `minecraftinstance.json` stops the tool. `--force` renames it to `minecraftinstance.json.<time>.bak` and writes a new one.
2. `baseModLoader` is copied from another instance in the parent folder on the same Forge build. Otherwise it is built from `<install>/versions/forge-<version>/forge-<version>.json`, without `installProfileJson`. If that Forge build isn't installed, only its name and URLs are written.
3. `installedAddons` gets every `mods` and `resourcepacks` entry of `mods.json` that has a `projectId` and `fileId`. Each file must match its SHA-1, or the tool lists the bad ones and writes nothing. It computes the CurseForge fingerprint (MurmurHash2, seed 1, whitespace bytes removed) and MD5 from the file.
4. `allowModDistribution` is true only for `curseforge` entries, so `./fetch.sh --generate` picks the same [sources](fetch.md#sources) again.

The tool makes no network requests (cargo downloads its crates on the first build). Authors, thumbnails, categories, dependencies and `latestFile` are not in `mods.json` and are left empty.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `--name` | command line | `Winterheart` | Instance name in the app |
| `--forge` | command line | `47.4.10` | Forge build |
| `--memory <MB>` | command line | none | Sets `allocatedMemory` and turns on the memory override |
| `--force` | command line | off | Replace an existing file, keeping a `.bak` |
| `MC_INSTALL` | environment | same as [run-pack](run-pack.md#config--tunables) | CurseForge install dir |

## Changes

- 2026-12-29: Added, ported from modpack-template. Tested on macOS in a scratch folder linked to this instance's files: it wrote 156 addons, and all 156 have the same project and file IDs as the app's own `minecraftinstance.json`, which lists 6 more. It refused to overwrite the existing file. Type-checked for Windows, not run there.

## Gotchas

- Importing a generated file into the CurseForge app is untested. The app's log (`~/Library/Application Support/CurseForge/agent/logs/`) says whether it imported or skipped a folder.
- Prefer creating the instance in the app when you can: the app's own file is more complete.
- `repo` files, `modrinth` files without a CurseForge project, and shader packs are not listed.
- Close the app before using `--force`, so it can't overwrite the new file.
- A Forge build that isn't installed still has to be installed by the app before run-pack works.
