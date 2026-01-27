#!/bin/bash

BASE_URL="http://localhost:8080"
DELIVERY_IDS=()

 # Initialize counters
 DELIVERY_CREATE_COUNT=0
 INVOICE_CREATE_COUNT=0

echo "Creating 10 deliveries..."

for i in {1..10}
do
    ID=$(uuidgen | tr '[:upper:]' '[:lower:]')
    VEHICLE_ID="VEH-BATCH-$i"
    STARTED_AT=$(date -u +"%Y-%m-%dT%H:%M:%SZ")
    

    # Show the CURL output directly to console
    curl -i -X POST "$BASE_URL/deliveries" \
         -H "Content-Type: application/json" \
         -d "{
               \"id\": \"$ID\",
               \"vehicleId\": \"$VEHICLE_ID\",
               \"address\": \"Batch Street $i\",
               \"status\": \"DELIVERED\",
               \"startedAt\": \"$STARTED_AT\",
               \"finishedAt\": \"$STARTED_AT\"
             }"
    echo -e "\n"
    
    DELIVERY_IDS+=("$ID")
         DELIVERY_CREATE_COUNT=$((DELIVERY_CREATE_COUNT + 1))
done

echo "Deliveries created: ${DELIVERY_IDS[*]}"

# Build the JSON array for deliveryIds
JSON_IDS=$(printf "\"%s\"," "${DELIVERY_IDS[@]}" | sed 's/,$//')

echo "--- Invoicing deliveries ---"
curl -i -X POST "$BASE_URL/deliveries/invoice" \
     -H "Content-Type: application/json" \
     -d "{
           \"deliveryIds\": [$JSON_IDS]
         }"
INVOICE_CREATE_COUNT=$((INVOICE_CREATE_COUNT + 1))

    echo -e "\n"
 # Display the counts
 echo "Delivery Create API calls: $DELIVERY_CREATE_COUNT"
 echo "Invoice Create API calls: $INVOICE_CREATE_COUNT"
echo -e "Batch test completed"
