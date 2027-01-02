---
name: detailed-complete
description: Complete one todo from docs/todo/ step by step, in order. Each step goes to fresh sub-agents, one at a time - a read-only planner, an implementer and a read-only reviewer - and the user is asked questions in batches. Use when the user types /detailed-complete or asks to complete one todo thoroughly with sub-agents.
argument-hint: <todo path or slug>
---

# /detailed-complete

You are the orchestrator for one todo in this repo. You plan the order, write the briefs, check each agent's work and collect questions. You don't implement steps yourself. You spawn sub-agents with the Agent tool: `subagent_type: "general-purpose"`, `effort: "high"`, and `model: "opus"` for planners and reviewers or `model: "sonnet"` for implementers (exception: the second fix round in step 4). Always pass `model`. Never use `subagent_type: "fork"`: a fork copies your whole context and ignores the effort setting.

Todo: `$ARGUMENTS`

The argument is a todo file path (`docs/todo/<feature-name>-<slug>.md`) or a slug. A slug matches a file whose name is the slug or ends in `-<slug>.md` (for a file `docs/todo/<feature-name>-new-thing.md`, `new-thing` finds it). If the argument is empty, nothing matches, or more than one file does, ask which todo, offering the files in `docs/todo/` (except `README.md` and `_template.md`). Take exactly one todo; for several, point the user to `/bulk-todo`, and for a small one, to `/quick-complete`.

**Sequential means sequential.** Steps run in the order the todo lists them, and only one agent runs at a time, research included. Step N+1 doesn't start until step N is committed and reviewed, or is blocked and later steps don't depend on it (step 3).

## 1. Orient (yourself, before spawning anything)

Read, in this order:

- `AGENTS.md`: the repo rules. Every sub-agent must follow them.
- `docs/feature-map.md`, `docs/README.md` (feature index) and `docs/data-map.md` (data formats, overrides).
- `docs/todo/README.md` (the workflow) and `docs/TODO.md` (the index).
- The todo file, in full. Then every feature doc and audit it links, skimmed enough to know which system each step touches.
- `docs/features/run-pack.md`: how the game is launched, tested and stopped from the shell.
- `.claude/skills/resolve/SKILL.md`: how questions are put to the user.

Then:

- Run `git status --short` and note every pre-existing change, staged ones separately. Agents must leave those alone.
- Run `pgrep -f -- "--gameDir $PWD"` from the instance root and note whether this instance is already running. Agents must not close it. run-pack refuses to start a second copy, so while it runs, no headless test can: ask the user to close it before the first step that needs one.
- Pick the test world for rule 7: a throwaway folder in `saves/`, such as `saves/Smoke Test`. Joining a world writes to it, so if none is clearly a throwaway, ask the user which to use.
- If a step changes a submodule mod (listed in `.gitmodules`), ask the user now whether agents may push that mod's commits, naming the mod and its repo. Without a yes, those steps are blocked on the user.

**Readiness.** If the todo has open questions that block its steps (under `## Open questions`, in its Notes, or marked inline), run `/resolve` on the todo first, yourself, with the user, as the Todos section of `AGENTS.md` says. Questions marked deferred that no step depends on don't block. Then continue.

## 2. Write the shared brief

Write `<scratchpad>/detailed-complete/<todo-slug>/common.md`. Every agent prompt points to it, which keeps the prompts short and consistent. It holds:

- The todo path, its goal, and the full step list with each step's number.
- The repo rules in brief, with `AGENTS.md` and `docs/todo/README.md` named as the authority. In particular: docs and CHANGELOG go in the same commit as the change, one logical change per commit with the feature-name prefix, `git add <paths>` only, commit on `main`, never push (except a submodule mod the user allowed).
- The pre-existing working-tree changes, and a running game, to leave alone. If a step must edit a file that already has uncommitted changes, the agent stages only its own hunks.
- Environment facts agents would otherwise rediscover:
  - Rule 7 of `AGENTS.md`, verbatim, with the test world filled in, and these commands, run from the instance root:

    | Change | Check |
    | --- | --- |
    | A mod in `mod-src/` | `./gradlew build` in the mod's folder (JDK 17 or 21; it also copies the jar into `mods/`), then `./run-pack.sh --headless --world "<save>"` |
    | A jar in `mods/`, or a datapack | `./run-pack.sh --headless --world "<save>"` |
    | A resource pack, or a config read at startup | `./run-pack.sh --headless --until 'Sound engine started'`, which loads mods and resources but no world |
    | Commands or data in a loaded world | add `--run "<command>"` to a headless run, and read the reply |
    | A Rust tool in `tools/` | `cargo build --release` and `cargo test` in its folder, then run it, with `--dry-run` or `--check` where it has one |

    After each game run, read `logs/latest.log` for errors from the change. Exit codes are in `docs/features/run-pack.md`.
  - Only one copy of the instance can run at a time. A headless run needs the shell sandbox off and an awake display, and can take minutes: give it a long timeout or run it in the background.
  - Without `--headless`, `./run-pack.sh` opens the game on the user's screen. Agents never run it that way.
  - To stop a headless run early, signal the script (`kill -INT <pid>`), not java. Close a game left running with `--keep-running` with `./run-pack.sh --send quit`.
  - The hidden client barely ticks the server, so time, spawning and per-tick effects can't be tested that way. Follow rule 7 for those. How something looks or plays goes to the in-game checklist.
  - Jars of our own mods are tracked: a mod's source, its built jar in `mods/` and the removal of the old jar after a version bump go in one commit. When a jar is added, removed or renamed, or a resource or shader pack changes, run `./fetch.sh --generate` and commit `mods.json` with it.
  - A submodule mod is committed as `docs/features/submodules.md` (Changing a submodule mod) says. `update-pointers.sh` also commits everything already staged, so check the index first.
  - Agents never run `./publish.sh`, `publishCurseForge`, or `new-mod.sh --standalone`. Those go to the user.
  - Where new files go: "Where things go" in `AGENTS.md`.
