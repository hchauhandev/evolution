# Evolution - build plan

Drafted 13 Dec 2026, reworked the same day around code quality, the Scaler backend curriculum, and an AI workflow that is built alongside the product.
Status: draft, waiting for Harsh's review.
Background and history live in `HANDOFF-full.md`.
How AI is used to build this is described in `docs/workflow/WORKFLOW.md`; this file describes what gets built.

## 1. What we are building

A free community web app for people working through a long-term plan.
The user describes their goal to the app, answers a few questions, and gets a plan built by AI inside the app.
The app turns that plan into a daily tracker with a themed journey (first theme: the life of a star).

AI is used in four places: building a plan, refitting a plan, turning a typed line into a log entry, and letting the user's own AI tool talk to the tracker.
With AI switched off no new plan can be built, and everything else still works.

What makes it different:

- It holds a long plan and moves unfinished work forward quietly.
- Any work on a day earns that day's star. Nothing is ever shown as lost or broken.
- The journey advances with the amount of work done, not with days passed.
- The journey teaches something real along the way.
- Small, clean animations make progress feel good.

It is also your largest from-scratch Java project.
The plan is built so the code can be shown with pride: the same concepts your LLD, HLD and Capstone modules teach, each used where the product really needs it.

## 2. Decisions

### Locked (you decided these)

