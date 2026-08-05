#!/bin/bash

# Ensure JWT Token is provided
if [ -z "$1" ]; then
  echo "Usage: ./simulate_donor_drive.sh <DONOR_JWT_TOKEN> <EMERGENCY_ID>"
  exit 1
fi

if [ -z "$2" ]; then
  echo "Usage: ./simulate_donor_drive.sh <DONOR_JWT_TOKEN> <EMERGENCY_ID>"
  exit 1
fi

TOKEN=$1
EMERGENCY_ID=$2

# Start slightly south of the hospital (40.7128, -74.0060)
LAT=40.7000
LNG=-74.0060

echo "🚗 Donor starting drive to hospital..."

for i in {1..15}
do
  # Move closer to the hospital (increment latitude by 0.0008 each ping)
  LAT=$(echo "$LAT + 0.0008" | bc)
  
  echo "📍 Pinging location: Lat $LAT, Lng $LNG"
  
  curl -s -X PUT http://localhost:8081/api/donor/tracking/$EMERGENCY_ID \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"latitude\": $LAT, \"longitude\": $LNG}"
  
  echo ""
  
  # Wait 2 seconds before next ping
  sleep 2
done

echo "🏁 Donor has arrived!"
