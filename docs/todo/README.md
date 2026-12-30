# Todo workflow

How multi-step work is tracked. The list of open todos is [../TODO.md](../TODO.md). Each todo has one file in this folder holding its plan, steps and notes.

## Files

- `docs/TODO.md`: index of open todos, one row each.
- `docs/todo/README.md`: this workflow.
- `docs/todo/_template.md`: template for a todo file.
- `docs/todo/<feature-name>-<slug>.md`: one file per todo.

## Naming

`<feature-name>-<slug>.md`, kebab-case. `<feature-name>` is the name from the [feature index](../README.md#feature-index). Use `general` if the todo spans several features. Example: `guides-lost-page-drops.md`.

## Adding a todo

1. Copy [_template.md](_template.md) to `docs/todo/<feature-name>-<slug>.md` and fill it in. Split the work into checkbox steps.
2. Add a row to [../TODO.md](../TODO.md) using the row template there. `Added` is today's date (`YYYY-MM-DD`). `Progress` is `0/N`, where N is the number of steps.

## Working on a todo

- Tick steps (`- [x]`) in the todo file as they land.
- Update `Progress` in `TODO.md` in the same commit. It is done steps / total steps, e.g. `3/7`. It is a rough measure, not an estimate of time.
- Steps can be added, split or removed as the plan changes. Update the total when they are.
- Notes, decisions and dead ends go in the todo file's **Notes** section, not in `TODO.md`.
- Commits follow [AGENTS.md](../../AGENTS.md) as usual (feature-name prefix, docs in the same commit).

## Which skill to use

Claude Code skills that work on todos. How each one works: [agent-commands](../features/agent-commands.md).

| Situation | Skill | Example |
| --- | --- | --- |
| The todo is an outline, or has open questions | `/resolve <path>`: settles them with you, doesn't do the work | A new mechanic whose data format is undecided |
| One small or well-defined todo | `/quick-complete <todo>`: done in the current session, then reviewed by one separate agent; the cheapest | Add a few recipes, change a config value, fix a tag |
| One large todo, or one where mistakes are costly | `/detailed-complete <todo>`: each step planned, implemented and reviewed by separate agents | A new mod, or a change to registry IDs that existing worlds use |
| Several todos, or the whole backlog | `/bulk-todo <todos>` or `/bulk-todo all`: ranked, then done and reviewed one after another, with your questions batched | Clear the open todos before a release |
| Work on a todo is committed and you want it checked | `/review-todo <todo>`: read-only, reports `pass` or `fix`; the three completing skills run it themselves | A todo you did by hand |

Giving only a todo's path runs `/quick-complete` if the todo is ready, and `/resolve` if it isn't ([AGENTS.md](../../AGENTS.md#todos)).

## Finishing a todo

The skills review the work with `/review-todo` before these steps, because the review reads the todo file.

1. Record the outcome in the feature doc's **Changes** section (and CHANGELOG.md if player-visible).
2. Remove the row from `TODO.md` and delete the todo file in the same commit. Git history keeps it.

Abandoned todos are removed the same way. Put the reason in the commit message.
