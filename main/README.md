# AutoTrace Pro - Backend API Documentation

## 🚀 Project Overview

AutoTrace Pro is a production-ready backend system for vehicle sales and traceability management. It's designed for car dealerships to manage inventory, clients, reservations, sales, and maintain complete audit trails of all vehicle events.

## 🏗️ Architecture

The project follows a clean layered architecture:

```
src/main/java/com/surcar/main/
├── entity/           # JPA entities (domain models)
├── dto/              # Data Transfer Objects (request/response)
├── controller/       # REST controllers (HTTP layer)
├── service/          # Business logic layer
├── repository/       # Data access layer (JPA repositories)
├── security/         # JWT authentication & authorization
├── config/           # Application configurations
└── exception/        # Custom exceptions & global error handling
```

## 🔐 Security

- **JWT Authentication**: Stateless token-based authentication
- **Role-Based Access Control**: ADMIN, SELLER, MANAGER roles
- **Password Encryption**: BCrypt hashing for secure password storage
- **Protected Endpoints**: All endpoints except `/auth/**` require authentication

## 🗄️ Database Schema

### Core Entities

**users**
- Manages system users with roles (ADMIN, SELLER, MANAGER)
- Password encrypted with BCrypt

**vehicles**
- Vehicle inventory with status (AVAILABLE, RESERVED, SOLD)
- Unique VIN and plate constraints
- Price and kilometers tracking

**clients**
- Customer information with unique DNI and email
- Contact information and address details

**reservations**
- Vehicle reservations with expiration dates
- Tracks reservation status and payment amounts

**sales**
- Complete sales transactions
- Links vehicle, client, seller, and payment method

**traceability**
- Audit log of all vehicle events
- Tracks status changes, sales, reservations, and custom events

## 🔄 Business Logic

### Vehicle Lifecycle

1. **Creation**: Vehicle created → AVAILABLE status + Traceability event
2. **Reservation**: Reserve → RESERVED status + Traceability event
3. **Cancellation**: Cancel reservation → AVAILABLE status + Traceability event
4. **Sale**: Sell → SOLD status + Traceability event

### Constraints

- Cannot reserve a SOLD vehicle
- Cannot sell a SOLD vehicle
- Soft delete for all entities (data preservation)
- Automatic timestamps (createdAt, updatedAt)

## 📚 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration

### Vehicles
- `GET /api/vehicles` - List all vehicles (paginated)
- `GET /api/vehicles/{id}` - Get vehicle details
- `POST /api/vehicles` - Create vehicle (SELLER+)
- `PUT /api/vehicles/{id}` - Update vehicle (MANAGER+)
- `DELETE /api/vehicles/{id}` - Delete vehicle (ADMIN)
- `GET /api/vehicles/status/{status}` - Filter by status

### Clients
- `GET /api/clients` - List all clients (paginated)
- `GET /api/clients/{id}` - Get client details
- `POST /api/clients` - Create client (SELLER+)
- `PUT /api/clients/{id}` - Update client (MANAGER+)
- `DELETE /api/clients/{id}` - Delete client (ADMIN)

### Reservations
- `GET /api/reservations` - List all reservations (paginated)
- `GET /api/reservations/{id}` - Get reservation details
- `GET /api/reservations/client/{clientId}` - Get client's reservations
- `POST /api/reservations` - Create reservation (SELLER+)
- `DELETE /api/reservations/{id}/cancel` - Cancel reservation (SELLER+)

### Sales
- `GET /api/sales` - List all sales (paginated)
- `GET /api/sales/{id}` - Get sale details
- `GET /api/sales/vehicle/{vehicleId}` - Get sales by vehicle
- `GET /api/sales/seller/{sellerId}` - Get sales by seller
- `POST /api/sales` - Create sale (SELLER+)

### Traceability
- `GET /api/traceability/vehicle/{vehicleId}` - Get vehicle history
- `GET /api/traceability/vehicle/{vehicleId}/paginated` - Paginated history
- `GET /api/traceability/{id}` - Get traceability event

### Health
- `GET /api/health` - API health check (public)

## 📋 Example API Requests

### 1. User Registration
```json
POST /api/auth/register
Content-Type: application/json

{
  "email": "seller@autotrace.com",
  "password": "SecurePass123!@",
  "fullName": "John Seller",
  "phone": "+1234567890",
  "role": "SELLER"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "email": "seller@autotrace.com",
  "fullName": "John Seller",
  "role": "SELLER"
}
```

### 2. User Login
```json
POST /api/auth/login
Content-Type: application/json

{
  "email": "seller@autotrace.com",
  "password": "SecurePass123!@"
}
```

### 3. Create Vehicle
```json
POST /api/vehicles
Authorization: Bearer {token}
Content-Type: application/json

{
  "brand": "Toyota",
  "model": "Camry",
  "year": 2023,
  "vin": "12345678901234567",
  "plate": "ABC-1234",
  "price": 25000.00,
  "color": "Silver",
  "kilometers": 15000,
  "description": "Used Toyota Camry in excellent condition"
}
```

**Response:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "brand": "Toyota",
  "model": "Camry",
  "year": 2023,
  "vin": "12345678901234567",
  "plate": "ABC-1234",
  "price": 25000.00,
  "color": "Silver",
  "kilometers": 15000,
  "status": "AVAILABLE",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

