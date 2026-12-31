# Contributor docs

Backend/feature docs for contributors and agents. Not a player guide. Rules: [AGENTS.md](../AGENTS.md). New docs start from [_template.md](_template.md).

- **[feature-map.md](feature-map.md):** every custom file and folder in the repo, grouped by feature. Start here to find where something lives.
- **[data-map.md](data-map.md):** what each datapack and data folder does and its format (overrides vs new content).
- **`features/<feature-name>.md`:** one deep-dive doc per feature.
- **[plot/plot.md](plot/plot.md):** the story (characters, timeline, endings) and its open questions. Check it before writing journal entries, titles or ending content.
- **`audits/`:** research notes and analyses that are not tied to one feature's doc.
- **[TODO.md](TODO.md):** open multi-step work, with date added and progress. Each todo's plan lives in `todo/`; workflow in [todo/README.md](todo/README.md).

## Feature index

One row per feature. Name = doc filename = CHANGELOG/commit prefix. Paths and details are in [feature-map.md](feature-map.md).

| Feature | Doc | Main path |
| --- | --- | --- |
| seppuku | [features/seppuku.md](features/seppuku.md) | `mod-src/seppuku/`, `mod-src/winterheart_survival/.../sanity/SeppukuTrigger.java` |
| winterheart-core | [features/winterheart-core.md](features/winterheart-core.md) | `mod-src/winterheart/` |
| singleplayer-only | [features/singleplayer-only.md](features/singleplayer-only.md) | `mod-src/winterheart/.../Winterheart.java` |
| winterheart-survival | [features/winterheart-survival.md](features/winterheart-survival.md) | `mod-src/winterheart_survival/` |
| winterheart-mod-template | [features/winterheart-mod-template.md](features/winterheart-mod-template.md) | `mod-src/_template/`, `tools/new_mod/` |
| mod-publishing | [features/mod-publishing.md](features/mod-publishing.md) | `publish.sh`, `python/publish/`, `*/pack.properties` |
| submodules | [features/submodules.md](features/submodules.md) | `.gitmodules`, `update-pointers.sh` |
| packfinder | [features/packfinder.md](features/packfinder.md) | `mod-src/packfinder/`, `config/packfinder/` |
| resource-packs | [features/resource-packs.md](features/resource-packs.md) | `resourcepacks/` |
| fetch | [features/fetch.md](features/fetch.md) | `fetch.sh`, `mods.json`, `tools/fetch/` |
| instance-file | [features/instance-file.md](features/instance-file.md) | `generate-instance.sh`, `tools/generate_instance/` |
| fishing | [features/fishing.md](features/fishing.md) | `mod-src/winterheart_fishing/`, `datapacks/winterheart_fishing/` |
| butchery-articulation | [features/butchery-articulation.md](features/butchery-articulation.md) | `mod-src/winterheart_extra_gore/`, `python/butchery_articulation/`, `datapacks/winterheart_butchery/data/winterheart_extra_gore/` |
| butchery-fixes | [features/butchery-fixes.md](features/butchery-fixes.md) | `datapacks/winterheart_butchery/`, `mod-src/winterheart_butchery_fixes/` |
| butchery-jei | [features/butchery-jei.md](features/butchery-jei.md) | `mod-src/winterheart_butchery/`, `python/butchery_jei/` |
| butchery-tool-models | [features/butchery-tool-models.md](features/butchery-tool-models.md) | `python/butchery_tools/`, `resourcepacks/winterheart_assets/assets/butchery/` |
| carcass-butchering | [features/carcass-butchering.md](features/carcass-butchering.md) | `docs/features/carcass-butchering.md` (clean-room spec of Butchery) |
| carcasses | [features/carcasses.md](features/carcasses.md) | `mod-src/carcasses/`, `datapacks/winterheart_carcasses/` |
| time-system | [features/time-system.md](features/time-system.md) | `mod-src/winterheart_time/`, `datapacks/winterheart_time/` |
| mob-spawning | [features/mob-spawning.md](features/mob-spawning.md) | `mod-src/winterheart_spawning/`, `datapacks/winterheart_spawning/` |
| sanity | [features/sanity.md](features/sanity.md) | `mod-src/winterheart_survival/.../sanity/SanityDespawn.java` |
| limb-poisoning | [features/limb-poisoning.md](features/limb-poisoning.md) | `mod-src/winterheart_survival/.../limb/LimbPoising.java` |
| proximity-effects | [features/proximity-effects.md](features/proximity-effects.md) | `mod-src/winterheart_survival/.../proximity/Proximity.java`, `datapacks/winterheart_survival/data/winterheart/proximity/rules.json` |
| beacon-base | [features/beacon-base.md](features/beacon-base.md) | `mod-src/winterheart_survival/.../world/BeaconBase.java` |
| survival-hud | [features/survival-hud.md](features/survival-hud.md) | `mod-src/winterheart_hud/` |
| test-utils | [features/test-utils.md](features/test-utils.md) | `mod-src/winterheart/.../api/TestMode.java`, `mod-src/winterheart/.../api/TestSwitches.java` |
| guides | [features/guides.md](features/guides.md) | `mod-src/winterheart_guides/`, `datapacks/winterheart_guides/`, `tools/guide_editor/` |
| recipes | [features/recipes.md](features/recipes.md) | `datapacks/winterheart_recipes/`, `python/recipes/gen_recipes.py` |
| tacz-guns | [features/tacz-guns.md](features/tacz-guns.md) | `datapacks/winterheart_tacz/`, `tacz/tacz-pre.toml`, `python/tacz/gen_gunsmith_recipes.py` |
| tacz-first-person | [features/tacz-first-person.md](features/tacz-first-person.md) | `mod-src/winterheart_tacz/` |
| worldgen | [features/worldgen.md](features/worldgen.md) | `datapacks/winterheart_worldgen/`, `datapacks/winterheart_novoatlas/` |
| structures | [features/structures.md](features/structures.md) | `mod-src/winterheart_structures/`, `datapacks/winterheart_structures/` |
| world-painter | [features/world-painter.md](features/world-painter.md) | `tools/worldpainter/` |
| survival-data | [features/survival-data.md](features/survival-data.md) | `datapacks/winterheart_survival/` |
| mod-configs | [features/mod-configs.md](features/mod-configs.md) | `config/` |
| run-pack | [features/run-pack.md](features/run-pack.md) | `run-pack.sh`, `tools/run_pack/`, `mod-src/winterheart/.../remote/` |
| spark | [features/spark.md](features/spark.md) | `mods/spark-1.10.53-forge.jar`, `config/spark/` |
| agent-commands | [features/agent-commands.md](features/agent-commands.md) | `.claude/skills/` |
