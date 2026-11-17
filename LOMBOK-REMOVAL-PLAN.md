# Remove Lombok — execution plan

Goal: remove `org.projectlombok:lombok` from the codebase entirely, replacing its generated
code with plain Java. Feasible and mostly mechanical — no hard Lombok features are used
(no `@Data`, no Lombok `@Value`, no `@With`, no `@SneakyThrows`). NB: most `@Value` in the
code is **Spring's** `@Value("${...}")` — leave those alone.

## Scope (regenerate exact file lists at execution time)
- `@RequiredArgsConstructor` — ~118 files. `grep -rln "import lombok.RequiredArgsConstructor;" src`
- `@Slf4j` — 7 files. `grep -rln "import lombok.extern.slf4j.Slf4j;" src`
- Class-level generation — **5 files** (do these by hand, first):
  - `src/.../security/data/KeycloakUser.java` — `@Getter @Setter @ToString @EqualsAndHashCode` (fiddliest: mutable OidcUser impl; hand-write equals/hashCode/toString + get/set)
  - `src/.../adapter/in/views/debug/model/AuthDebugInfo.java` — `@Getter @Builder`
  - `src/.../domain/model/Result.java` — `@Getter @AllArgsConstructor`
  - `src/.../domain/exception/DomainException.java` — `@Getter`
  - `src/.../domain/exception/ErrorCode.java` — `@Getter`

## Conversion rules
- **`@RequiredArgsConstructor`** → explicit constructor taking **every `final` field** (and any
  `@NonNull` field) in **declaration order**, body `this.x = x;`. Remove the import + annotation.
  Spring `@Value`/non-final fields are NOT constructor params. Most of these are `@Service`/
  use-case impls doing constructor injection — one constructor each.
- **`@Slf4j`** → add `private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(X.class);`
  (field name MUST stay `log`). Add the two imports; remove the Lombok import + annotation.
- **5 class-level files**: PRESERVE THE PUBLIC API so call sites don't change —
  - `@Getter`/`@Setter` → hand-written `getX()`/`setX()` (do NOT convert to records: records expose
    `x()` not `getX()`, which would break every caller).
  - `@AllArgsConstructor` → explicit all-args constructor.
  - `@Builder` (AuthDebugInfo) → hand-write a static `builder()` returning a builder with the same
    fluent setters + `build()`, matching the Lombok-generated API callers already use.
  - `@EqualsAndHashCode`/`@ToString` (KeycloakUser) → hand-write equals/hashCode/toString.
  - `Result` / `ErrorCode` / `DomainException`: keep as class/enum, add explicit getters.

## Safe order (critical)
1. Convert the **5 class-level files** by hand first (stabilises the public API).
2. Convert the **mechanical 125** (`@RequiredArgsConstructor` + `@Slf4j`). Lombok STAYS in the pom
   during this step, so converted and un-converted files coexist and compile.
3. Only AFTER all code is converted: remove Lombok from the build (see below).
4. `mvn -o clean compile test-compile`, then `mvn verify`.

## Build changes (do LAST, step 3)
- `pom.xml`: remove the `<dependency> org.projectlombok:lombok </dependency>`.
- Check `maven-compiler-plugin` for `<annotationProcessorPaths>` containing lombok → remove that
  entry (grep pom for `lombok`). Check `spring-boot-maven-plugin` `<excludes>` for a lombok exclude
  → remove.
- Grep the whole pom for `lombok` afterwards to confirm none remains.

## Execution strategy (sub-agents)
- Orchestrator does the 5 class-level files + the final pom change itself (judgement).
- Fan out sub-agents for the mechanical 125, in batches of ~15-20 files each. Each sub-agent:
  converts its files per the rules above, then runs `mvn -o compile test-compile` and reports
  any failure. Keep Lombok in the pom until every batch is done.
- Idempotent/resumable: a converted file no longer imports lombok, so re-running grep gives the
  remaining work.

## Gotcha (seen this session — write it into any sub-agent prompt)
A single bad annotation aborts the javac annotation-processing round, so Lombok stops generating
and you get a FLOOD of misleading `cannot find symbol` errors across unrelated files. Fix the
FIRST real compile error and the cascade vanishes — do not chase the cascade. (See memory
`lombok-annotation-error-cascade`.)

## Acceptance
- `grep -rln "import lombok" src` → 0 files.
- `grep -i lombok pom.xml` → nothing.
- `mvn -o clean verify` → BUILD SUCCESS, all tests pass.
- One (or a few) cohesive "Remove Lombok" commit(s); do not fold in the in-flight pom/frontend edits.
