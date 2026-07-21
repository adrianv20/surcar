# 🚀 AutoTrace Pro - API Backend (Documentación)

Bienvenido a la documentación oficial del backend de **AutoTrace Pro** / **Surcar**, un sistema premium de grado de producción diseñado para la gestión integral y trazabilidad de ventas de vehículos en concesionarios.

Esta API REST está construida con **Java 17** y **Spring Boot 4.0.6**, siguiendo las mejores prácticas de desarrollo de software, seguridad basada en tokens (JWT) y arquitectura limpia.

---

## 🏗️ Arquitectura del Sistema

El proyecto sigue una arquitectura en capas limpia, lo que facilita la mantenibilidad, escalabilidad y pruebas unitarias/de integración:

```
src/main/java/com/surcar/main/
├── config/           # Configuraciones generales (Security, Cors, Cloudinary, etc.)
├── controller/       # Controladores REST (Mapeo de rutas HTTP)
├── dto/              # Objetos de Transferencia de Datos (Request/Response validation)
├── entity/           # Entidades JPA (Mapeo relacional de base de datos)
├── exception/        # Manejador global de excepciones y respuestas de error
├── repository/       # Interfaces de acceso a base de datos (Spring Data JPA)
├── security/         # Filtros y utilidades para JWT, Autenticación y Autorización
└── service/          # Capa de lógica de negocio y servicios
```

---

## 🛠️ Tecnologías y Dependencias Core

El backend aprovecha un ecosistema moderno de herramientas de Java:

| Tecnología / Librería | Versión | Propósito / Descripción |
| :--- | :--- | :--- |
| **Java** | `17` | Versión LTS de Java utilizada para compatibilidad y rendimiento. |
| **Spring Boot** | `4.0.6` | Framework principal para desarrollo de microservicios y APIs REST. |
| **Spring Security** | `4.0.6` | Módulo de seguridad para autenticación y control de accesos por roles. |
| **JSON Web Tokens (JWT)** | `0.12.3` | Implementación de `jjwt` para seguridad stateless y autenticación por tokens. |
| **PostgreSQL** | `15+` | Base de datos relacional para el almacenamiento persistente de datos. |
| **Cloudinary** | `1.38.0` | Integración para almacenamiento y optimización de imágenes en la nube. |
| **Lombok** | — | Reducción de código repetitivo (Boilerplate) mediante anotaciones. |
| **Jakarta Validation** | — | Validación robusta de datos de entrada en controladores y DTOs. |

---

## 🔐 Seguridad y Autorización (RBAC)

La API cuenta con un esquema de seguridad **Stateless** implementado con JWT.

### Roles del Sistema
*   **`ROLE_ADMIN`**: Acceso completo al sistema, incluyendo operaciones destructivas (soft delete) de registros del sistema.
*   **`ROLE_MANAGER`**: Capacidad para actualizar información comercial, modificar inventarios y ver reportes generales.
*   **`ROLE_SELLER`**: Capacidad para registrar vehículos, clientes, crear reservas y registrar ventas.

> [!NOTE]
> Todos los endpoints bajo la ruta `/api/**` requieren que el encabezado `Authorization: Bearer <TOKEN>` esté presente y sea válido, excepto los endpoints públicos de `/api/auth/**` y `/api/health`.

---

## 🗄️ Esquema de Base de Datos y Entidades

El modelo relacional está diseñado para asegurar la consistencia del negocio mediante restricciones y preservación de datos histórica:

```mermaid
erDiagram
    USERS ||--o{ SALES : "registra"
    CLIENTS ||--o{ RESERVATIONS : "realiza"
    CLIENTS ||--o{ SALES : "compra"
    VEHICLES ||--o{ RESERVATIONS : "tiene"
    VEHICLES ||--o{ SALES : "se vende en"
    VEHICLES ||--o{ TRACEABILITY : "registra historial"
    
    USERS {
        UUID id PK
        String email UK
        String password
        String fullName
        String phone
        String role
        Boolean deleted
    }
    
    VEHICLES {
        UUID id PK
        String brand
        String model
        Integer year
        String vin UK
        String plate UK
        BigDecimal price
        String color
        Integer kilometers
        String status "AVAILABLE | RESERVED | SOLD"
        Boolean deleted
    }

    CLIENTS {
        UUID id PK
        String fullName
        String dni UK
        String email UK
        String phone
        String address
        String city
        String zipCode
        Boolean deleted
    }

    RESERVATIONS {
        UUID id PK
        UUID vehicleId FK
        UUID clientId FK
        LocalDateTime expirationDate
        BigDecimal amount
        String notes
        String status "ACTIVE | CANCELLED | EXPIRED"
        Boolean deleted
    }

    SALES {
        UUID id PK
        UUID vehicleId FK
        UUID clientId FK
        UUID sellerId FK
        BigDecimal amount
        String paymentMethod "CASH | BANK_TRANSFER | FINANCING | CARD"
        String notes
        LocalDateTime saleDate
    }

    TRACEABILITY {
        UUID id PK
        UUID vehicleId FK
        String eventType "CREATED | RESERVED | RESERVATION_CANCELLED | SOLD | UPDATED"
        String description
        LocalDateTime eventDate
    }
```

