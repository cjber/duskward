#!/usr/bin/env bash
# Rebuild docs/screenshots from a fresh fixed-seed world with the mod loaded.
# Needs Xvfb and Java 21. Removes the local capture world first.
set -euo pipefail
cd "$(dirname "$0")/.."

rm -rf run/saves/duskward-capture
rm -f run/screenshots/duskward-portal.png \
  run/screenshots/duskward-duskslate.png \
  run/screenshots/duskward-night.png \
  run/screenshots/duskward-escalation.png \
  run/screenshots/duskward-dawn.png
mkdir -p run run/screenshots docs/screenshots

pid=
cleanup() {
  set +e
  trap - EXIT INT TERM
  if [ -n "$pid" ]; then
    kill -- -"$pid" 2>/dev/null
    sleep 1
    kill -9 -- -"$pid" 2>/dev/null
    wait "$pid" 2>/dev/null
  fi
}
trap cleanup EXIT INT TERM

setsid env DUSKWARD_SCREENSHOT=1 LIBGL_ALWAYS_SOFTWARE=1 ALSOFT_DRIVERS=null \
  timeout --signal=TERM --kill-after=15s 600s \
  xvfb-run -a -s "-screen 0 1280x720x24" nice ./gradlew --no-daemon runClient --console=plain \
  > run/capture.log 2>&1 &
pid=$!
if ! wait "$pid"; then
  tail -n 80 run/capture.log >&2
  exit 1
fi
pid=

for shot in duskward-portal duskward-duskslate duskward-night duskward-escalation duskward-dawn; do
  if [ ! -s "run/screenshots/${shot}.png" ]; then
    echo "Missing run/screenshots/${shot}.png" >&2
    exit 1
  fi
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done
