# tacz-first-person

`winterheart_tacz`, a client-side mod that makes TACZ guns work in first person while First-person Model shows the player's body, and the clean-room behaviour spec it was written from. It replaces TaCZ First Person Compat.

## Files

- `docs/features/tacz-first-person.md`: this spec and the implementation notes.
- `mod-src/winterheart_tacz/`: the mod's source (Gradle project, own README and CHANGELOG).
- `mod-src/winterheart_tacz/src/main/java/io/github/soldierdonkey2/winterheart_tacz/WinterheartTacz.java`: entry point.
- `mod-src/winterheart_tacz/src/main/java/io/github/soldierdonkey2/winterheart_tacz/client/DrawnGun.java`: whether a gun is drawn.
- `mod-src/winterheart_tacz/src/main/java/io/github/soldierdonkey2/winterheart_tacz/mixin/LogicHandlerMixin.java`: the three hooks.
- `mod-src/winterheart_tacz/src/main/java/io/github/soldierdonkey2/winterheart_tacz/client/ClientSetup.java`: load-time hook check.
- `mod-src/winterheart_tacz/src/main/java/io/github/soldierdonkey2/winterheart_tacz/client/FirstPersonHooked.java`: marker interface the mixin adds.
- `mod-src/winterheart_tacz/src/main/resources/winterheart_tacz.mixins.json`: mixin config.
- `mods/winterheart_tacz-1.0.0.jar`: its jar.
- `config/firstperson.json`: First-person Model's settings (owned by [mod-configs](mod-configs.md)).

## How it works

### Implementation

A gun is drawn for an entity when it is the local player, First-person Model is enabled, and SimpleBedrockModel's active animation instance holds an `IGun` item (`DrawnGun.overrides`). While that is true, a mixin answers three `LogicHandler` methods at their head:

| Method | Answer | Why |
| --- | --- | --- |
| `showVanillaHands(LivingEntity)` | `true` | First-person Model no longer cancels `RenderHandEvent`, so SimpleBedrockModel draws the gun, also after the held item has changed. TACZ's renderer blocks the offhand, so SimpleBedrockModel cancels that hand's event and no second arm is drawn under `ALL_DOUBLE`. |
| `hideArmsAndItems(LivingEntity, ItemStack, ItemStack)` | `true` | The body is drawn without arms and held items, also while swimming or looking down. |
| `dynamicHandsEnabled(LivingEntity, ItemStack, ItemStack)` | `false` | Stops dynamic mode from tilting or showing body arms and from lowering the hands when looking down. |

With no gun drawn the methods run unchanged. No item list or setting of First-person Model is read or written. First-person Model's other swimming cancel (in `ItemInHandRenderer#renderArmWithItem`) is never reached for a gun, because Forge posts `RenderHandEvent` first and SimpleBedrockModel cancels it.

**Load check:** a missing target method fails the mixin (`required`, `defaultRequire: 1`). A missing target class would only log a warning, so client setup also loads `LogicHandler`, checks that the mixin's marker interface is on it, and resolves the other members used (`getActiveAnimationInstance`, `currentItem`, `isEnabled`, `IGun`). Any failure stops the load.

**Build:** compiles against the jars in `mods/` and the SimpleBedrockModel jar inside TACZ's (`build.gradle`). No deobfuscation is needed, as only the mods' own members are used.

### Clean-room rules

