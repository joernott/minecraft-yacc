#!/usr/bin/env bash
# Smoke test: starts the dedicated test servers with the built mod, checks that the mod is loaded and the
# servers respond to RCON commands, and stops them again.
#
# Usage: contrib/itest/smoke.sh [node ...]
#   Without arguments, all nodes of contrib/docker/compose.yaml are tested, one server after the other.
#   The jars must have been built before (./gradlew build). The tested servers get new worlds.
#   KEEP_SERVERS=1 leaves the servers running after the test.
set -euo pipefail
cd "$(dirname "$0")/../.."

COMPOSE=(docker compose -f contrib/docker/compose.yaml)
TIMEOUT_SECONDS=${TIMEOUT_SECONDS:-600}
NODES=("$@")
if [ ${#NODES[@]} -eq 0 ]; then
    mapfile -t NODES < <("${COMPOSE[@]}" config --services | sed -n 's/^yacc-//p')
fi

fail() {
    echo "::error title=Smoke test::$*"
    exit 1
}

# The log of a service, read completely before it is searched (see the c0de smoke test)
logs() {
    "${COMPOSE[@]}" logs --no-log-prefix "$1" 2>&1 || true
}

rcon() {
    local service="$1"
    shift
    "${COMPOSE[@]}" exec -T "$service" rcon-cli "$@" 2>&1 || true
}

diagnose() {
    local log
    log="$(logs "$1")"
    grep -iE "yacc|loading [0-9]+ mods|incompatible|mods/|error" <<<"$log" | head -15 \
        | while IFS= read -r line; do echo "::notice title=$1 log::$(cut -c1-400 <<<"$line")"; done || true
}

services=()
for node in "${NODES[@]}"; do
    jar=""
    for candidate in versions/"$node"/build/libs/yacc-*.jar; do
        [[ "$candidate" == *-sources.jar ]] || jar="$candidate"
    done
    [ -n "$jar" ] && [ -f "$jar" ] || fail "No mod jar for $node in versions/$node/build/libs. Run ./gradlew build first."
    mkdir -p "contrib/docker/mods/$node"
    rm -f "contrib/docker/mods/$node"/*.jar
    cp "$jar" "contrib/docker/mods/$node/"
    services+=("yacc-$node")
done

cleanup() {
    if [ "${KEEP_SERVERS:-0}" != 1 ]; then
        "${COMPOSE[@]}" rm -sfv "${services[@]}" >/dev/null 2>&1 || true
        for node in "${NODES[@]}"; do
            docker volume rm "yacc_${node#*-}-${node%-*}" >/dev/null 2>&1 || true
        done
    fi
}
trap cleanup EXIT

# The test starts with new worlds
"${COMPOSE[@]}" rm -sfv "${services[@]}" >/dev/null 2>&1 || true
for node in "${NODES[@]}"; do
    docker volume rm "yacc_${node#*-}-${node%-*}" >/dev/null 2>&1 || true
done

status=0
for i in "${!services[@]}"; do
    service="${services[$i]}"
    node="${NODES[$i]}"
    echo "==> $service"
    "${COMPOSE[@]}" up -d "$service"

    deadline=$((SECONDS + TIMEOUT_SECONDS))
    until grep -q 'Done ([0-9.]*s)! For help' <<<"$(logs "$service")"; do
        if [ $SECONDS -ge $deadline ]; then
            echo "::error title=Smoke test::$service did not start within $TIMEOUT_SECONDS seconds"
            diagnose "$service"
            status=1
            continue 2
        fi
        if ! grep -qx "$service" <<<"$("${COMPOSE[@]}" ps --status running --services)"; then
            echo "::error title=Smoke test::$service stopped during startup"
            diagnose "$service"
            status=1
            continue 2
        fi
        sleep 5
    done
    echo "started"

    case "${node#*-}" in
        fabric) loader=Fabric ;;
        neoforge) loader=NeoForge ;;
        *) fail "Unknown loader in node $node" ;;
    esac
    if grep -q "yacc [0-9.]* for Minecraft [0-9.]* on $loader" <<<"$(logs "$service")"; then
        echo "mod loaded"
    else
        echo "::error title=Smoke test::The yacc mod was not loaded on $service"
        diagnose "$service"
        status=1
    fi

    if grep -q "players online" <<<"$(rcon "$service" list)"; then
        echo "RCON responds"
    else
        echo "::error title=Smoke test::$service does not respond to RCON"
        status=1
    fi

    if grep -q "Tester1" <<<"$("${COMPOSE[@]}" exec -T "$service" cat /data/ops.json 2>&1)"; then
        echo "Tester1 is operator"
    else
        echo "::error title=Smoke test::Tester1 is not operator on $service"
        status=1
    fi

    if grep -q "yacc.properties" <<<"$("${COMPOSE[@]}" exec -T "$service" ls /data/config 2>&1)"; then
        echo "configuration file written"
    else
        echo "::error title=Smoke test::$service has no config/yacc.properties"
        status=1
    fi
done

[ $status -eq 0 ] && echo "Smoke test passed"
exit $status
