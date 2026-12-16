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

### Checked again on 15 Dec 2026: the Spring Boot version against Spring AI (plan decision L25)

L25 says the Spring Boot version is chosen so that Spring AI supports it, and that this is checked before the project is generated.
Result: **Spring Boot 4.2.0 stays.**

| Fact | Value | Where it was read |
|---|---|---|
| Current stable Spring AI | 2.1.0, published 19 Nov 2026 | Maven Central, and the Spring AI releases page |
| Spring Boot version Spring AI 2.1.0 is built on | 4.2.0 | The published `pom` of `spring-ai-starter-model-anthropic` 2.1.0 on Maven Central |
| What the generator pairs with each Spring Boot line | Spring AI 2.1.0 for Spring Boot 4.2, Spring AI 2.0.3 for Spring Boot 4.0 and 4.1 | start.spring.io, its own version table |
| Current stable Spring Boot | still 4.2.0 | start.spring.io |

One thing that reads differently: Spring AI's "Getting started" page only says "Spring AI 2.0.x supports Spring Boot 4.0.x and 4.1.x", and has no sentence for 2.1.0.
The published build files and the generator both pair 2.1.0 with Spring Boot 4.2, so the page is behind, and 4.2.0 is the newest supported version.
Nothing from Spring AI is added in this chunk; it is looked at again in chunk 5A.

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
Both were delegated to the AI on 14 Dec 2026 and are confirmed in the Design section.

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

Decided by the AI on 14 Dec 2026, because you delegated all four questions and both confirmations (see `answers.md`).
Change any of them before you generate the project; after that, Q1 and Q2 become costly to change.

**Changed by you on 16 Dec 2026:** the project and the product are named **Evolution**.
You generated the project under that name on 15 Dec 2026, so Q2 below is now your choice, and the old name `astro-tracker` is gone from this brief.

| Question | Choice | Whose |
|---|---|---|
| P5 | Maven with the Maven Wrapper | AI, delegated |
| P6 | Java 17 now, Java 25 at the deploy chunk | AI, delegated |
| Q1 | The app sits at the top of the repository | AI, delegated |
| Q2 | Base package `io.github.hchauhandev.evolution` | The form is the AI's, delegated; the name is the developer's |
| Q3 | Only the starters chunk 0 needs: Spring Web and Actuator | AI, delegated |
| Q4 | Actuator's ready-made health address | AI, delegated |

### Q1 - Where the app sits: at the top

`pom.xml` goes next to `README.md` and `CLAUDE.md`.

- The plan has one app that serves both the API and the front end, so there is one thing to build.
- Every tool looks at the top first: your editor, `./mvnw`, GitHub Actions in chunk 1, and Cloud Run in chunk 3. With an `app/` folder, each of them needs an extra setting.
- The workflow's files already live in their own folders (`.claude/` and `docs/`), so they do not mix with the code.

What the other choice costs: an `app/` folder would only pay off if a second app joined the repository, and the plan has none.

### Q2 - Base package: `io.github.hchauhandev.evolution`

Maven group: `io.github.hchauhandev`. Artifact: `evolution`.

Java's convention is a web address you control, written backwards.
GitHub gives every account the address `<name>.github.io`, so `io.github.<name>` is the accepted choice for people without their own domain, and it matches where the code lives.
A package name cannot contain a dash, so a one-word name such as `evolution` can be the same in the artifact and in the package.

Why it is costly to change later: the package is written at the top of every Java file and in every import, it is the folder path under `src/main/java`, and the architecture test in chunk 1 and the logging settings will name it.
Renaming it later touches every file in the project in one commit, which makes the history hard to read.

### Q3 - Starters: only what this chunk needs

Tick **Spring Web** and **Spring Boot Actuator**, and nothing else.

This follows from the one idea in the concept section: the dependencies decide how the app behaves.

- With the database starter present and no database set up, the app does not start. Auto-configuration finds the database library, looks for a connection address, finds none, and stops with "Failed to configure a DataSource".
- With the security starter present, every address asks for a login from the first run, with a password printed in the console.

So each starter is added in the chunk that sets it up: the database in chunk 2, security and Google sign-in in chunk 4.
You then see what each one changes, one at a time.

### Q4 - The test address: Actuator's health address

`http://localhost:8080/actuator/health` replies with the status `UP`, with no code written.
The real reply also lists two groups, `liveness` and `readiness`: `{"groups":["liveness","readiness"],"status":"UP"}`.
Corrected on 16 Dec 2026 from the running app; this brief first predicted the status alone.

- It is the address the hosting platform will call in chunk 3 to decide whether the app is alive, so it is needed anyway.
- The first hand-written controller belongs to chunk 1, where it is built with its tests and the error format from the first line. A throwaway controller now would be written once in a hurry and then rewritten.

One safety point: Actuator has many more addresses, and some show settings.
Only `health` will be open over the web, set explicitly in `application.properties`, and a test will prove that another Actuator address is closed.

### Smaller choices

- Settings file format: `.properties`, the generator's default and the format your course uses.
- Packaging: `jar`. The app carries its own web server.
- No DevTools yet. It is added when front-end work starts in chunk 8.

### What is already done

- **The GitHub repository exists.** It was created on 14 Dec 2026 as **private**, at your request, and everything so far is pushed. The plan says public; that switch is yours to make, and it is not part of this chunk's gate.
- Before it goes public, the saved verifier reports need their machine paths removed.
- GitHub's secret scanning and push protection are tied to the repository being public. Checked on 16 Dec 2026: GitHub's documentation says secret scanning runs automatically and free on public repositories. Push protection is checked when the repository goes public.

### Honest limits