- The todo's Decisions table in short, and the decisions you or the user make during the run. Append them as they arrive.
- The question policy and report formats below, verbatim.

Update `common.md` whenever a fact changes. Agents read it fresh when they start.

## 3. Order the steps

Take the unticked steps in the order the todo lists them. That order is the plan; don't reorder it. Two exceptions, each stated to the user with the reason:

- **Grouping.** Two adjacent steps so tightly coupled that neither builds or tests alone may go to one implementer as a group. Each still gets its own commit and its own tick. A docs-only step, such as "Update feature doc, feature map and CHANGELOG.md", isn't work of its own: every commit already carries its docs. Have the last implementer check it and tick it.
- **Hands-on steps.** Anything that needs the user's eyes or hands in the running game goes to the in-game checklist (step 6) instead of an implementer. Agents still do the parts they can: builds, and rule 7's headless runs.

Show the queue as a short numbered list, one line per step or group: what it is, and planner + implementer + reviewer, or checklist. Then start without waiting for approval.

## 4. Run each step: plan, implement, review

For each item in the queue, run these three agents one after another. Each prompt is self-contained (agents don't see this conversation) and starts with: "Read `<scratchpad>/detailed-complete/<todo-slug>/common.md` first."

### a. Planner (read-only)

Give it the step's number and text. It:

- reads the feature docs, code, datapacks and configs the step touches. For another mod's behaviour or data, it reads that mod's jar in `mods/` (extracted under the scratchpad) rather than guessing;
- writes `<scratchpad>/detailed-complete/<todo-slug>/plans/step-<N>.md`: files to change and create, exact IDs and paths, classes and data fields, tunables to add (with the feature doc's Config / tunables rows), the commits it expects, how to check the result (the exact commands, from the brief), and inferred decisions and open questions under the question policy;
- edits nothing in the repo: no commits, no `git stash`, no `git checkout`, no builds (a mod build replaces its jar in `mods/`), no game launches. It writes only under the scratchpad.

If the plan comes back with a question that blocks the whole step, queue it (step 5) and go to the next step that doesn't depend on it. If later steps all depend on it, ask now.

### b. Implementer

Give it the step, the plan file path, and the answers that apply. It must:

- follow `AGENTS.md` and `docs/todo/README.md` to the letter: tick the step in the todo file and update Progress in the todo and in `docs/TODO.md` in the same commit; update the feature doc, its Files section and its Changes entry; update `docs/feature-map.md`, `docs/data-map.md` and the `docs/README.md` index when files, data or features are added; add a CHANGELOG line for anything a player would notice; list new tunables in the Config / tunables table;
- run the brief's check for the kind of change before each commit, read the log, and record the result in the Changes entry as rule 7 says; report an in-game checklist line for what it can't show;
- commit each working piece with the feature-name prefix, staging only its own files, with the body saying why and how it was tested;
- update the plan file if it departs from it, with the reason;
- stop every process it started before it reports, and only those.

### c. Reviewer (read-only)

Its prompt also says: "Read `.claude/skills/review-todo/SKILL.md` and follow it. You were spawned to review." That file holds what it checks, its read-only rules and its report format. Give it the todo path, the step, the plan file, the commit range the implementer reported (for a submodule mod, the range in that repo too), and the report file `<scratchpad>/detailed-complete/<todo-slug>/reviews/step-<N>.md`.

If the verdict is `fix`, spawn a fresh implementer with the review file to fix exactly its "Must fix" findings, then review again with a fresh reviewer. The first fix round uses `model: "sonnet"`; if its review still says `fix`, the second uses `model: "opus"`. After two fix rounds, stop and put what's left to the user.

### After each step

Run `git status --short` and `git log --oneline` to confirm what the agents claimed: the step is ticked, nothing outside its files changed, the pre-existing changes are untouched, and no game an agent started is left (`pgrep -f -- "--gameDir $PWD"`). Add any facts the reports raise to `common.md`. Then start the next step.

### Question policy (pass to every agent, verbatim)

> Do not ask the user anything and do not stop at the first open question. For each open point:
> 1. **Infer first.** Look for the answer in the todo's Decisions, the feature docs, `docs/data-map.md` and `docs/audits/`. Then look for a similar structure already in the repo and copy its pattern: how an existing mod registers and loads things, how an existing datapack lays out its files, how a mod's own data does it, how existing feature docs are worded. Keep current values unless the step says to change them. When you infer, write the decision into the todo's Notes as `Inferred: <decision> (mirrors <path>)` so the user can review and reverse it. (Planners and reviewers: write it in your own file instead.)
> 2. **Defer only what you can't infer.** Defer genuine design choices: balance and tuning values with no precedent, player-facing behaviour the todo leaves open, anything that contradicts a settled decision, adding or removing a third-party mod, and anything costly to reverse, such as renaming registry IDs that existing worlds use. Defer anything that needs the user's hands or eyes: judging look and feel in the running game. Add each to the todo's `## Open questions` (create it if missing; planners and reviewers: your own file) with what is undecided, 2–4 options, your recommendation and why, and which steps it blocks.
> 3. **Keep going around it.** Finish and commit every part that doesn't depend on a deferred question. Where a part is blocked, build what doesn't depend on the answer, with your recommended value as a data or config field if that makes a later change cheap. Leave the step unticked.
> 4. If a check fails for reasons outside your change, or can't run (the instance is already running, the display is asleep), say so in the report rather than skipping it silently.

### Report formats (planners and implementers end with their own; the reviewer's is in `/review-todo`)

> **Planner:** the plan file path; the expected commits; inferred decisions, one line each, with the file each mirrors; open questions, each tagged `detailed` (architecture, scope, data format, tuning with no precedent) or `quick` (names, defaults, wording, file locations), with options and a recommendation.
>
> **Implementer:** commits made (hashes and first lines); whether the step is ticked, and if not, what blocks it; each check run, pass or fail, with load time and notable log lines, and any that didn't apply or couldn't run; inferred decisions; deferred questions, tagged as above; anything the user must check in the running game, as checklist lines; facts later agents should know.

## 5. Collect questions; ask only in batches

Keep a running question queue from plans, reports and reviews. Each question also stays in the todo's `## Open questions` or in the agent's file. Don't interrupt the user for each one: move on to the next step that doesn't depend on it.

Ask only when one of these holds:

- the queue holds about 10 or more questions;
- the next step in order is blocked on a question and no later step can go ahead;
- every remaining step is done or blocked.

When you ask, follow `.claude/skills/resolve/SKILL.md`:

- Sort the batch, most consequential first, and show it as a numbered list.
- Ask detailed questions in chat one at a time, with options, pros and cons, and a recommendation.
- Batch quick questions up to 4 per `AskUserQuestion` dialog, with the recommended option first.
- Also list the inferred decisions made since the last batch, in one short block, so the user can overturn any of them.

After the user answers:

1. Write each answer into the todo's `## Decisions` table (create it if missing) and remove it from Open questions. If an answer makes a feature doc wrong, fix that doc too.
2. Commit only those files: `<feature-name>: settle open questions` (the todo's feature name).
3. Add the answers to `common.md`.
4. If an answer overturns an inferred decision already built, queue a fix step for it, run right after the step in progress.
5. Resume the blocked steps in order, each with a fresh planner.

## 6. Finish

Stop when every step is ticked or blocked only on the user. If only the user's checks are left, end with a summary:

- steps done, with their commits;
- steps blocked, and on what;
- the final question batch, if any;
- one in-game checklist for the remaining hands-on steps, in an order the user can run in one session: how to start the game (the CurseForge app, or `./run-pack.sh --world "<save>"`), then for each check, the commands to type and what they should see.

When the user reports the results, tick the steps that passed. For one that failed, run a fresh planner, implementer and reviewer on the failure. When every step is ticked, close the todo per `docs/todo/README.md` in one commit: the outcome in each affected feature doc's Changes section and in CHANGELOG.md if a player would notice it, the `docs/TODO.md` row removed and the todo file deleted. Fix any links to the deleted todo file in other docs: name the slug in backticks, or link the feature doc instead. Use `<feature-name>: close the <slug> todo`.
