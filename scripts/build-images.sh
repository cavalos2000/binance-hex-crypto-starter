#!/usr/bin/env bash
set -euo pipefail

export DOCKER_BUILDKIT="${DOCKER_BUILDKIT:-1}"

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

pushd "${PROJECT_ROOT}" >/dev/null
  docker compose build --parallel "$@"
popd >/dev/null
