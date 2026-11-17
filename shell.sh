#!/bin/bash
# Interactive data-curation shell (Spring Shell commands over the admin use cases).
#
# Requires PostgreSQL running (see ./start-postgres.sh).
#
# IMPORTANT: -Dspring-boot.run.fork=false is REQUIRED. By default spring-boot:run
# forks a new JVM that gets no controlling terminal, so the interactive JLine shell
# starts but cannot read input and just hangs with no prompt. Running unforked keeps
# the app in Maven's process, which has your terminal (TTY), so the shell works.
#
# The Vaadin web server also starts (the app's SecurityConfiguration depends on the
# Vaadin servlet, so it cannot be disabled) and stays up after you type `quit`;
# press Ctrl-C to stop the process. The web UI is available at http://localhost:8080
# during the session.
#
# Usage:
#   ./shell.sh            # open the interactive shell, then type: help
# Inside the shell, for example:
#   event-list
#   talk-list --event 42
#   talk-create --event 42 --title "Project Loom" --description "..."
#   talk-add-resource --talk 7 --type SLIDES --url https://... --title "Slides"
#   speaker-create --name "Jane Dev" --github janedev
#   speaker-set-socials --id 3 --linkedin https://linkedin.com/in/janedev
#   quit
set -e
cd "$(dirname "$0")"
exec mvn spring-boot:run -Dspring-boot.run.fork=false -Dspring-boot.run.profiles=shell