---

## 🔄 Ciclo de Vida del Vehículo y Reglas de Negocio

El flujo de estados de los vehículos está controlado estrictamente por la lógica de servicios:

```mermaid
stateDiagram-v2
    [*] --> AVAILABLE : Creado en Sistema (Genera Trazabilidad CREATED)
    AVAILABLE --> RESERVED : Crear Reserva (Genera Trazabilidad RESERVED)
    RESERVED --> AVAILABLE : Expiración / Cancelación (Genera Trazabilidad RESERVATION_CANCELLED)
    AVAILABLE --> SOLD : Registrar Venta (Genera Trazabilidad SOLD)
    RESERVED --> SOLD : Confirmar Venta (Genera Trazabilidad SOLD)
    SOLD --> [*] : Vehículo Entregado (Historial Completo Guardado)
```

### Reglas Críticas
1.  **Venta Única**: No se puede registrar la venta de un vehículo que ya tiene el estado `SOLD`.
2.  **Reserva Exclusiva**: No se puede reservar un vehículo que ya esté `RESERVED` o `SOLD`.
3.  **Preservación de Datos (Soft Delete)**: Las entidades `User`, `Vehicle` y `Client` no se eliminan físicamente de la base de datos para no corromper el historial de ventas. En su lugar, se actualiza el atributo `deleted = true`.
4.  **Trazabilidad Inmutable**: Cada cambio de estado genera un registro en la tabla `traceability` con marcas de tiempo en formato UTC.

---

## 📚 Endpoints de la API

### Autenticación y Cuentas
| Método | Endpoint | Descripción | Rol Mínimo |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Registro de nuevo usuario (Vendedor/Manager) | Público |
| `POST` | `/api/auth/login` | Inicio de sesión, devuelve token JWT | Público |

### Vehículos (Inventario)
| Método | Endpoint | Descripción | Rol Mínimo |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/vehicles` | Listar vehículos con paginación y ordenamiento | `SELLER` |
| `GET` | `/api/vehicles/{id}` | Obtener detalles de un vehículo | `SELLER` |
| `POST` | `/api/vehicles` | Registrar nuevo vehículo al inventario | `SELLER` |
| `PUT` | `/api/vehicles/{id}` | Actualizar datos de un vehículo | `MANAGER` |
| `DELETE` | `/api/vehicles/{id}` | Borrado lógico de un vehículo | `ADMIN` |
| `GET` | `/api/vehicles/status/{status}`| Filtrar vehículos por su estado actual | `SELLER` |

### Clientes
| Método | Endpoint | Descripción | Rol Mínimo |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/clients` | Obtener listado paginado de clientes | `SELLER` |
| `GET` | `/api/clients/{id}` | Detalles de un cliente específico | `SELLER` |
| `POST` | `/api/clients` | Registrar un nuevo cliente | `SELLER` |
| `PUT` | `/api/clients/{id}` | Actualizar información del cliente | `MANAGER` |
| `DELETE` | `/api/clients/{id}` | Borrado lógico de un cliente | `ADMIN` |

### Reservas
| Método | Endpoint | Descripción | Rol Mínimo |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/reservations` | Listar todas las reservas realizadas | `SELLER` |
| `GET` | `/api/reservations/{id}` | Obtener detalle de una reserva | `SELLER` |
| `GET` | `/api/reservations/client/{clientId}` | Historial de reservas de un cliente | `SELLER` |
| `POST` | `/api/reservations` | Crear una reserva de vehículo (Estado -> `RESERVED`) | `SELLER` |
| `DELETE` | `/api/reservations/{id}/cancel` | Cancelar una reserva activa (Estado -> `AVAILABLE`) | `SELLER` |

### Ventas
| Método | Endpoint | Descripción | Rol Mínimo |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/sales` | Listado paginado de transacciones de venta | `SELLER` |
| `GET` | `/api/sales/{id}` | Obtener detalles de una transacción de venta | `SELLER` |
| `GET` | `/api/sales/vehicle/{vehicleId}` | Obtener la venta asociada a un vehículo | `SELLER` |
| `GET` | `/api/sales/seller/{sellerId}` | Listar ventas concretadas por un vendedor | `SELLER` |
| `POST` | `/api/sales` | Registrar una venta (Estado -> `SOLD`) | `SELLER` |

### Trazabilidad y Auditoría
| Método | Endpoint | Descripción | Rol Mínimo |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/traceability/vehicle/{vehicleId}` | Historial completo de eventos de un vehículo | `SELLER` |
| `GET` | `/api/traceability/{id}` | Detalles de un evento de auditoría específico | `SELLER` |

---

## 📋 Ejemplos de Peticiones y Respuestas

### 1. Registro de Usuario (`POST /api/auth/register`)
**Cuerpo de la Petición:**
```json
{
  "email": "carlos.vendedor@autotrace.com",
  "password": "MiPasswordSeguro123!",
  "fullName": "Carlos Mendoza",
  "phone": "+34600123456",
  "role": "SELLER"
}
```

**Respuesta Exitosa (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJjYXJsb3MudmVuZGVkb3J...",
  "type": "Bearer",
  "email": "carlos.vendedor@autotrace.com",
  "fullName": "Carlos Mendoza",
  "role": "SELLER"
}
```

