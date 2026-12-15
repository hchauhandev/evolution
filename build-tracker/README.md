# Build tracker

A small page that shows how far the work on Astro Tracker has come: both what has been learned and what has been built.
It is a helper for the build phase only, and is not part of the product.

## Use it

Double-click `start-tracker.cmd`.
It starts a small local server and opens the page at `http://localhost:4310`.
Keep that window open while you use the page, and close it when you are done.
If the tracker is already running with no window (see below), it only opens the page.

From a terminal, the same thing is:

```powershell
node build-tracker/server.js --open
```

## Start it with Windows

Double-click `autostart-on.cmd` once.
From then on the tracker starts by itself each time you sign in, with no window and without opening the browser.
The page is then always at `http://localhost:4310`.

It works by adding one shortcut, "Astro build tracker", to your Windows Startup folder.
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
- A stage has up to two groups of tiles. **Learn** holds what you study: one tile per part of `docs/ai-learning/concept-map.md`. **Build** holds what gets built: one tile per chunk of `PLAN.md`.
- A stage is complete when both groups are.
- Click a tile to mark it complete. Click it again to undo.
- Move between stages with the stage buttons at the top, the buttons at the bottom, or the left and right arrow keys.

## Where the progress is stored

Everything is in `tracker.json`: the stages, the tiles, and for each tile whether it is done and on which day.
The file is in git, so progress travels with the repository and shows up in its history.

A browser cannot write a file on its own.
That is the only reason `server.js` exists: it receives a click and writes it into `tracker.json`.
It has no dependencies, and it answers only on this computer.

To change a tile's name or text, or to add a tile, edit `tracker.json`.
Every tile needs an `id` that no other tile uses, and a `kind` that is `learn` or `build`.

## Files

| File | What it is |
|---|---|
| `index.html` | The page |
| `tracker.json` | The stages, the tiles and the progress |
| `server.js` | The local server that saves a click into the file |
| `tracker-store.js` | The rules for changing and checking the data |
| `tracker-store.test.js` | Tests for those rules |
| `start-tracker.cmd` | Starts the server and opens the page |
| `start-tracker-hidden.cmd` | Starts the server with no window and does not open the page |
| `stop-tracker.cmd` | Stops the server |
| `autostart-on.cmd` | Makes the tracker start each time you sign in to Windows |
| `autostart-off.cmd` | Undoes that |

## Tests

```powershell
node --test build-tracker/tracker-store.test.js
```
