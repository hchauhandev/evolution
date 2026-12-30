# Evolution

A free community web app for tracking a long-term plan as a themed journey.

The project is at its start: the app runs and lets an invited person sign in with Google and list their plans.
It is online at <https://evolution-dlu0.onrender.com>.
The free host puts it to sleep when nobody visits, so the first reply can take about 40 seconds.
If it shows an error instead, load it again.

## What comes next

Now: a small layer for calling a language model, with time-outs, one retry, a daily limit and a record of every call.
The app works fully with it switched off.

After that, in this order:

1. A plan the app can check, save and show, and then an AI plan builder whose output has to pass the same checks.
2. An engine in plain Java that works out each day's work, and the screen that shows it.
3. The calendar of stars and the themed journey.
4. Changing a plan without losing finished work.
5. An MCP server, so that a person's own AI tool can read and update their plan.

## How AI is used to build it

I build this with Claude Code, and it has written most of the code and tests so far.
My part is to decide what gets built, agree how, and check the result before it goes online.

- **Before the code:** I choose the product, the stack and the scope, and agree a short plan for each piece of work.
- **Design decisions:** the options, the choice and its cost are written down in [docs/decisions](docs/decisions/README.md).
- **After the code:** I go through what was built and try it myself, for example by signing in with two Google accounts to see that each one gets only its own plans.
- **Accounts and secrets:** the hosting, the database, the Google sign-in client and their secrets are set up by me, and the secrets stay out of the repository.

AI does not get to approve its own work:

- Every change passes the same check: code style, tests against a real PostgreSQL, architecture rules and a search for common bugs. `main` accepts nothing that fails it.
- A second AI agent that did not write the code tests it against an agreed list. It has no tools for editing files.
- A guard script refuses AI edits to files I have reserved, and to the guard itself.

[docs/workflow/WORKFLOW.md](docs/workflow/WORKFLOW.md) describes the steps.

## Start the app

You need Java 17 and Docker.
Maven is not needed, because the wrapper in this repository downloads it.

Start the database first, with Docker running:

```sh
docker compose up -d
```

Then start the app.

On Windows, in PowerShell:

```powershell
.\mvnw spring-boot:run
```

On macOS or Linux:

```sh
./mvnw spring-boot:run
```

The first run downloads the libraries, so it takes a few minutes.
Then open <http://localhost:8080/actuator/health>.
The app is running when the reply contains `"status":"UP"`.
Open <http://localhost:8080> to sign in and add a plan.
`ALLOWED_EMAILS` says who may sign in: addresses separated by commas, or `*` for everybody with a Google account.
Stop it with Ctrl+C.

Stop the database with `docker compose stop`; its data is kept.

## Build and test

Docker must be running, because the tests start a PostgreSQL of their own.
They never touch your local database.

```sh
./mvnw verify
```

If it fails on the code style, this fixes it:

```sh
./mvnw spotless:apply
```

## Put it online

Render builds the `Dockerfile` and runs the app as `render.yaml` describes.
A change goes online after it is merged into `main` and the check there has passed.
Render holds the secrets: `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` and `ALLOWED_EMAILS`.
They are never in this repository.
The app does not start while one of the last three is missing.

## Built with

Java and Spring Boot, with plain HTML, CSS and JavaScript for the front end.

## Documents

[docs/README.md](docs/README.md) says what each folder of documents holds.

## Licence

[MIT](LICENSE)
