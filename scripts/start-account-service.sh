#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

export SPRING_DATA_MONGODB_URI="${SPRING_DATA_MONGODB_URI:-mongodb://localhost:27017/crypto}"
export BINANCE_BASE_URL="${BINANCE_BASE_URL:-https://testnet.binance.vision}"

cd "$PROJECT_ROOT"

echo "==> Building account-service (skip tests)"
mvn -q -pl account-service -am -DskipTests install

echo "==> Starting account-service on port 8083"
cd account-service
exec mvn -q spring-boot:run
