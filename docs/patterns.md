# Design patterns used

A pattern is added only when the problem it solves has shown up in the code.

Each entry says:

- the problem that appeared;
- the pattern;
- where it lives in the code;
- what the code would look like without it.

## Repository

- **Problem:** the rest of the app needs "the plans of this user", not SQL and connections.
- **Pattern:** an interface that answers in terms of plans and hides how they are stored. Spring Data writes the class behind it at startup.
- **Where:** `PlanRepository` and `AppUserRepository`, in `adapters/database`.
- **Without it:** every use case would hold its own SQL and turn rows into objects itself.
