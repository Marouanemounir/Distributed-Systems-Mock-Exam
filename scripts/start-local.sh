#!/usr/bin/env bash
# Demarre les micro-services en local (hors Docker) dans l'ordre :
# Discovery -> Config -> services metier -> Gateway.
# Prerequis : docker compose up -d mysql axon-server kafka keycloak ; ./mvnw -DskipTests install
cd "$(dirname "$0")/.." || exit 1
LOGS=${LOGS:-./logs}
mkdir -p "$LOGS"

start() {
  echo "Starting $1 ..."
  nohup java -jar "$1/target/$1-1.0.0.jar" > "$LOGS/$1.log" 2>&1 &
}

wait_for() {
  until curl -sf "http://localhost:$1/actuator/health" > /dev/null; do sleep 2; done
  echo "  -> port $1 is UP"
}

start discovery-service;  wait_for 8761
start config-service;     wait_for 9999
start customer-service
start inventory-service
start order-service
start analytics-service
wait_for 8081; wait_for 8082; wait_for 8083; wait_for 8084
start gateway-service;    wait_for 8888
echo "All services are running. Eureka dashboard: http://localhost:8761"
