# Build tracker

A small page that shows how far the work on Evolution has come: both what has been learned and what has been built.
Each tile holds its plan, and a journal of the decisions, issues and successes on the way.
It is a helper for the build phase only, and is not part of the product.

## Use it

Double-click `start-tracker.cmd`.
It starts a small local server and opens the page at `http://localhost:4310`.
Keep that window open while you use the page, and close it when you are done.
If the tracker is already running with no window (see below), it only opens the page.

From a terminal, the same thing is:

```powershell
node tools/build-tracker/server.js --open
```

## Start it with Windows

Double-click `autostart-on.cmd` once.
From then on the tracker starts by itself each time you sign in, with no window and without opening the browser.
The page is then always at `http://localhost:4310`.

It works by adding one shortcut, "Evolution build tracker", to your Windows Startup folder.
The shortcut runs `start-tracker-hidden.cmd`, which you can also double-click yourself.
Nothing else on the computer is changed.

- To stop the tracker for now, double-click `stop-tracker.cmd`. There is no window to close.
- To start it again without signing out, double-click `start-tracker-hidden.cmd`.
- To stop it from starting by itself, double-click `autostart-off.cmd`.
- If the page does not load, read `tracker.log` in this folder. It holds whatever the tracker printed the last time it started.
- If this folder is moved or renamed, run `autostart-on.cmd` again, because the shortcut points at the old place.

## How it works

- The page shows one stage at a time, as tiles.
- Each tile is one independent piece of work.
- A stage has up to two groups of tiles. **Learn** holds what you study: one tile per part of `docs/ai-learning/concept-map.md`. **Build** holds what gets built: one tile per chunk of `docs/plan/PLAN.md`.
- A stage is complete when both groups are.
- Move between stages with the stage buttons at the top, the buttons at the bottom, or the left and right arrow keys.
- Click a tile to open its plan in a panel. Close it with the cross, the Escape key, or the browser's back button.

### What a tile's panel holds

- **A build tile** shows what it is for, when it counts as done, and its plan as a short list of steps.
  Each step says who does it: you, the AI, or both together.
  Tick a step when it is done. The tile is complete when every step is ticked.
- **A learning tile** shows the concepts of that part, each with the question it answers, and the chunk that uses them.
  The concepts have no boxes to tick. The whole part is marked once, with "Mark this part as learned".
- **Every tile has a journal** for what happened on the way: a decision, an issue, a success or a note.
  An issue stays open, and shows on the tile, until it is marked as solved with how it was solved.

### The journal of the whole project

The Journal button at the top lists every entry from every tile, newest first, and can show one kind at a time.
Entries that are not about one tile are added there, to the whole project.

Each tile has its own address, for example `http://localhost:4310/#stage-2/chunk-5a`.
The journal is at `http://localhost:4310/#journal`.

## Where the progress is stored

Everything is in `tracker.json`: the stages, the tiles, each tile's plan, what is done and on which day, and the journal.
The file is in git, so progress travels with the repository and shows up in its history.

A browser cannot write a file on its own.
That is the only reason `server.js` exists: it receives a tick or a journal entry and writes it into `tracker.json`.
It has no dependencies, and it answers only on this computer.

The plan text is a short form of two longer files, which stay the full version:

- A build tile's steps come from its chunk in `docs/plan/PLAN.md`.
- A learning tile's concepts come from its part of `docs/ai-learning/concept-map.md`.

Each tile names its longer file at the bottom of its panel.
When one of those files changes, the tile is changed to match.

### Changing the file by hand

To change a tile's text, its steps or its concepts, edit `tracker.json`.
The page refuses a file that breaks one of these rules, and says which one:

- A tile needs an `id` that no other tile uses, and a `kind` that is `learn` or `build`.
- A step needs an `id` that is its own within the tile, a `text`, and `done` set to `true` or `false`. Its `by` is `you`, `ai` or `both`.
- A tile with steps is `done` exactly when all of its steps are.
- A journal entry needs an `id` that no other entry uses, a `date` as `YYYY-MM-DD`, a `text`, and a `type` that is `decision`, `issue`, `success` or `note`.

## Files

| File | What it is |
|---|---|
| `index.html` | The page |
| `tracker.json` | The stages, the tiles, each tile's plan, the progress and the journal |
| `server.js` | The local server that saves a tick or a journal entry into the file |
| `tracker-store.js` | The rules for changing and checking the data |
| `tracker-store.test.js` | Tests for those rules |
| `start-tracker.cmd` | Starts the server and opens the page |
| `start-tracker-hidden.cmd` | Starts the server with no window and does not open the page |
| `stop-tracker.cmd` | Stops the server |
| `autostart-on.cmd` | Makes the tracker start each time you sign in to Windows |
| `autostart-off.cmd` | Undoes that |

## Tests

```powershell
node --test tools/build-tracker/tracker-store.test.js
```
