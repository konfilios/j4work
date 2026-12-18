#!/usr/bin/env bash
# Usage: bin/check-interactive.sh
#
# Runs the tests of the interactive table player (docs/how-it-works/interactive/test/player.test.js) with node's built-in test
# runner and exits with its status. Needs node 20 or newer and nothing else: no package, no build. It is NOT part of
# `./mvnw verify`, which stays Java-only; run it after changing player.js, player.css or the generated traces.js/legend.js.
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
exec node --test docs/how-it-works/interactive/test/
