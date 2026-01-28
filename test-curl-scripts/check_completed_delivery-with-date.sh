#!/bin/bash

BASE_URL="http://localhost:8080"

# Generate a lowercase UUID (v4) which works with 99% of UUIDv7 validators
ID=$(uuidgen | tr '[:upper:]' '[:lower:]')


echo "Creating Delivery with ID: $ID"

# Use a clean variable for the JSON to avoid escaping nightmares
PAYLOAD=$(cat <<EOF
{
  "id": "$ID",
  "vehicleId": "VEH-SCRIPT-1",
  "address": "Script Street 123",
  "status": "DELIVERED",
  "startedAt": "2026-01-27T12:40:00Z",
  "finishedAt": "2026-01-27T16:30:00Z"
}
EOF
)

curl -i -X POST "$BASE_URL/deliveries" \
     -H "Content-Type: application/json" \
     -d "$PAYLOAD"

echo -e "\nDone."