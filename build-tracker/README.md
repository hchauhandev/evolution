# Build tracker

A small page that shows how far the build of Astro Tracker has come.
It is a helper for the build phase only, and is not part of the product.

## Use it

Double-click `start-tracker.cmd`.
It starts a small local server and opens the page at `http://localhost:4310`.
Keep that window open while you use the page, and close it when you are done.

From a terminal, the same thing is:

```powershell
node build-tracker/server.js --open
```

## How it works

- The page shows one stage at a time, as tiles.
- Each tile is one independent piece of work: one chunk of `PLAN.md`.
- Click a tile to mark it complete. Click it again to undo.
- Move between stages with the stage buttons at the top, the buttons at the bottom, or the left and right arrow keys.

## Where the progress is stored

Everything is in `tracker.json`: the stages, the tiles, and for each tile whether it is done and on which day.
The file is in git, so progress travels with the repository and shows up in its history.

A browser cannot write a file on its own.
That is the only reason `server.js` exists: it receives a click and writes it into `tracker.json`.
It has no dependencies, and it answers only on this computer.

To change a tile's name or text, or to add a tile, edit `tracker.json`.
Every tile needs an `id` that no other tile uses.

## Files

| File | What it is |
|---|---|
| `index.html` | The page |
| `tracker.json` | The stages, the tiles and the progress |
| `server.js` | The local server that saves a click into the file |
| `tracker-store.js` | The rules for changing and checking the data |
| `tracker-store.test.js` | Tests for those rules |
| `start-tracker.cmd` | Starts the server and opens the page |

## Tests

```powershell
node --test build-tracker/tracker-store.test.js
```
