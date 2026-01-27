#!/bin/bash

BASE_URL="http://localhost:8080"
ID=$(uuidgen)
STARTED_AT=$(date -u +"%Y-%m-%dT%H:%M:%SZ")

echo "Creating Delivery with ID: $ID"

curl -v -X POST "$BASE_URL/deliveries" \
     -H "Content-Type: application/json" \
     -d "{
           \"id\": \"$ID\",
           \"vehicleId\": \"VEH-SCRIPT-1\",
           \"address\": \"Script Street 123\",
           \"status\": \"IN_PROGRESS\",
           \"startedAt\": \"$STARTED_AT\"
         }"

echo -e "\nDone."
