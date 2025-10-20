#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

export SPRING_DATA_MONGODB_URI="${SPRING_DATA_MONGODB_URI:-mongodb://localhost:27017/crypto}"
export BINANCE_BASE_URL="${BINANCE_BASE_URL:-https://testnet.binance.vision}"
export BINANCE_WS_BASE="${BINANCE_WS_BASE:-wss://testnet.binance.vision/ws}"

cd "$PROJECT_ROOT"

echo "==> Building marketdata-service (skip tests)"
mvn -q -pl marketdata-service -am -DskipTests install

echo "==> Starting marketdata-service on port 8081"
cd marketdata-service
exec mvn -q spring-boot:run