### 4. Create Client
```json
POST /api/clients
Authorization: Bearer {token}
Content-Type: application/json

{
  "fullName": "Jane Doe",
  "dni": "12345678",
  "email": "jane.doe@example.com",
  "phone": "+1234567890",
  "address": "123 Main St",
  "city": "New York",
  "zipCode": "10001"
}
```

### 5. Create Reservation
```json
POST /api/reservations
Authorization: Bearer {token}
Content-Type: application/json

{
  "vehicleId": "550e8400-e29b-41d4-a716-446655440000",
  "clientId": "660e8400-e29b-41d4-a716-446655440001",
  "expirationDate": "2024-02-15T23:59:59",
  "amount": 5000.00,
  "notes": "Customer interested in financing"
}
```

### 6. Create Sale
```json
POST /api/sales
Authorization: Bearer {token}
Content-Type: application/json

{
  "vehicleId": "550e8400-e29b-41d4-a716-446655440000",
  "clientId": "660e8400-e29b-41d4-a716-446655440001",
  "sellerId": "770e8400-e29b-41d4-a716-446655440002",
  "amount": 25000.00,
  "paymentMethod": "BANK_TRANSFER",
  "notes": "Sold with warranty"
}
```

### 7. Get Vehicle Traceability
```
GET /api/traceability/vehicle/550e8400-e29b-41d4-a716-446655440000
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "id": "880e8400-e29b-41d4-a716-446655440003",
    "vehicleId": "550e8400-e29b-41d4-a716-446655440000",
    "eventType": "CREATED",
    "description": "Vehicle created",
    "eventDate": "2024-01-15T10:30:00",
    "createdAt": "2024-01-15T10:30:00"
  },
  {
    "id": "880e8400-e29b-41d4-a716-446655440004",
    "vehicleId": "550e8400-e29b-41d4-a716-446655440000",
    "eventType": "RESERVED",
    "description": "Vehicle reserved by client: Jane Doe",
    "eventDate": "2024-01-15T11:15:00",
    "createdAt": "2024-01-15T11:15:00"
  },
  {
    "id": "880e8400-e29b-41d4-a716-446655440005",
    "vehicleId": "550e8400-e29b-41d4-a716-446655440000",
    "eventType": "SOLD",
    "description": "Vehicle sold to: Jane Doe | Payment method: BANK_TRANSFER",
    "eventDate": "2024-01-15T12:00:00",
    "createdAt": "2024-01-15T12:00:00"
  }
]
```

### 8. List Vehicles with Pagination
```
GET /api/vehicles?page=0&size=10&sortBy=createdAt&direction=DESC
Authorization: Bearer {token}
```

**Response:**
```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "brand": "Toyota",
      "model": "Camry",
      "year": 2023,
      "vin": "12345678901234567",
      "plate": "ABC-1234",
      "price": 25000.00,
      "status": "SOLD",
      "createdAt": "2024-01-15T10:30:00",
      "updatedAt": "2024-01-15T12:00:00"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "numberOfElements": 1,
  "size": 10,
  "number": 0,
  "first": true,
  "last": true
}
```

## ✅ Input Validation

All endpoints validate input using Jakarta Validation annotations:

- **Email**: Must be valid email format
- **Phone**: Valid phone format (+country-code format)
- **VIN**: Exactly 17 characters
- **DNI**: 7-15 characters
- **Price/Amount**: Must be greater than 0
- **Dates**: Future dates required for expirations

## 🛡️ Error Handling

Global exception handler returns consistent error responses:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Error",
  "message": "Invalid input parameters",
  "path": "/api/vehicles",
  "validationErrors": {
    "brand": "Brand is required",
    "vin": "VIN must be 17 characters"
  }
}
```

## 🚀 Getting Started

### Prerequisites
- Java 21+
- PostgreSQL 15+
- Docker & Docker Compose (optional)

### Database Setup
The application uses PostgreSQL running in Docker:

```yaml
db:
  image: postgres:15
  environment:
    POSTGRES_USER: devuser
    POSTGRES_PASSWORD: devpass
    POSTGRES_DB: devdb
  ports:
    - "5432:5432"
```

### Configuration
Update `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://db:5432/devdb
spring.datasource.username=devuser
spring.datasource.password=devpass
spring.jpa.hibernate.ddl-auto=update
jwt.secret=your-secret-key
jwt.expiration=86400000
```

### Running the Application
```bash
# Build
./gradlew build

# Run
./gradlew bootRun

# Server starts on http://localhost:8080/api
```

## 📦 Dependencies

Core:
- Spring Boot 4.0.6
- Spring Data JPA
- Spring Security
- Spring Web

Database:
- PostgreSQL
- Hibernate

Authentication:
- JWT (io.jsonwebtoken)
- BCrypt

Utilities:
- Lombok
- Jakarta Validation

## 🔗 API Base URL

```
http://localhost:8080/api
```

## 📝 Notes

- All timestamps are in UTC
- Soft deletes preserve data integrity
- JWT tokens expire after 24 hours
- Pagination defaults: page=0, size=10
- Role-based access control is enforced on protected endpoints

## 👨‍💻 Author

Built with ❤️ for AutoTrace Pro

---

**Last Updated**: January 2024
**Version**: 1.0.0
