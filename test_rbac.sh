#!/bin/bash
# Register a true DONOR
curl -s -X POST http://localhost:8081/api/auth/register -H "Content-Type: application/json" -d '{"email":"test.rbac@test.com","password":"password123","role":"DONOR"}' > /dev/null

# Login to get token
TOKEN=$(curl -s -X POST http://localhost:8081/api/auth/login -H "Content-Type: application/json" -d '{"email":"test.rbac@test.com","password":"password123"}' | grep -o '"token":"[^"]*' | grep -o '[^"]*$')

echo "DONOR TOKEN: $TOKEN"

# Try to create emergency
curl -s -X POST http://localhost:8081/api/emergency/create -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '{"patientName":"Test","requiredBloodGroup":"O_NEG","unitsNeeded":1,"urgencyLevel":"CRITICAL"}'
