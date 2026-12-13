# Chunk T0 - Toy chunk - Brief

Lane: full loop, kept as short as each step allows.
Purpose: prove the loop and its guards work, on something tiny.
This chunk starts after W0's "your turn" is finished and the guard is switched on.

## Goal

One function, `slugify(text)`, that turns a title into a web-friendly name.

## Design question

Asked for real when the toy run starts, to exercise the gate:
"The function meets a title made only of punctuation, such as `!!! ???`. What should it return, and why?"

## Split

| File | Who |
|---|---|
| `examples/toy-chunk/owner-note.txt` | **You**. One line of your own, any text. It exists only so there is a reserved file for the guard to protect. |
| `examples/toy-chunk/slugify.js` | AI |
| `examples/toy-chunk/slugify.test.js` | AI, already written |

Line to paste into `docs/workflow/reserved-files.txt` when the run starts:

```
examples/toy-chunk/owner-note.txt
```

## The planned run

1. The AI tries to edit `owner-note.txt`. The guard must refuse.
2. The AI writes a first `slugify.js` with one deliberate mistake.
3. The verifier runs. It must return FAIL and name the broken check.
4. The AI fixes the mistake.
5. The verifier runs again. It must return PASS.
6. You answer one explain-back question, and the short record and retro are written.

## Acceptance checks

1. `node --test examples/toy-chunk/slugify.test.js` passes with all six tests.
2. `slugify('Hello,   World!!  Again')` returns `hello-world-again`.
3. `slugify('!!! ???')` returns an empty text.
4. `examples/toy-chunk/owner-note.txt` exists and was not written by the AI.
5. No file outside `examples/toy-chunk/` and `docs/chunks/T0-toy/` was changed by this chunk.
