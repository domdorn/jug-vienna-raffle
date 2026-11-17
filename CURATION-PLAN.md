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

## WIP
- Sub-agent sweep over EVERY event (incl. the ones already split) via the skill + API:
  set/verify per-talk bios, clean the prose, catch prose-vs-talk/speaker mismatches.
  Run the app with the `curation` profile first (driver profiles = `shell,curation`).
- Review items flagged earlier: event 58 workshop speaker (unassigned), event 80 duplicate
  "(Copy)" (likely delete), talk 31 speaker (README: Lukas Berger vs DB: Damjan Gjurovski).

## Idempotency rules for the API
- Talk: match by (eventId, title) → update else create.
- Speaker: match by name → reuse (fill missing socials) else create.
- Resources: replace the talk's set with the payload set (by url).
- Per-talk bio: upsert per (talk, speaker); blank clears.
