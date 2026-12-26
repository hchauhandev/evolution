# 0002 - PostgreSQL, with tables changed only by migrations

Decided 26 Dec 2026, in chunk 2.

## Situation

Plans and people must survive a restart, so the app needs a database.
The data is a fixed set of things that point to each other: a person owns plans, and a plan will hold stages and tasks.
Something also has to create the tables, the same way on every computer.

## Options

For the database:

1. PostgreSQL.
2. A document database such as MongoDB, with a whole plan in one document.
3. An in-memory database such as H2 for local work and tests, and PostgreSQL only when deployed.

For the tables:

1. Hibernate creates and changes them from the Java classes.
2. Numbered SQL files, run once each by Flyway.

## Choice

PostgreSQL 18 everywhere: locally, in tests and when deployed.
The database can then refuse bad data itself, such as a plan with no owner.
A task will be ticked one at a time, which suits rows better than one large document.
Using the same database in tests means a mistake shows up there and not after a deploy.

Flyway runs the SQL files in `src/main/resources/db/migration`.
Hibernate only checks at startup that the tables match the classes.
A change to a table is then a file that can be read and reviewed, and data that already exists is handled on purpose.

Ids are version 7 UUIDs.
They cannot be guessed by counting, and they start with the time, so new rows stay close together in the index.

## Cost

Docker must be running for the app and for `./mvnw verify`, and the check takes longer.
Every change to a table is written twice: in SQL and in the Java class.
A migration that has run cannot be edited; a mistake needs another migration.
A version 7 id shows when its row was made to anyone who sees the id.
