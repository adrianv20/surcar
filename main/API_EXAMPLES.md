# AutoTrace Pro - API Test Examples (cURL)

## Base URL
```
http://localhost:8080/api
```

## 1. Health Check
```bash
curl -X GET http://localhost:8080/api/health
```

## 2. Register Admin User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@autotrace.com",
    "password": "AdminPass123!@",
    "fullName": "Admin User",
    "phone": "+1234567890",
    "role": "ADMIN"
  }'
```

## 3. Register Seller User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "seller@autotrace.com",
    "password": "SellerPass123!@",
    "fullName": "John Seller",
    "phone": "+1234567891",
    "role": "SELLER"
  }'
```

## 4. Register Manager User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "manager@autotrace.com",
    "password": "ManagerPass123!@",
    "fullName": "Jane Manager",
    "phone": "+1234567892",
    "role": "MANAGER"
  }'
```

## 5. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "seller@autotrace.com",
    "password": "SellerPass123!@"
  }'
```

**Save the token from response**:
```bash
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

## 6. Create Vehicle (requires SELLER or higher)
```bash
curl -X POST http://localhost:8080/api/vehicles \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "brand": "Toyota",
    "model": "Camry",
    "year": 2023,
    "vin": "12345678901234567",
    "plate": "ABC-1234",
    "price": 25000.00,
    "color": "Silver",
    "kilometers": 15000,
    "description": "Used Toyota Camry in excellent condition"
  }'
```

## 7. Create Another Vehicle
```bash
curl -X POST http://localhost:8080/api/vehicles \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "brand": "Honda",
    "model": "Civic",
    "year": 2022,
    "vin": "98765432109876543",
    "plate": "XYZ-5678",
    "price": 22000.00,
    "color": "Black",
    "kilometers": 25000,
    "description": "Certified pre-owned Honda Civic"
  }'
```

## 8. Get All Vehicles (paginated)
```bash
curl -X GET "http://localhost:8080/api/vehicles?page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

## 9. Get Vehicle by ID
```bash
# Replace {VEHICLE_ID} with actual ID from vehicle creation response
curl -X GET http://localhost:8080/api/vehicles/{VEHICLE_ID} \
  -H "Authorization: Bearer $TOKEN"
```

## 10. Get Vehicles by Status
```bash
curl -X GET "http://localhost:8080/api/vehicles/status/AVAILABLE" \
  -H "Authorization: Bearer $TOKEN"
```

## 11. Create Client
```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "fullName": "Jane Doe",
    "dni": "12345678",
    "email": "jane.doe@example.com",
    "phone": "+1234567890",
    "address": "123 Main St",
    "city": "New York",
    "zipCode": "10001",
    "notes": "Premium customer"
  }'
```

## 12. Create Another Client
```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "fullName": "John Smith",
    "dni": "87654321",
    "email": "john.smith@example.com",
    "phone": "+9876543210",
    "address": "456 Oak Ave",
    "city": "Los Angeles",
    "zipCode": "90001",
    "notes": "First-time buyer"
  }'
```

## 13. Get All Clients
```bash
curl -X GET "http://localhost:8080/api/clients?page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

## 14. Get Client by ID
```bash
# Replace {CLIENT_ID} with actual ID
curl -X GET http://localhost:8080/api/clients/{CLIENT_ID} \
  -H "Authorization: Bearer $TOKEN"
```

## 15. Create Reservation
```bash
# Replace {VEHICLE_ID} and {CLIENT_ID} with actual IDs
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "vehicleId": "{VEHICLE_ID}",
    "clientId": "{CLIENT_ID}",
    "expirationDate": "2024-02-15T23:59:59",
    "amount": 5000.00,
    "notes": "Customer interested in financing"
  }'
```

## 16. Get All Reservations
```bash
curl -X GET "http://localhost:8080/api/reservations?page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

## 17. Get Reservations by Client
```bash
# Replace {CLIENT_ID} with actual ID
curl -X GET "http://localhost:8080/api/reservations/client/{CLIENT_ID}" \
  -H "Authorization: Bearer $TOKEN"
```

## 18. Get Reservation by ID
```bash
# Replace {RESERVATION_ID} with actual ID
curl -X GET http://localhost:8080/api/reservations/{RESERVATION_ID} \
  -H "Authorization: Bearer $TOKEN"
```

## 19. Create Sale
```bash
# Replace {VEHICLE_ID}, {CLIENT_ID}, and {SELLER_ID} with actual IDs
curl -X POST http://localhost:8080/api/sales \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "vehicleId": "{VEHICLE_ID}",
    "clientId": "{CLIENT_ID}",
    "sellerId": "{SELLER_ID}",
    "amount": 25000.00,
    "paymentMethod": "BANK_TRANSFER",
    "notes": "Sold with extended warranty"
  }'
```

