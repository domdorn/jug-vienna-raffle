# Repository Guidelines

## Project Structure & Module Organization
Backend code lives in `src/main/java/com/dominikdorn/javavienna/portal`, arranged by hexagonal layers (`adapter`, `application`, `domain`, `event`). Vaadin views and client assets stay in `src/main/frontend`; shared themes live in `frontend/themes`. Flyway migrations sit under `src/main/resources/db/migration`, with fixtures in `src/test/resources`. Use root scripts (`run-with-clean-db.sh`, `reset-database.sh`, `scripts/*.sh`) for database and deploy tasks, and review `docs/` before extending modules.

## Build, Test, and Development Commands
- `./mvnw clean verify` — compiles Java, validates Vaadin-generated assets, and runs the full unit-test suite.
- `./mvnw spring-boot:run` — starts the Spring Boot app on port 8080; start Postgres first with `docker-compose up -d postgres`.
- `./run-with-clean-db.sh` — wipes and recreates the local database, then boots the app with fresh seed data.
- `./01_package_production.sh` followed by `./02_build_docker.sh` — produces the production JAR and pushes the OCI image used by GitHub Actions.

## Coding Style & Naming Conventions
Target Java 17 with four-space indentation and Lombok where it reduces boilerplate. Keep ports and adapters in `adapter.in.*` and `adapter.out.*`; name services `*Service` or `*UseCase` for clarity. Favor immutable aggregates, constructor injection, and avoid field `@Autowired`. Frontend components in `src/main/frontend` keep PascalCase filenames with colocated styles; shared theme tokens belong in `frontend/themes/jug-vienna-raffle/`. Use English copy and kebab-case static asset names.

## Testing Guidelines
JUnit 5 and Testcontainers power the suite. Use `./mvnw test` for fast feedback and `./mvnw verify` before publishing to run integration tests. Name integration tests `*IntegrationTest`; temporarily skipped cases should keep the `.disabled` suffix plus a TODO. When adding database behaviour, update Flyway fixtures in `src/test/resources/db` and confirm they pass against a clean container.

## Commit & Pull Request Guidelines
Commits use short, imperative titles (see `git log`: “Add Sponsors...”, “Allow public access...”); add body details when touching multiple layers. PRs should describe the user-facing impact, list verification steps you ran, and reference related issues. Attach screenshots or GIFs for Vaadin UI changes and flag schema updates so reviewers can run migrations.

## Security & Configuration Tips
Copy `.env.example` into `.env` for local secrets and never commit the filled file. Keep Keycloak and Meetup credentials in your `.env` or direnv-managed shell, not in code. Review scripts in `scripts/` before executing in production and rotate GHCR tokens referenced in CI when deploy credentials change.
