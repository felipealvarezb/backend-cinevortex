# Análisis de Arquitectura Backend - CineVortex

## Visión General del Sistema

CineVortex es un sistema de gestión de cine compuesto por dos microservicios independientes que trabajan de forma coordinada:

1. **ms-users-cinevortex**: Gestión de usuarios y autenticación
2. **ms-core-cinevortex**: Gestión de películas, compras y tickets

## Arquitectura General

### Patrón Arquitectónico
Ambos microservicios implementan **Arquitectura Hexagonal (Ports & Adapters)** con las siguientes capas:

```
├── domain/
│   ├── model/          # Entidades de dominio
│   └── ports/
│       ├── in/         # Casos de uso (interfaces)
│       └── out/        # Repositorios (interfaces)
├── application/
│   └── usecase/        # Implementación de casos de uso
└── infra/
    ├── driver/
    │   └── rest/       # Controladores REST, DTOs, Security
    └── driven/
        └── jpa/        # Implementación de repositorios
```

### Stack Tecnológico

**Común a ambos microservicios:**
- Java 21
- Spring Boot 3.4.4
- Spring WebFlux (Programación Reactiva)
- Spring Data R2DBC (Base de datos reactiva)
- PostgreSQL
- JWT para autenticación
- MapStruct para mapeo de objetos
- Flyway para migraciones de BD
- Log4j2 para logging

## Microservicio: ms-users-cinevortex

### Responsabilidades
- Registro y gestión de usuarios
- Autenticación y generación de tokens JWT
- Validación de tokens
- Administración de usuarios (solo ADMIN)

### Puerto
`8082`

### Base de Datos
`cinevortex` (PostgreSQL)

### Modelo de Dominio

**User (Usuario)**
```
- id: Long
- email: String (único)
- password: String (encriptado con BCrypt)
- firstName: String
- lastName: String
- phoneNumber: String
- documentType: String (CC, CE, TI, etc.)
- documentNumber: String
- role: RoleEnum (USER, ADMIN)
- status: StatusEnum (ACTIVE, INACTIVE)
- createdAt: LocalDateTime
- lastLogin: LocalDateTime
```

### Enumeraciones
- **RoleEnum**: USER, ADMIN
- **StatusEnum**: ACTIVE, INACTIVE

### Casos de Uso (Puertos de Entrada)

**IAuthInPort**
- `authenticate(email, password)`: Autenticar usuario y generar token JWT
- `validateToken(token)`: Validar token JWT

**IUserInPort**
- `registerUser(user)`: Registrar nuevo usuario
- `getUserById(id)`: Obtener usuario por ID
- `getUserByEmail(email)`: Obtener usuario por email
- `getAllUsers()`: Listar todos los usuarios
- `deactivateUser(id)`: Desactivar usuario

### Seguridad

**JWT Configuration**
- Secret: `myVerySecretKeyForCineVortexUsersService2024`
- Expiración: 86400000ms (24 horas)
- Algoritmo: HmacSHA256

**Claims del Token JWT:**
- `userId`: ID del usuario
- `email`: Email del usuario
- `role`: Rol del usuario (USER o ADMIN)
- `sub`: Subject (email)
- `iat`: Issued at
- `exp`: Expiration

**Reglas de Autorización:**
- `/api/auth/**`: Público
- `/api/users/register`: Público
- `/api/admin/**`: Solo ADMIN
- Resto de endpoints: Autenticado

### Endpoints Detallados

#### Autenticación

