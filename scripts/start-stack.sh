#!/usr/bin/env bash
set -euo pipefail

usage() {
  cat <<'EOF'
Usage: start-stack.sh [--env-file <path>]

Options:
  --env-file <path>   Path to the environment file with secrets (default: .env.local)

The environment file must define:
  BINANCE_API_KEY
  BINANCE_API_SECRET
  OPENAI_API_KEY
EOF
}

ENV_FILE=".env.local"

while [[ $# -gt 0 ]]; do
  case "$1" in
    --env-file)
      shift
      [[ $# -gt 0 ]] || { echo "ERROR: --env-file requires a value" >&2; usage; exit 1; }
      ENV_FILE="$1"
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      echo "ERROR: Unknown option '$1'" >&2
      usage
      exit 1
      ;;
  esac
  shift
done

if [[ ! -f "$ENV_FILE" ]]; then
  echo "ERROR: Environment file '$ENV_FILE' not found." >&2
  echo "Create it (e.g. copy .env.example) and set the required secrets." >&2
  exit 1
fi

# Load variables for validation without exporting everything permanently.
set -a
source "$ENV_FILE"
set +a

missing=()
for var in BINANCE_API_KEY BINANCE_API_SECRET OPENAI_API_KEY; do
  if [[ -z "${!var:-}" || "${!var}" == "changeme" ]]; then
    missing+=("$var")
  fi
done

if [[ ${#missing[@]} -ne 0 ]]; then
  echo "ERROR: Missing required environment variables: ${missing[*]}" >&2
  exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

cd "$PROJECT_ROOT"
echo "Starting stack with environment file: $ENV_FILE"
docker compose --env-file "$ENV_FILE" up -d
