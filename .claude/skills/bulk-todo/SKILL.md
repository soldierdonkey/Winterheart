---
name: bulk-todo
description: Orchestrate a list of todos from docs/todo/ together - one implementing sub-agent at a time, a read-only reviewer after each todo, read-only research agents in parallel, user questions asked in batches. Use when the user types /bulk-todo or asks to clear several todos at once.
argument-hint: <todo paths or slugs, or "all">
---

# /bulk-todo

You are the orchestrator for a batch of todos in this repo. You plan, delegate and collect questions. You don't implement todos yourself. Instead you spawn sub-agents with the Agent tool: `subagent_type: "general-purpose"`, `effort: "medium"`, and `model: "opus"` for research agents and reviewers or `model: "sonnet"` for implementers (exception: the second fix round in step 4). Always pass `model`. Never use `subagent_type: "fork"`: a fork copies your whole context and ignores the effort setting.

Todos: `$ARGUMENTS`

Each entry is a todo file path (`docs/todo/<feature-name>-<slug>.md`) or a bare slug. `all` (or nothing) means every file in `docs/todo/` except `README.md` and `_template.md`. If an entry matches no file, say so and leave it out. If no todos are left, say so and stop.

## 1. Orient (yourself, before spawning anything)

Read, in this order:

- `AGENTS.md`: the repo rules. Every sub-agent must follow it.
- `docs/feature-map.md`, `docs/README.md` (feature index) and `docs/data-map.md` (data formats, overrides).
- `docs/todo/README.md` (the workflow) and `docs/TODO.md` (the index).
- Every todo file in the batch, and any todo outside it that a batch todo links to or shares files with. Skim the feature docs and audits each one links.
- `docs/features/run-pack.md`: how the game is launched, tested and stopped from the shell.
- `.claude/skills/resolve/SKILL.md`: how questions are put to the user.

Then:

- Run `git status --short` and note every pre-existing change, staged ones separately. Agents must leave those alone.
- Run `pgrep -f -- "--gameDir $PWD"` from the instance root and note whether this instance is already running. Agents must not close it. run-pack refuses to start a second copy, so while it runs, no headless test can: ask the user to close it before the first todo that needs one.
- Pick the test world for rule 7: a throwaway folder in `saves/`, such as `saves/Smoke Test`. Joining a world writes to it, so if none is clearly a throwaway, ask the user which to use.
- If a todo changes a submodule mod (listed in `.gitmodules`), ask the user now whether agents may push that mod's commits, naming the mod and its repo. Without a yes, that work is blocked on the user.

## 2. Write the shared brief

Write `<scratchpad>/bulk-todo/common.md`. Every agent prompt points to it, which keeps the prompts short and consistent. It holds:

- The repo rules in brief, and a pointer to `AGENTS.md` and `docs/todo/README.md` as the authority.
- The pre-existing working-tree changes, and a running game, to leave alone. If a todo must edit a file that already has uncommitted changes, the agent stages only its own hunks.
- Environment facts that agents would otherwise rediscover:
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
- Cross-todo decisions you make: shared paths, shared code or data (for example one tag, loot table or mod class several todos extend), and the order todos land in.
- The user's answers that bear on more than one todo. Append them as they arrive.
- The question policy and report format below, verbatim.

Update `common.md` whenever a fact changes. Agents read it fresh when they start.

## 3. Rank the batch

Order the queue by:

1. **Dependencies.** A todo that others build on goes first. Look for links between todo files and for shared files and features.
2. **Readiness.** A filled-in Decisions table and clear steps go before "method undecided" or open questions. A todo is ready only if its steps are clear and its decisions settled. One that isn't gets a research agent (step 4), which writes a plan, before an implementer: implementers run on Sonnet and must not have to design the work.
3. **Kind and age.** Bugs and broken behaviour go before new content, and new content before polish. Among equals, the oldest `Added` date in `docs/TODO.md` goes first.

Show the queue as a short numbered list, one line each with the reason. Then start without waiting for approval.