**POST /api/auth/login**
- Descripción: Iniciar sesión
- Acceso: Público
- Request Body:
```json
{
  "email": "usuario@example.com",
  "password": "password123"
}
```
- Response 200:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "email": "usuario@example.com"
}
```
- Response 400: Credenciales inválidas

**POST /api/auth/validate**
- Descripción: Validar token JWT
- Acceso: Público
- Query Param: `token`
- Response 200: `true` o `false`

#### Usuarios

**POST /api/users/register**
- Descripción: Registrar nuevo usuario
- Acceso: Público
- Request Body:
```json
{
  "email": "nuevo@example.com",
  "password": "password123",
  "firstName": "Juan",
  "lastName": "Pérez",
  "phoneNumber": "3001234567",
  "documentType": "CC",
  "documentNumber": "12345678",
  "role": "USER"
}
```
- Response 201: UserResponse
- Response 400: Error de validación

**GET /api/users/{id}**
- Descripción: Obtener usuario por ID
- Acceso: Autenticado
- Response 200: UserResponse
- Response 404: Usuario no encontrado

**GET /api/users/email/{email}**
- Descripción: Obtener usuario por email
- Acceso: Autenticado
- Response 200: UserResponse
- Response 404: Usuario no encontrado

**GET /api/users**
- Descripción: Listar todos los usuarios
- Acceso: Autenticado
- Response 200: Array de UserResponse

**DELETE /api/users/{id}**
- Descripción: Desactivar usuario
- Acceso: Autenticado
- Response 200: Vacío
- Response 404: Usuario no encontrado

#### Administración

**GET /api/admin/users**
- Descripción: Listar todos los usuarios
- Acceso: Solo ADMIN
- Response 200: Array de UserResponse

**PUT /api/admin/users/{id}/deactivate**
- Descripción: Desactivar usuario
- Acceso: Solo ADMIN
- Response 200: Vacío
- Response 404: Usuario no encontrado

## Microservicio: ms-core-cinevortex

### Responsabilidades
- Gestión de películas (CRUD)
- Gestión de compras de tickets
- Generación de tickets con QR
- Consulta de historial de compras

### Puerto
`8085`

### Base de Datos
`cinevortex` (PostgreSQL)

### Modelo de Dominio

**Movie (Película)**
```
- id: Long
- title: String
- originalTitle: String
- description: String
- genre: String
- releaseDate: LocalDate
- director: String
- rating: String
- language: String
- imageUrl: String
- status: MovieStatusEnum
- createdAt: LocalDateTime
```

**Purchase (Compra)**
```
- id: Long
- userId: Long (referencia a ms-users)
- movieId: Long
- purchaseDate: LocalDateTime
- totalTickets: Integer
- unitPrice: BigDecimal
- totalAmount: BigDecimal
- status: PurchaseStatusEnum
- createdAt: LocalDateTime
```

**Ticket (Boleta)**
```
- id: Long
- purchaseId: Long
- ticketNumber: String (único)
- seatNumber: String
- status: TicketStatusEnum
- qrCode: String
- createdAt: LocalDateTime
- updatedAt: LocalDateTime
```

**Payment (Pago)**
```
- id: Long
- purchaseId: Long
- paymentMethod: PaymentMethodEnum
- cardHolderName: String
- cardLastFourDigits: String
- cardType: String
- status: PaymentStatusEnum
- createdAt: LocalDateTime
```

### Enumeraciones
- **MovieStatusEnum**: ACTIVE, INACTIVE, COMING_SOON
- **PurchaseStatusEnum**: PENDING, CONFIRMED, CANCELLED
- **TicketStatusEnum**: VALID, USED, CANCELLED
- **PaymentMethodEnum**: CREDIT_CARD, DEBIT_CARD, PSE
- **PaymentStatusEnum**: PENDING, APPROVED, REJECTED

### Casos de Uso (Puertos de Entrada)

**IMovieInPort**
- `createMovie(movie)`: Crear película
- `getMovieById(id)`: Obtener película por ID
- `getAllMovies()`: Listar todas las películas
- `getMoviesByStatus(status)`: Filtrar por estado
- `searchMovies(title, genre)`: Buscar películas
- `updateMovie(movie)`: Actualizar película
- `deactivateMovie(id)`: Desactivar película

**IPurchaseInPort**
- `createPurchase(purchase)`: Crear compra
- `getPurchaseById(id)`: Obtener compra por ID
- `getPurchasesByUserId(userId)`: Historial de usuario
- `getPurchasesByMovieId(movieId)`: Compras por película

**ITicketInPort**
- `getTicketsByPurchaseId(purchaseId)`: Obtener tickets de una compra

### Seguridad

**Reglas de Autorización:**
- `GET /api/movies/**`: Público
- `POST /api/movies`: Solo ADMIN
- `PUT /api/movies/**`: Solo ADMIN
- `DELETE /api/movies/**`: Solo ADMIN
- `/api/purchases/**`: Autenticado
- `/api/admin/**`: Solo ADMIN

### Endpoints Detallados

#### Películas

**POST /api/movies**
- Descripción: Crear película
- Acceso: Solo ADMIN
- Request Body:
```json
{
  "title": "Inception",
  "originalTitle": "Inception",
  "description": "A thief who steals corporate secrets...",
  "genre": "Sci-Fi",
  "releaseDate": "2010-07-16",
  "director": "Christopher Nolan",
  "rating": "PG-13",
  "language": "English",
  "imageUrl": "https://example.com/inception.jpg",
  "status": "ACTIVE"
}
```
- Response 201: MovieResponse

**GET /api/movies/{id}**
- Descripción: Obtener película por ID
- Acceso: Público
- Response 200: MovieResponse
- Response 404: Película no encontrada

**GET /api/movies**
- Descripción: Listar películas con filtros opcionales
- Acceso: Público
- Query Params:
  - `status`: Filtrar por estado (ACTIVE, INACTIVE, COMING_SOON)
  - `title`: Buscar por título
  - `genre`: Filtrar por género
- Response 200: Array de MovieResponse

**PUT /api/movies/{id}**
- Descripción: Actualizar película
- Acceso: Solo ADMIN
- Request Body: CreateMovieRequest
- Response 200: MovieResponse
- Response 404: Película no encontrada

**DELETE /api/movies/{id}**
- Descripción: Desactivar película
- Acceso: Solo ADMIN
- Response 200: Vacío

#### Compras

**POST /api/purchases**
- Descripción: Crear compra de tickets
- Acceso: Autenticado
- Headers: `Authorization: Bearer {token}`
- Request Body:
```json
{
  "movieId": 1,
  "totalTickets": 2,
  "paymentMethod": "CREDIT_CARD",
  "cardHolderName": "Juan Pérez",
  "cardLastFourDigits": "1234",
  "cardType": "Visa"
}
```
- Response 201: PurchaseResponse
- Response 400: Error de validación

**GET /api/purchases/{id}**
- Descripción: Obtener compra por ID
- Acceso: Autenticado
- Response 200: PurchaseResponse
- Response 404: Compra no encontrada

**GET /api/purchases/user/{userId}**
- Descripción: Historial de compras del usuario
- Acceso: Autenticado
- Response 200: Array de PurchaseResponse

**GET /api/purchases/movie/{movieId}**
- Descripción: Compras de una película
- Acceso: Autenticado
- Response 200: Array de PurchaseResponse

**GET /api/purchases/{purchaseId}/tickets**
- Descripción: Obtener tickets de una compra
- Acceso: Autenticado
- Response 200: Array de TicketResponse

## Integración entre Microservicios

### Flujo de Autenticación
1. Usuario se registra en `ms-users` (POST /api/users/register)
2. Usuario inicia sesión en `ms-users` (POST /api/auth/login)
3. `ms-users` genera token JWT con claims (userId, email, role)
4. Frontend almacena el token
5. Frontend envía token en header `Authorization: Bearer {token}` a ambos microservicios
6. Ambos microservicios validan el token usando el mismo secret JWT

### Flujo de Compra
1. Usuario autenticado consulta películas en `ms-core` (GET /api/movies)
2. Usuario selecciona película y cantidad de tickets
3. Frontend envía compra a `ms-core` (POST /api/purchases) con token JWT
4. `ms-core` extrae `userId` del token JWT
5. `ms-core` crea Purchase, Payment y Tickets
6. `ms-core` genera QR codes para cada ticket
7. Frontend recibe PurchaseResponse con ID de compra
8. Frontend consulta tickets (GET /api/purchases/{id}/tickets)

## Consideraciones para el Frontend

### Gestión de Tokens
- Almacenar token JWT en localStorage o sessionStorage
- Incluir token en header: `Authorization: Bearer {token}`
- Implementar refresh de token antes de expiración (24h)
- Limpiar token al cerrar sesión

### Manejo de Errores HTTP
- 200: Éxito
- 201: Recurso creado
- 400: Error de validación o credenciales inválidas
- 401: No autenticado
- 403: No autorizado (sin permisos)
- 404: Recurso no encontrado
- 500: Error del servidor

### CORS
Ambos microservicios tienen CORS deshabilitado en desarrollo. En producción se debe configurar.

### Programación Reactiva
Los endpoints retornan `Mono<T>` (un elemento) o `Flux<T>` (múltiples elementos), pero el frontend los consume como JSON estándar.

## Datos de Configuración

### URLs Base
- ms-users: `http://localhost:8082`
- ms-core: `http://localhost:8085`

### Base de Datos
- Host: localhost:5432
- Database: cinevortex
- User: postgres
- Password: admin

### JWT
- Secret: `myVerySecretKeyForCineVortexUsersService2024`
- Expiración: 24 horas
- Algoritmo: HS256
