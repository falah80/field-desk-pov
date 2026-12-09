#!/bin/sh
# Sends the Field Desk traffic the playbook labs expect.
# Curl does not execute JavaScript, so browser sessions still need a real browser.

BASE=${FIELDDESK_BASE:-http://127.0.0.1:8080}
echo "Load against $BASE/fielddesk — Ctrl-C to stop"

while true; do
  curl -fsS -o /dev/null "$BASE/fielddesk/catalog" || true
  curl -fsS -o /dev/null "$BASE/fielddesk/product?sku=TENT-2P&buyer=north-trade" || true
  curl -fsS -o /dev/null "$BASE/fielddesk/checkout?sku=TENT-2P&buyer=north-trade&qty=2" || true
  curl -fsS -o /dev/null "$BASE/fielddesk/checkout?sku=MISSING-SKU&buyer=north-trade&qty=1" || true
  curl -fsS -o /dev/null "$BASE/fielddesk/report?buyer=north-trade" || true
  sleep 1
done
