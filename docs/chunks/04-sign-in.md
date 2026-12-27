# Chunk 4 - Sign-in and who may do what

Started 26 Dec 2026, finished 27 Dec 2026.

## The plan

You open the app, sign in with Google and see only your own plans.
Google says who the person is, and the app remembers them with a session kept in PostgreSQL.

- The developer creates the Google sign-in client, enters its two secrets on the computer and in Render, and tries it with two accounts.
- The AI writes the security rules, a simple page (sign in, your plans, add a plan by title), the tests and the decision page.

## Done when

1. Without signing in, only the landing page, the sign-in addresses and the health check answer. Everything else is refused, including `/api/days-to-go`.
2. Two Google accounts each see only their own plans.
3. Tests prove that person A cannot read person B's plan, even with its id.
4. A signed-in person is still signed in after the app has slept and woken.
5. An email address that is not allowed is refused.
6. Changes from another website are blocked, and no secret is in the repository.

## Key decisions

| Decision | Reason | Cost |
|---|---|---|
| Sessions are kept in the database | Render stops the app after 15 quiet minutes, and sessions in memory would be lost | Two more tables |
| Only allowed email addresses can sign in | The address is public, and accounts cannot be deleted before chunk 14 | Each address is added by hand |
| `ALLOWED_EMAILS=*` lets everybody with a Google account in | Trying the app with several accounts on one computer is easier | Used online, strangers could fill the free database, so the app writes a warning when it starts |
| A session lasts 30 days after the last visit | It is a personal app that is opened often | A lost phone stays signed in longer |
| Our own id is the person's name inside the app, and Google's id is stored once | An email address can change or pass to somebody else | - |
| The app does not start without its three sign-in settings | A forgotten setting would otherwise show up only when somebody tries to sign in | They must be in Render before this chunk is merged |
| Java gets fixed memory sizes in the image | The start-up cache grew with the sign-in libraries and no longer fitted the small memory Java chose on a 512 MB host, so the app did not start | The sizes have to be looked at again if the app grows a lot |

Why sessions and not our own tokens: [decision 0004](../decisions/0004-sessions-instead-of-own-tokens.md).

## What was built

- Sign-in with Google, a page that lists a person's plans and adds one by title, and `/api/me` and `/api/plans`.
- Two migrations: Google's id on `app_user`, and the session tables.
- The first tries with real Google led to four changes. Google always asks which account to use, the log says why somebody was refused, a badly written guest list stops the app, and requests with many cookies are accepted.

## Not done or not checked

- Nothing limits how many plans a person can add.
- Taking an address off the list does not end a session that is already open.

## Verdict

Two verifier rounds: 4 checks PASS, 0 FAIL, 2 NOT VERIFIED.
The developer confirmed those two by hand: number 2 locally with two real Google accounts, and number 4 on the online app after it had slept.
