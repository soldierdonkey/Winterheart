# agent-commands

Project skills for Claude Code, stored in `.claude/skills/<name>/SKILL.md`. Each is a prompt that the agent follows when a contributor types `/<name>`. Claude can also start a skill itself when a request matches its description.

## Files

- `.claude/skills/resolve/SKILL.md`: `/resolve <plan file>`, which resolves the open questions in a plan or draft.
- `.claude/skills/quick-complete/SKILL.md`: `/quick-complete <todo>`, which completes one todo in the current session.
- `.claude/skills/detailed-complete/SKILL.md`: `/detailed-complete <todo>`, which completes one todo step by step with sub-agents.
- `.claude/skills/bulk-todo/SKILL.md`: `/bulk-todo <todos or all>`, which works through several todos with sub-agents.
- `.claude/skills/review-todo/SKILL.md`: `/review-todo <todo> [<base>..<end>]`, which reviews the commits made for a todo. The other three todo skills use it for their reviews.
- `.claude/settings.json`: project permissions (allows `git add` and `git commit`, so rule 8 commits run without prompts).
- `AGENTS.md`: contributor rules. `CLAUDE.md` imports it so Claude Code always loads it.

## How it works

Which skill fits which situation: [todo workflow](../todo/README.md#which-skill-to-use).

### /resolve

The recommended way to fill out a skeleton plan, such as a new `docs/todo/<feature-name>-<slug>.md`. Write the outline with its open questions marked, then run `/resolve <path>`. The full procedure is in the skill file. In short:

1. **Collect:** it gathers open questions from "Open questions" sections, inline markers (`TBD`, `TODO`, `?`, `not decided`) and ambiguities the agent spots itself (labelled "inferred"). It ranks them most consequential first and shows the list.
2. **Ask:** it takes the questions from the top of the list.
   - **Detailed** questions (control flow, architecture, major UI changes, anything other questions depend on) are asked one at a time in chat. Each option gets pros, cons and an example, plus a recommended option with reasoning. The user replies in text or says *defer*.
   - **Quick** questions (names, syntax, config keys) go in the question dialog, up to 4 independent ones at a time, with the recommended option first.
3. **Update:** answers can add follow-up questions, which are inserted by rank. Questions that earlier answers settle are auto-resolved, with a one-line note the user can overrule.
4. **Write:** after each round, it adds each answer as a row in the plan's `## Decisions` table, rewrites the steps it affects, and adds a dated `## Notes` line for each detailed answer. This follows the format used in `docs/todo/`.
5. **Update referencing docs:** it greps the existing docs for mentions of the resolved questions and brings them in line with the answers. A doc that needs more than a wording fix is reported, not edited.
6. **Commit:** it commits the plan and those docs together, prefixed with the plan's feature name (`<feature-name>: resolve open questions in <slug>`). It does not carry out the plan.

### /quick-complete, /detailed-complete and /bulk-todo

All three carry out todos from `docs/todo/` ([workflow](../todo/README.md)). With `/quick-complete`, the main session does the work itself and spawns only a reviewer. With the other two it only orchestrates: it writes a shared brief in its scratchpad, spawns sub-agents, checks their commits and collects questions. All three have the work reviewed with [/review-todo](#review-todo).

| | `/quick-complete` | `/detailed-complete` | `/bulk-todo` |
| --- | --- | --- | --- |
| Takes | One todo | One todo | Several, or `all` |
| Agents | One reviewer, however many steps | Planner, implementer and reviewer for each step, one at a time | One implementer at a time, then one reviewer for its todo; up to about 3 read-only research agents beside them |
| Model | The session's own; reviewer Opus | Planner and reviewer Opus, implementer Sonnet | Research agents and reviewer Opus, implementer Sonnet |
| Effort | The session's own; reviewer medium | High | Medium |
| Review | Once, after the last step | After each step | After each todo |
| Fixes | The main session, not reviewed again | A fresh implementer, then a new review; up to two rounds | As `/detailed-complete` |
| Order | As the todo lists its steps | As the todo lists its steps | Dependencies, readiness, then bugs first and oldest first |

- **One implementer at a time**, because they share the checkout, `mods/` and the one game instance run-pack can start. Read-only agents never build a mod: that replaces its jar in `mods/`.
- **Opus plans and reviews, Sonnet implements.** A wrong plan or a missed bug costs more than a slow edit, and implementing probably uses the most tokens. Two safeguards: in `/bulk-todo`, a todo without clear steps and settled decisions gets a plan from an Opus research agent before its implementer starts; and if the first fix round (Sonnet) fails its review, the second runs on Opus. The orchestrator runs on the session's own model.
- **Tests** follow AGENTS.md rule 7. The session picks a throwaway world first, and asks if there is none. What a headless run can't show ends up in one in-game checklist for the user.
- **Questions:** what existing docs and patterns answer is inferred (logged as `Inferred:` in the todo). The rest goes to the user in `/resolve`'s format: in batches with sub-agents, or as soon as it blocks the work in `/quick-complete`.
- **Pushing:** nothing is pushed, except commits of a [submodule mod](submodules.md) the user allowed. Publishing and creating repos are left to the user.

### /review-todo

An independent, read-only review of the commits made for one todo. The reviewer is a fresh sub-agent that hasn't seen the implementer's reasoning. It checks four things: correctness, the todo's intent (steps, Decisions, inferred decisions), the rules in `AGENTS.md`, and the test evidence. It ends with a verdict, `pass` or `fix`, and findings with file and line. Minor findings don't cause a `fix`.

- The skill file is the only copy of the review rules. The calling skills say when to review, what to pass in and who fixes the findings.
- Callers have the sub-agent read the skill file by path.
- Typed by a user, it spawns a reviewer only if the session wrote the changes itself. Without a range, it works one out from the git history.
- A todo is closed only after its review, because closing deletes the file the reviewer reads. In `/bulk-todo` the orchestrator closes it, not the implementer.

## Config / tunables

None.

## Changes

- 2026-11-22: Added `/resolve`, `AGENTS.md`, `CLAUDE.md` (imports AGENTS.md so Claude Code loads it) and `.claude/settings.json` (allows `git add`/`git commit`), ported from the Soulrend development instance.
- 2026-12-29: ported `/quick-complete`, `/detailed-complete`, `/bulk-todo` and `/review-todo` from modpack-template. `/resolve` moved from `.claude/commands/` to `.claude/skills/`, and now also updates the docs that mention a resolved question. The bare path of a ready todo now runs `/quick-complete`. Not yet run on a real todo.
- 2027-01-01: implementers in `/detailed-complete` and `/bulk-todo` now run on Sonnet; planners, research agents and reviewers stay on Opus. Added the two safeguards above. Not yet run on a real todo.

## Gotchas

- In detailed mode the agent waits for a typed reply instead of opening the question dialog, so that the pros/cons text stays visible.
- If the plan is new, `/resolve` doesn't add its `docs/TODO.md` row. It only says the row is missing.
- `/detailed-complete` and `/bulk-todo` repeat the same environment facts and nearly the same question policy, so that each works alone. Change both together, and check them when rule 7 or [run-pack](run-pack.md) changes.
- It is named `/review-todo`, not `/review`, to stay clear of Claude Code's own review commands.
- `/detailed-complete` and `/bulk-todo` use many sub-agents, so they cost far more than `/quick-complete`.
