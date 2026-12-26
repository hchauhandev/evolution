# Chunk 3 - First deploy

Started 26 Dec 2026.

## The plan

The app online for free, on Render, with its database on Neon. Both are in Singapore.

- The developer creates the Neon database and the Render service, and enters the password there.
- The AI writes the `Dockerfile`, makes the app ready for Render (`render.yaml`, the port, the fast start), measures the wake-up time and writes the decision page.

## Done when

1. The public address reports `UP`, and the developer has opened it on a phone.
2. `/api/days-to-go` gives the right answer there.
3. The migration created the tables in Neon, and a restart changes nothing.
4. No online password is in the repository.
5. No card is on file with either service.
6. The real wake-up time is measured three times and written down.

## Key decisions

| Decision | Reason | Cost |
|---|---|---|
| Render and Neon, not Google Cloud Run | Nothing may be spent until the app is complete, and Google needs a card | The app takes about a minute to wake after 15 quiet minutes |
| The image runs Java 25 with a prepared start-up cache | Under Render's limits the app started in 285 seconds on Java 17, and in 39 to 77 seconds this way. A few single runs, measured locally. | The image is larger |
| The code still targets Java 17 | The developer needs nothing new installed, and GitHub runs the full check on Java 25, as online | Features newer than Java 17 are not available |
