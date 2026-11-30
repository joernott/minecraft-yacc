#!/usr/bin/env bash
# Puts the newly built mod jars onto the test servers and (re)starts them. The worlds are kept, so test
# builds survive an update of the mod.
#
# Usage: contrib/itest/deploy.sh [node ...]   (default: all nodes of contrib/docker/compose.yaml)
set -euo pipefail
cd "$(dirname "$0")/../.."

COMPOSE=(docker compose -f contrib/docker/compose.yaml)
NODES=("$@")
if [ ${#NODES[@]} -eq 0 ]; then
    mapfile -t NODES < <("${COMPOSE[@]}" config --services | sed -n 's/^yacc-//p')
fi

for node in "${NODES[@]}"; do
    jar=""
    for candidate in versions/"$node"/build/libs/yacc-*.jar; do
        [[ "$candidate" == *-sources.jar ]] || jar="$candidate"
    done
    if [ -z "$jar" ] || [ ! -f "$jar" ]; then
        echo "No mod jar for $node in versions/$node/build/libs. Run ./gradlew build first." >&2
        exit 1
    fi
    mkdir -p "contrib/docker/mods/$node"
    rm -f "contrib/docker/mods/$node"/*.jar
    cp "$jar" "contrib/docker/mods/$node/"
    # Recreating (not restarting right after starting) keeps the first installation of NeoForge on a new volume intact
    "${COMPOSE[@]}" up -d --force-recreate "yacc-$node"
    echo "yacc-$node: $(basename "$jar")"
done
