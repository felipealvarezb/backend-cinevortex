# Contrato de API Backend - CineVortex
## Documento para Implementación Frontend

---

## 1. INFORMACIÓN GENERAL

### 1.1 URLs Base
```
MS-USERS:  http://localhost:8082
MS-CORE:   http://localhost:8085
```

### 1.2 Autenticación
- **Tipo**: JWT Bearer Token
- **Header**: `Authorization: Bearer {token}`
- **Expiración**: 24 horas
- **Formato del Token**: JWT estándar con claims

### 1.3 Content-Type
```
Content-Type: application/json
```

---

## 2. MICROSERVICIO DE USUARIOS (MS-USERS)

### Base URL: `http://localhost:8082`

---

### 2.1 AUTENTICACIÓN

#### 2.1.1 Login
```http
POST /api/auth/login
```

**Acceso**: Público (sin token)

**Request Body**:
```json
{
  "email": "usuario@example.com",
  "password": "password123"
}
```

**Validaciones**:
- `email`: Requerido, formato email válido
- `password`: Requerido

**Response 200 OK**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsImVtYWlsIjoidXN1YXJpb0BleGFtcGxlLmNvbSIsInJvbGUiOiJVU0VSIiwic3ViIjoidXN1YXJpb0BleGFtcGxlLmNvbSIsImlhdCI6MTcwOTU2MjAwMCwiZXhwIjoxNzA5NjQ4NDAwfQ.signature",
  "type": "Bearer",
  "email": "usuario@example.com"
}
```

**Response 400 Bad Request**:
```json
{}
```
*Nota: Credenciales inválidas retornan 400 con body vacío*

**Uso del Token**:
El token debe ser decodificado para obtener:
- `userId`: ID del usuario
- `email`: Email del usuario
- `role`: Rol (USER o ADMIN)

---

#### 2.1.2 Validar Token
```http
POST /api/auth/validate?token={jwt_token}
```

**Acceso**: Público

**Query Parameters**:
- `token`: Token JWT a validar

**Response 200 OK**:
```json
true
```

**Response 400 Bad Request**:
```json
false
```

---

### 2.2 GESTIÓN DE USUARIOS

#### 2.2.1 Registrar Usuario
```http
POST /api/users/register
```

**Acceso**: Público (sin token)

**Request Body**:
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

**Validaciones**:
- `email`: Requerido, formato email, único
- `password`: Requerido
- `firstName`: Requerido
- `lastName`: Requerido
- `phoneNumber`: Opcional
- `documentType`: Requerido (CC, CE, TI, etc.)
- `documentNumber`: Requerido
- `role`: Requerido (USER o ADMIN)

**Response 201 Created**:
```json
{
  "id": 1,
  "email": "nuevo@example.com",
  "firstName": "Juan",
  "lastName": "Pérez",
  "phoneNumber": "3001234567",
  "documentType": "CC",
  "documentNumber": "12345678",
  "role": "USER",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00",
  "lastLogin": null
}
```

**Response 400 Bad Request**:
```json
{}
```
*Nota: Email duplicado o validación fallida retorna 400*

---

#### 2.2.2 Obtener Usuario por ID
```http
GET /api/users/{id}
```

**Acceso**: Requiere autenticación

**Headers**:
```
Authorization: Bearer {token}
```

**Path Parameters**:
- `id`: ID del usuario

**Response 200 OK**:
```json
{
  "id": 1,
  "email": "usuario@example.com",
  "firstName": "Juan",
  "lastName": "Pérez",
  "phoneNumber": "3001234567",
  "documentType": "CC",
  "documentNumber": "12345678",
  "role": "USER",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00",
  "lastLogin": "2024-01-20T14:25:00"
}
```

**Response 404 Not Found**:
```json
{}
```

---

#### 2.2.3 Obtener Usuario por Email
```http
GET /api/users/email/{email}
```

**Acceso**: Requiere autenticación

**Headers**:
```
Authorization: Bearer {token}
```

**Path Parameters**:
- `email`: Email del usuario

**Response 200 OK**:
```json
{
  "id": 1,
  "email": "usuario@example.com",
  "firstName": "Juan",
  "lastName": "Pérez",
  "phoneNumber": "3001234567",
  "documentType": "CC",
  "documentNumber": "12345678",
  "role": "USER",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00",
  "lastLogin": "2024-01-20T14:25:00"
}
```

**Response 404 Not Found**:
```json
{}
```

---

#### 2.2.4 Listar Todos los Usuarios
```http
GET /api/users
```

**Acceso**: Requiere autenticación

**Headers**:
```
Authorization: Bearer {token}
```

**Response 200 OK**:
```json
[
  {
    "id": 1,
    "email": "usuario1@example.com",
    "firstName": "Juan",
    "lastName": "Pérez",
    "phoneNumber": "3001234567",
    "documentType": "CC",
    "documentNumber": "12345678",
    "role": "USER",
    "status": "ACTIVE",
    "createdAt": "2024-01-15T10:30:00",
    "lastLogin": "2024-01-20T14:25:00"
  },
  {
    "id": 2,
    "email": "admin@example.com",
    "firstName": "Admin",
    "lastName": "Sistema",
    "phoneNumber": "3009876543",
    "documentType": "CC",
    "documentNumber": "87654321",
    "role": "ADMIN",
    "status": "ACTIVE",
    "createdAt": "2024-01-10T08:00:00",
    "lastLogin": "2024-01-21T09:15:00"
  }
]
```

---

#### 2.2.5 Desactivar Usuario
```http
DELETE /api/users/{id}
```

**Acceso**: Requiere autenticación

**Headers**:
```
Authorization: Bearer {token}
```

**Path Parameters**:
- `id`: ID del usuario

**Response 200 OK**:
```
(Sin contenido)
```

**Response 404 Not Found**:
```
(Sin contenido)
```

---

### 2.3 ADMINISTRACIÓN (Solo ADMIN)

#### 2.3.1 Listar Todos los Usuarios (Admin)
```http
GET /api/admin/users
```

**Acceso**: Solo ADMIN

**Headers**:
```
Authorization: Bearer {token}
```

**Response 200 OK**:
```json
[
  {
    "id": 1,
    "email": "usuario@example.com",
    "firstName": "Juan",
    "lastName": "Pérez",
    "phoneNumber": "3001234567",
    "documentType": "CC",
    "documentNumber": "12345678",
    "role": "USER",
    "status": "ACTIVE",
    "createdAt": "2024-01-15T10:30:00",
    "lastLogin": "2024-01-20T14:25:00"
  }
]
```

**Response 403 Forbidden**: Usuario no es ADMIN

---

#### 2.3.2 Desactivar Usuario (Admin)
```http
PUT /api/admin/users/{id}/deactivate
```

**Acceso**: Solo ADMIN

**Headers**:
```
Authorization: Bearer {token}
```

**Path Parameters**:
- `id`: ID del usuario

**Response 200 OK**:
```
(Sin contenido)
```

**Response 404 Not Found**:
```
(Sin contenido)
```

**Response 403 Forbidden**: Usuario no es ADMIN

---

## 3. MICROSERVICIO CORE (MS-CORE)

### Base URL: `http://localhost:8085`

