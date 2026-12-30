# Design decisions

One short page per important decision, also called an architecture decision record.

Each page is named `NNNN-short-title.md`, numbered in order, and answers four questions:

1. **Situation:** what had to be decided, and why now.
2. **Options:** what could have been chosen.
3. **Choice:** what was chosen, and the reason.
4. **Cost:** what was given up.

A page is not rewritten when a decision changes.
A new page replaces it, and the old page links to the new one.

## Pages

- [0001 - Changes reach main only through a green pull request](0001-main-only-through-a-green-pull-request.md)
- [0002 - PostgreSQL, with tables changed only by migrations](0002-postgresql-and-migrations.md)
- [0003 - Free hosting on Render and Neon](0003-free-hosting-on-render-and-neon.md)
- [0004 - Sessions in the database, not our own tokens](0004-sessions-instead-of-own-tokens.md)
- [0005 - Our own client for the model, not Spring AI](0005-our-own-model-client-not-spring-ai.md)
