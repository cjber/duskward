#!/usr/bin/env bash
# Rebuild docs/screenshots by playing scripts/gallery.scene in a fresh fixed-seed world with the mod
# loaded, muted and on its own Xvfb. Needs Xvfb and Java 25 for Gradle. Removes the local capture world first.
set -euo pipefail
cd "$(dirname "$0")/.."

scene="$PWD/scripts/gallery.scene"
mapfile -t shots < <(sed -n 's/^shot //p' "$scene")

run=run/capture
rm -rf "$run"/saves/duskward-capture
mkdir -p "$run/screenshots" docs/screenshots
printf '%s\n' 'onboardAccessibility:false' 'soundCategory_master:0.0' > "$run/options.txt"
for shot in "${shots[@]}"; do
  rm -f "$run/screenshots/${shot}.png"
done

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

setsid env -u WAYLAND_DISPLAY -u XDG_SESSION_TYPE DUSKWARD_SCREENSHOT="$scene" LIBGL_ALWAYS_SOFTWARE=1 ALSOFT_DRIVERS=null SDL_AUDIODRIVER=dummy \
  timeout --signal=TERM --kill-after=15s 1500s \
  xvfb-run -n "$((400 + RANDOM % 400))" -a -s "-screen 0 1920x1080x24" nice ./gradlew --no-daemon :fabric:1.20.1:runCapture --console=plain \
  > run/capture.log 2>&1 &
pid=$!
if ! wait "$pid"; then
  tail -n 80 run/capture.log >&2
  exit 1
fi
pid=

for shot in "${shots[@]}"; do
  if [ ! -s "$run/screenshots/${shot}.png" ]; then
    echo "Missing $run/screenshots/${shot}.png" >&2
    tail -n 80 run/capture.log >&2
    exit 1
  fi
  mv "$run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done
