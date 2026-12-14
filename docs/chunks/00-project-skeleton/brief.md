# Chunk 0 - Workspace and project skeleton - Brief

Started 14 Dec 2026.
Lane: full loop, because this chunk fixes a few things that are costly to change later.
Opened at your request while chunk W0 waits for the guard to be switched on.

## Goal

An empty Spring Boot app that starts on your machine and answers on one test address, in a public GitHub repository.

Fixed by the plan already:

- **Verify:** `./mvnw spring-boot:run` starts the app, and the test address replies in the browser.
- **Done when:** the first commit is pushed, and you can explain what each top-level file is for.

## Recall check

None.
Recall questions come from the record step of earlier chunks, and W0 has not reached that step.

## Concept: a Spring Boot project, read through what you know from .NET

You build ASP.NET Core apps every day.
Almost every part of a Spring Boot project has a part you already know.

| Spring Boot | Closest thing in .NET | The difference worth knowing |
|---|---|---|
| `pom.xml` | `.csproj` | Both list dependencies and build settings. The `pom.xml` also names a parent it inherits from. |
| Maven | the `dotnet` command plus NuGet | One tool builds, tests and downloads libraries. |
| Maven Wrapper (`mvnw`, `mvnw.cmd`) | `global.json` pinning the SDK | The wrapper goes further: it downloads the pinned Maven version itself, so nobody installs Maven. |
| `spring-boot-starter-parent` | central package versions (`Directory.Packages.props`) | It fixes the version of every library Spring Boot has tested together, so you rarely write a version number. |
| A starter, such as `spring-boot-starter-webmvc` | a framework reference such as `Microsoft.AspNetCore.App` | One dependency that brings a whole tested set of libraries. |
| The main class with `@SpringBootApplication` | `Program.cs` | One `main` method that starts everything. |
| Auto-configuration | what `WebApplication.CreateBuilder()` sets up for you | Spring decides what to set up by looking at which libraries are present. Add a library, and behaviour appears. |
| Embedded Tomcat | Kestrel | The web server lives inside your app. There is nothing to install or deploy to. |
| `application.properties` | `appsettings.json` | Settings, with a separate file per environment possible. |
| `src/main/resources/static/` | `wwwroot/` | Files served as they are. Our HTML, CSS and JavaScript will live here. |
| `src/test/java/` | a separate test project | In Maven, tests live in the same project, in a mirrored folder. |

The one idea to take from this table: **in Spring Boot, the dependencies you add decide how the app behaves.**
In ASP.NET Core you call `builder.Services.Add...()` to switch a feature on.
In Spring Boot, adding the starter is the switch, and auto-configuration does the rest.
That is powerful, and it is also the usual cause of "why did the app start doing that?".

Why this matters in real work: most Spring Boot startup failures you will meet are auto-configuration finding a library and not finding the settings it needs.
Knowing that turns a long stack trace into a one-line cause.

## What I checked today

Spring Initializr is the official project generator at start.spring.io.
I read its current options on 14 Dec 2026.

| Fact | Value |
|---|---|
| Current stable Spring Boot | 4.2.0 |
| Java versions offered with it | 17, 21, 25, 27 (17 is the default) |
| Default build tool | **Gradle**. Maven has to be chosen by hand. |
| Default settings file format | `.properties` (YAML is the other choice) |
| Name of the web starter | `spring-boot-starter-webmvc`. Your course material calls it `spring-boot-starter-web`, its older name. |
| Test libraries | Each starter now has its own test partner, such as `spring-boot-starter-webmvc-test`. |

On this machine:

| Tool | State |
|---|---|
| Java | Amazon Corretto 17.0.14 |
| Maven | not installed, and not needed, because the wrapper brings it |
| Docker | 29.4.3 (first used in chunk 2) |
| Git | 2.49 |
| GitHub command-line tool | 2.96 |

## Two proposals from the plan to confirm

Both shape what you tick on the generator's page.
A yes or a change is enough.

- **P5:** Maven with the Maven Wrapper.
- **P6:** Java 17 now, moving to Java 25 in the deploy chunk.

Already answered on 14 Dec 2026: you asked me to commit and push the work as we go, so I commit my own work in small commits in this chunk too.
Your own files stay yours to commit.

## Design questions

Answer these before I show my design.
Short answers are fine, and a guess is a good answer.
"You decide" is allowed too, and is recorded as delegated.
You can answer in chat by voice; I save your words unchanged in `answers.md` next to this file.

**Q1. Where the app sits in the repository.**
This folder already holds the plan, the workflow files and `docs/`.
The Spring Boot project can sit at the top of the repository, with `pom.xml` next to `PLAN.md`, or inside its own folder such as `app/`.
Which would you choose, and what does the other choice cost?

**Q2. The base package name.**
Every Java class in the app will live under one base package, and by convention it is a web address you control, written backwards (a company owning `example.com` uses `com.example`).
You do not own a domain.
What would you use as the base package?
And why is this one of the few things in this chunk that is costly to change later?

**Q3. Which starters to tick now.**
Over the whole plan the app needs web, database access, migrations, security and Google sign-in.
You could tick all of them on the generator's page today, or only what chunk 0 needs.
Which would you do?
As a prediction: if the database starter is present and no database is set up, what happens when the app starts?

**Q4. The test address.**
The chunk is done when one address replies in the browser.
That address can be a small controller written by hand, or the health address that Spring Boot provides ready-made through a starter called Actuator.
Which would you pick for this chunk, and why?

## Design

Revealed after your answers.

## Split and acceptance checks

Written with the design, after your answers.
What is already certain from the plan:

- **You:** create the public GitHub repository, and generate the project on start.spring.io yourself with this brief beside you. This is application work, so it is yours.
- **AI:** explains every generated file, and adds the README, the MIT licence file and the `docs/` folders.

The AI topic that rides along with this chunk is small: what belongs in a project's instruction file, and why a short one works better than a long one.

## Sources

- Spring Initializr options and a sample generated `pom.xml`, read from https://start.spring.io on 14 Dec 2026.
- Tool versions: read from this machine on 14 Dec 2026.
