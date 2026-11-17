# Spring Shell for data curation — investigation & decision

Context for a possible talk: *"Driving a Vaadin + Spring Boot app from the command line to do
event-sourced data cleanup."* This file records the reasoning, the investigation, and the
gotchas found — not just the final answer.

## The problem

The Java Vienna portal holds events, talks, speakers and talk resources (slides / code / video).
Two data jobs are pending:

1. **Enrich** talks with slides, videos, source-repo links and speaker social profiles, pulled
   from the community README
   (`https://raw.githubusercontent.com/JavaVienna/.github/refs/heads/main/profile/README.md`).
2. **Split** the free-text prose description of each event into distinct `TalkRecord`s.

Question: what is the best way to *do* this work — a CLI (Spring Shell) or an MCP server?

## The one constraint that shapes everything: event sourcing

Every write in this app publishes a domain event for audit
(`DomainEventService`, table `domain_events`, migration `V15_0__create_domain_events_table.sql`).
State is meant to be reproducible from the event log.

Consequence: **bulk `INSERT`/`UPDATE` SQL is off the table.** It bypasses the event log and makes
state unreproducible. The repo-root `import_speakers_and_talks.sql` is exactly the pattern to retire.

The good news — the write paths already exist as use cases, so any transport just has to call them:

| Job | Existing use case(s) |
|-----|----------------------|
| Create / edit talks | `CreateTalkUseCase`, `UpdateTalkUseCase`, `ReorderTalksUseCase` |
| Link speakers to talks | `AssignSpeakersToTalkUseCase` |
| Create / edit speakers | `CreateSpeakerUseCase`, `UpdateSpeakerUseCase` |
| Event drafts | `SaveEventDraftUseCase` |
| Talk resources | `TalkResourceRecord` (enum `ResourceType`: `SLIDES`, `CODE`, `VIDEO`) |

So the transport layer is the cheap part. The expensive part — reading prose and the README and
turning it into correct structured data — is model/judgment work that is identical no matter which
transport we pick.

One modelling gap surfaced: `ResourceType` has no `SOCIAL` value. Speaker social links belong on the
speaker, not on a talk resource — that is a small domain decision to make before the enrich job.

## The three transport options

| Option | What it is | Strength | Weakness |
|--------|-----------|----------|----------|
| **File-based import pipeline** | Commit a YAML/JSON file per event; an `ImportCurationUseCase` validates it and applies it through the existing use cases (dry-run first). | Reviewable diffs, versioned, re-runnable, trivially TDD-able. Minimum new code. | No interactive "poke at live state" loop. |
| **Spring Shell CLI** | A thin command layer (`@ShellComponent`) over the same use cases, run by a human by hand. | The human can trigger imports; scriptable; non-interactive command mode exits after one command. | New framework; must coexist with Vaadin's web context (see gotcha). |
| **MCP server** | Expose the same use cases as MCP tools the assistant calls directly. | Best for *ongoing, interactive, multi-session* curation with live-state queries. | Most infra to build/maintain; needs the app running as a tool server. |

All three sit on the **same use-case layer**, so they are not mutually exclusive — you can start with
one and add another later at near-zero extra cost.

## Investigation: does Spring Shell even work on Spring Boot 4?

This was the real risk. The app is on **Spring Boot 4.0.1 / Java 21 / Vaadin 25.0.3** — Boot 4 is new,
and Spring Shell tracks Boot's major version closely.

Checked Maven Central metadata for `org.springframework.shell:spring-shell-starter`:

```
... 3.4.0 3.4.1 3.4.2 3.4.3
4.0.0-M1 4.0.0-M2 4.0.0-RC1 4.0.0 4.0.1 4.0.2 4.0.3   (lastUpdated 2026-06-11)
```

- Spring Shell **3.4.x** → Boot 3.4 (would clash with Boot 4).
- Spring Shell **4.0.x** → the Boot 4.0 / Spring Framework 7 track. Latest **4.0.3**.

**Conclusion: Spring Shell 4.0.3 is the version to use.** Pin the exact transitive Boot version at
integration time (read it from `spring-shell-dependencies-4.0.3.pom`) rather than trusting the major
alignment blindly — a talk-worthy habit: *major-version alignment is a convention, not a guarantee.*

## Gotcha: Spring Shell inside a Vaadin web app

Vaadin needs a servlet web context. Spring Shell's default **interactive** mode runs a REPL on the
foreground thread after the context starts. If you just add the starter, every `spring-boot:run`
would boot the web server **and** drop into a shell — not what you want in production.

Handling (to validate when building):

- Keep the REPL **off by default**: `spring.shell.interactive.enabled=false`. Production start-up is
  then unchanged.
