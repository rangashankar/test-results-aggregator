#!/usr/bin/env bash
set -euo pipefail

if [[ $# -lt 3 ]]; then
  echo "Usage: post-results.sh <apiUrl> <apiKey> <payloadPath>"
  exit 1
fi

API_URL="$1"
API_KEY="$2"
PAYLOAD="$3"

curl -sS -X POST "${API_URL}/api/test-runs" \
  -H "Content-Type: application/json" \
  -H "X-API-Key: ${API_KEY}" \
  --data "@${PAYLOAD}"