---

### 3.1 PELÍCULAS

#### 3.1.1 Crear Película
```http
POST /api/movies
```

**Acceso**: Solo ADMIN

**Headers**:
```
Authorization: Bearer {token}
```

**Request Body**:
```json
{
  "title": "Inception",
  "originalTitle": "Inception",
  "description": "A thief who steals corporate secrets through the use of dream-sharing technology",
  "genre": "Sci-Fi",
  "releaseDate": "2010-07-16",
  "director": "Christopher Nolan",
  "rating": "PG-13",
  "language": "English",
  "imageUrl": "https://example.com/inception.jpg",
  "status": "ACTIVE"
}
```

**Validaciones**:
- `title`: Requerido
- `originalTitle`: Opcional
- `description`: Opcional
- `genre`: Opcional
- `releaseDate`: Opcional (formato: YYYY-MM-DD)
- `director`: Opcional
- `rating`: Opcional
- `language`: Opcional
- `imageUrl`: Opcional
- `status`: Opcional (ACTIVE, INACTIVE, COMING_SOON)

**Response 201 Created**:
```json
{
  "id": 1,
  "title": "Inception",
  "originalTitle": "Inception",
  "description": "A thief who steals corporate secrets through the use of dream-sharing technology",
  "genre": "Sci-Fi",
  "releaseDate": "2010-07-16",
  "director": "Christopher Nolan",
  "rating": "PG-13",
  "language": "English",
  "imageUrl": "https://example.com/inception.jpg",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00"
}
```

