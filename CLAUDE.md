# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands
- Run application: `mvn spring-boot:run`
- Run with production profile: `mvn -Pproduction spring-boot:run`
- Run single test: `mvn test -Dtest=TestClassName`
- Run specific test method: `mvn test -Dtest=TestClassName#methodName`
- Package application: `mvn package`
- Build Docker image: `./02_build_docker.sh`
- Run in Docker: `./03_run_docker.sh`
- Data-curation shell (Spring Shell): `./shell.sh`

## Operator entry points (shell & HTTP)
- The Spring Shell data-curation CLI and the HTTP/REST endpoints (Image API `/api/images`,
  always-on Admin Ops API `/api/admin`, dev-only Curation API `/api/curation`) are documented in
  `docs/SHELL_AND_HTTP_ENDPOINTS.md`.
  Consult/update it when adding or changing a shell command or endpoint.

## Code Style Guidelines
- Java version: 17
- Framework: Spring Boot with Vaadin
- Entity pattern: Extend AbstractEntity for JPA entities
- Tests: JUnit 5 with descriptive method names
- Imports: Organized by package, no wildcard imports
- Naming: CamelCase for classes, camelCase for methods/variables
- Error handling: Use appropriate exceptions with descriptive messages
- TypeScript/React used for frontend components
- Lombok annotations preferred for boilerplate reduction
- Repository pattern for data access

## Architecture Guidelines
- Follow hexagonal architecture (ports and adapters pattern)
- Domain models should be immutable Java records
- UI layer must not directly use JPA entities
- Use application services to coordinate between UI and domain
- Adapters should translate between JPA entities and domain records
- Only create UI-specific form records when requirements differ from domain models
- Database access uses JDBI (not Hibernate/JPA)
- All write operations should publish domain events for audit logging
- Use EventReplayService to recreate state from domain events in tests
- See EVENT_SOURCING.md for event sourcing implementation details

## Workflow Guidelines
- Regularly create commits for significant changes
- Each commit should represent a logical unit of work
- Include descriptive commit messages
- Do not mention claude in commit messages, comments in files or anywhere else
- Run tests (`mvn verify`) before committing to ensure code is working correctly
- run `mvn compile test-compile` before claiming your work is done. fix all compile errors
- run `mvn verify` before claiming your work is done. fix all failures/errors

## Database Migration Guidelines
- Never change a committed database migration
- Always ensure new database migrations have a higher version number than previous ones