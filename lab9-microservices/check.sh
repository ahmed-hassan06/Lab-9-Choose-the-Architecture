#!/usr/bin/env bash
# Usage: ./check.sh MENU_URL ORDER_URL
req() {
  echo "== $1 $3"
  curl -s -X "$1" -w '\nstatus=%{http_code}\n' "$2$3"
}
for item in pizza burger sushi; do
  req GET  "$1" "/menu/price?item=$item"
  req POST "$2" "/orders?customer=ahmed&item=$item"
done
