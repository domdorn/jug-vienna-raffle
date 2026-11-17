# Event data curation — work queue

Goal: every event has structured talks (title, abstract, order), speakers with per-talk
bios, and resources (slides/code/video) matching the community README; the free-text event
description is cleaned so the now-structured abstracts and "About the speaker" bios are
removed from it. Driven by a JSON curation API + a `curate-event` skill run by sub-agents.
The Spring Shell commands stay for manual/interactive tweaks.

## DONE
- Per-talk speaker bio feature: `talk_speaker_bio` table (V21), port, use cases, shell
  commands (`talk-set-speaker-bio`, `talk-speaker-bios`), `@file` support.
- `event-show` / `talk-show` / `speaker-show` read commands.
- Resource backfill: all 78 README videos attached; slides/code verified; no dupes/bogus.
- Split into talks (shell): events 84, 83, 81, 85, 88, 87, 86, 89, 64, 58 (10 events),
  with speakers, resources, and per-talk bios.
- **Wire per-talk bio into the public event view** (`DisplayEventDetailUseCaseImpl` uses the
  per-talk override, falling back to the default bio).
- **JSON curation API**: `POST /api/curation/events/{id}` — idempotent full-event apply
  (cleaned description + talks[title, abstract, order, speakers[name/handles/socials/bio],
  resources]). Gated by `curation` profile + `X-Curation-Key`. Verified live on event 85
  (idempotent: 2 talks stayed 2; prose cleaned; 4 bios kept).
- **`curate-event` skill** (`.claude/skills/curate-event/SKILL.md`): per-event procedure,
  JSON schema, extraction/cleanup/matching conventions for sub-agents.

- **Curation API enriches existing speakers' missing socials** (not only on create).
- **Sub-agent sweep over ALL 96 events with talks — DONE.** Via the skill + API: prose
  cleaned, per-talk bios set where the prose had them (140 bios), resources matched to the
  README, speaker socials enriched. Verified: 0 duplicate talks; 182/183 talks have a
  speaker (the 1 without is event 58's unassigned OAuth workshop).

## Resolved by the user
- **Event 3 / talk 31** "API First revisited" — speaker corrected to **Lukas Berger** (#123;
  user confirmed from the video it is not Damjan's voice). His per-talk bio text was lost when
  the prose was cleaned (it had been mis-attributed), so Lukas Berger has no bio yet —
  re-source from the meetup page if wanted.
- **Event 38** "API on the leash" — speaker renamed to **Lukáš Krejčí** (user confirmed).

## Needs a human decision (flagged by the sweep, not guessed)
- **Event 58** OAuth workshop — no speaker named in the prose; talk left unassigned.
- **Event 4** "Claudiu" first-name-only co-speaker; orphaned "ING-DiBa Team" speaker row.
- **Event 46** "Case Study: Spring Framework at Craftwork" has placeholder "Craftwork Team".
- **Event 80** "(Copy)" duplicate of event 10 — should be DELETED (not curated).
- Several talks: README/prose have a fuller title than the DB; kept the DB title to stay
  idempotent (renames need care to avoid duplicating). Marco Sussitz's README handle is
  `ReneThu` (consistent across events, likely correct but worth a glance).

## TODO (optional follow-ups)
- Decide whether to support ARTICLE/TUTORIAL/DOCS/BLOG resource types (several talks have
  such links the API currently skips).
- Commit the 2 pom.xml deps (spring-shell-starter, spring-boot-starter-flyway) with the upgrade.
- Review items flagged earlier: event 58 workshop speaker (unassigned), event 80 duplicate
  "(Copy)" (likely delete), talk 31 speaker (README: Lukas Berger vs DB: Damjan Gjurovski).

## Idempotency rules for the API
- Talk: match by (eventId, title) → update else create.
- Speaker: match by name → reuse (fill missing socials) else create.
- Resources: replace the talk's set with the payload set (by url).
- Per-talk bio: upsert per (talk, speaker); blank clears.