- Run imports in **non-interactive command mode** — pass the command as program arguments; Spring
  Shell runs it once and exits:
  `java -jar app.jar import-event events/2024-05.yaml`
- The web server still starts in that mode (wasteful but harmless). Trying to skip it with
  `spring.main.web-application-type=none` risks breaking Vaadin auto-configuration, which expects a
  servlet context — **test this before relying on it.** A dedicated `cli` profile that excludes
  Vaadin auto-config is the clean-but-more-work alternative.

## Decision

Direction chosen by the maintainer: **"you run it too"** — a Spring Shell front end so a human can
trigger imports by hand, over the same use cases.

Recommended build order (each step is independently useful and shares the use-case layer):

1. **Import use case + file format first.** `ImportCurationUseCase` reading a committed YAML/JSON
   file, idempotent, with a **dry-run** that prints the diff before writing. TDD with a fixture file
   → expected domain events. This is needed regardless of transport.
2. **Spring Shell 4.0.3 wrapper** over that use case: `import-event <file> [--dry-run]`,
   `list-events`, etc. Interactive REPL disabled by default; commands usable non-interactively.
3. **(Optional, later) MCP** over the *same* use cases, only if curation becomes continuous and
   interactive.

The data-extraction work (prose → talks, README → resources) is done by the model and emitted as the
reviewable import files — the transport just applies them through audited use cases.

## Talk angles worth keeping

- "The transport is cheap, the data is expensive" — why the use-case/event-sourcing layer made the
  CLI-vs-MCP question almost irrelevant.
- The Boot-4 / Spring-Shell version-alignment scare and how to verify it instead of assuming.
- Running a REPL framework inside a web UI framework — the coexistence gotcha and the
  non-interactive-command escape hatch.
- Event sourcing as a forcing function: it *forbids* the quick bulk-SQL fix and pushes you to a
  reproducible, auditable import.

---

## Implementation results & hard-won lessons

The approach chosen was **"you run it too"**: the shell is a headless command surface over the
*same* admin use cases the Vaadin UI calls — no markdown parser in the codebase. The assistant reads
the community README / event prose and drives the commands; the use cases do the writing. "Proper
domain events" turned out to mean **"go through the use-case write path, not bulk SQL"** — not "add
new event types". We added **no** new event sourcing.

### What was built (3 commits)

1. **Persist talk resources through `UpdateTalkUseCase`** — fixes a latent bug (below).
2. **Single-resource write path** — `TalkWritePort.addResource/removeResource` + JDBI impls +
   `AddTalkResourceUseCase` / `RemoveTalkResourceUseCase`.
3. **Spring Shell commands** (group "Data Curation"): `event-list`; `talk-list` / `talk-create` /
   `talk-assign-speakers` / `talk-add-resource` / `talk-remove-resource`; `speaker-list` /
   `speaker-create` / `speaker-set-socials`.

The `spring-shell-starter` dependency line in `pom.xml` is intentionally left **uncommitted** —
the tree held in-flight build edits (HikariCP→`spring-boot-starter-jdbc`, `vaadin-dev`) and commit
hygiene said not to fold those into these commits.

### Lesson 1 — Spring Shell 4.0 deleted the old annotation API

The whole web is full of `@ShellComponent` / `@ShellMethod` / `@ShellOption`
(`org.springframework.shell.standard.*`). **Spring Shell 4.0 removed that package.** The 4.0 model:

| Annotation | Package `org.springframework.shell.core.command.annotation` | Target |
|------------|-------------------------------------------------------------|--------|
| `@Command` | command declaration, attrs `name`/`alias`/`group`/`description`/`hidden`… | **METHOD only** |
| `@CommandGroup` | class-level grouping (`name`/`description`/`prefix`) | **TYPE only** |
| `@Option` | `longName`/`shortName`/`required`/`defaultValue` | parameter |
| `@Argument` | positional (`index`/`defaultValue`) | parameter |
| `@EnableCommand` | register command classes explicitly | type |

The trap: putting `@Command` on the **class** compiles-errors with *"annotation interface not
applicable to this kind of declaration"* — because `@Command` is `@Target(METHOD)`. Class-level
grouping is `@CommandGroup`. Verify annotation targets with `javap -v` on the jar instead of trusting
tutorials written for 3.x.

### Lesson 2 — a bad annotation makes Lombok "lose" hundreds of symbols

Fixing the class-level `@Command` error surfaced the scariest-looking moment: ~40 *unrelated*
`cannot find symbol` errors (missing `log`, builders, getters) across `ImageController`,
`MainLayout`, `KeycloakUser`, email adapters… It looked like the Boot 4 upgrade had broken the build.

