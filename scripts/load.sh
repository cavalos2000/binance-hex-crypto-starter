#!/usr/bin/env bash
set -euo pipefail

BASE_ORDERS=${BASE_ORDERS:-http://localhost:8082}
BASE_ACCOUNTS=${BASE_ACCOUNTS:-http://localhost:8083}
BASE_MD=${BASE_MD:-http://localhost:8081}

echo "==> Creating MARKET order 0.001 BTCUSDT (BUY)"
curl -sS -X POST "$BASE_ORDERS/orders"   -H "Content-Type: application/json"   -d '{"symbol":"BTCUSDT","side":"BUY","type":"MARKET","quantity":"0.001"}' | jq . || true

echo ""
echo "==> Fetching account balances"
curl -sS "$BASE_ACCOUNTS/accounts/balances" | jq . || true

echo ""
echo "==> Subscribing SSE bookTicker for btcusdt (press Ctrl+C to stop)"
curl -N "$BASE_MD/md/stream/bookTicker/btcusdt" | head -n 10
