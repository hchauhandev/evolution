# Evolution

A free community web app for tracking a long-term plan as a themed journey.

The project is at its start: the app runs and lets an invited person sign in with Google and list their plans.
It is online at <https://evolution-dlu0.onrender.com>.
The free host puts it to sleep when nobody visits, so the first reply can take about 40 seconds.
If it shows an error instead, load it again.

## What comes next

The first call to a language model is built: a person types a goal and gets the names of seven stages for it.
It has time-outs, one retry, a daily limit and a record of every call.
It is off online for now, and the app works fully without it.

After that, in this order:

1. A plan the app can check, save and show, and then an AI plan builder whose output has to pass the same checks.
2. An engine in plain Java that works out each day's work, and the screen that shows it.
3. The calendar of stars and the themed journey.
4. Changing a plan without losing finished work.
5. An MCP server, so that a person's own AI tool can read and update their plan.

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
The parts that use AI are off, and the app works without them.
To switch them on, put `AI_ENABLED=true` and a `GROQ_API_KEY` from <https://console.groq.com> in `.env`.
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