## 20. Get All Sales
```bash
curl -X GET "http://localhost:8080/api/sales?page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

## 21. Get Sales by Vehicle
```bash
# Replace {VEHICLE_ID} with actual ID
curl -X GET "http://localhost:8080/api/sales/vehicle/{VEHICLE_ID}" \
  -H "Authorization: Bearer $TOKEN"
```

## 22. Get Sales by Seller
```bash
# Replace {SELLER_ID} with actual ID
curl -X GET "http://localhost:8080/api/sales/seller/{SELLER_ID}" \
  -H "Authorization: Bearer $TOKEN"
```

## 23. Get Sale by ID
```bash
# Replace {SALE_ID} with actual ID
curl -X GET http://localhost:8080/api/sales/{SALE_ID} \
  -H "Authorization: Bearer $TOKEN"
```

## 24. Get Vehicle Traceability (complete history)
```bash
# Replace {VEHICLE_ID} with actual ID
curl -X GET http://localhost:8080/api/traceability/vehicle/{VEHICLE_ID} \
  -H "Authorization: Bearer $TOKEN"
```

## 25. Get Vehicle Traceability (paginated)
```bash
# Replace {VEHICLE_ID} with actual ID
curl -X GET "http://localhost:8080/api/traceability/vehicle/{VEHICLE_ID}/paginated?page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

## 26. Get Traceability Event by ID
```bash
# Replace {EVENT_ID} with actual ID
curl -X GET http://localhost:8080/api/traceability/{EVENT_ID} \
  -H "Authorization: Bearer $TOKEN"
```

## 27. Cancel Reservation
```bash
# Replace {RESERVATION_ID} with actual ID
curl -X DELETE http://localhost:8080/api/reservations/{RESERVATION_ID}/cancel \
  -H "Authorization: Bearer $TOKEN"
```

## 28. Update Vehicle (requires MANAGER or higher)
```bash
# Replace {VEHICLE_ID} with actual ID - Use MANAGER token
curl -X PUT http://localhost:8080/api/vehicles/{VEHICLE_ID} \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $MANAGER_TOKEN" \
  -d '{
    "brand": "Toyota",
    "model": "Camry",
    "year": 2023,
    "vin": "12345678901234567",
    "plate": "ABC-1234",
    "price": 24000.00,
    "color": "Silver",
    "kilometers": 16000,
    "description": "Updated: Price reduced for quick sale"
  }'
```

## 29. Update Client (requires MANAGER or higher)
```bash
# Replace {CLIENT_ID} with actual ID - Use MANAGER token
curl -X PUT http://localhost:8080/api/clients/{CLIENT_ID} \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $MANAGER_TOKEN" \
  -d '{
    "fullName": "Jane Doe Updated",
    "dni": "12345678",
    "email": "jane.doe@example.com",
    "phone": "+1234567890",
    "address": "123 Main St",
    "city": "New York",
    "zipCode": "10001",
    "notes": "VIP customer - special discount"
  }'
```

## 30. Delete Vehicle (requires ADMIN)
```bash
# Replace {VEHICLE_ID} with actual ID - Use ADMIN token
curl -X DELETE http://localhost:8080/api/vehicles/{VEHICLE_ID} \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

## 31. Delete Client (requires ADMIN)
```bash
# Replace {CLIENT_ID} with actual ID - Use ADMIN token
curl -X DELETE http://localhost:8080/api/clients/{CLIENT_ID} \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

---

## Testing Workflow

### Complete Flow Example:

```bash
# 1. Register and login
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"seller@autotrace.com","password":"SellerPass123!@"}' \
  | jq -r '.token')

# 2. Create vehicle
VEHICLE=$(curl -s -X POST http://localhost:8080/api/vehicles \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "brand":"Honda","model":"Civic","year":2023,
    "vin":"HGCM55007A123456","plate":"ABC-1234",
    "price":22000.00,"color":"Black","kilometers":0
  }' | jq -r '.id')

# 3. Create client
CLIENT=$(curl -s -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "fullName":"John Buyer","dni":"12345678",
    "email":"buyer@example.com","phone":"+1234567890",
    "address":"789 Elm St","city":"Chicago","zipCode":"60601"
  }' | jq -r '.id')

# 4. Create reservation
curl -s -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d "{
    \"vehicleId\":\"$VEHICLE\",\"clientId\":\"$CLIENT\",
    \"expirationDate\":\"2024-02-15T23:59:59\",
    \"amount\":5000.00,\"notes\":\"Test reservation\"
  }"

# 5. View vehicle history
curl -s -X GET http://localhost:8080/api/traceability/vehicle/$VEHICLE \
  -H "Authorization: Bearer $TOKEN" | jq
```

---

## Status Codes

- `200 OK` - Successful GET/PUT requests
- `201 Created` - Successful POST requests
- `204 No Content` - Successful DELETE requests
- `400 Bad Request` - Validation errors
- `401 Unauthorized` - Missing or invalid token
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

---

**Note**: Replace `$TOKEN`, `{VEHICLE_ID}`, `{CLIENT_ID}`, etc. with actual values from your API responses.
