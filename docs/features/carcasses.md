# carcasses

Our own mod `carcasses`, meant to replace Butchery: animals leave carcasses that are hung, bled and cut up for their meat. It is an empty mod for now. A cow-only prototype comes first ([todo](../todo/general-in-house-butchering.md)).

## Files

- `mod-src/carcasses/`: the mod
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Carcasses.java`: entry point; only logs `carcasses loaded`
- `mod-src/carcasses/LICENSE`: MIT, also packed into the jar
- `mods/carcasses-1.0.0.jar`: the built jar

## How it works

### Standalone

The mod must work without `winterheart`, Butchery and Gore Edition. It has no dependency on them in `mods.toml` or `build.gradle`; anything of theirs is referred to by ID or tag, and its absence must be harmless. After a go it becomes a [submodule](submodules.md), so its own files don't mention this pack.

### Clean room

Butchery and Gore Edition are All Rights Reserved. The mod is written from [carcass-butchering](carcass-butchering.md) (behaviour) and [the carcass art audit](../audits/butchery-carcass-art.md) (looks, in words), without opening either jar. Keep it that way.

## Config / tunables

None yet.

## Changes

- 2026-12-30: Added the empty mod from the template, MIT licensed. The build passed. Headless run (`--world "Carcass Test"`, a copy of a world) passed: joined in 29 s, `carcasses loaded` in the log, 56 ERROR lines, none from `carcasses` and no new messages compared with `logs/2026-12-29-6.log.gz`. Not tested without the rest of the pack, or on a dedicated server.
