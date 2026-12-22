# 0001 - Changes reach main only through a green pull request

Decided 22 Dec 2026, in chunk 1.

## Situation

The full check runs on GitHub after every push.
On its own that only marks a bad push red, after it has already arrived.

## Options

1. Push to `main` directly and watch the pipeline.
2. Protect `main`, but let administrators bypass it.
3. Protect `main` for everyone.

## Choice

Option 3.
The `verify` check must pass on a branch that is up to date with `main`.
No approving review is required, because one person works on the project.
Administrators are included, because the only developer is one.

## Cost

Every change, even to a document, needs a branch, a pull request and about a minute of waiting.
Renaming the job in `.github/workflows/verify.yml` means changing the protection rule too.
