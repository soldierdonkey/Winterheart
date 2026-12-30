# submodules

Some of our mods have their own public repos and are mounted here as git submodules. This repo records one commit of each; `./update-pointers.sh` moves that record.

## Files

- `.gitmodules`: the list of submodules, with each one's path, URL and branch (`main`).
- `update-pointers.sh`: commits the new submodule commits here.
- `mod-src/_template/new-mod.sh`: `--standalone` creates a mod in its own repo ([winterheart-mod-template](winterheart-mod-template.md#standalone-mods)).
- `publish.sh`: skips submodule mods unless named, and reports updated ones ([mod-publishing](mod-publishing.md#submodule-mods)).

## Criteria

A mod may be a submodule only if it meets **both**:

1. It does not depend on a core mod specific to this modpack. No `mods.toml` dependency, compile path or import points at `winterheart`, directly or through another mod.
2. It has use cases outside this modpack.

Any other mod stays a plain folder in `mod-src/`. If a submodule mod stops meeting either one, move it back into this repo.

Submodule mods skip the `winterheart_` prefix: the mod id, folder, repo and jar are all named without it.

## How it works

A submodule sits at its usual `mod-src/<mod_id>/` path, so builds, `publish.sh` and the [feature map](../feature-map.md) use the same paths as before. This repo stores its URL and a commit hash (the pointer), not its files.

These stay in this repo: the built jar in `mods/`, `docs/features/`, the top-level `CHANGELOG.md`, and the mod's configs and datapacks. The mod repo has the source, its own `README.md`, `CHANGELOG.md` and `.gitignore`.

### Setting up a clone

```sh
git clone --recurse-submodules https://github.com/soldierdonkey/Winterheart.git
git config submodule.recurse true             # pull and checkout update submodules too
git config push.recurseSubmodules check       # refuse to push pointers to unpushed commits
```

In an existing clone, and after a pull that adds a submodule: `git submodule update --init --recursive`.

### Adding a new submodule mod

1. Check the [criteria](#criteria).
2. `./mod-src/_template/new-mod.sh <mod_id> "<Mod Name>" "<description>" --standalone` ([mod-template](winterheart-mod-template.md#standalone-mods)).
3. Write the code and the feature doc, then build.
4. Commit in `mod-src/<mod_id>/`.
5. Back in the instance root, run `./fetch.sh --generate` to list the new jar ([fetch](fetch.md)), then `git add .gitignore mods.json docs/ CHANGELOG.md`.
6. `./update-pointers.sh --push -m "<feature-name>: add standalone mod" <mod_id>`.

### Changing a submodule mod

1. `cd mod-src/<mod_id>`. If `git status` says `HEAD detached`, run `git switch main && git pull` (updating a submodule checks out a bare commit).
2. Edit, build (`./gradlew build` puts the jar in `mods/`) and test.
3. Commit in that folder, with the feature name as prefix.
4. Back in the instance root, stage the docs and changelog: `git add docs/features/<feature-name>.md CHANGELOG.md`.
5. `./update-pointers.sh --push <mod_id>`.

### update-pointers.sh

```
./update-pointers.sh [--push] [--dry-run] [-m "<message>"] [submodule name or path...]
```

It makes one commit here containing the moved pointers, each moved mod's changed jar (`mods/<mod_id>-<version>.jar`) and **everything already staged**. With no names, it takes every submodule that has moved. It never pushes this repo.

- The message is the mod commit's message. `-m` is required for a new submodule, when several submodules moved, or when one moved by several commits.
- It stops, before changing anything, if a submodule commit isn't on its remote (`--push` pushes it to the branch in `.gitmodules`), is behind that branch, or doesn't contain the recorded commit. The last case usually means a pull without `git submodule update`.
- It stages everything before it pushes, so a failure to stage pushes nothing. The old jar of a version bump may already be staged as deleted.
- It warns about uncommitted changes in a submodule (not included) and about an unchanged jar.
- `--dry-run` shows the commit's contents and pushes and commits nothing. It does fetch in the submodules.

### Moving another mod to its own repo

The mod must meet the [criteria](#criteria). `winterheart_guides`, `_hud`, `_spawning`, `_structures`, `_survival` and `_time` compile against `../<mod>/build/`.

```sh
m=<mod_id>
git subtree split --prefix=mod-src/$m -b split-$m
gh repo create soldierdonkey/$m --public
git push https://github.com/soldierdonkey/$m.git split-$m:main
git rm -r --cached mod-src/$m
mv mod-src/$m /tmp/$m-old                     # holds the ignored build output
git submodule add -b main https://github.com/soldierdonkey/$m.git mod-src/$m
git branch -D split-$m
```

Then add a `.gitignore` in the mod repo (`.DS_Store`, `.idea/`, `*.iml`, `build/`, `.gradle/`, `bin/`, `out/`, `run/`), because this repo's ignore rules don't reach into a submodule. Check its license before making it public, and update its feature doc and feature-map row.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `submodule.<path>.branch` | `.gitmodules` | `main` | Branch `--push` pushes to |
| `submodule.recurse` | clone's git config | unset (set it to `true`) | `pull` and `checkout` update submodules |
| `push.recurseSubmodules` | clone's git config | unset (set it to `check`) | Blocks pushing a pointer to an unpushed commit |

## Changes

- 2026-12-29: Added the criteria and the steps for a new submodule mod, created with `new-mod.sh --standalone` ([winterheart-mod-template](winterheart-mod-template.md#standalone-mods)).
- 2026-12-29: `update-pointers.sh` no longer fails on an old jar whose deletion is already staged. It used to push the mod, then stop at `git add` with `pathspec ... did not match`. It now stages before it pushes. Ported from modpack-template. Tested in scratch repos with a local bare remote, with the deletion staged and unstaged: the old script failed on the staged one, the new one committed the pointer and both jars each time.
- 2026-11-29: Added, with `packfinder` and `seppuku` as the first submodules. Tested `update-pointers.sh` in a throwaway clone with a local bare remote: nothing moved, unpushed commit, `--dry-run`, `--push` with a staged doc and a changed jar, pointer moving backwards, and two commits without and with `-m`. `publish.sh` stopped with its message in a clone with submodules not checked out.

## Gotchas

- A commit from before a mod moved can't be checked out while the submodule is checked out (`untracked working tree files would be overwritten`). Run `git submodule deinit --all` first, and `git submodule update --init` after returning to `main`. `deinit` removes the submodule folders, including build output, and refuses if they have uncommitted changes.
- A new jar file name (version bump) also needs `./fetch.sh --generate`; stage `mods.json` before running the script ([fetch](fetch.md)).
- `./publish.sh <mod_id>` bumps `mod_version` inside the submodule after an upload. Commit that change there on its own ([why](mod-publishing.md#gotchas)) and run `update-pointers.sh --push`.
- A mod repo cloned on its own copies its built jar to `../../mods`, relative to the mod folder, deleting older `<mod_id>-*.jar` files there.
- Download ZIP on GitHub leaves submodule folders empty.
