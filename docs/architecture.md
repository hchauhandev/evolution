# The shape of the system

```
Browser (plain HTML / CSS / JS)
        |
        |  JSON over HTTPS, session cookie
        v
Spring Boot app
  web          controllers, sign-in, request and reply objects, error handling
  application  use cases
  domain       plain Java: the rules of the product
  adapters     database (JPA), outside services
        |
        v
PostgreSQL (tables created by migration scripts)
```

## The rule for dependencies

`domain` knows nothing about Spring, the database or the web.
Everything else may depend on `domain`, never the other way round.
`ArchitectureTests` enforces this on every push, so it cannot quietly erode.

## Ideas that hold the design together

They also apply to the parts that are not built yet.

- **The plan says what, the app decides when.** A plan holds tracks, stages and tasks with minutes. The engine works out each day's work.
- **Progress is kept apart from the plan.** Finished tasks and day logs are their own records.
- **Two separate measures.** A star in the calendar means "you showed up that day". The position in the journey means "this share of the work is done".
- **The model proposes, the code decides.** Anything a language model produces is a draft. It passes our own checks, a preview and the person's confirmation, and the model never writes to the database.

## Strict where the logic is, light where it is not

The engine, the plan rules and the changes to a plan get the full treatment: pure domain code, patterns and heavy tests.
Simple read-and-save features stay simple, because extra layers around plain data access would add work and no safety.