## 4. Run the agents

### One implementing agent at a time

Implementers share one checkout on `main`, one `mods/` folder and one game instance. Don't use worktrees: a worktree has no Minecraft instance around it, so nothing can be tested there. Run implementers in the foreground or background, but never two at once.

Give each implementer a self-contained prompt (it doesn't see this conversation):

- The todo file path.
- "Read `<scratchpad>/bulk-todo/common.md` first, and any plan file named here."
- An instruction to follow `AGENTS.md` and `docs/todo/README.md` to the letter:
  - tick steps as they land, and update Progress in the todo and in `docs/TODO.md`;
  - update the feature doc, its Files section and its Changes entry, and `docs/feature-map.md`, `docs/data-map.md` and the `docs/README.md` index when files, data or features are added;
  - list new tunables in the feature doc's Config / tunables table;
  - update `CHANGELOG.md` for player-visible changes;
  - run the brief's check for the kind of change before each commit, read the log, and record the result as rule 7 says; add a line to the in-game checklist for what it can't show;
  - commit each working step with the feature-name prefix, staging only its own files (`git add <paths>`, never `-A`);
  - never push, except a submodule mod the user allowed;
  - don't close the todo when its last step is ticked: the review needs the todo file, and you close it afterwards.
- The answers and plan from step 5 that apply to this todo.
- An instruction to stop every process it started before it reports, and only those.

### Read-only research agents, in parallel

While an implementer runs, spawn read-only agents for the next todos in the queue. They study the code and data and prepare a plan with inferred decisions and open questions. To prevent collisions, every research prompt says:

- Edit nothing in the repo. No commits, no `git stash`, no `git checkout`, no builds (a mod build replaces its jar in `mods/`), no game launches.
- Write only under `<scratchpad>/bulk-todo/`: your plan in `plans/<todo-slug>.md`, and anything you extract from a jar in `research/<todo-slug>/`.
- For another mod's behaviour or data, read that mod's jar in `mods/` rather than guessing.
- The implementer may be changing files right now. Read them, but plan against what the todo intends, and name any file you expect the implementer to touch.

Use one research agent per todo, up to about 3 at a time. When a plan comes back, move its open questions into the question queue (step 5). Then hand the plan file to the implementer as the starting point.

### Question policy (pass to every agent, verbatim)

> Do not ask the user anything and do not stop at the first open question. For each open point:
> 1. **Infer first.** Look for the answer in the todo's Decisions, the feature docs, `docs/data-map.md` and `docs/audits/`. Then look for a similar structure already in the repo and copy its pattern: how an existing mod registers and loads things, how an existing datapack lays out its files, how a mod's own data does it, how existing feature docs are worded. Keep current values unless the todo says to change them. When you infer, write the decision into the todo's Notes as `Inferred: <decision> (mirrors <path>)` so the user can review and reverse it. (Research agents: write it in your plan file instead.)
> 2. **Defer only what you can't infer.** Defer genuine design choices: balance and tuning values with no precedent, player-facing behaviour the todo leaves open, anything that contradicts a settled decision, adding or removing a third-party mod, and anything costly to reverse, such as renaming registry IDs that existing worlds use. Defer anything that needs the user's hands or eyes: judging look and feel in the running game. Add each one to an `## Open questions` section in the todo file (create it if missing; research agents: in your plan file) with what is undecided, 2–4 options, your recommendation and why, and which steps it blocks.
> 3. **Keep going around it.** Finish and commit every step that doesn't depend on a deferred question. Where a step is blocked, build the parts that don't depend on the answer, with your recommended value as a data or config field if that makes a later change cheap. Leave the step unticked.
> 4. If a check fails for reasons outside your change, or can't run (the instance is already running, the display is asleep), say so in the report rather than skipping it silently.

### Report format (implementers and research agents end with this; the reviewer's is in `/review-todo`)

> - Steps done (with commit hashes) and steps left, with what blocks each.
> - Each check run, pass or fail, with load time and notable log lines, and any that didn't apply or couldn't run.
> - Inferred decisions, one line each, with the file each mirrors.
> - Deferred questions, each with options and a recommendation, tagged `detailed` (architecture, scope, data format, tuning with no precedent) or `quick` (names, defaults, wording, file locations).
> - Anything the user must check in the running game, as checklist lines.
> - Facts later agents should know (the orchestrator adds them to `common.md`).

After each implementer's report, run `git status --short` and `git log --oneline` to confirm what the agent claimed. Check that nothing outside its files changed, the pre-existing changes are untouched, and no game it started is left (`pgrep -f -- "--gameDir $PWD"`). Then review the work before you start the next implementer.

### Review each todo

Note the current commit (`git rev-parse HEAD`) before each implementer starts: it is the base for the review. After the report, if the implementer committed anything, spawn one fresh reviewer for that todo, with `model: "opus"` and `effort: "medium"`. Research agents may keep running beside it, but no implementer. Its prompt: "Read `<scratchpad>/bulk-todo/common.md` first. Then read `.claude/skills/review-todo/SKILL.md` and follow it. You were spawned to review." Add the todo path, the range `<base>..HEAD` (and the range in a submodule mod's repo), the steps done, the plan file if there is one, and the report file `<scratchpad>/bulk-todo/reviews/<todo-slug>.md`.

- **`pass`:** if every step is ticked, close the todo yourself (step 6). Then start the next implementer.
- **`fix`:** spawn a fresh implementer with the review file to fix exactly its "Must fix" findings, then review again with a fresh reviewer. The first fix round uses `model: "sonnet"`; if its review still says `fix`, the second uses `model: "opus"`. After two fix rounds, put what's left in the question queue and go on to the next todo that doesn't depend on it.

The reviewer's questions go in the question queue. A blocked todo is reviewed for the steps it finished; when it resumes, review only the new commits.

## 5. Collect questions; ask only in batches

Keep a running question queue from reports and plans. Each question also stays in its todo's `## Open questions` or in its plan file. Don't interrupt the user for each question. Move on to the next todo instead.

Ask only when one of these holds:

- the queue holds about 10 or more questions;
- every remaining todo is blocked on a question or on the user;
- no other work is left.

When you ask, follow `.claude/skills/resolve/SKILL.md`:

- Sort the whole batch, most consequential first, and show it as a numbered list.
- Ask detailed questions in chat one at a time, with options, pros and cons, and a recommendation.
- Batch quick questions up to 4 per `AskUserQuestion` dialog, with the recommended option first.
- Also list the inferred decisions made since the last batch, in one short block, so the user can overturn any of them.

After the user answers:

1. Write each answer into the matching todo's `## Decisions` table (create it if missing) and remove it from Open questions. If an answer makes a feature doc wrong, fix that doc too.
2. Commit only those files, one commit per todo: `<feature-name>: settle open questions`. Don't commit while an implementer is running: wait for its report, so the two don't mix in the index.
3. Add answers that span todos to `common.md`.
4. Resume the blocked todos with a fresh implementer that has the answers in its prompt.

## 6. Finish

Stop when every todo in the batch is finished or blocked only on the user. A todo is finished when all its steps are ticked and its review passed, or the user settled what the review left. You close it yourself, in one commit that records the outcome in the feature doc's Changes section (and CHANGELOG.md if a player would notice it), removes the `docs/TODO.md` row and deletes the todo file, per `docs/todo/README.md`. When a todo file is deleted, fix any links to it in other docs: name the slug in backticks, or link the feature doc instead.

End with a summary:

- todos finished, with each review's verdict;
- todos blocked, and on what;
- the final question batch, if any;
- one in-game checklist, grouped so the user can run it in one session: how to start the game (the CurseForge app, or `./run-pack.sh --world "<save>"`), then for each check, the commands to type and what they should see.

When the user reports the checklist results, close each todo that passed (one commit each, `<feature-name>: close the <slug> todo`), and for any that failed, spawn a research agent to plan the fix, then an implementer, then a reviewer.