**Response 403 Forbidden**: Usuario no es ADMIN

---

#### 3.1.2 Obtener Película por ID
```http
GET /api/movies/{id}
```

**Acceso**: Público (sin token)

**Path Parameters**:
- `id`: ID de la película

**Response 200 OK**:
```json
{
  "id": 1,
  "title": "Inception",
  "originalTitle": "Inception",
  "description": "A thief who steals corporate secrets through the use of dream-sharing technology",
  "genre": "Sci-Fi",
  "releaseDate": "2010-07-16",
  "director": "Christopher Nolan",
  "rating": "PG-13",
  "language": "English",
  "imageUrl": "https://example.com/inception.jpg",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00"
}
```

**Response 404 Not Found**:
```json
{}
```

---

#### 3.1.3 Listar Películas (con filtros)
```http
GET /api/movies
GET /api/movies?status=ACTIVE
GET /api/movies?title=Inception
GET /api/movies?genre=Sci-Fi
GET /api/movies?title=Inc&genre=Sci-Fi
```

**Acceso**: Público (sin token)

**Query Parameters** (todos opcionales):
- `status`: Filtrar por estado (ACTIVE, INACTIVE, COMING_SOON)
- `title`: Buscar por título (búsqueda parcial)
- `genre`: Filtrar por género

**Response 200 OK**:
```json
[
  {
    "id": 1,
    "title": "Inception",
    "originalTitle": "Inception",
    "description": "A thief who steals corporate secrets through the use of dream-sharing technology",
    "genre": "Sci-Fi",
    "releaseDate": "2010-07-16",
    "director": "Christopher Nolan",
    "rating": "PG-13",
    "language": "English",
    "imageUrl": "https://example.com/inception.jpg",
    "status": "ACTIVE",
    "createdAt": "2024-01-15T10:30:00"
  },
  {
    "id": 2,
    "title": "The Matrix",
    "originalTitle": "The Matrix",
    "description": "A computer hacker learns about the true nature of reality",
    "genre": "Sci-Fi",
    "releaseDate": "1999-03-31",
    "director": "Wachowski Brothers",
    "rating": "R",
    "language": "English",
    "imageUrl": "https://example.com/matrix.jpg",
    "status": "ACTIVE",
    "createdAt": "2024-01-14T09:20:00"
  }
]
```

---

#### 3.1.4 Actualizar Película
```http
PUT /api/movies/{id}
```

**Acceso**: Solo ADMIN

**Headers**:
```
Authorization: Bearer {token}
```

**Path Parameters**:
- `id`: ID de la película

**Request Body**:
```json
{
  "title": "Inception (Updated)",
  "originalTitle": "Inception",
  "description": "Updated description",
  "genre": "Sci-Fi",
  "releaseDate": "2010-07-16",
  "director": "Christopher Nolan",
  "rating": "PG-13",
  "language": "English",
  "imageUrl": "https://example.com/inception-new.jpg",
  "status": "ACTIVE"
}
```

**Response 200 OK**:
```json
{
  "id": 1,
  "title": "Inception (Updated)",
  "originalTitle": "Inception",
  "description": "Updated description",
  "genre": "Sci-Fi",
  "releaseDate": "2010-07-16",
  "director": "Christopher Nolan",
  "rating": "PG-13",
  "language": "English",
  "imageUrl": "https://example.com/inception-new.jpg",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00"
}
```

**Response 404 Not Found**:
```json
{}
```

**Response 403 Forbidden**: Usuario no es ADMIN

---

#### 3.1.5 Desactivar Película
```http
DELETE /api/movies/{id}
```

**Acceso**: Solo ADMIN

