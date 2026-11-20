# Shell commands & HTTP endpoints

Reference for the operator-facing entry points of the portal: the Spring Shell
**data-curation CLI** and the **HTTP/REST endpoints**. Each is a thin adapter in
`adapter/in/{shell,rest}` over the existing use cases, so every write still goes through
the normal event-sourced write path (`DomainEventService`) — no raw SQL.

See also: `SPRING_SHELL_DATA_IMPORT.md` (why a CLI over an MCP server; Boot-4 gotchas),
`CURATION-PLAN.md` (the JSON curation API + `curate-event` skill), `docs/MCP_SERVER_SETUP.md`.

---

## 1. Spring Shell — data-curation CLI

- **Code:** `adapter/in/shell/{EventShellCommands,SpeakerShellCommands,TalkShellCommands}.java`
  (Spring Shell 4.0.3; commands grouped under `@CommandGroup("Data Curation")`).
- **Launch:** `./shell.sh` → `mvn spring-boot:run -Dspring-boot.run.fork=false -Dspring-boot.run.profiles=shell`.
  Requires PostgreSQL (`./start-postgres.sh`).
  - `fork=false` is **required**: a forked JVM has no controlling terminal, so the JLine
    REPL hangs with no prompt.
  - The REPL is **off by default** in a normal run (`spring.shell.interactive.enabled=false`
    in `application.properties`); the `shell` profile turns it on (`application-shell.properties`).
  - The Vaadin web server also starts (SecurityConfig needs the servlet context) and stays up
    after `quit` — press Ctrl-C to stop. UI at http://localhost:8080 during the session.
- **Inside the shell:** `help` lists commands; type a command with `--option value`.
- **Long/multi-line text args** (abstracts, bios): pass `@path` instead of the text and the
  value is read from that UTF-8 file (`ShellValues.resolve`), avoiding shell-quoting pain.
  e.g. `talk-create --event 42 --title "Loom" --description @/tmp/abstract.txt`

### Commands

| Command | Options (`*` = required) | Purpose |
|---|---|---|
| `event-list` | — | List all events (id, date, title), sorted by date |
| `event-show` | `--event*` | Show an event's metadata + full prose description |
| `speaker-list` | `--search` | List speakers, optional name/bio filter |
| `speaker-show` | `--id*` | Show one speaker: bio + social links |
| `speaker-create` | `--name*`, `--bio`, `--linkedin`, `--twitter`, `--github`, `--website` | Create a speaker |
| `speaker-rename` | `--id*`, `--name*` | Rename a speaker (keeps all other fields) |
| `speaker-set-socials` | `--id*`, `--linkedin`, `--twitter`, `--github`, `--website` | Set social links (omitted options keep current value) |
| `talk-list` | `--event*` | List an event's talks (id, order, title, speakers) |
| `talk-show` | `--talk*` | Show one talk: description, speaker ids, resources |
| `talk-create` | `--event*`, `--title*`, `--description` | Create a talk under an event |
| `talk-assign-speakers` | `--talk*`, `--speakers*` (comma-separated ids) | Assign speakers to a talk |
| `talk-add-resource` | `--talk*`, `--type*` (`SLIDES`\|`CODE`\|`VIDEO`), `--url*`, `--title` | Add a resource to a talk |
| `talk-remove-resource` | `--resource*` | Remove a talk resource by id |
| `talk-set-speaker-bio` | `--talk*`, `--speaker*`, `--bio` | Set a speaker's per-talk bio (omit `--bio` to clear → falls back to default bio) |
| `talk-speaker-bios` | `--talk*` | Show each speaker's effective bio for a talk |
| `localize-images` | `--scope` (`SPEAKERS`\|`COMPANIES`\|`BOTH`, default `BOTH`), `--dry-run`, `--include-linkedin`, `--limit` | Re-host external speaker photos / company logos (github.com avatars, secure.meetupstatic.com, …) into the local image store and link them. Idempotent (already-local images are skipped). LinkedIn (`media.licdn.com`) photos are **skipped by default** — PII + expiring URLs — fetched only with `--include-linkedin`. The external URLs must still resolve at fetch time. |

> `localize-images` exists so the public site can stop hot-linking third-party images (which leaks
> visitor IPs and rots when the external URL expires). It downloads each external image **once**, on
> the admin side, through the `ImageFetchPort` → `HttpImageFetchAdapter`, stores it via the normal
> image store, and links it through the audited `SetSpeakerPhotoUseCase` / `UpdateCompanyUseCase`
> write path (so a domain event is published). Example: `localize-images --dry-run` to preview, then
> `localize-images` to apply, `localize-images --include-linkedin` to also fetch LinkedIn photos.
>
> The fetch adapter **follows HTTP redirects** (`HttpClient.Redirect.NORMAL`) — GitHub avatar URLs
> (`https://github.com/<user>.png`) 302 to `avatars.githubusercontent.com`. The image store
> **accepts SVG** company logos (`image/svg+xml`): it stores the raw bytes, skips raster decoding,
> and reads the size from the `<svg>` tag (0x0 if absent). `GET /api/images/{uuid}` serves by the
> stored content-type, so SVGs render. See `IMAGE_UPLOAD_IMPROVEMENTS.md` for the rationale.

---

## 2. HTTP endpoints

### Image API — `/api/images` (always active)

- **Code:** `adapter/in/rest/ImageController.java`. Backs the admin image upload/crop feature.

| Method & path | Auth | Purpose |
|---|---|---|
| `POST /api/images` (multipart: `file`, `altText?`, `caption?`) | `ROLE_ADMIN` | Upload an image; returns `{uuid, url, width, height, size}` |
| `GET /api/images/{uuid}` | public | Serve the stored image bytes |
| `PATCH /api/images/{uuid}` (JSON `{altText, caption}`) | `ROLE_ADMIN` | Update image metadata |
| `DELETE /api/images/{uuid}` | `ROLE_ADMIN` | Delete an image |

### Curation API — `/api/curation` (dev-only, `curation` profile)

- **Code:** `adapter/in/rest/CurationController.java`, annotated `@Profile("curation")` — the
  bean only exists when the app runs with the `curation` profile, so it is **never exposed in a
  normal/production run**.
- **Auth:** header `X-Curation-Key` must match `curation.api-key` (default `local-curation-key`,
  override via the property/env). Wrong/missing key → `401`.
- Purpose: let the `curate-event` skill / sub-agents apply a full event curation in one
  idempotent POST (see `CURATION-PLAN.md`).

| Method & path | Body | Purpose |
|---|---|---|
| `POST /api/curation/events/{eventId}` | `{ description, talks: [TalkSpec] }` | Idempotent full-event apply: set description, split/update talks, speakers, bios, resources. Returns a text log |
| `POST /api/curation/speakers/{speakerId}/photo` | `{ url }` | Download the image at `url` (e.g. an expiring LinkedIn photo), store it in the app's own image store, link it as the speaker's profile photo |

Example:
```bash
curl -X POST http://localhost:8080/api/curation/events/85 \
  -H 'X-Curation-Key: local-curation-key' -H 'Content-Type: application/json' \
  -d '{"description":"...","talks":[ ... ]}'
```

> Note: the `// Use: curl -X POST .../api/data/init` comment in `Application.java` is stale —
> there is no `/api/data/init` endpoint; data is seeded via the shell/curation paths above.
