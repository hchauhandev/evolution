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
| Render and Neon, not Google Cloud Run | Nothing may be spent until the app is complete, and Google needs a card | The app takes about 40 seconds to wake after 15 quiet minutes |
| The image runs Java 25 with a prepared start-up cache | Under Render's limits the app started in 285 seconds on Java 17, and in 39 to 77 seconds this way. A few single runs, measured locally. | The image is larger |
| The code still targets Java 17 | The developer needs nothing new installed, and GitHub runs the full check on Java 25, as online | Features newer than Java 17 are not available |
| Files that cannot affect the app do not start a Render build | Free build minutes are limited | A new kind of file has to be added to the list by hand |

Why Render and Neon: [decision 0003](../decisions/0003-free-hosting-on-render-and-neon.md).

## Wake-up time

Measured on the online app on 26 Dec 2026, from a computer in India.

| Asleep since | First reply | Healthy reply |
|---|---|---|
| about 7 minutes after a failed visit | the healthy one | 39 seconds |
| 25 quiet minutes | error 502 after 1 second | 38 seconds after asking again |
| 25 quiet minutes | the healthy one | 39 seconds |

While awake, the app answers in 0.1 to 0.3 seconds.

## Result

One verifier round, with no failed check.
It confirmed two checks itself.
The developer confirmed the phone, that no card is on file, and that Neon still has one migration row after several restarts.
The wake-up times come from the timing script that the AI ran; the verifier could not repeat them.

## Not done or not checked

- Some first visits after a sleep get an error 502 at once: 3 of the 5 that were made. Two of those came from an earlier script that did not ask again, so they are not in the table. Asking again works. The cause is not known. One lead: Render asks an app to stop with exit code 0, and Java stops with 143. What a browser shows in that case has not been looked at.
- The first deploy failed on a typing mistake in `DATABASE_URL`. The app stopped with a clear message, as it should.