**Headers**:
```
Authorization: Bearer {token}
```

**Path Parameters**:
- `id`: ID de la película

**Response 200 OK**:
```
(Sin contenido)
```

**Response 403 Forbidden**: Usuario no es ADMIN

---

### 3.2 COMPRAS

#### 3.2.1 Crear Compra
```http
POST /api/purchases
```

**Acceso**: Requiere autenticación

**Headers**:
```
Authorization: Bearer {token}
```

**Request Body**:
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

**Validaciones**:
- `movieId`: Requerido
- `totalTickets`: Requerido, mínimo 1
- `paymentMethod`: Requerido (CREDIT_CARD, DEBIT_CARD, PSE)
- `cardHolderName`: Requerido
- `cardLastFourDigits`: Requerido, 4 dígitos
- `cardType`: Opcional (Visa, Mastercard, etc.)

**Lógica de Negocio**:
- El `userId` se extrae automáticamente del token JWT
- Se crea un registro de Purchase
- Se crea un registro de Payment
- Se generan N tickets (según totalTickets)
- Cada ticket tiene un número único y QR code
- Precio unitario: $15000 (fijo)
- Total: unitPrice * totalTickets

**Response 201 Created**:
```json
{
  "id": 1,
  "userId": 1,
  "movieId": 1,
  "purchaseDate": "2024-01-20T15:30:00",
  "totalTickets": 2,
  "unitPrice": 15000.00,
  "totalAmount": 30000.00,
  "status": "CONFIRMED",
  "createdAt": "2024-01-20T15:30:00"
}
```

**Response 400 Bad Request**:
```json
{}
```

---

#### 3.2.2 Obtener Compra por ID
```http
GET /api/purchases/{id}
```

**Acceso**: Requiere autenticación

**Headers**:
```
Authorization: Bearer {token}
```

**Path Parameters**:
- `id`: ID de la compra

**Response 200 OK**:
```json
{
  "id": 1,
  "userId": 1,
  "movieId": 1,
  "purchaseDate": "2024-01-20T15:30:00",
  "totalTickets": 2,
  "unitPrice": 15000.00,
  "totalAmount": 30000.00,
  "status": "CONFIRMED",
  "createdAt": "2024-01-20T15:30:00"
}
```

**Response 404 Not Found**:
```json
{}
```

---

#### 3.2.3 Obtener Compras por Usuario
```http
GET /api/purchases/user/{userId}
```

**Acceso**: Requiere autenticación

**Headers**:
```
Authorization: Bearer {token}
```

**Path Parameters**:
- `userId`: ID del usuario

**Response 200 OK**:
```json
[
  {
    "id": 1,
    "userId": 1,
    "movieId": 1,
    "purchaseDate": "2024-01-20T15:30:00",
    "totalTickets": 2,
    "unitPrice": 15000.00,
    "totalAmount": 30000.00,
    "status": "CONFIRMED",
    "createdAt": "2024-01-20T15:30:00"
  },
  {
    "id": 2,
    "userId": 1,
    "movieId": 3,
    "purchaseDate": "2024-01-18T12:15:00",
    "totalTickets": 1,
    "unitPrice": 15000.00,
    "totalAmount": 15000.00,
    "status": "CONFIRMED",
    "createdAt": "2024-01-18T12:15:00"
  }
]
```

---

#### 3.2.4 Obtener Compras por Película
```http
GET /api/purchases/movie/{movieId}
```

**Acceso**: Requiere autenticación

**Headers**:
```
Authorization: Bearer {token}
```

**Path Parameters**:
- `movieId`: ID de la película

**Response 200 OK**:
```json
[
  {
    "id": 1,
    "userId": 1,
    "movieId": 1,
    "purchaseDate": "2024-01-20T15:30:00",
    "totalTickets": 2,
    "unitPrice": 15000.00,
    "totalAmount": 30000.00,
    "status": "CONFIRMED",
    "createdAt": "2024-01-20T15:30:00"
  }
]
```

---

### 3.3 TICKETS

#### 3.3.1 Obtener Tickets por Compra
```http
GET /api/purchases/{purchaseId}/tickets
```