### 2. Registrar Vehículo (`POST /api/vehicles`)
**Headers:**
`Authorization: Bearer {token}`

**Cuerpo de la Petición:**
```json
{
  "brand": "Audi",
  "model": "A4 Avant",
  "year": 2022,
  "vin": "WAUZZZ8W3NA123456",
  "plate": "1234-LMX",
  "price": 38500.00,
  "color": "Gris Daytona",
  "kilometers": 45000,
  "description": "Audi A4 familiar en excelente estado con techo panorámico y faros Matrix LED."
}
```

**Respuesta Exitosa (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "brand": "Audi",
  "model": "A4 Avant",
  "year": 2022,
  "vin": "WAUZZZ8W3NA123456",
  "plate": "1234-LMX",
  "price": 38500.00,
  "color": "Gris Daytona",
  "kilometers": 45000,
  "status": "AVAILABLE",
  "createdAt": "2026-07-20T22:00:15",
  "updatedAt": "2026-07-20T22:00:15"
}
```

### 3. Registrar una Venta (`POST /api/sales`)
**Cuerpo de la Petición:**
```json
{
  "vehicleId": "550e8400-e29b-41d4-a716-446655440000",
  "clientId": "660e8400-e29b-41d4-a716-446655440001",
  "sellerId": "770e8400-e29b-41d4-a716-446655440002",
  "amount": 38500.00,
  "paymentMethod": "BANK_TRANSFER",
  "notes": "Venta cerrada con 1 año de garantía premium incluida."
}
```

---

## 🛡️ Control de Errores y Validaciones de Entrada

La API implementa un `@ControllerAdvice` para asegurar que todas las respuestas fallidas tengan la misma estructura corporativa.

### Ejemplo de Error de Validación (400 Bad Request)
Si intentas registrar un vehículo con un VIN incorrecto (menor a 17 caracteres) o campos vacíos:

```json
{
  "timestamp": "2026-07-20T22:05:10",
  "status": 400,
  "error": "Validation Error",
  "message": "Los datos proporcionados no cumplen con los requisitos de validación.",
  "path": "/api/vehicles",
  "validationErrors": {
    "vin": "El VIN debe tener exactamente 17 caracteres alfanuméricos.",
    "brand": "La marca del vehículo no puede estar vacía."
  }
}
```

---

## 🚀 Guía de Inicio y Despliegue Local

### Prerrequisitos
*   **Java Development Kit (JDK)** versión 17 o superior.
*   **PostgreSQL** (local o en Docker).
*   **Gradle** (se incluye el Gradle Wrapper en el proyecto).

### 1. Configuración de Base de Datos y Docker Compose
El proyecto incluye soporte para Docker Compose en el perfil de desarrollo, lo que facilita levantar PostgreSQL de inmediato:

```bash
# Iniciar contenedor de base de datos
docker-compose up -d
```

Si prefieres usar una base de datos local, asegúrate de crear la base de datos `devdb` y configurar tu archivo `.env` en la raíz de `surcar/main` o modificar las propiedades en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/devdb
spring.datasource.username=devuser
spring.datasource.password=devpass
spring.jpa.hibernate.ddl-auto=update
```

### 2. Configuración de Cloudinary (Imágenes)
Añade las siguientes variables de entorno para habilitar la carga de fotos de vehículos en la nube:
```env
CLOUDINARY_URL=cloudinary://<API_KEY>:<API_SECRET>@<CLOUD_NAME>
JWT_SECRET=tu_clave_secreta_super_segura_de_mas_de_256_bits
```

### 3. Compilar y Ejecutar el Servidor

Usa los scripts incluidos para compilar y ejecutar el proyecto:

```bash
# Otorgar permisos de ejecución (en Linux/macOS)
chmod +x gradlew

# Compilar el proyecto libre de tests
./gradlew build -x test

# Ejecutar el servidor en modo desarrollo
./gradlew bootRun
```

Una vez completado el inicio, la API estará disponible en **`http://localhost:8080/api`**.

---

## 🧪 Ejecución de Pruebas Unitarias y de Integración

El backend cuenta con pruebas automatizadas usando JUnit 5, Mockito y Spring Security Test:

```bash
# Ejecutar toda la suite de pruebas
./gradlew test
```

Los reportes de las pruebas se generarán automáticamente en `build/reports/tests/test/index.html`.

---

## 👨‍💻 Contribución y Autoría

Desarrollado y mantenido con ❤️ por el equipo de **AutoTrace Pro / Surcar**.  
Para consultas de soporte técnico o reporte de fallos, por favor contactar al administrador del sistema.
