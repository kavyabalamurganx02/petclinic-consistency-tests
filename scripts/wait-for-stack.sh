#!/usr/bin/env bash
# Waits until the API and the UI both answer 200, for at most 5 minutes.
# Containers that are "up" are not ready yet: the API still has to start and fill the database.
set -u

API_URL="${API_URL:-http://localhost:9966/petclinic/api/owners}"
UI_URL="${UI_URL:-http://localhost:8080/petclinic/}"
TIMEOUT_SECONDS="${TIMEOUT_SECONDS:-300}"

status_of() {
  # Prints the HTTP status code, or 000 when nothing answers.
  curl --silent --output /dev/null --max-time 5 --write-out '%{http_code}' "$1"
}

deadline=$((SECONDS + TIMEOUT_SECONDS))
while true; do
  api=$(status_of "$API_URL")
  ui=$(status_of "$UI_URL")
  if [ "$api" = "200" ] && [ "$ui" = "200" ]; then
    echo "Ready after ${SECONDS}s"
    exit 0
  fi
  if [ "$SECONDS" -ge "$deadline" ]; then
    echo "Timeout after ${SECONDS}s: API answered $api, UI answered $ui" >&2
    exit 1
  fi
  echo "Waiting... API: $api, UI: $ui"
  sleep 3
done