**Acceso**: Requiere autenticación

**Headers**:
```
Authorization: Bearer {token}
```

**Path Parameters**:
- `purchaseId`: ID de la compra

**Response 200 OK**:
```json
[
  {
    "id": 1,
    "purchaseId": 1,
    "ticketNumber": "TKT-1-1",
    "seatNumber": "A1",
    "status": "VALID",
    "qrCode": "QR-1-1-1706112600000",
    "createdAt": "2024-01-20T15:30:00",
    "updatedAt": "2024-01-20T15:30:00"
  },
  {
    "id": 2,
    "purchaseId": 1,
    "ticketNumber": "TKT-1-2",
    "seatNumber": "A2",
    "status": "VALID",
    "qrCode": "QR-1-2-1706112600000",
    "createdAt": "2024-01-20T15:30:00",
    "updatedAt": "2024-01-20T15:30:00"
  }
]
```

---

## 4. ENUMERACIONES Y VALORES PERMITIDOS

### 4.1 Usuario (MS-USERS)

**RoleEnum**:
- `USER`: Usuario regular
- `ADMIN`: Administrador del sistema

**StatusEnum**:
- `ACTIVE`: Usuario activo
- `INACTIVE`: Usuario desactivado

**DocumentType** (ejemplos):
- `CC`: Cédula de Ciudadanía
- `CE`: Cédula de Extranjería
- `TI`: Tarjeta de Identidad
- `PP`: Pasaporte

---

### 4.2 Películas (MS-CORE)

**MovieStatusEnum**:
- `ACTIVE`: Película activa en cartelera
- `INACTIVE`: Película inactiva
- `COMING_SOON`: Próximamente

**Genre** (ejemplos):
- `Action`
- `Comedy`
- `Drama`
- `Sci-Fi`
- `Horror`
- `Romance`
- `Thriller`

**Rating** (ejemplos):
- `G`: General Audiences
- `PG`: Parental Guidance
- `PG-13`: Parents Strongly Cautioned
- `R`: Restricted
- `NC-17`: Adults Only

---

### 4.3 Compras (MS-CORE)

**PurchaseStatusEnum**:
- `PENDING`: Compra pendiente
- `CONFIRMED`: Compra confirmada
- `CANCELLED`: Compra cancelada

**PaymentMethodEnum**:
- `CREDIT_CARD`: Tarjeta de crédito
- `DEBIT_CARD`: Tarjeta de débito
- `PSE`: PSE (Pagos Seguros en Línea)

**PaymentStatusEnum**:
- `PENDING`: Pago pendiente
- `APPROVED`: Pago aprobado
- `REJECTED`: Pago rechazado

---

### 4.4 Tickets (MS-CORE)

**TicketStatusEnum**:
- `VALID`: Ticket válido
- `USED`: Ticket usado
- `CANCELLED`: Ticket cancelado

---

## 5. CÓDIGOS DE RESPUESTA HTTP

### 5.1 Códigos de Éxito
- **200 OK**: Solicitud exitosa
- **201 Created**: Recurso creado exitosamente

### 5.2 Códigos de Error del Cliente
- **400 Bad Request**: Error de validación o datos inválidos
- **401 Unauthorized**: Token no proporcionado o inválido
- **403 Forbidden**: Sin permisos para acceder al recurso
- **404 Not Found**: Recurso no encontrado

### 5.3 Códigos de Error del Servidor
- **500 Internal Server Error**: Error interno del servidor

---

## 6. FLUJOS DE TRABAJO PRINCIPALES

### 6.1 Flujo de Registro y Login

```
1. Usuario se registra
   POST /api/users/register (MS-USERS)
   
2. Usuario inicia sesión
   POST /api/auth/login (MS-USERS)
   
3. Backend retorna token JWT
   
4. Frontend almacena token
   
5. Frontend incluye token en todas las peticiones autenticadas
   Authorization: Bearer {token}
```

---

### 6.2 Flujo de Compra de Tickets