- **Original:** [TaCZ First Person Compat](https://www.curseforge.com/minecraft/mc-mods/tacz-first-person-compat). **Treat every version as All Rights Reserved.** Its jars declare MIT in `META-INF/mods.toml`; the author says that is a mistake.
- **Why replace it:** licensing; a reputation for bugs; far larger in scope than Winterheart needs; early in development, so its future is unknown.
- **Contamination:** whoever wrote this spec had disassembled the installed 1.1.4 jar and listed the contents of a newer dev build. They must not write the implementation.
- **Contents of this spec:** required behaviour, decisions made for Winterheart, and facts about the mods being connected. No code, names, structure or tuning numbers from the original.
- **Implementers:** work from this document. Don't open, decompile, disassemble or read the source of any version of the original. Start from a session that has never seen it (not a fork of the one that wrote this spec). If something is missing, ask for the spec to be extended.
- TACZ, First-person Model and SimpleBedrockModel may be inspected to find hooks. Their own licences cover their code, so don't copy it.

### Scope

Only what the period weapons in [tacz-guns](tacz-guns.md) need: `ak47`, `db_long`, `db_short`, `fn_fal`, `hk_g3`, `kar98`, `m1911`, `m870`, `rpk`, `springfield1873`, `uzi`, with their kept attachments.

Not wanted:

- Replacing, lengthening or reshaping arms. TACZ's own arms are used.
- Arms joined to the body.
- Changes to body pose, heading, crouching or crawling.
- Changes to gun position, aiming, muzzle, recoil, animations or sounds.
- Settings, keybinds, commands, assets or startup messages.
- Support for anything beyond TACZ and First-person Model.

### Required behaviour

A **gun is drawn** when TACZ is drawing a gun as the local player's first-person main-hand item. This includes the put-away animation, which carries on after the held item has changed.

| # | While a gun is drawn, with First-person Model on |
| --- | --- |
| R1 | TACZ's gun and arms appear as they do without First-person Model. Nothing First-person Model does may suppress them. |
| R2 | The body (torso, legs) stays visible. Its arms, and any held items on it, are hidden. There is only ever one pair of arms. |
| R3 | R1 and R2 hold while sprint-swimming, prone, looking straight down, and under every First-person Model `vanillaHandsMode` and `dynamicMode` setting. |
| R4 | The drawn gun decides, not the held item. After switching to a non-gun, the put-away animation plays in full, as it does with First-person Model off. Arms stay hidden until the old gun is gone, then First-person Model behaves normally for the new item. Switching to a gun applies as soon as TACZ draws it. Gun to gun has no frame with body arms. |

At all times:

| # | Rule |
| --- | --- |
| R5 | A gun in the offhand has no effect. First-person Model treats it like any other item. |
| R6 | With no gun drawn, First-person Model behaves exactly as without this mod, including its configured item list, mode and swimming setting. |
| R7 | Only the local player's first-person view changes. Third person, other entities and the inventory preview don't. |
| R8 | Behaviour survives changing First-person Model's settings in game, rejoining the world, death and dimension changes, without a restart. |
| R9 | With First-person Model toggled off, TACZ behaves as if this mod weren't installed. |
| R10 | Any item implementing TACZ's gun interface counts. No gun IDs are listed in the mod. |

Other requirements:

- Mod ID `winterheart_tacz`, client side only, loading after `tacz` and `firstperson`.
- A hook that no longer applies must be loud: the game fails to load, naming the hook. It must never be skipped silently.
- The per-frame cost is a few field reads. No scanning of registries or inventories.

### Dependency facts

From static reading of `tacz-1.20.1-1.1.8-hotfix2.jar`, `firstperson-forge-2.7.3-mc1.20.1.jar` and SimpleBedrockModel 2.2.2 (bundled inside the TACZ jar under `META-INF/jarjar/`), on Forge 47.4.10. **None of these facts is confirmed in a running game** (observed bugs are under [Gotchas](#gotchas)).

**TACZ**

- Every gun is the item `tacz:modern_kinetic_gun`; the NBT string `GunId` says which gun. Its class extends `com.tacz.guns.api.item.gun.AbstractGunItem`, which implements `com.tacz.guns.api.item.IGun`.
- Prone (the crawl key) forces `Pose.SWIMMING` without making the player swim (`Entity#isSwimming` stays false).
- `com.tacz.guns.client.event.FirstPersonRenderEvent#onRenderHand` has no event subscription and no caller was found. Don't hook it; first-person drawing goes through SimpleBedrockModel.

**SimpleBedrockModel** (`com.github.mcmodderanchor.simplebedrockmodel.v1.client.handler.FirstPersonRenderHandler`)

- It tracks the main hand only, and updates at the start of each client tick.
- `static getActiveAnimationInstance()` returns the instance being drawn: during a put-away, the previous one. It can be null. `IFPAnimationInstance#currentItem()` gives that instance's item stack.
- Its `RenderHandEvent` listener has default priority and ignores cancelled events. It draws the active instance and cancels the event.

**First-person Model** (`dev.tr7zw.firstperson`)

- `FirstPersonModelCore.instance.getLogicHandler()` gives the `LogicHandler`; `FirstPersonModelCore.instance.isEnabled()` says whether the mod is on.
- `LogicHandler#showVanillaHands(...)` (three overloads, ending in `(ItemStack, ItemStack)`): when false, First-person Model cancels `RenderHandEvent` (default priority) and vanilla held-item drawing.
- `LogicHandler#hideArmsAndItems(...)` (three overloads, ending in `(LivingEntity, ItemStack, ItemStack)`): when true, the body is drawn without arms or held items. It returns false while swimming if `vanillaHandsSkipSwimming` is on, and while looking down in dynamic mode.
- With the pack's settings, both are true only for items in its "auto vanilla hands" (or auto disable) sets, in either hand.
- That set is filled from `autoVanillaHands` in `config/firstperson.json`. `addAutoVanillaHandsItem(Item)` adds to it at run time, and `reloadAutoVanillaHandsSettings()` clears and refills it (on the first client tick and from the settings screen).
- `api.FirstPersonAPI.registerPlayerHandler` with an `api.ActivationHandler` turns the body off altogether, which doesn't meet R2.

### Acceptance checks

In a running game, in first person:

- [x] Each of the 11 guns: hip, aim, fire, reload, inspect, draw and put away show one pair of arms and a visible body when looking down.
- [x] Scopes (`scope_1873_6x`, `scope_98k`, `scope_retro_2x`), bayonet and choke look as they do with First-person Model off.
- [x] Sprint, crouch, jump, prone and sprint-swim with a gun.
- [x] Switch gun to empty hand, gun to item and gun to gun: every put-away animation plays in full. Drop the gun; die holding it.
- [x] Gun in the offhand with another item in the main hand: same as First-person Model without this mod.
- [x] Non-gun items, swimming without a gun: unchanged.
- [x] Change a First-person Model setting in game, then recheck a gun.
- [x] Toggle First-person Model off; third person; F1.
- [x] Body does not twist or poke into the view while aiming or reloading. Unknown from static reading: report anything seen and ask whether it is in scope.

## Config / tunables

The mod has none. First-person Model settings that matter, with the pack's values:

| Key | File | Pack value | Effect |
| --- | --- | --- | --- |
| `vanillaHandsMode` | `config/firstperson.json` | `OFF` | Which items always use vanilla hands |
| `dynamicMode` | same | `true` | Look-down behaviour in other modes |
| `vanillaHandsSkipSwimming` | same | `true` | Shows body arms while swimming, even for listed items. The mod overrides it while a gun is drawn (R3) |
| `autoVanillaHands` | same | no TACZ entry | Items that always use vanilla hands |

## Changes

- 2026-11-29: Wrote the spec. Nothing implemented or tested.
- 2026-11-29: Tested the old setup in a running game: the offhand bug and a broken put-away animation are real. R4 now requires the animation to play in full.
- 2026-11-29: Removed `tacz-firstperson-compat-forge-1.20.1-1.1.4.jar` and added the stopgap `autoVanillaHands` entry. Headless load of `New World`: pass, joined 29 s after the wait began; the only related lines are the expected missing-mod warnings (`tacz_firstperson_compat (version 3.0.0 -> MISSING)`, `Missing data pack mod:tacz_firstperson_compat`). Guns not yet checked in a running game.
- 2026-11-29: Built `winterheart_tacz` 1.0.0 from this spec, in a session that had never opened the old jar, and removed the stopgap entry. Headless load of `New World`: pass, joined 28 s after the wait began, `winterheart_tacz 1.0.0` listed, no log line from the mod or its mixin. With one target method deliberately misnamed, the load failed with `InvalidInjectionException` naming `winterheart_tacz$showGun` and the method. The class-missing check in client setup wasn't triggered. Behaviour not yet checked in a running game.
- 2026-11-29: The user removed the old mod in the CurseForge app, ran the acceptance checks in a running game and reported that all passed.

## Gotchas

- The removed 1.1.4 jar's two mixins fail to load (`missing an @Mixin annotation` in `logs/latest.log`). From that and static reading, all it did was hide the body arms while a gun is in either hand; TACZ's own arms show.
- Seen in a running game with the old jar (2026-11-29): a gun in the offhand hides the body arms (R5), and the put-away animation is completely broken (R4).
- Likely cause of the put-away bug, unconfirmed: First-person Model cancels `RenderHandEvent` as soon as the held item isn't listed, and SimpleBedrockModel's listener ignores cancelled events, so the old gun is never drawn.
- Don't list `tacz:modern_kinetic_gun` in `autoVanillaHands`: it breaks R5.
- While sprint-swimming, First-person Model also hides the torso and cape, with any item. The mod leaves that alone, although R2 with R3 reads as if the torso stays visible. The acceptance checks passed this way.
- Updating TACZ or First-person Model can move any hook listed above. Rebuild and run a headless load after updating either.
