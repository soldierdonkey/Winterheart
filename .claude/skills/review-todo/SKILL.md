---
name: review-todo
description: Independently review the commits made for a todo from docs/todo/ - correctness, the todo's intent, the repo rules and the test evidence - and report a pass or fix verdict without editing anything. Use when the user types /review-todo, or when /quick-complete, /detailed-complete or /bulk-todo reaches its review.
argument-hint: <todo path or slug> [<base>..<end>]
---

# /review-todo

Review the work done for one todo, and report what's wrong with it. You review; you don't fix.

Input: `$ARGUMENTS`, or the prompt of the agent that spawned you.

## 1. Who runs this

The review must come from an agent that didn't write the changes.

- **You were spawned to review:** do the review yourself, from step 2. Don't spawn agents.
- **The user typed `/review-todo`:** if this session wrote any of the changes, spawn one sub-agent with the Agent tool (`subagent_type: "general-purpose"`, `model: "opus"`, `effort: "medium"`; never `"fork"`, which would copy this session's context). Tell it to read this file and follow it, and give it the inputs below. Then relay its report. If this session wrote none of them, review here.

## 2. Inputs

| Input | If it isn't given |
| --- | --- |
| Todo: a path, or a slug that matches `docs/todo/<slug>.md` or `docs/todo/*-<slug>.md` | Ask which todo. A spawned reviewer reports that it's missing instead |
| Commit range `<base>..<end>`, where `<base>` is the commit before the work started. For a submodule mod, the range in that repo too | Work it out from `git log` on the todo file and the commits around it, and say which range you used. If it's unclear, ask |
| Steps to review | Every step ticked within the range |
| Plan file | Review without one |
| Brief (`common.md`) with environment facts and the test world | Use `AGENTS.md` and `docs/features/run-pack.md` |
| Report file | Give the report only in your reply |

If the todo file is already deleted, read its last version: `git log --diff-filter=D --format=%H -- <path>` gives the closing commit, then `git show <commit>^:<path>`.

## 3. Rules

- Edit nothing in the repo: no commits, no `git stash`, no `git checkout`, no builds (a mod build replaces its jar in `mods/`). Write only the report file and files under the scratchpad.
- Don't ask the user anything when spawned. Put what you can't settle in the report.
- Leave pre-existing uncommitted changes alone, and don't report them as findings.
- You may repeat a headless run (rule 7 of `AGENTS.md`) when the recorded evidence is missing or doubtful. Use the test world from the brief, or a save that is clearly a throwaway; without one, skip the run and say so. Never run `./run-pack.sh` without `--headless`. If the instance is already running, don't close it: say the run wasn't possible. Stop every process you started, and only those.

## 4. Review

Read `AGENTS.md`, the todo, the plan if there is one, and the feature docs the change touches. Then read the whole diff (`git diff <base>..<end>`) and the commit list (`git log --stat <base>..<end>`). Open the surrounding code where the diff alone doesn't show whether something is right.

Judge the result by what is in the repo. Commit messages, ticks and Notes are claims to check, not evidence.

1. **Correctness.** Bugs, unhandled cases, broken references, and IDs, paths or fields that don't exist. Anything that used to work and no longer does.
2. **Intent.** Each reviewed step is really done, and matches its text, the todo's Decisions and the plan (or the plan records why it departs). Each `Inferred:` decision is reasonable and matches the file it says it mirrors. A choice that was the user's to make wasn't made silently. Nothing unrelated was changed.
3. **Repo rules** in `AGENTS.md`:
   - The feature doc, its Files section, Config / tunables table and Changes entry are current. So are `docs/feature-map.md`, `docs/data-map.md` and the `docs/README.md` index, where they apply.
   - New files are where "Where things go" puts them.
   - `CHANGELOG.md` covers what a player would notice.
   - Ticks agree with Progress in the todo and in `docs/TODO.md`.
   - Tracked jars and `mods.json` are in step with the source.
   - Each commit is one logical change, with the feature-name prefix and its docs.
4. **Test evidence.** The check that rule 7 asks for was run and its result recorded, or the reason it couldn't run is stated. The check could have caught a failure of this change. What it can't show is on the in-game checklist.

A step left unticked because it waits on the user isn't a finding.

## 5. Report

Check each finding against the files before you report it. If you can't confirm one, say so in it. Report only real problems: an empty list is a good result.

Write this to the report file, if you were given one, and give it as your reply:

- **Verdict:** `fix` if any finding must be fixed before the todo is closed, else `pass`.
- **Reviewed:** the range and the steps.
- **Must fix:** most severe first. For each: file and line, what is wrong, what it causes, and the fix you suggest.
- **Minor:** in the same form. These don't cause a `fix`.
- **Questions for the user:** choices only they can make, with options and a recommendation.
- **Checks run:** each with its result, and any that couldn't run.
