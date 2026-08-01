#!/usr/bin/env bash
set -euo pipefail

repo_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_dir"

: "${IMAGE:=ezychat-server}"
: "${CONTAINER:=ezychat-server}"

cleanup() {
  docker rm --force "$CONTAINER" >/dev/null 2>&1 || true
}

docker build --tag "$IMAGE" .
docker rm --force "$CONTAINER" >/dev/null 2>&1 || true

trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

docker run --detach \
  --name "$CONTAINER" \
  --publish 3333:3333 \
  --volume ezychat-data:/data \
  "$IMAGE"

docker wait "$CONTAINER" >/dev/null
