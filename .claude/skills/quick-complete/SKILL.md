---
name: quick-complete
description: Complete one todo from docs/todo/ directly in this session - a short check that it is ready, then implement, test and commit each step, with one sub-agent to review the result. Use when the user types /quick-complete, gives the bare path of a todo that is ready to complete, or asks to complete one small or well-defined todo.
argument-hint: <todo path or slug>
---

# /quick-complete

Complete one todo yourself, in this session, with as little ceremony as the repo rules allow. Spawn exactly one sub-agent, the reviewer in step 3, however many steps the todo has. Quick means no separate plan or brief; it doesn't mean skipping tests, docs or the changelog.

Todo: `$ARGUMENTS`

The argument is a todo file path (`docs/todo/<feature-name>-<slug>.md`) or a slug. A slug matches a file whose name is the slug or ends in `-<slug>.md`. If the argument is empty, nothing matches, or more than one file does, ask which todo, offering the files in `docs/todo/` (except `README.md` and `_template.md`). Take exactly one todo; for several, point the user to `/bulk-todo`.

## 1. Check that it's ready

1. Read `AGENTS.md`, `docs/todo/README.md` and the todo file in full. Then read only the feature docs and files its steps touch.
2. Run `git status --short`. Leave pre-existing changes alone. If a step must edit a file that already has some, stage only your own hunks.
3. If open questions block the steps, run `/resolve` on the todo first, then continue here. Questions that no step depends on don't block.
4. If the todo turns out to be large or risky (many steps across several systems, or changes that are costly to reverse, such as renaming registry IDs), say so in one line and recommend `/detailed-complete`. Go on here only if the user says to.

Otherwise note the current commit (`git rev-parse HEAD`), which is the base for the review, and start without waiting for approval.

## 2. Do each step

Take the unticked steps in order. For each one:

1. **Implement it.** Copy the pattern of a similar mod, datapack or doc already in the repo.
   - Settle small choices (names, defaults, file locations) yourself, and add each to the todo's Notes as `Inferred: <decision> (mirrors <path>)`.
   - Ask the user about a genuine design choice as soon as it blocks you, in the format of `.claude/skills/resolve/SKILL.md`. Write the answer into the todo's `## Decisions` table (create it if missing). If other steps don't depend on it, do those first.
2. **Test it** as rule 7 of `AGENTS.md` says, and read `logs/latest.log` for errors from the change. How to run and stop the game is in `docs/features/run-pack.md`.
   - Use a throwaway world in `saves/`, because joining a world writes to it. If none is clearly a throwaway, ask which to use.
   - If the instance is already running, ask the user to close it. Don't close it yourself.
   - Never run `./run-pack.sh` without `--headless` unasked: it opens the game on the user's screen.
   - Steps that build on each other can share one headless run, if they are tested before the first of them is committed.
3. **Commit it** with its docs, following the checklist in `AGENTS.md`: tick the step, and update Progress in the todo and in `docs/TODO.md`, in the same commit. Stage by path.

What a headless run can't show, such as how something looks or plays, goes on an in-game checklist for the user. Leave that step unticked.

Ask before pushing a submodule mod's commits, and push nothing else. Don't run `./publish.sh`, `publishCurseForge` or `new-mod.sh --standalone`: those are the user's.

## 3. Review

When every step is committed or waits on the user, stop every process you started, and only those. Then spawn one reviewer with the Agent tool: `subagent_type: "general-purpose"`, `model: "opus"`, `effort: "medium"`. Never use `"fork"`: it would copy your reasoning, and the review must be independent. Don't review the diff yourself as well.

Its prompt: "Read `.claude/skills/review-todo/SKILL.md` and follow it. You were spawned to review." Add the todo path, the range `<base>..HEAD` (and the range in a submodule mod's repo), the steps you did, the test world, and any pre-existing changes to leave alone. Don't argue for your choices in it.

On a `fix` verdict, fix the findings under "Must fix", test again as in step 2 and commit. If you disagree with one, leave it and tell the user why. Fix minor findings only if that's cheap. Don't spawn a second reviewer: check your fixes against the findings yourself. Put the reviewer's questions to the user.

## 4. Finish

1. If every step is ticked, close the todo per `docs/todo/README.md` in one commit, `<feature-name>: close the <slug> todo`: the outcome in the feature doc's Changes section (and CHANGELOG.md if a player would notice it), the `docs/TODO.md` row removed, the todo file deleted, and links to it in other docs replaced with its slug in backticks or a link to the feature doc.
2. Give the user a short summary: commits, test results, the review's verdict and what you did about its findings, inferred decisions, anything blocked, and the in-game checklist if there is one. When they report that its checks passed, tick those steps and close the todo.