- Actuator's defaults were checked in the build step, on 16 Dec 2026: in Spring Boot 4.2.0 only `health` is open over HTTP by default. The setting in `application.properties` states that on purpose, so a changed default cannot open more.
- Nothing is deployed in this chunk. "It runs" means it runs on your machine.

## Split: who does what

| Part | Who | Why |
|---|---|---|
| Generate the project on start.spring.io and bring it into this folder | **You** | This is the application's first code, and choosing each option is how the layout becomes yours. |
| Commit the generated files, in a commit of your own | **You** | The loop's rule since W0: your files arrive in your own commit, before I build. |
| Run the app and open the health address | **You** | The demo is always yours. |
| Ignore rules for Java build output | AI | |
| `application.properties`: open only the health address | AI | |
| A test that the health address replies and another Actuator address does not | AI | |
| `README.md`, the MIT `LICENSE`, the `docs/` folders | AI | |
| The build and run commands in the project profile | AI | |

### Your part, step by step

Steps 2 to 5 are done.
You generated the project on 15 Dec 2026, and at your request the AI copied it into this folder, unchanged, on 16 Dec 2026.
You committed it the same day (step 7).
Step 1 is dropped: it was there to keep the AI from writing the generated files, and they are committed now. Reserving `src/` from here on would block the AI's own share of the split.
The name and description in `pom.xml` are filled in and committed (`125e700`), and step 6 is done.
Nothing is left in this part.

Run the commands in PowerShell, where the prompt starts with `PS`.
In a Command Prompt window, type `powershell` first.

1. Reserve the generated files, so I cannot write them for you:

   ```powershell
   Add-Content docs/workflow/reserved-files.txt "pom.xml","src/"
   ```

2. Open https://start.spring.io and set exactly this:

   | Field | Value |
   |---|---|
   | Project | **Maven** (the page starts on Gradle) |
   | Language | Java |
   | Spring Boot | 4.2.0 |
   | Group | `io.github.hchauhandev` |
   | Artifact | `evolution` |
   | Name | `evolution` |
   | Description | `A free community web app for tracking a long-term plan as a themed journey` |
   | Package name | `io.github.hchauhandev.evolution` |
   | Packaging | Jar |
   | Configuration | Properties |
   | Java | 17 |
   | Dependencies | **Spring Web** and **Spring Boot Actuator**, nothing else |

3. Press Generate. A zip file downloads.
4. Extract the zip anywhere. Inside is a folder named `evolution`.
5. Copy everything **inside** that folder into this project folder. When Windows asks about `.gitignore` and `.gitattributes`, choose **Skip**: this project already has its own, and I add the Java lines to them.
6. Start the app from this folder:

   ```powershell
   .\mvnw spring-boot:run
   ```

   The first run downloads Maven and the libraries, so it takes a few minutes.
   Then open `http://localhost:8080/actuator/health` in the browser.
   Stop the app with Ctrl+C.

7. Commit your files:

   ```powershell
   git add pom.xml mvnw mvnw.cmd .mvn src
   ```

   ```powershell
   git commit -m "feat: add the generated Spring Boot project"
   ```

Then tell me it is done.
If anything looks different from this list, stop and tell me what you see.

While you do this, read the generated files once.
The explain-back at the end asks what each top-level file is for.

## Acceptance checks

The independent verifier tests this list.

1. `./mvnw verify` finishes successfully.
2. A test in the project asserts that `GET /actuator/health` answers with status 200 and a body whose status is `UP`, and it passes in that run.
3. A test in the project asserts that `GET /actuator/env` answers with status 404, and it passes in that run.
4. `pom.xml` names `spring-boot-starter-parent` version `4.2.0`, Java version `17`, group `io.github.hchauhandev` and artifact `evolution`.
5. The only Spring Boot starters in `pom.xml` are the web one, the Actuator one and their test partners.
6. The class with the `main` method is in the package `io.github.hchauhandev.evolution`.
7. `application.properties` sets `management.endpoints.web.exposure.include=health`.
8. After `./mvnw verify`, `git status` shows no build output as changed or untracked.
9. `pom.xml` and the class with the `main` method arrive in a commit that holds only generated files, made before the builder's commits.
10. `LICENSE` holds the MIT licence text, and `README.md` says how to start the app.
11. `docs/decisions/`, `docs/diagrams/`, `docs/patterns.md` and `docs/learning-log.md` exist.
12. `HANDOFF-full.md` is not tracked by git.

Checked by you, not by the verifier: the app starts with `./mvnw spring-boot:run`, and the health address shows the status `UP` in your browser. **Done by you on 16 Dec 2026.**

One line for you to paste when the build step starts, so the verifier may run the check:

```
./mvnw verify
```

It goes into `docs/workflow/verifier-commands.txt`.

The AI topic that rides along with this chunk is small: what belongs in a project's instruction file, and why a short one works better than a long one.

## Sources

- Spring Initializr options and a sample generated `pom.xml`, read from https://start.spring.io on 14 Dec 2026.
- Tool versions: read from this machine on 14 Dec 2026, and Java read again on 15 Dec 2026.
- Spring Initializr options and its Spring AI version table, read again from https://start.spring.io on 15 Dec 2026.
- Spring Boot 4.2.0 Actuator endpoints, read from https://docs.spring.io/spring-boot/reference/actuator/endpoints.html on 16 Dec 2026.
- GitHub secret scanning, read from https://docs.github.com/en/code-security/secret-scanning/introduction/about-secret-scanning on 16 Dec 2026.
- Spring AI 2.1.0 build files, read from https://repo1.maven.org/maven2/org/springframework/ai/ on 15 Dec 2026.
- Spring AI "Getting started" page and releases page, read from https://docs.spring.io/spring-ai/reference/getting-started.html and https://github.com/spring-projects/spring-ai/releases on 15 Dec 2026.
