#!/usr/bin/env bash
# Envoie des commandes aleatoires pour alimenter l'analytique temps reel.
# Usage : ./scripts/simulate-orders.sh [nombre] [url] [token]
#   url par defaut : http://localhost:8083 (order-service en direct)
#   via la gateway : http://localhost:8888/ORDER-SERVICE avec un token Keycloak
COUNT=${1:-30}
BASE_URL=${2:-http://localhost:8083}
TOKEN=${3:-}
CUSTOMERS=(C-001 C-002 C-003)
PRODUCTS=(P-001 P-002 P-003 P-004 P-005)
AUTH=()
[ -n "$TOKEN" ] && AUTH=(-H "Authorization: Bearer $TOKEN")

for i in $(seq 1 "$COUNT"); do
  c=${CUSTOMERS[$((RANDOM % ${#CUSTOMERS[@]}))]}
  p=${PRODUCTS[$((RANDOM % ${#PRODUCTS[@]}))]}
  q=$((RANDOM % 2 + 1))
  curl -s -X POST "$BASE_URL/commands/orders" "${AUTH[@]}" -H 'Content-Type: application/json' \
    -d "{\"customerId\":\"$c\",\"deliveryAddress\":\"Casablanca\",\"lines\":[{\"productId\":\"$p\",\"quantity\":$q,\"discount\":0}]}"
  echo
  sleep 0.$((RANDOM % 9 + 1))
done
