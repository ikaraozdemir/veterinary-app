# Contributing

See the [README](README.md#getting-started) to set up the project and [Architecture](docs/architecture.md) for how the code is organized.

## Workflow

1. Pick an [issue](https://github.com/ikaraozdemir/veterinary-app/issues) or open one that says why the change is needed and when it is done.
2. Create a branch for that issue from an up-to-date `master`:

   ```bash
   git switch master
   git pull
   git switch -c 16-configurable-working-hours
   ```

3. Make the change and add tests for it.
4. Run `./mvnw clean test`.
5. Open a pull request to `master` and say how you checked the change.

Keep each pull request to one issue. Update the documentation in the same pull request if an endpoint, rule or setting changes. For an important technical decision, add a [decision record](docs/adr/README.md).

## Commit messages

Use [Conventional Commits](https://www.conventionalcommits.org) and refer to the issue on the last line:

```text
feat(exception): list validation errors per field

Explain why the change was made, if the title does not say it.

Part of #11
```

- Types in use: `feat`, `fix`, `refactor`, `test`, `docs`, `build`, `chore`
- `Part of #N` for intermediate commits, `Closes #N` for the one that completes the issue

## Code guidelines

- Put business rules in services, not in controllers.
- Accept and return DTOs, never entities.
- For an expected business error, throw a subclass of `BusinessException` with the right HTTP status.
- Never return database messages or stack traces to the client.

## Changing the database schema

Never edit a migration that has already been applied: Flyway compares checksums and the application will not start. Instead:

1. Add a new file to `src/main/resources/db/migration`, for example `V2__add_appointment_note.sql`.
2. Update the entity to match.
3. Start the application to check that the migration runs and that Hibernate accepts the schema.

## Personal data and secrets

- Use only made-up data in code, tests, seed files, screenshots and issues: `@example.com` addresses and `555` phone numbers.
- Never commit `.env`, passwords or database dumps.
