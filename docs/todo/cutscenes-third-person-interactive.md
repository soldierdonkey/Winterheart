# cutscenes-third-person-interactive

Build a system for scripted, interactive cutscenes seen from a free third-person camera, with a first-person option. The first use is the [dreams](../plot/plot.md#dreams); later uses are the beacon catastrophe and the bad ending.

- **Feature:** `cutscenes` (doc to be written: `docs/features/cutscenes.md`)
- **Added:** 2026-11-27
- **Progress:** 0/14 (keep in sync with the row in [../TODO.md](../TODO.md))

## Steps

- [ ] Scaffold `winterheart_cutscenes` with `mod-src/_template/new-mod.sh`.
- [ ] **Camera:** a camera detached from the player, moved along keyframes (position, rotation, FOV) with smooth easing. Done with a mixin into `Camera#setup` or a camera entity set through `Minecraft#setCameraEntity`; pick one by spike.
- [ ] **Cinematic mode:** hide the HUD, lock movement and input, add letterbox bars and fades. Turn off CameraOverhaul's tilt (`mods/CameraOverhaul-v2.1.2-forge+mc[1.20-1.20.5].jar`) and notenoughanimations (`mods/notenoughanimations-forge-1.12.6-mc1.20.1.jar`) while a cutscene plays.
- [ ] **Actors:** client-side entities that the script moves, turns and animates. One is a copy of the player with the player's own skin, posed with PlayerAnimator (already used by [seppuku](../features/seppuku.md)). The other is the figure, using the `antlers:wendigo` model hidden in shadow, or a GeckoLib model of our own.
- [ ] **First-person option:** a `perspective` field (`third_person` or `first_person`) on the script, overridable per shot. In first person the camera sits at the eyes of an actor (the dream body), with the hand and HUD hidden. The player can look around within yaw/pitch limits set by the script, and optionally walk inside a bounded area of the stage; the script waits for them to reach a trigger point or look at a target. Camera keyframes become look-at hints, not a fixed path. Dreams can then mix both: embodied (first person) and disembodied (third person, seeing the sleeping body).
- [ ] **Stage:** a `winterheart:dream` dimension with built sets, or the cutscene plays where Kaamos sleeps. Decide which, and whether the dream dimension can share the `limbo` dimension from [loop-winterheart-loop-mod](loop-winterheart-loop-mod.md).
- [ ] **Script format:** JSON in `datapacks/winterheart_cutscenes/data/winterheart/cutscenes/<id>.json`, re-read on `/reload`. It holds tracks for camera, actors, subtitles, sounds and fades, plus choice nodes. The server sends the script to the client.
- [ ] **Dialogue and choices:** a subtitle box and a reply menu (number keys or mouse) for branching. The choice goes to the server and is saved in the world state ([winterheart-core](../features/winterheart-core.md)) so the journal and endings can read it.
- [ ] **Server flow:** add `CutsceneApi.play(player, id)` and a finished event. Make the player invulnerable during a cutscene. Handle a disconnect or reload partway through.
- [ ] **Sleep hook:** make [time-system](../features/time-system.md) hold the wake-up until the dream ends. Read the day-to-dream table from config.
- [ ] **Skip and debugging:** a skip key. Add `/cutscene play|stop|list`, and `/cutscene record` to capture keyframes while flying in spectator.
- [ ] **Sound:** wind and heartbeat ambience, with text only (no voice acting).
- [ ] **Proof of concept:** build one ice dream from start to finish. Test it in a running game, because the headless client can't show it.
- [ ] Write `docs/features/cutscenes.md`, add it to the feature map and the docs index, update CHANGELOG.md, and run the headless load test.

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/winterheart_cutscenes/`
- `datapacks/winterheart_cutscenes/data/winterheart/cutscenes/`
- `mod-src/winterheart_time/src/main/java/io/github/soldierdonkey2/winterheart_time/TimeSystem.java`
- `datapacks/winterheart_time/data/winterheart/time/config.json`
- `docs/features/cutscenes.md`
- `docs/feature-map.md`
- `docs/README.md`
- `CHANGELOG.md`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-11-27: Scope is the system plus one proof dream. The other dreams' content waits on the open questions in [plot](../plot/plot.md#open-questions).
- 2026-11-27: Added the first-person option. Open: which dreams use it (the plot calls the dreams disembodied, so first person may suit only some shots, e.g. the ice creeping in), and whether players get a client setting to force one perspective for all dreams.