Cause: **one invalid annotation aborts the javac annotation-processing round, so Lombok never runs**,
and every Lombok-generated member vanishes at once. The fix is to ignore the cascade and fix the
*first real* error — the build went straight back to green. Rule for the talk: *when a trivial change
triggers a flood of "cannot find symbol" on Lombok projects, suspect a single broken
annotation/processor, not a mass breakage.*

### Lesson 3 — `@Component` is enough; `@EnableCommand` is not needed

`@Command` is meta-annotated only with `@Reflective` (AOT hint), **not** `@Component`, so a command
class must be a Spring bean some other way. Two paths exist: explicit `@EnableCommand({…})`, or just
making the class a `@Component` — `CommandRegistry` scans context beans for `@Command` methods at
startup and `CommandFactoryBean` resolves the target **by type**, so constructor DI works. We use
`@Component` only. This is proven by `ShellCommandRegistrationTest`, which boots a tiny
`AnnotationConfigApplicationContext` (mocked use cases, **no database**) and asserts
`CommandRegistry.getCommandByName("talk-create")` etc. resolve — a fast, DB-free way to test shell
wiring.

### Lesson 4 — the resource editor bug (event-sourcing / use-case gap)

The Vaadin talk dialog had a resource editor, but `CreateTalkUseCase`/`UpdateTalkUseCase.Input`
carried **no** resources field — so slides/code/video typed into the dialog were silently dropped;
the only talk resources in the DB came from an old migration. A use-case layer can hide a
"write path that doesn't write". Commit 1 closed it and added a regression test.

### Lesson 5 — versions & coexistence (confirmed)

- **Spring Shell 4.0.3 works on Spring Boot 4.0.1 / Java 21** — resolved and compiled, no upgrade
  needed. (Shell major tracks Boot major: 4.0.x ↔ Boot 4.0.)
- REPL off by default (`spring.shell.interactive.enabled=false`); the `shell` profile turns it on.
  Vaadin's web server runs on its own threads while the shell owns the foreground, so both coexist in
  one curation session.

### How to run it

```bash
./start-postgres.sh   # the app needs its DB to boot
./shell.sh            # opens the interactive shell; then type: help
```

`shell.sh` runs `mvn spring-boot:run -Dspring-boot.run.fork=false -Dspring-boot.run.profiles=shell`.
Inside the shell (commands appear under "Data Curation"):

```
event-list
talk-list --event 42
talk-create --event 42 --title "Project Loom" --description "..."
talk-add-resource --talk 7 --type SLIDES --url https://... --title "Slides"
speaker-set-socials --id 3 --github someuser --linkedin https://...
quit            # leaves the shell; press Ctrl-C to stop the web server too
```

### Lesson 6 — getting a JLine shell to actually run in THIS app (the painful part)

Shipping the commands was easy; *launching* the interactive shell in a Vaadin + devtools +
Spring-Security app took several dead ends. All verified against the real app/DB:

| Attempt | Result |
|---------|--------|
| `mvn spring-boot:run -Dspring-boot.run.profiles=shell` | Shell says "Running in interactive mode" but **hangs** — the plugin **forks** a JVM with no controlling terminal, so JLine can't read input. *(This was the original broken instruction.)* |
| `java -jar target/*.jar --spring.profiles.active=shell` (dev jar) | Fails: `'vaadin-dev-server' not found` → Tomcat won't start. |
| Same with a `-Pproduction` jar | Still forced into Vaadin dev mode (devtools on the classpath) → Tomcat fails. |
| `-Dspring.main.web-application-type=none` | Fails: Vaadin's `SpringBootAutoConfiguration` requires a `WebApplicationContext`. |
| Exclude Vaadin autoconfig to drop the web server | Fails: the app's `SecurityConfiguration` depends on Vaadin's `SpringServlet` registration (`vaadinDefaultRequestCache` → `requestUtil` → `springServletRegistration`). The web stack is **not optional** here. |
| **`mvn spring-boot:run -Dspring-boot.run.fork=false -Dspring-boot.run.profiles=shell`** | **Works.** Unforked, the app runs in Maven's process and inherits the real TTY; the shell reads input, runs commands, `quit` exits. Tomcat also runs (and stays up after `quit`). |

Talk takeaway: **an interactive JLine shell needs a controlling terminal, and `spring-boot:run` forks
by default — `fork=false` is the single setting that makes or breaks it.** And when a web UI framework
(Vaadin) is wired into security, you cannot simply "turn off the web server" to get a lean CLI; the
shell has to ride along inside the full web app.

Non-interactive single command (scriptable; boots the whole app, prints, stays up — Ctrl-C to stop):
`mvn spring-boot:run -Dspring-boot.run.arguments="talk-list --event 42"`.
