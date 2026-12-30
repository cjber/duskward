#!/usr/bin/env bash
# Join a dedicated server with a real client and look at everything Duskward draws, for one build:
#   scripts/client-check.sh fabric 26.4.1
# Fails on a crash, a client error or a missing model, texture or renderer. Screenshots and logs go to
# run/client-check/<loader>-<minecraft>. Muted, on its own Xvfb. Needs xvfb, xdotool, ImageMagick and Java 25.
set -euo pipefail
cd "$(dirname "$0")/.."
loader=$1 mc=$2
out=$PWD/run/client-check/$loader-$mc
rm -rf "$out"
mkdir -p "$out/server" "$out/client"
port=$((20000 + RANDOM % 10000))
printf 'eula=true\n' > "$out/server/eula.txt"
printf '%s\n' "server-port=$port" server-ip=127.0.0.1 online-mode=false white-list=false gamemode=creative difficulty=normal \
  spawn-protection=0 view-distance=6 pause-when-empty-seconds=-1 > "$out/server/server.properties"
printf '%s\n' onboardAccessibility:false soundCategory_master:0.0 tutorialStep:none skipMultiplayerWarning:true \
  joinedFirstServer:true renderDistance:6 pauseOnLostFocus:false gamma:1.0 fullscreen:true > "$out/client/options.txt"
mkfifo "$out/stdin"

pids=()
cleanup() {
  trap - EXIT INT TERM
  for pid in "${pids[@]}"; do kill -- -"$pid" 2>/dev/null || true; done
  sleep 1
  for pid in "${pids[@]}"; do kill -9 -- -"$pid" 2>/dev/null || true; done
  rm -f "$out/stdin"
}
trap cleanup EXIT INT TERM
fail() {
  echo "client check failed for $loader $mc: $1" >&2
  tail -n 40 "$out/$2.log" >&2
  exit 1
}
joined() {
  ! grep -q 'Traveller.*lost connection' "$out/server.log" || fail 'the client left the server' client
}
# await <log> <pattern> <seconds>: waits for a line, and fails as soon as that game has exited
await() {
  local pid=${pids[0]}
  [ "$1" = server ] || pid=${pids[1]}
  for ((i = 0; i < $3 * 2; i++)); do
    grep -qE "$2" "$out/$1.log" && return
    kill -0 "$pid" 2>/dev/null || fail "the game exited before: $2" "$1"
    ! grep -qsE 'Mods loaded with [0-9]+ (warning|error)' "$out/client.log" || fail 'the loader shows a warning screen' client
    joined
    sleep 0.5
  done
  fail "timed out waiting for: $2" "$1"
}

gradle=(./gradlew --no-daemon --configure-on-demand --console=plain "-PclientCheck=$out")
setsid nice "${gradle[@]}" ":$loader:$mc:runServer" <> "$out/stdin" > "$out/server.log" 2>&1 &
pids+=("$!")
exec 4<>"$out/stdin"
await server 'Done \(' 600

display=:$((400 + RANDOM % 400))
while [ -e "/tmp/.X${display#:}-lock" ]; do display=:$((400 + RANDOM % 400)); done
setsid env -u WAYLAND_DISPLAY -u XDG_SESSION_TYPE LIBGL_ALWAYS_SOFTWARE=1 VK_LOADER_DRIVERS_SELECT='*lvp*' ALSOFT_DRIVERS=null SDL_AUDIODRIVER=dummy \
  xvfb-run -n "${display#:}" -f "$out/xauth" -s "-screen 0 1280x720x24" nice "${gradle[@]}" ":$loader:$mc:runClient" \
  "--args=--username Traveller --width 1280 --height 720 --quickPlayMultiplayer 127.0.0.1:$port" > "$out/client.log" 2>&1 &
pids+=("$!")
await server 'Traveller joined the game' 600

say() { printf '%s\n' "$@" >&4; }
# The game's own screenshot key saves the frame it drew, where a grab of the X screen can come out black.
shoot() {
  local shots=$out/client/screenshots
  rm -rf "$shots"
  for ((i = 0; i < 20; i++)); do
    DISPLAY=$display XAUTHORITY=$out/xauth xdotool key F2
    sleep 1
    compgen -G "$shots/*.png" > /dev/null && break
  done
  joined
  sleep 1
  mv "$(compgen -G "$shots/*.png" | head -n 1)" "$out/$1.png" || fail "no $1 screenshot" client
  [ "$(identify -format %k "$out/$1.png")" -gt 500 ] || fail "$1 is blank" client
}
here='execute in duskward:duskward run'
say "$here tp Traveller 0.5 202 9.5 180 12"
await server 'Teleported Traveller' 60
say "$here fill -7 200 -4 7 200 10 duskward:gloam_turf" \
  "$here fill -7 201 -4 7 206 -4 duskward:duskslate" \
  "$here fill -1 201 -3 1 203 -3 duskward:duskward_portal[axis=x]" \
  "$here fill -4 201 -3 -3 201 -3 duskward:duskslate_stairs[facing=north]" \
  "$here fill 3 201 -3 4 201 -3 duskward:duskslate_slab" \
  "$here fill 5 201 -3 6 201 -3 duskward:duskslate_wall" \
  "$here setblock -6 201 1 duskward:dawn_lantern[charge=4]" \
  "$here setblock 6 201 1 duskward:dawn_lantern[charge=0]" \
  "$here fill -5 201 3 -4 201 3 duskward:duskbloom" \
  "$here tp Traveller 0.5 201 9.5 180 12"
for item in duskslate duskslate_stairs duskslate_slab duskslate_wall dawn_lantern gloam_turf duskbloom night_ember dusk_essence; do
  say "give Traveller duskward:$item"
done
say 'time set 6000' 'say staged'
await server '\] staged' 60
# Let the advancement and recipe toasts clear.
sleep 14
shoot day
# Mobs are placed at night because daylight clears them.
say 'time set 18000' \
  "$here summon duskward:duskwraith -2.5 201 1.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[0f,0f]}" \
  "$here summon duskward:gloamhound 2.5 201 1.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[30f,0f]}" \
  "$here particle duskward:dusk_mote 0 203 3 3 1 1 0 60 force" 'say night'
sleep 4
shoot night

# The Gloam itself: its sky, fog, water, terrain and ambient particles.
say 'gamemode spectator Traveller' 'time set 6000' "$here tp Traveller 0.5 110 0.5 -45 35"
sleep 10
shoot gloam

kill -0 "${pids[1]}" 2>/dev/null || fail 'the client exited' client
if grep -F '<--[HERE]' "$out/server.log"; then
  fail 'a scene command was refused' server
fi
# Ids and class names only: this checkout's own path also contains the mod's name.
if grep -E '/(WARN|ERROR)\]|Exception|^\s+at ' "$out/client.log" | grep -E 'duskward:|dev\.cjber\.duskward'; then
  fail 'the client logged a Duskward error' client
fi
say stop
echo "client check passed for $loader $mc: $out"
