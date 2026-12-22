# Evolution

A free community web app for tracking a long-term plan as a themed journey.

The project is at its start: the app runs and has its first endpoint, which works out how many days of work are left.
What comes next is in [the plan](docs/plan/PLAN.md).

## Start the app

You need Java 17.
Maven is not needed, because the wrapper in this repository downloads it.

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

## Build and test

```sh
./mvnw verify
```

If it fails on the code style, this fixes it:

```sh
./mvnw spotless:apply
```

## Built with

Java and Spring Boot, with plain HTML, CSS and JavaScript for the front end.

## Documents

[docs/README.md](docs/README.md) says what each folder of documents holds.

## Licence

[MIT](LICENSE)
