#!/usr/bin/env bash
# Stop hook: the agent cannot say "done" while the gate fails.
# Exit code 2 blocks the stop and sends stderr to the model.
input=$(cat)
if [ "$(echo "$input" | jq -r '.stop_hook_active')" = "true" ]; then
  exit 0 # the gate already sent the agent back one time; do not loop forever
fi
cd "$(dirname "$0")/../.." || exit 0
if git diff --quiet HEAD -- . && [ -z "$(git ls-files --others --exclude-standard .)" ]; then
  exit 0 # nothing changed, nothing to check
fi
if ! output=$(./gate.sh 2>&1); then
  echo "$output" >&2
  exit 2
fi
