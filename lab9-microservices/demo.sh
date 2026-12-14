#!/usr/bin/env bash
# Builds everything, compares old and new behavior, then shows the team requirements.
set -e
cd "$(dirname "$0")"
PIDS=()
trap 'kill "${PIDS[@]}" 2>/dev/null || true' EXIT

for p in 8080 8081 8082 8083; do
  if curl -s -o /dev/null "http://localhost:$p"; then echo "Port $p is busy"; exit 1; fi
done

start() { # jar port
  java -jar "$1" --server.port="$2" > "log-$2.txt" 2>&1 &
  PID=$!; PIDS+=("$PID")
  for _ in $(seq 60); do
    curl -s -o /dev/null "http://localhost:$2" && return 0
    sleep 1
  done
  echo "Port $2 did not start, see log-$2.txt"; exit 1
}
M=http://localhost:8081
O=http://localhost:8082
ORDER_JAR=order-service/target/order-service-1.0.0.jar

echo "### Each service builds on its own"
for s in monolith restaurant-service order-service; do mvn -q -f $s/pom.xml clean package; done

echo "### Behavior: old vs new"
start monolith/target/monolith-1.0.0.jar 8080
./check.sh http://localhost:8080 http://localhost:8080 > before.txt
start restaurant-service/target/restaurant-service-1.0.0.jar 8081
start $ORDER_JAR 8082; ORDER_PID=$PID
./check.sh $M $O > after.txt
cat after.txt
diff before.txt after.txt && echo "SAME BEHAVIOR"

echo "### Scale ordering only: second order instance, still one restaurant"
start $ORDER_JAR 8083
curl -s -X POST "http://localhost:8083/orders?customer=mona&item=burger"; echo

echo "### Restart ordering only: menu stays up"
kill $ORDER_PID; wait $ORDER_PID 2>/dev/null || true
curl -s "$M/menu/price?item=pizza"; echo
start $ORDER_JAR 8082

echo "### Data ownership: order-service has no menu endpoint (expect 404)"
curl -s -o /dev/null -w 'status=%{http_code}\n' "$O/menu/price?item=pizza"

echo "### Known limit: restaurant down means no checkout (expect 503)"
kill "${PIDS[1]}"; wait "${PIDS[1]}" 2>/dev/null || true
curl -s -o /dev/null -w 'status=%{http_code}\n' -X POST "$O/orders?customer=ali&item=pizza"
