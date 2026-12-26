# Evolution

A free community web app for tracking a long-term plan as a themed journey.

The project is at its start: the app runs and has its first endpoint, which works out how many days of work are left.
It is online at <https://evolution-dlu0.onrender.com/api/days-to-go?minutesLeft=540&minutesPerDay=45>.
The free host puts it to sleep when nobody visits, so the first reply can take about 40 seconds.
If it shows an error instead, load it again.
What comes next is in [the plan](docs/plan/PLAN.md).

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
The first endpoint is <http://localhost:8080/api/days-to-go?minutesLeft=540&minutesPerDay=45>.
Stop it with Ctrl+C.

To have a sample plan in your local database, start the app with the `local` profile:

```sh
./mvnw spring-boot:run "-Dspring-boot.run.profiles=local"
```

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
Render holds the three database values, `DATABASE_URL`, `DATABASE_USERNAME` and `DATABASE_PASSWORD`; they are never in this repository.

## Built with

Java and Spring Boot, with plain HTML, CSS and JavaScript for the front end.

## Documents

[docs/README.md](docs/README.md) says what each folder of documents holds.

## Licence

[MIT](LICENSE)