```
1. Usuario consulta películas disponibles
   GET /api/movies?status=ACTIVE (MS-CORE)
   
2. Usuario selecciona película y cantidad de tickets
   
3. Usuario completa datos de pago
   
4. Frontend envía compra
   POST /api/purchases (MS-CORE)
   Headers: Authorization: Bearer {token}
   
5. Backend crea Purchase, Payment y Tickets
   
6. Backend retorna PurchaseResponse
   
7. Frontend consulta tickets generados
   GET /api/purchases/{purchaseId}/tickets (MS-CORE)
   
8. Frontend muestra tickets con QR codes
```

---

### 6.3 Flujo de Administración de Películas (ADMIN)

```
1. Admin inicia sesión
   POST /api/auth/login (MS-USERS)
   Token debe contener role: "ADMIN"
   
2. Admin crea película
   POST /api/movies (MS-CORE)
   Headers: Authorization: Bearer {token}
   
3. Admin actualiza película
   PUT /api/movies/{id} (MS-CORE)
   
4. Admin desactiva película
   DELETE /api/movies/{id} (MS-CORE)
```

---

## 7. MANEJO DE ERRORES

### 7.1 Errores de Validación (400)
```json
{}
```
*Nota: Los endpoints retornan body vacío en errores de validación*

### 7.2 Errores de Autenticación (401)
```
Sin token o token inválido
```

### 7.3 Errores de Autorización (403)
```
Usuario sin permisos (no es ADMIN)
```

### 7.4 Recurso No Encontrado (404)
```json
{}
```

---

## 8. CONSIDERACIONES DE SEGURIDAD

### 8.1 Almacenamiento del Token
- Usar `localStorage` o `sessionStorage`
- Limpiar token al cerrar sesión
- Verificar expiración antes de cada petición

### 8.2 Renovación de Token
- Token expira en 24 horas
- Implementar renovación automática o re-login

### 8.3 Validación de Rol
- Verificar rol del usuario antes de mostrar opciones de ADMIN
- Backend valida permisos en cada endpoint

### 8.4 HTTPS
- En producción, usar HTTPS para todas las comunicaciones

---

## 9. DATOS DE PRUEBA

### 9.1 Usuario Regular
```json
{
  "email": "user@cinevortex.com",
  "password": "user123",
  "role": "USER"
}
```

### 9.2 Usuario Administrador
```json
{
  "email": "admin@cinevortex.com",
  "password": "admin123",
  "role": "ADMIN"
}
```

### 9.3 Película de Ejemplo
```json
{
  "title": "Inception",
  "genre": "Sci-Fi",
  "director": "Christopher Nolan",
  "status": "ACTIVE"
}
```

---

## 10. CHECKLIST DE IMPLEMENTACIÓN FRONTEND

### 10.1 Autenticación
- [ ] Implementar formulario de registro
- [ ] Implementar formulario de login
- [ ] Almacenar token JWT
- [ ] Incluir token en headers de peticiones
- [ ] Implementar logout (limpiar token)
- [ ] Manejar expiración de token

### 10.2 Gestión de Usuarios
- [ ] Mostrar perfil de usuario
- [ ] Permitir consulta de usuarios (si autenticado)

### 10.3 Películas
- [ ] Listar películas disponibles
- [ ] Filtrar por estado, título, género
- [ ] Mostrar detalle de película
- [ ] CRUD de películas (solo ADMIN)

### 10.4 Compras
- [ ] Formulario de compra de tickets
- [ ] Validar datos de pago
- [ ] Mostrar confirmación de compra
- [ ] Listar historial de compras
- [ ] Mostrar tickets con QR codes

### 10.5 Administración (ADMIN)
- [ ] Panel de administración
- [ ] Gestión de películas
- [ ] Gestión de usuarios
- [ ] Validar permisos de ADMIN

### 10.6 Manejo de Errores
- [ ] Mostrar mensajes de error apropiados
- [ ] Manejar 400, 401, 403, 404, 500
- [ ] Validación de formularios en frontend

---

## 11. CONTACTO Y SOPORTE

Para dudas o problemas con la API, contactar al equipo de backend.

**Versión del Documento**: 1.0  
**Fecha**: Enero 2024  
**Microservicios**: ms-users-cinevortex v1.0, ms-core-cinevortex v1.0
