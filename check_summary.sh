#!/bin/bash

BASE_URL="http://localhost:8080"

echo "Checking Business Summary..."
curl -v -X GET "$BASE_URL/deliveries/business-summary"
echo -e "\nDone."