| # | Decision |
|---|---|
| L1 | Free community tool. No pricing, no revenue goal. |
| L2 | Backend is Java Spring Boot. Front end is plain HTML, CSS and JavaScript. No front-end framework. |
| L3 | Free hosting and free database. |
| L4 | Changed on 15 Dec 2026. Was: no AI inside the app for now. Now: AI is used inside the app in the four places named in L21. |
| L5 | Changed on 27 Dec 2026. Was: our prompt, the user's own AI tool, and a file given to our app. Now: plans are built by AI inside the app. There is no plan file and no prompt for people to copy. |
| L6 | Themes follow one fixed structure. You create theme content yourself with AI. No community theme packs. |
| L7 | Show only true, positive things. No broken streaks, no red, no "missed" labels. "Tasks to go" is shown gently. |
| L8 | Journey progress depends on work done, not on the calendar. |
| L9 | Animations are small and clean. CSS comes first. One small, light animation library is allowed where it makes an animation simpler, as long as it puts no real load on the page. The rules are in chunk 13. |
| L10 | You stay involved at every step. Each chunk is its own piece of learning. |
| L11 | Code quality is a first-class goal. Design patterns and backend concepts from the Scaler curriculum are used wherever they are relevant, and never forced. |
| L12 | The project is built with an AI workflow of skills, agents and hooks. A skill is created whenever a task repeats. Skills you already have are reused. Learning to work with AI is a goal alongside learning Java. |
| L13 | The AI workflow is built to a standard where it can become its own GitHub project that other people use on any stack. Its name is XLR8. |
| L14 | Changed on 26 Dec 2026. Was: Google Cloud Run with a card on file. Now: nothing is spent and no card is given until the app is complete. Hosting is Render (free), and the database is Neon (free), both in Singapore. Google Cloud Run is looked at again once the app is finished. |
| L15 | The code lives in a public GitHub repository. |
| L16 | A plan supports parallel tracks from the start: at least one, at most three. |
| L17 | The journey's stage follows the share of work done. Each theme's storyline decides how many stages it has, so the number differs between themes (seven for the star's life). Our prompt has the user's work divided into that many stages, and the user may name the stages themselves. |
| L18 | Dropped on 27 Dec 2026 together with the plan file (L5). A fixed JSON shape still exists inside the app, because it is sent to the model as the form to fill in. |
| L19 | The public repository carries the MIT licence. |
| L20 | Changed on 15 Dec 2026. Chunks 17 and 18 are now part of the plan, because the MCP server needs them. Chunk 16 is still decided when we reach it. |
| L21 | AI inside the product, in four workflows: the plan builder, the rework assistant, the quick log and the MCP server. The model only ever proposes; our code checks and decides. The engine, the stars and the journey position never use AI. |
| L22 | A coach chatbot is added later, for your own learning and not as a product requirement. It is chunk 19 and is scoped when we reach it. |
| L23 | You are learning how AI is integrated into software systems, starting from no knowledge of it. This is a learning goal of its own, not only a matter of who types the code. In the AI chunks the AI is your mentor, not your builder: it teaches each concept from the ground up, points to good documentation and articles, and reviews the code you write. The concepts and their order are in `docs/ai-learning/concept-map.md`, and the mentoring rules are in the `ai-mentor` skill. Decided 15 Dec 2026. |
| L24 | The chunks stay in the order written. The database, the deploy and sign-in come before the AI chunks. Decided 15 Dec 2026. Since 27 Dec 2026 stage 2 is 5A, 6, 6A and 6B; chunk 5 is dropped (L5). |
| L25 | The Spring Boot 4 version is chosen so that Spring AI supports it. The exact version is checked against Spring AI's documentation in chunk 0's brief, before the project is generated, and the newest supported one is used. Decided 15 Dec 2026. |
| L26 | The split is reversed. The AI writes the application code. You do the engineering around it: the build, the quality guards, the pipeline, containers, migrations, deployment, monitoring and security settings. You have written application code for years, and this side is new to you. In the chunks that put AI into the product, L23 still holds. Decided 22 Dec 2026. In stage 2, L27 replaces this. |
| L27 | In stage 2 (chunks 5A, 6, 6A and 6B) you write all the code, including tests, migrations and screens. The AI explains, sets the steps and reviews. It writes code only when you ask for it. Decided 27 Dec 2026. |

### Proposed by me (please confirm or change)

| # | Proposal | Reason |
|---|---|---|
| P2 | One Spring Boot app serves both the API and the static front end. | One thing to build, run and deploy. No cross-site cookie problems. |
| P3 | Sign-in is Google only, through Spring Security, with a server-side session. | No passwords to store, no emails to send. Section 7 explains where JWT fits. |
| P4 | PostgreSQL everywhere: Docker on your laptop, Neon (free) in production. | Same database in both places means fewer surprises. |
| P5 | Maven with the Maven Wrapper (`mvnw`). | Most common build tool in Java interviews. Nothing extra to install. |
| P6 | The code targets the installed Java 17. The deployed image and the pipeline run on Java 25, from chunk 3. | Spring Boot 4 runs on both. Java 25 is only needed for faster startup. |
| P8 | The plan engine is plain Java with no Spring inside it. | It is the heart of the product and must be easy to test and explain. |
| P9 | No "working days" setting. Whenever the user opens the app, Today shows the next piece of work. | You said no weekday is a rest day. |

| P11 | Every AI call goes through one interface of our own, with a switch that turns AI off. | The provider can be swapped, tests run without a network, and the app never depends on AI being up. |
| P12 | The first model call is written by hand with `RestClient`. Spring AI is adopted afterwards only if it supports our Spring Boot version and makes the code simpler. | You see what a model call really is before a library hides it. Spring AI is not required: a model call is a web request, and the interface in P11 lets the hand-written client stay if Spring AI does not earn its place. The Spring Boot version is picked to match Spring AI (L25). Compared on 30 Dec 2026: the hand-written client stays (decision 0005). |
| P13 | Only free models are used until the app is complete (L14). The first provider is Groq with `openai/gpt-oss-120b`, and Gemini Flash is added as the second in chunk 6B, where both are scored on the same goals. Limits live in our own code: a daily limit for the whole app from chunk 5A, and one per user from chunk 6B. | The number of free calls a day is the real limit, because one plan needs about eight. Groq lists 100 a day and does not keep the data by default. Google publishes no number, and may use and read what is sent on its free tier. Checked 27 Dec 2026. |
| P14 | A plain notice says what is sent to the model provider. Nothing is sent until the user chooses an AI feature. | People's goals are personal. |

P1, P7 and P10 were confirmed on 13 Dec 2026 and are now L18, L14 and L15.

## 3. How we work together

Every chunk follows the same five steps, so you always know where we are and what the AI is doing.
`docs/workflow/WORKFLOW.md` describes them in full; this is the short version.

1. **Plan.** A short plan in chat: what we build, the idea behind it, the real choices, and who writes what. You say yes or change it. Nothing is coded yet.
2. **Build.** You do the engineering around the code, with me guiding you one step at a time. I write the application code in small commits (L26).
3. **Check.** The automated checks run, and an independent read-only agent tests the chunk against its "done" list. You only hear about problems.
4. **Walkthrough.** I take you through what was built, file by file, and end with a few interview-style questions for you to study on your own.
5. **Note.** One short file on what was built and the key decisions.

Changed on 16 Dec 2026: the first version had six steps, stored your answers and asked you to explain each chunk back. It made the work too slow.

In stage 2 you write all the code (L27).
In the later AI chunks (11A, 12A, 18, 19) you write the code that touches the model and I teach, as described in section 8 under "AI inside the product".

Each chunk leaves one note in `docs/chunks/`, and `docs/chunks/STATUS.md` shows where every chunk stands.
What you say in chat is not stored.

Rules for the AI:

- No code before the plan is agreed.
- One chunk at a time. No work from a later chunk sneaks in.
- Every commit is small and uses conventional-commit style (`feat:`, `fix:`, `test:`, `refactor:`, `docs:`).
- If something needs your account, a secret, or a decision, I stop and ask.
- Secrets are never typed into chat or committed.
- Versions and library behaviour are checked against documentation, not recalled.

Things only you can do:

- Create and own the accounts: GitHub repository, Render, Neon, the Google sign-in client.
- Put secrets into your local file and the host.
- Create theme content with AI and check it reads well.

## 4. The shape of the system

```
Browser (plain HTML / CSS / JS)
        |
        |  JSON over HTTPS, session cookie
        v
Spring Boot app
  web          controllers, request and response objects, error handling
  application  use cases: build a plan, get today, tick a task, rework a plan
  domain       plain Java: plan, task, the engine, the journey rules
  adapters     database (JPA), theme files, the AI model, outside services
        |
        v
PostgreSQL (tables created by migration scripts)
```

The rule for dependencies: `domain` knows nothing about Spring, the database or the web.
Everything else may depend on `domain`, never the other way round.
An automated test enforces this rule, so it cannot quietly erode.

Three ideas hold the design together:

- **The plan says what, the app decides when.** The plan holds tracks, stages and tasks with minutes. The engine works out each day's work.
- **Progress is kept apart from the plan.** Finished tasks and day logs are their own records, under IDs the app creates.
- **Two separate measures.** A calendar star means "you showed up that day". The journey position means "this share of the work is done".
- **The model proposes, the code decides.** Anything an AI model produces is a draft. It passes our validation, a preview and the user's confirmation, and the model never writes to the database.

**Strict where the logic is, light where it is not.**
The engine, the plan rules and the rework feature get the full treatment: pure domain code, patterns, heavy tests.
Simple read-and-save features stay simple.
Wrapping plain data access in extra layers would be forcing it.

## 5. The engineering standard

These apply to every chunk.

### Code

- SOLID principles, named and checked in each code review of yours and mine.
- Small classes with one reason to change, constructor injection only, no hidden shared state.
- Immutable values by default (Java records for data that only carries values).
- Request and response objects are separate from database entities.
- One consistent error format for the whole API, produced in one place.
- Input is validated at the edge. The domain refuses invalid states by construction.
- Comments explain why, not what.

### Tests

- **Unit tests** for domain code: fast, no Spring, no database.
- **Slice tests** for controllers and repositories: only the needed part of Spring starts.
- **Integration tests** against a real PostgreSQL in a throwaway container.
- The engine is written test-first.
- Bugs get a failing test before the fix.

### Automated guards, set up in chunk 1 and run on every push

| Guard | What it protects |
|---|---|
| Code formatter check | One consistent style, no style debates |
| Test run with coverage report | The engine and the plan rules stay well covered |
| Architecture test | `domain` never imports Spring, web or database code |
| Static analysis | Common bug patterns caught before review |

Exact tools and versions are chosen and verified in chunk 1, not from memory.

### Records that make the project explainable

- `docs/decisions/` - one short page per important decision: the situation, the options, the choice, what we gave up. These are called architecture decision records.
- `docs/patterns.md` - every design pattern used: the problem that appeared, the pattern, where it lives in the code, and what the code would look like without it.
- `docs/diagrams/` - the database diagram and the class diagrams for the engine and the plan rules, in the UML style from LLD 2.
- `docs/learning-log.md` - a place for your own notes, if you want to keep them here.

### The rule for patterns

A pattern is added only when the problem it solves has shown up in our code.
We write the plain version first when it is cheap, feel the problem, then refactor.
That refactor is a commit of its own, so the before and after are both visible in the history.

## 6. Design patterns and where they earn their place

| Pattern | The real problem in this product | Chunk |
|---|---|---|
| Repository | Keep database access behind an interface the rest of the code speaks to. | 2 |
| Builder | Tests need many slightly different plans and tasks without long constructor calls. | 2, 7 |
| Adapter | Google's description of a person must become our own user. A model provider's reply must become our own objects, so the provider can be swapped and faked in tests. | 4, 5A, 6B |
| Strategy | Plan mode and log-only mode measure journey progress differently. | 10, 11 |
| Registry with a factory method | Look up a theme by its name. | 10 |
| Chain of small rule objects | Plan validation is many independent rules, each reporting its own clear message. | 6 |
| Facade | Controllers call one use-case class instead of juggling the engine and several repositories. | 6, 8 |
| Flyweight | One theme is loaded once and shared by every user. Each user's progress is kept outside it. | 10 |
| Observer | Finishing a task may unlock a log, complete a stage and trigger an animation, without the tick code knowing about any of them. | 10 |
| Command | A rework is a list of changes (add, change, archive) that can be previewed first and then applied. The rework assistant produces the same commands, so AI changes get the same preview and undo. | 12, 12A |
| Memento | Undo a rework by restoring the plan as it was before. | 12 |
| Decorator and proxy | Transactions, caching and security checks are wrapped around our methods by Spring. We study how, then use it knowingly. | 2, 4, 14 |
| Singleton | Spring beans are single instances managed by the container. We learn why hand-written singletons are avoided. | 1 |

Considered and left out, with the reason recorded:

| Pattern | Why not |
|---|---|
| Prototype | Nothing in the product needs cloning of configured objects. |
| State | A task is open, done or archived. Three values and two rules do not justify state classes. |
| Abstract factory | There is one family of objects, not several interchangeable families. |

## 7. Your Scaler curriculum, mapped to the build

### Capstone

| Capstone topic | Where it is used for real | Chunk |
|---|---|---|
| Spring framework and APIs, MVC | The whole app | 0, 1 |
| Exceptions and error handling | One API-wide error format | 1, 6 |
| Spring Data JPA | All storage | 2 |
| UUIDs as IDs | IDs for plans and tasks, created without asking anyone for the next number | 2 |
| JPA queries and repositories | Stars per month, today's tasks | 8, 9 |
| Fetch types and modes | Loading a plan with its tracks, stages and tasks without the "N+1 queries" trap | 8 |
| Inheritance in JPA | A free log and a side quest are both day entries. We compare an inheritance mapping with a simple type column and keep the better one. | 11 |
| Auth vs authorization | Sign-in proves who you are. Ownership checks and an admin role decide what you may do. | 4, 14 |
| OAuth2 | Google sign-in | 4 |
| JWT | Google's identity token is a JWT. We open one, read its parts and see how Spring verifies it. Later we issue our own for the MCP server's clients. | 4, 17 |
| Calling third-party APIs | The AI model provider, with time-outs, retries, a fallback and cost logging. Also the optional "sky today" card. | 5A, 16 (optional) |
| Docker | Local database, the production image | 2, 3 |

Two honest notes:

- **Sessions, not our own JWTs, for the browser.** For a web app served from the same address as its API, a server session in a secure cookie is the safer and simpler choice. Issuing our own JWTs becomes right when a second kind of client appears. Since 15 Dec 2026 that client is real: the user's own AI tool, through the MCP server. That is chunk 17, and the reasoning goes into a decision record you can quote in interviews.
- **`RestClient`, not `RestTemplate`.** Spring has deprecated `RestTemplate` in favour of `RestClient`. Your course teaches the older one; the ideas carry over directly.

### LLD

| LLD topic | Where it is used |
|---|---|
| SOLID | The standard in section 5, checked in every review |
| Design patterns from LLD 2 | Section 6 |
| UML diagrams | Class and database diagrams drawn before chunks 2, 6, 7 and 12 |
| LLD 3 approach: requirements, then classes, then code | The engine in chunk 7 is run exactly like a machine-coding round |

### HLD

| HLD topic | Where it is used for real | Chunk |
|---|---|---|
| SQL vs NoSQL | A decision record on why PostgreSQL, when a plan could also be stored as a document | 2 |
| Indexes | Queries by user and date | 2, 9 |
| Unique IDs | Time-ordered UUIDs created by the app | 2 |
| Transactions and concurrent updates | The same user ticking on phone and laptop at once, handled with version checks | 8 |
| Idempotent requests | Ticking the same task twice must be harmless | 8 |
| Caching | Themes in memory, static files in the browser, the outside API's answer | 10, 14, 16 |
| Stateless servers and load balancing | Sessions kept in the database, so any copy of the app can serve any request | 4 |
| Rate limiter | Protecting the AI endpoints. You write a token-bucket limiter yourself. | 14 |
| Messaging (Kafka) | In-process events now. A decision record explains what would change if this became several services. | 10 |

Deliberately not built, with the reason written down:

| Topic | Why it does not belong here |
|---|---|
| Microservices | One small team and one small domain. Splitting it would add failure points and no benefit. |
| Kafka | There is one app and no second consumer. In-process events do the job. |
| Sharding and replication | A few KB per user. One small database is enough for years. |
| Search engine | Nothing to search beyond a user's own short list. |

Knowing why not to use something is as strong in an interview as knowing how to use it.

## 8. The chunks

Each chunk ends in something you can run and see.
Each one teaches one clear topic, so you can stop after any chunk and still have learned something complete.

The "You" and "AI" lines of chunks 2 to 16 were written before the split was reversed (L26).
Where they disagree with L26, L26 wins, and each chunk's plan states the split again.

### The AI side of each chunk

| Chunk | AI topic you learn | Existing skills used | Skill likely to be extracted |
|---|---|---|---|
| W0 | The building blocks: instruction file, skill, subagent, hook, permission rule | `skill-creator` | the `chunk` loop itself |
| 0 | What belongs in project instructions, and why short beats long | `init` | - |
| 1 | Hooks as guarantees; the built-in "Learning" output style compared with our loop | `engineering:testing-strategy`, `code-review` | - |
| 2 | Subagents and fresh context; why an independent checker finds more | `engineering:architecture`, `senior-technical-advisor` | new migration (on the third one) |
| 3 | Keeping secrets away from an agent | `neon`, `neon-postgres`, `engineering:deploy-checklist` | deploy |
| 4 | AI-assisted security review | `security-review` | - |
| 5A, 6A, 6B | AI as mentor and reviewer only: you write, it explains and reviews | `ai-mentor`, `engineering:code-review`, `security-review` | - |
| 6 | The same, on a chunk with no AI in it | `engineering:system-design` | new endpoint in house style |
| 7 | AI as reviewer only: you drive, it questions | `engineering:code-review` | - |
| 8 | An agent driving the browser to check a screen | `run`, `simplify` | new front-end module |
| 9 | Reading a query plan with AI help | - | new entity with repository |
| 10 | Agents in parallel, results combined | `engineering:system-design` | add a theme |
| 11 | Comparing two designs with an agent arguing each side | `business-tech-debate` | - |
| 12 | A multi-step agent procedure with preview and confirm | `engineering:system-design` | - |
| 13 | An agent checking animation and reduced-motion behaviour in the browser | `run` | - |
| 14 | A full multi-agent test pass | `qa`, `security-review`, `engineering:documentation` | - |
| 15 | Verifying a one-off data migration with an independent agent | - | - |
| After the product | Packaging, versioning, documenting and publishing an agent workflow | `skill-creator` | - |

Nothing in the last column is built in advance.
A skill is extracted on the third repetition, with test cases written first.

### AI inside the product

Decided on 15 Dec 2026 (L21, L22).
This is separate from the table above: that one is about using AI to build the product, this one is about AI as part of the product.

| Chunk | Workflow | AI concepts you learn | Needs first |
|---|---|---|---|
| 5A | First call to a model | What a model call is: messages, system prompt, tokens, context limit, structured output, keeping a key secret, time-outs, cost | 4 |
| 6A | Plan builder | Prompts as an interface, chained prompts, a validate-and-repair loop, prompt versions | 5A, 6 |
| 6B | A plan builder to trust | A test set that scores prompts (evals), showing progress live, prompt injection, usage limits, a second provider | 6A |
| 11A | Quick log | Extraction and classification, choosing a small fast model, confidence and fallback | 5A, 11 |
| 12A | Rework assistant | Tool calling, designing tools for a model, a bounded agent loop, human approval before any change | 5A, 12 |
| 17, 18 | MCP server | The protocol AI tools use to call outside systems, an API whose caller is an AI, token access | 14 |
| 19 | Coach chatbot (for your learning) | Multi-turn conversation, memory and summarising, a persona, safety for open chat | 6B |

How these chunks are taught (L23):

You use AI tools every day, but you have not yet learned how AI is built into a system.
So these chunks teach that subject from zero: how a backend calls a model, constrains it, checks it, tests it, pays for it, secures it and survives its failures.
It is not machine-learning theory or model training.

The full list of concepts, in teaching order, is in `docs/ai-learning/concept-map.md`: 43 concepts in seven parts.
Part 0 is foundations with no product code, and can be taught before chunk 5A is reached.
The `ai-mentor` skill holds the rules the AI follows when teaching.

Each concept is one lesson, in this order:

1. **The concept**, in plain words, tied to what you already know from Java and from this project.
2. **A reading list.** The provider's own documentation first, then one or two good articles. Every link is opened and checked on the day the brief is written, and each comes with what to read it for.
3. **The work in small steps**, each ending in something you can run. You write every step.
4. **Review.** The AI reads your code and says plainly what is wrong and why. When you are stuck it starts with a hint, and gives the answer when you ask for it.

The AI writes code in these chunks only when you ask for it.
The independent verifier still checks the finished chunk.

Considered and left out:

| Idea | Why not |
|---|---|
| Search over embeddings (RAG) | A user's whole history fits inside one prompt, so retrieval adds nothing here. Knowing when not to use it is the lesson. |
| A weekly reflection written by AI | It strains two decisions: show only true things (L7), and theme text written by you (L6). |
| Fine-tuning a model | Nothing in the product needs a custom model. |
| AI inside the engine, the stars or the journey position | Those must be true and repeatable. Plain Java decides them. |

### Chunk W0 - The workflow's foundation

- **Goal:** the smallest working version of the workflow, proven on a throwaway example before any product code.
- **You learn:** what a skill, a subagent, a hook and a permission rule are, and which job each one is right for.
- **You:** read the verifier agent's instructions and the reserved-files hook script, and switch the hook on. (First planned as files you write. Changed on 14 Dec 2026: your own writing time goes to the application.)
- **AI:** writes the `chunk` skill with one reference file per step, the status file, the project profile, the hook script and the verifier agent.
- **Verify:** we run a toy chunk end to end. You watch the hook refuse an AI edit to a reserved file, and the verifier fail a deliberately broken change.
- **Done when:** the loop runs once from Brief to Improve, and the generic pieces contain no project-specific words.

### Chunk 0 - Workspace and project skeleton

- **Goal:** an empty Spring Boot app that starts and answers on one test address.
- **You learn:** how a Spring Boot project is laid out, what Maven does, what a starter is, how the app boots.
- **You:** create the public GitHub repository. Generate the project from Spring Initializr yourself, with the brief beside you.
- **AI:** explains each generated file, adds `.gitignore`, a README, the MIT licence file, a project `CLAUDE.md` with our conventions, and the `docs/` folders.
- **Verify:** `./mvnw spring-boot:run` starts the app and the test address replies in the browser.
- **Done when:** the first commit is pushed and you can explain what each top-level file is for.

Because the repository is public from the first commit:

- `HANDOFF-full.md` stays out of the repository. It holds your personal context and your own progress history. It is listed in `.gitignore` before the first commit.
- Commits use GitHub's private "noreply" email address, so your real address is not published in the history.
- GitHub's secret scanning and push protection are switched on, so a secret pushed by mistake is blocked.
- The chunk notes are public too. Older process notes are still in the git history, so what to do about them is decided before the repository goes public.

### Chunk 1 - First API slice, tests and the quality guards

- **Goal:** one real endpoint built the way every later one will be, with the automated guards running on every push.
- **You learn:** controllers, services, dependency injection, records, JUnit 5, the test pyramid, continuous integration.
- **Course topics:** Spring MVC, exception handling, SOLID (single responsibility, dependency inversion).
- **Pattern:** Singleton, through how Spring manages beans.
- **You:** break each guard on purpose, locally and on GitHub, and see what stops it.
- **AI:** writes the application code. Also sets up the guards and the pipeline, because the split changed (L26) after they were built.
- **Verify:** `./mvnw verify` is green. You break a rule on purpose and watch the right guard fail.
- **Done when:** a push with a failing test or a broken architecture rule is rejected automatically.

### Chunk 2 - Database and migrations

- **Goal:** PostgreSQL in Docker, the first tables, and data saved and read back.
- **You learn:** Docker Compose, migration scripts, JPA entities, repositories, indexes, testing against a real database.
- **Course topics:** Spring Data JPA, UUIDs, SQL vs NoSQL, unique IDs, schema design as in LLD 3.
- **Patterns:** Repository, Builder (for test data).
- **You:** write the Compose file, the database part of the build and the settings, and the first migration.
- **AI:** writes the entities, repositories and their tests, the sample row, the database diagram and the decision record on PostgreSQL.
- **Verify:** you open the database, see the tables, and see a row the app wrote.
- **Done when:** the app starts from an empty database and creates its own tables.

Planned tables.
Changed on 22 Dec 2026: this chunk creates only `app_user` and `plan`, and each other table is added by the chunk that first uses it:

| Table | Holds |
|---|---|
| `app_user` | one row per signed-in person, with their settings |
| `plan` | a user's plan: title, theme, and the highest stage reached |
| `track` | one to three parallel tracks of a plan, each with its name and minutes per day |
| `stage` | ordered stages of a plan, each with its title |
| `task` | ordered tasks, each in one stage and one track: title, minutes, optional link, archived flag |
| `task_completion` | which task was finished on which date |
| `day_entry` | a free log or a side quest for a date |

Stars are not a table.
A day has a star if it has a task completion or a day entry.

### Chunk 3 - Deploy the skeleton early

- **Goal:** the nearly empty app running on the internet for free, with its database.
- **You learn:** Dockerfiles, container images, environment variables and secrets, how a sleeping service wakes, reading production logs.
- **Course topics:** Docker, cloud deployment basics.
- **You:** create the Neon database and the Render service, enter the secrets.
- **AI:** writes the Dockerfile, makes the app ready for the host, measures the wake-up time, and walks you through each step.
- **Verify:** you open the public address on your phone. We measure the wait after the app has been idle.
- **Done when:** the app answers at a public address, nothing has been paid, and we have a real number for the wake-up wait.

Changed on 26 Dec 2026: Render replaces Google Cloud Run, because nothing may be spent until the app is complete (L14).
The host is looked at again when the app is finished and used every day.

### Chunk 4 - Sign-in and who may do what

- **Goal:** "Sign in with Google", a session that survives restarts, and data that belongs to one user.
- **You learn:** Spring Security's filter chain, OAuth2 login, sessions and cookies, CSRF protection, testing secured endpoints.
- **Course topics:** auth vs authorization, OAuth2, JWT (reading and verifying Google's token), stateless servers.
- **Patterns:** Adapter (Google's user becomes ours), proxy (how security wraps our methods).
- **You:** create the Google sign-in client. Draw the sign-in flow in your own words. Decode a real identity token and label its parts.
- **AI:** writes the security configuration, the tests proving user A cannot read user B's data, and the decision record on sessions vs our own JWTs.
- **Verify:** you sign in on two browsers as two people and see separate data.
- **Done when:** every endpoint except the landing page refuses an anonymous caller.

### Chunk 5 - dropped

Dropped on 27 Dec 2026.
It was the plan file format and a generic prompt for the user's own AI tool.
Plans are now built inside the app (L5), so nobody handles a file.
The shape of a plan is settled in chunk 6.

### Chunk 5A - First call to a model

- **Goal:** type a goal on the page and get the names of seven stages for it, written by a model and checked by our code.
- **You learn:** what a model call is on the wire: messages, the system prompt, tokens, the context limit, temperature and structured output. Also keeping a key secret, time-outs and retries, and recording what each call used.
- **Course topics:** calling third-party APIs, exception handling.
- **Pattern:** Adapter (our interface on one side, the provider's API on the other).
- **You:** write all of it (L27).
- **AI, as your mentor:** teaches the concepts, gives a reading list with links checked that day, sets the work as small steps, and reviews what you write.
- **Verify:** the tests pass with a fake model and no network. One real call returns seven stage names, and its record shows the tokens and the time.
- **Done when:** with AI switched off, or the provider down, the app still starts and every non-AI feature still works.

Rules for this chunk:

- One interface of our own (P11). Only one package knows the provider's field names.
- The first call is written by hand with `RestClient`, and then compared with Spring AI (P12). Spring AI 2.1 needs Spring Boot 4.2 and Java 17, which is what we have.
- Every call leaves one row in the database: model, tokens, time, how it ended, the provider's request id and the prompt version. The user's goal and the key are never in it.
- A daily limit for the whole app is counted from those rows. A count kept in memory would be lost each time the free host puts the app to sleep.
- AI is off unless a setting turns it on, so a missing key never stops the app.

The key is yours to create.
It lives in your local secrets file and on the host, never in chat and never in the repository.

### Chunk 6 - A plan the app can hold

- **Goal:** the app can check, save and show a full plan with its tracks, stages and tasks. There is no AI in this chunk.
- **You learn:** why the rules must exist in code before a model fills them. Validating untrusted input, transactions, and error messages that name the place and the fix.
- **Course topics:** exception handling, transactions, open-closed principle.
- **Patterns:** a chain of rule objects (validation), Facade (one "save a plan" use case).
- **You:** write all of it (L27): the migration, the plan's records, the rules, the use case and a simple page that shows a plan.
- **AI:** draws the class diagram with you, reviews, and records each pattern in `docs/patterns.md`.
- **Verify:** a good sample plan is saved and shown. Each bad sample is refused with a message naming the place and the fix.
- **Done when:** adding a new rule means adding one class and changing no existing one.

The messages matter twice: a person reads them, and in chunk 6A the model gets them back as repair instructions.

Draft shape of a plan, to be settled in this chunk:

```json
{
  "title": "Backend interview preparation",
  "tracks": [
    { "name": "DSA", "minutesPerDay": 90 },
    { "name": "Course", "minutesPerDay": 60 }
  ],
  "stages": [
    {
      "title": "Foundations",
      "tasks": [
        { "track": "DSA", "title": "Two pointers 1-3", "minutes": 45, "link": "https://example.com/two-pointers" },
        { "track": "Course", "title": "Singleton lecture", "minutes": 60 }
      ]
    }
  ]
}
```

The example shows one stage to stay short.
A real plan has as many stages as its theme's storyline: seven for the star's life, a different number for another story.
The shape itself sets no fixed number, only a sensible lower and upper limit that is settled in this chunk.

Tracks:

- A plan has one, two or three tracks. Each has a name and its own minutes per day.
- Every task names its track. A plan with a single stream of work simply has one track.
- The order of a track's tasks is the order they appear in the plan.
- The shape stays two levels deep (stages, then tasks). Deeper nesting is where models make the most mistakes.

### Chunk 6A - The AI plan builder

- **Goal:** the user states a goal, answers a few questions, and gets a full plan to preview and save.
- **You learn:** writing a prompt as an interface, chaining prompts (the stage outline first, then the tasks of each stage), a validate-and-repair loop, and keeping prompt versions in files.
- **Patterns:** only what the code asks for. The rules and the use case from chunk 6 are reused, not copied.
- **You:** write all of it (L27). Before the first prompt, write five test goals and what must be true of each result.
- **AI, as your mentor:** teaches the concepts, gives a reading list with links checked that day, sets the work as small steps, and reviews what you write.
- **Verify:** each of the five goals gives a plan that passes every rule, has the chosen theme's number of stages and at most three tracks.
- **Done when:** nothing is saved without the user's confirmation, a plan that still breaks a rule after two repairs is never shown as finished, and the user's answers are kept for another try.

What the builder asks and does:

- The app knows the chosen theme, so it knows the number of stages (L17).
- It asks whether the user wants to name the stages or have them proposed. Named stages are kept, and the tasks are fitted into them.
- It asks for the tracks, up to three with minutes per day each, and whether the plan is for 30, 60 or 90 days.
- It asks the model for stages of roughly similar size, so the journey does not have one tiny stage and one huge one.
- The prompt carries the number of stages, not the theme's story. The same plan then works under any theme with that number.

### Chunk 6B - A plan builder to trust

- **Goal:** the builder shows its progress live, has a score for every prompt version, resists instructions hidden in pasted text, and stays inside the free limits.
- **You learn:** evals, live progress with server-sent events, prompt injection, quotas, and swapping a provider.
- **Pattern:** Adapter again. A second provider behind the same interface shows whether the interface was right.
- **You:** write all of it (L27).
- **AI, as your mentor:** teaches the concepts, gives a reading list with links checked that day, sets the work as small steps, and reviews what you write.
- **Verify:** the eval run scores Groq and Gemini on the same goals, and the better one becomes the first choice. Pasted material that contains an instruction does not change what the builder does. At the daily limit the user gets a gentle message.
- **Done when:** every prompt version in use has a recorded eval score, and no score is lower than the one it replaced.

Good to know before this chunk:

- The free limits are too small to run the evals on every push. They are run by hand on the laptop, and the scores are saved beside the prompt.
- Groq cannot stream a reply that must fit a schema (checked 27 Dec 2026). Progress is therefore shown stage by stage, as each call of the chain finishes.
- The second provider also takes over when the first is down or its daily limit is used up.

### Chunk 7 - The engine: today's work

- **Goal:** plain Java code that answers "what should this person do today?".
- **You learn:** modelling a domain, pure functions, test-first development, edge cases with dates and time zones.
- **Course topics:** the LLD 3 approach, run as a machine-coding round: requirements, then classes, then code.
- **Patterns:** Builder (test plans). Others only if the code asks for them.
- **You:** this is the chunk to write mostly yourself. I give the rules and test cases; you write the code; I review.
- **AI:** writes the test list with you, reviews against SOLID, and suggests simplifications.
- **Verify:** the tests read like the product rules and all pass.
- **Done when:** the engine handles a fresh plan, a half-done day, a week away, a three-track plan with one track already finished, and a finished plan, with no Spring import anywhere in it.

Rules to start from:

- Each track is its own queue. Today's work is, for each track, its next unfinished tasks in order, up to that track's minutes per day.
- A track may run ahead of the others. Nothing holds it back at a stage boundary.
- What happens to a finished track's daily time is a design question for you in this chunk's brief.
- Unfinished work from earlier days is simply first in line, shown in a neutral style.
- A day with nothing done is just blank. Nothing is recorded against it.
- "To go" is a gentle number, for example "about 12 more days of work to stardust".

### Chunk 8 - Today screen and ticking tasks

- **Goal:** the first real screen: today's tasks with tick boxes that save.
- **You learn:** REST design for a small action, `fetch` and ES modules in plain JavaScript, building page elements safely.
- **Course topics:** fetch types and the N+1 queries trap, concurrent updates with version checks, idempotent requests.
- **Pattern:** Facade (the "get today" and "tick a task" use cases).
- **You:** design the tick endpoint (address, method, reply) before I show mine. Find the N+1 problem in the query log yourself.
- **AI:** writes the HTML, CSS and JavaScript modules in the v4 mockup's style, and the test for two devices ticking at once.
- **Verify:** you tick tasks on your phone, reload, and they are still ticked.
- **Done when:** loading Today runs a fixed, small number of queries, and user text can never run as code in the page.

### Chunk 9 - Stars and the calendar

- **Goal:** the month calendar with a star on every day you showed up.
- **You learn:** queries that group by date, time zones done properly, compact replies for a calendar.
- **Course topics:** JPA queries, indexes.
- **You:** write the query that returns the star days for a month, and check its plan uses the index.
- **AI:** writes the calendar screen and the day-detail pop-up.
- **Verify:** tick a task today and see the star appear. Days without work are simply empty.
- **Done when:** a day counts as "today" by the user's own clock, not the server's.

### Chunk 10 - Themes, the journey and events

- **Goal:** the star's life journey that moves forward as work gets done.
- **You learn:** loading and validating files at startup, keeping content separate from code, in-process events.
- **Course topics:** caching, messaging concepts (with the decision record on why not Kafka).
- **Patterns:** Flyweight (shared themes), Registry (theme lookup), Strategy (how progress is measured), Observer (task finished leads to log unlocked and stage reached).
- **You:** create the first theme file from the handoff content. Write the stage calculation and one event listener.
- **AI:** writes the theme loader, the journey calculation, the event wiring and the journey screen.
- **Verify:** finish tasks and watch the marker move along the route and a new log unlock.
- **Done when:** adding a second theme with a different number of stages needs only a new folder with one theme file and its pictures, and no code change. A test theme with a different number proves it.

Journey rule: position equals minutes of finished work divided by total minutes of the plan.
A 30-day plan with 10 days of work left sits two thirds of the way along, however many calendar days have passed.

Stage rules (decision L17):

- One measure only: the journey position above. The current stage is read from that position.
- The plan's own stages set where each stage begins and ends. A stage holding 20% of the plan's minutes takes 20% of the route.
- Each theme's storyline sets its own number of stages. The theme file states them, and no code assumes seven.
- A plan built for a theme has that theme's number of stages, so they pair up one to one. The screen shows both names, for example "Protostar - Foundations".
- Changing to a theme with a different number of stages is a normal thing to do, and it works at once: the new theme's stages take equal shares of the route, and the user's own stages appear as small flags along it. Nothing is refused and no progress moves backwards.
- The app then offers, gently and only once, to regroup the plan for the new story, through the rework assistant of chunk 12A. Tasks keep their identity, so every tick and star stays.
- A stage once reached is never taken back, even if a rework moves the boundaries. The highest stage reached is stored.
- Log-only mode has no plan stages, so the theme's stages take equal shares of the 30, 60 or 90 stars.
- With several tracks, one track running ahead simply adds to the minutes done. There is still one position and one stage.

### Chunk 11 - Side quests and log-only mode

- **Goal:** log work that was not in the plan, and let someone use the app with no plan at all.
- **You learn:** extending a model without bending it, backfilling past dates.
- **Course topics:** inheritance in JPA, compared honestly against a simple type column.
- **Pattern:** Strategy (log-only mode measures the journey in stars, not minutes).
- **You:** write the day-entry endpoints with tests. Argue for one of the two mappings before I give my view.
- **AI:** writes the "log a side quest" and "tap a day to log" screens, and the side-discovery cards.
- **Verify:** log a side quest and see the violet dot on the day and a new discovery in the codex.
- **Done when:** a user with no plan can pick 30, 60 or 90 stars as their journey and advance one step per star.

### Chunk 11A - The quick log

- **Goal:** the user types one line, such as "2 hours graphs, one mock interview", and the app turns it into log entries with minutes and a track or side quest. The user confirms before anything is saved.
- **You learn:** extraction and classification, choosing a small fast model for a small job, checking how sure the model is, and falling back to the manual form.
- **You:** write the example set (sentences and the entries they should become), the prompt, the code that reads the model's reply with its tests, and the endpoint.
- **AI, as your mentor:** teaches the concepts first, gives a reading list with links checked that day, sets the work as small steps, and reviews what you write with questions and hints. It writes code here only if you ask.
- **Verify:** the example set passes. A line the model cannot place opens the manual form with what it did understand filled in.
- **Done when:** nothing is saved without the user's confirmation, and with AI off the manual form is all the user sees.

### Chunk 12 - Reworking a plan

Changed on 27 Dec 2026: with the plan file gone (L5), there is no export and no re-import.
What stays is the core: changes as objects, a preview, an undo, and finished work that is never lost.
The text below is from before that decision and is scoped again when we reach it.

- **Goal:** export the plan, change it with an AI tool, bring it back, and lose nothing. This also covers regrouping a plan into a new theme's stages.
- **You learn:** matching old and new records, previewing before changing data, undo.
- **Course topics:** transactions, data integrity.
- **Patterns:** Command (each change is an object that can be previewed and applied), Memento (undo).
- **You:** write down, before the brief, everything that could go wrong when an AI rewrites a file. Write one command class.
- **AI:** draws the class diagram, writes the export, the comparison step and the preview screen.
- **Verify:** re-import a changed plan. The preview lists added, changed and removed tasks, and every earlier star is still there.
- **Done when:** a finished task can never be deleted by an import, only archived, and a stage already reached is still shown as reached.

### Chunk 12A - The rework assistant

- **Goal:** the user says what changed, such as "I lost two weeks, refit the DSA track", or switches to a theme with a different number of stages. The model proposes a list of changes. The user sees the same preview as in chunk 12 and applies or discards it.
- **You learn:** tool calling, designing tools for a model, a bounded agent loop with a step limit, and human approval before any change.
- **Pattern:** Command, reused from chunk 12. The model's proposals are turned into the same command objects.
- **You:** design the tool list: each tool's name, its inputs, and what it may read. Write the tool adapters, the prompts, and the loop with its step limit and stop rule, with tests.
- **AI, as your mentor:** teaches the concepts first, gives a reading list with links checked that day, sets the work as small steps, and reviews what you write with questions and hints. It writes code here only if you ask.
- **Verify:** a set of rework requests each produces a valid preview. A request that tries to delete finished work is turned into an archive or refused.
- **Done when:** every change from the assistant goes through the same commands, preview and undo as every other change to a plan, and the model has no way to write to the database.

This is also how chunk 10's "regroup for the new story" offer is carried out.

### Chunk 13 - Animations

- **Goal:** the small moments: a star appearing, a stage completing (the milestone moment), the space background gently alive.
- **You learn:** CSS transitions and keyframes, animating SVG, the browser's built-in animation API, respecting the "reduce motion" setting, and how to judge a dependency before adding it.
- **You:** pick which three moments matter most and describe how each should feel. Build one of them twice, once in plain CSS and once with the library, and decide which code you would rather maintain.
- **AI:** writes each animation as a small separate module.
- **Verify:** it runs smoothly on your phone and stays calm when "reduce motion" is on.
- **Done when:** the page still loads fast and the animation budget below is met.

Animation library rules:

- **CSS first.** Simple moments (a fade, a glow, a gentle drift in the background) stay in CSS, which costs nothing to download.
- **One library at most**, used only where CSS gets awkward: several steps in sequence, such as a star being created.
- **First candidate: Motion's small `animate` function.** Its own documentation puts it at about 2.5 to 3.3 kB, and it runs on the browser's built-in animation API, so the browser does the heavy work.
- **Fallback: Anime.js version 4.** MIT licence and split into small modules, for the case where we need richer timelines. I found no official size figure, so we measure it before choosing.
- **Not chosen: GSAP.** It is free now, but it is about 27 kB at minimum and its licence is a custom one, not an open-source one.
- **No particle library for the space background.** A few lines of CSS or canvas are enough, and particle libraries are far heavier than everything above.
- **Served from our own app,** as one file copied into the project at a fixed version. No outside network request at runtime, which also keeps the security headers in chunk 14 simple.
- **Budget:** the library plus all our own animation code stays under 15 kB compressed. We measure it in this chunk.
- **Wrapped.** Our code calls the library through one small module of our own (the Adapter pattern again), so the library can be swapped or removed without touching the screens.
- The exact file to copy is confirmed in this chunk's brief, because the project has no build step and the file we copy is the file every user downloads.

### Chunk 14 - Hardening and launch

- **Goal:** safe to share with other people.
- **You learn:** security headers, health checks, readable logs, metrics, backups, a privacy notice, deleting an account.
- **Course topics:** rate limiter, caching of static files, authorization with an admin role.
- **Patterns:** Decorator and proxy (how caching and security wrap our methods).
- **You:** write a token-bucket rate limiter yourself, with tests. Write the privacy notice from my outline.
- **AI:** adds the protections, the admin-only status endpoint, and a short runbook for when the app is down.
- **Verify:** we run through a launch checklist together.
- **Done when:** a stranger can sign in, build a plan, tick a task and delete their account.
- **Check first:** the model providers' terms for an app with other users. Google's free tier may not be used for users in the EEA, Switzerland or the United Kingdom, and asks that no personal information is sent (checked 27 Dec 2026).

### Chunk 15 - Bring your own tracker in

- **Goal:** you become the first real user, with your full history.
- **You learn:** one-off data migration, verified carefully.
- **You:** check every past cross, tick and side quest against the handoff after the import.
- **AI:** writes a one-off import of your plan and your history.
- **Verify:** every date in section 4.2 of the handoff shows its star, and the portfolio days show their side quest.
- **Done when:** nothing from the old tracker is missing and you switch over.

### Chunk 16 (optional) - "Sky today": calling an outside service

- **Goal:** a small card showing a real astronomy item of the day from a public space-agency service.
- **You learn:** calling a third-party API with `RestClient`, time-outs, a fallback when it is down, caching the answer for a day.
- **Course topics:** calling third-party APIs, exception handling, caching.
- **Pattern:** Adapter (their reply becomes our own small object), so the provider can be swapped.
- **Why optional:** the product works without it. It fits the theme and covers a capstone topic nothing else in the product needs.
- **Check first:** the usage terms and image rights of the service.

### Chunk 17 - Token access for a second client

- **Goal:** let a non-browser client use the API with bearer tokens. The first such client is the user's own AI tool, through the MCP server of chunk 18.
- **You learn:** issuing and validating JWTs, token lifetimes and refresh, a resource server in Spring Security, and how a user grants and takes back access.
- **Course topics:** JWT generation and validation, the `UserAuthService` idea from your capstone.
- **No longer optional** since 15 Dec 2026, because chunk 18 needs it.
- **Checked in the brief:** what sign-in the MCP standard currently expects from a server.

### Chunk 18 - An MCP server for the tracker

- **Goal:** a user's own AI tool can read today's tasks, tick one, log a side quest, and send a finished plan straight to the app, with no copy and paste.
- **You learn:** the Model Context Protocol, which is the standard way AI tools call outside systems. Designing an API whose caller is an AI. Keeping each tool narrow and safe.
- **You:** design the tool list and decide which tools may change data. Write the server wiring and the tools, with tests.
- **AI, as your mentor:** teaches the concepts first, gives a reading list with links checked that day, sets the work as small steps, and reviews what you write with questions and hints. It writes code here only if you ask.
- **Verify:** from an AI chat tool, ask "what is on my plan today?" and "tick the first one", then see the tick in the app.
- **Done when:** a tool can do nothing the signed-in user could not do in the app, and a plan sent this way goes through the same validation and preview as one built in the app.
- **No longer optional** since 15 Dec 2026 (L21). It costs you nothing in model calls, because the user's own AI does the thinking.

### Chunk 19 (for your learning) - A coach chatbot

- **Goal:** a chat inside the app that talks with the user about their plan and progress.
- **Why it is here:** you asked for it on 15 Dec 2026 for your own learning, not as a product requirement (L22). It stays behind its own switch.
- **You learn:** multi-turn conversation, keeping and summarising a conversation's memory, a persona through the system prompt, streaming a chat, and safety for open-ended chat.
- **Rule it must keep:** show only true, positive things (L7). It reads the user's real numbers and never invents them.
- **You:** write it. This chunk is taught the same way as the other AI chunks (L23).
- **Scoped when we reach it.** If you want to learn search over embeddings (RAG), this is the one place it could be tried honestly, as an experiment compared against simply putting the history in the prompt.

### The workflow as its own project, after the product

The AI workflow is developed inside this repository and is used for every chunk.
Since 14 Dec 2026 a clean copy of its generic pieces is also kept in its own private GitHub repository, `xlr8`, and synced whenever one of them changes.
It is released as a public project only after the product is finished and you judge the workflow good enough.
`docs/workflow/WORKFLOW.md` section 7 has the detail.

| Stage | Result |
|---|---|
| Decision | You decide whether the workflow is worth publishing |
| Extract | The generic pieces move to their own repository as a plugin, with a README and an eval suite |
| Second-project test | The workflow is run on a small project in a different stack with no changes to the workflow itself |
| Release | Version 1.0 under the MIT licence, with this project's history as the worked example |

## 9. Tooling on this machine (checked 13 Dec 2026)

| Tool | Found | Needed for |
|---|---|---|
| Java | 17 (Amazon Corretto) | all chunks; Java 25 is used only inside the image and the pipeline |
| Git | 2.49 | all chunks |
| Docker | 29.4 | chunk 2 onward |
| Maven | not installed | not needed, the project carries its own wrapper |
| Git repository in this folder | not yet | chunk 0 |

## 10. Risks I am watching

| Risk | Where it gets settled |
|---|---|
| The app takes too long to wake on free hosting. | Chunk 3, by measuring. |
| A model's plan is cut off or slightly wrong. | Chunk 6 (the rules) and chunk 6A (validate and repair). |
| A rework damages someone's progress. | Chunk 12, and by design from chunk 2. |
| Patterns get added for show and make the code harder to read. | The rule in section 5: the problem must appear first, and each pattern is justified in `docs/patterns.md`. |
| Theme facts generated by AI may contain errors. | Your review when you create each theme. |
| Building the workflow distracts from building the product. | Workflow changes happen only in the Improve step, at most one per chunk. |
| Gates turn into reflex approvals. | Every gate needs something written or run, and small work takes the fast lane. |
| The front end grows messy without a framework. | Small modules from chunk 8, one per screen section. |
| Something private or secret lands in the public repository. | Chunk 0: the handoff file is ignored, a private commit email, and push protection. |
| Hosting leads to an unexpected bill. | Chunk 3: no card is given to any host until the app is complete (L14). |
| The AI builds stages of very unequal size, so the journey feels uneven. | Chunk 6A: the prompt asks for similar sizes. The preview shows a gentle note, and never refuses for this. |
| Three tracks make a plan harder for a model to get right. | Chunk 6A: a three-track goal is one of the five test goals. |
| AI calls run up a bill on a free tool. | No card is given to a model provider, so there is nothing to charge (L14). |
| A stranger, or a bug, uses up the day's free AI calls. | Chunk 5A: a daily limit for the whole app. Chunk 6B: a daily limit per user. |
| The provider is down or changes its free limits, and no plan can be built. | Chunk 6A: the user's answers are kept for another try. Chunk 6B: a second provider. |
| Text a user pastes carries hidden instructions for the model (prompt injection). | Chunk 6B: pasted text is treated as data, the reply passes the same rules, and a test proves an injected instruction changes nothing. |
| A model's reply is wrong or made up. | The model only proposes (L21). Validation, preview and the user's confirmation stand between every reply and the database. |
| People's goals are sent to a model provider. | Chunk 5A: the provider's data terms are read first. P14: a plain notice, and nothing sent until the user chooses an AI feature. |
| AI features push the core tracker later. | The AI chunks sit after the piece each one builds on, and the app works fully with AI off. |

## 11. Open questions for you

All answered on 13 Dec 2026: hosting with a card on file (L14), public repository (L15), up to three tracks (L16), stages set by each theme's storyline (L17), JSON plan file (L18), MIT licence (L19), optional chunks decided later (L20), and the workflow's name (L13).

Opened on 15 Dec 2026 by adding AI to the product:

1. **Confirm or change P11 to P14.**
2. **The order of the chunks.** Answered on 15 Dec 2026: the order stays as written (L24).

Design questions inside a chunk are asked in that chunk's brief.