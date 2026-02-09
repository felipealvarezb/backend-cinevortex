# Análisis Arquitectónico Backend - CineVortex

## 1. ARQUITECTURA GENERAL

### 1.1 Patrón Arquitectónico
**Arquitectura Hexagonal (Ports & Adapters)** con **Microservicios**

### 1.2 Stack Tecnológico
- **Framework**: Spring Boot 3.4.4
- **Paradigma**: Programación Reactiva (Spring WebFlux)
- **Base de Datos**: PostgreSQL 17.7
- **ORM**: Spring Data R2DBC (Reactive)
- **Migraciones**: Flyway
- **Seguridad**: Spring Security + JWT
- **Mapeo**: MapStruct
- **Build**: Maven

---

## 2. MICROSERVICIOS

### 2.1 User Service (ms-users-cinevortex)
**Puerto**: 8081
**Base de Datos**: cinevortex_users (PostgreSQL)
**Responsabilidad**: Gestión de usuarios y autenticación

#### Estructura de Capas:
```
users/
├── domain/              # Lógica de negocio pura
│   ├── model/          # Entidades de dominio
│   └── ports/          # Interfaces (contratos)
├── application/         # Casos de uso
│   └── usecases/       # Implementación de lógica
└── infra/              # Infraestructura
    ├── driven/         # Adaptadores de salida (BD)
    │   └── r2dbc/
    └── driver/         # Adaptadores de entrada (REST)
        └── rest/
```

#### Funcionalidades:
- Registro de usuarios
- Autenticación con JWT
- Gestión de perfiles
- Administración de usuarios (solo ADMIN)

---

### 2.2 Core Service (ms-core-cinevortex)
**Puerto**: 8085
**Base de Datos**: cinevortex (PostgreSQL)
**Responsabilidad**: Gestión de películas, compras y tickets

#### Estructura de Capas:
```
core/
├── domain/              # Lógica de negocio pura
│   ├── model/          # Entidades de dominio
│   └── ports/          # Interfaces (contratos)
├── application/         # Casos de uso
│   └── usecases/       # Implementación de lógica
└── infra/              # Infraestructura
    ├── driven/         # Adaptadores de salida (BD)
    │   └── r2dbc/
    └── driver/         # Adaptadores de entrada (REST)
        └── rest/
```

#### Funcionalidades:
- CRUD de películas
- Búsqueda y filtrado de películas
- Compra de entradas
- Generación automática de tickets
- Procesamiento de pagos

---

## 3. MODELO DE DATOS

### 3.1 User Service Database (cinevortex_users)

#### Tabla: users
```sql
users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    document_type VARCHAR(20),
    document_number VARCHAR(50) UNIQUE,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',  -- USER, ADMIN
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE, INACTIVE
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP,
    last_login TIMESTAMP
)
```

---

### 3.2 Core Service Database (cinevortex)

#### Tabla: movies
```sql
movies (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    original_title VARCHAR(255),
    description TEXT,
    genre VARCHAR(100),
    release_date DATE,
    director VARCHAR(255),
    rating VARCHAR(50),
    language VARCHAR(50),
    image_url VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE, INACTIVE, COMING_SOON
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
)
```

#### Tabla: purchases
```sql
purchases (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,  -- Referencia lógica a users
    movie_id BIGINT NOT NULL,  -- FK a movies
    purchase_date TIMESTAMP DEFAULT NOW(),
    total_tickets INTEGER NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',  -- PENDING, CONFIRMED, CANCELLED
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
)
```

#### Tabla: tickets
```sql
tickets (
    id BIGSERIAL PRIMARY KEY,
    purchase_id BIGINT NOT NULL,  -- FK a purchases
    ticket_number VARCHAR(100) UNIQUE NOT NULL,
    seat_number VARCHAR(10),
    status VARCHAR(20) NOT NULL DEFAULT 'VALID',  -- VALID, USED, CANCELLED
    qr_code TEXT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
)
```

#### Tabla: payments
```sql
payments (
    id BIGSERIAL PRIMARY KEY,
    purchase_id BIGINT UNIQUE NOT NULL,  -- FK a purchases
    payment_method VARCHAR(20) NOT NULL,  -- CREDIT_CARD, DEBIT_CARD, PSE
    card_holder_name VARCHAR(255),
    card_last_four_digits VARCHAR(4),
    card_type VARCHAR(50),
    payment_date TIMESTAMP DEFAULT NOW(),
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',  -- PENDING, APPROVED, REJECTED
    transaction_id VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
)
```

---

## 4. SEGURIDAD Y AUTENTICACIÓN

### 4.1 JWT (JSON Web Token)

#### Configuración:
- **Secret**: `myVerySecretKeyForCineVortexUsersService2024`
- **Algoritmo**: HS256 (HMAC-SHA256)
- **Expiración**: 24 horas (86400000 ms)

#### Estructura del Token:
```json
{
  "role": "USER",           // USER o ADMIN
  "userId": 3,              // ID del usuario
  "sub": "user@test.com",   // Email del usuario
  "iat": 1770475823,        // Issued at
  "exp": 1770562223         // Expiration
}
```

#### Generación:
- Se genera en User Service al hacer login
- Incluye: email (sub), role, userId
- Se firma con el secret compartido

#### Validación:
- Ambos servicios validan con el mismo secret
- Core Service extrae userId del token para asociar compras

---

### 4.2 Autorización por Endpoints

#### User Service (Puerto 8081):
| Endpoint | Método | Autenticación | Rol Requerido |
|----------|--------|---------------|---------------|
| /api/auth/login | POST | ❌ No | Público |
| /api/auth/validate | POST | ❌ No | Público |
| /api/users/register | POST | ❌ No | Público |
| /api/users/{id} | GET | ❌ No | Público |
| /api/users/email/{email} | GET | ❌ No | Público |
| /api/users/{id} | DELETE | ❌ No | Público |
| /api/admin/users | GET | ✅ Sí | ADMIN |
| /api/admin/users/{id}/deactivate | PUT | ✅ Sí | ADMIN |

#### Core Service (Puerto 8085):
| Endpoint | Método | Autenticación | Rol Requerido |
|----------|--------|---------------|---------------|
| /api/movies | GET | ❌ No | Público |
| /api/movies/{id} | GET | ❌ No | Público |
| /api/movies | POST | ✅ Sí | ADMIN |
| /api/movies/{id} | PUT | ✅ Sí | ADMIN |
| /api/movies/{id} | DELETE | ✅ Sí | ADMIN |
| /api/purchases | POST | ✅ Sí | USER/ADMIN |
| /api/purchases/{id} | GET | ✅ Sí | USER/ADMIN |
| /api/purchases/user/{userId} | GET | ✅ Sí | USER/ADMIN |
| /api/purchases/movie/{movieId} | GET | ✅ Sí | USER/ADMIN |
| /api/purchases/{purchaseId}/tickets | GET | ✅ Sí | USER/ADMIN |

---

## 5. FLUJOS DE NEGOCIO

### 5.1 Flujo de Registro y Login
```
1. Usuario → POST /api/users/register
2. User Service → Hashea password (BCrypt)
3. User Service → Guarda en BD
4. User Service → Retorna UserResponse

5. Usuario → POST /api/auth/login
6. User Service → Valida credenciales
7. User Service → Genera JWT (con role y userId)
8. User Service → Actualiza last_login
9. User Service → Retorna AuthResponse con token
```

### 5.2 Flujo de Compra de Entradas
```
1. Usuario autenticado → POST /api/purchases (con token)
2. Core Service → Valida token JWT
3. Core Service → Extrae userId del token
4. Core Service → Valida que película exista y esté ACTIVE
5. Core Service → Crea Purchase (status: PENDING)
6. Core Service → Crea Payment (status: APPROVED)
7. Core Service → Genera N tickets (según totalTickets)
8. Core Service → Actualiza Purchase (status: CONFIRMED)
9. Core Service → Retorna PurchaseResponse
```

### 5.3 Flujo de Gestión de Películas (Admin)
```
1. Admin → POST /api/auth/login
2. User Service → Retorna token con role: ADMIN
3. Admin → POST /api/movies (con token)
4. Core Service → Valida token
5. Core Service → Verifica role = ADMIN
6. Core Service → Crea película
7. Core Service → Retorna MovieResponse
```

---

## 6. COMUNICACIÓN ENTRE SERVICIOS

### 6.1 Actual
- **No hay comunicación directa** entre servicios
- Core Service valida tokens localmente usando el mismo JWT secret
- user_id en purchases es una referencia lógica (no FK física)

### 6.2 Recomendado para Producción
- Implementar cliente HTTP (WebClient/Feign)
- Core Service consulta User Service para validar usuarios
- Implementar circuit breaker para resiliencia

---

## 7. CORS (Cross-Origin Resource Sharing)

### Configuración Actual:
```java
allowedOrigins: ["http://localhost:3000", "http://localhost:4200"]
allowedMethods: ["GET", "POST", "PUT", "DELETE", "OPTIONS"]
allowedHeaders: ["*"]
allowCredentials: true
```

### Para Frontend:
- React: puerto 3000
- Angular: puerto 4200
- Puede hacer peticiones desde estos orígenes
- Debe incluir credenciales (cookies, headers de auth)

---

## 8. MANEJO DE ERRORES

### Códigos HTTP Utilizados:
- **200 OK**: Operación exitosa
- **201 Created**: Recurso creado
- **400 Bad Request**: Datos inválidos o error de validación
- **401 Unauthorized**: Token faltante o inválido
- **403 Forbidden**: Sin permisos (rol incorrecto)
- **404 Not Found**: Recurso no encontrado
- **500 Internal Server Error**: Error del servidor

### Formato de Error:
```json
{
  "timestamp": "2026-02-07T10:00:00",
  "path": "/api/movies",
  "status": 400,
  "error": "Bad Request",
  "message": "Title is required"
}
```

---

## 9. VALIDACIONES

### User Service:
- Email formato válido
- Password no vacío
- Nombres no vacíos
- Documento único
- Email único

### Core Service:
- Título de película no vacío
- Total tickets mínimo 1
- Payment method requerido
- Card holder name requerido
- Card last four digits: exactamente 4 dígitos

---

## 10. CARACTERÍSTICAS REACTIVAS

### Tipos de Retorno:
- **Mono<T>**: 0 o 1 elemento (operaciones individuales)
- **Flux<T>**: 0 a N elementos (listas, streams)

### Ventajas:
- No bloqueante
- Mejor uso de recursos
- Escalabilidad
- Backpressure automático

### Para Frontend:
- Las respuestas son estándar JSON
- No requiere cliente reactivo
- Funciona con fetch/axios normal

---

## 11. CONSIDERACIONES PARA PRODUCCIÓN

### Pendientes:
1. ❌ Envío de emails de confirmación
2. ❌ Almacenamiento de imágenes en S3/Azure
3. ❌ Generación real de códigos QR
4. ❌ Paginación en listados
5. ❌ Caché con Redis
6. ❌ Rate limiting
7. ❌ Logs estructurados
8. ❌ Métricas y monitoreo
9. ❌ Tests unitarios e integración
10. ❌ Documentación Swagger/OpenAPI

### Implementado:
1. ✅ Autenticación JWT
2. ✅ Autorización por roles
3. ✅ CORS configurado
4. ✅ Validaciones de entrada
5. ✅ Manejo de errores
6. ✅ Arquitectura hexagonal
7. ✅ Programación reactiva
8. ✅ Migraciones de BD

---

## 12. VARIABLES DE ENTORNO

### User Service (application.properties):
```properties
# Database
spring.r2dbc.url=r2dbc:postgresql://localhost:5432/cinevortex_users
spring.r2dbc.username=postgres
spring.r2dbc.password=admin

# Flyway
spring.flyway.url=jdbc:postgresql://localhost:5432/cinevortex_users
spring.flyway.user=postgres
spring.flyway.password=admin

# Server
server.port=8081

# JWT
jwt.secret=myVerySecretKeyForCineVortexUsersService2024
jwt.expiration=86400000
```

### Core Service (application.properties):
```properties
# Database
spring.r2dbc.url=r2dbc:postgresql://localhost:5432/cinevortex
spring.r2dbc.username=postgres
spring.r2dbc.password=admin

# Flyway
spring.flyway.url=jdbc:postgresql://localhost:5432/cinevortex
spring.flyway.user=postgres
spring.flyway.password=admin

# Server
server.port=8085

# JWT (mismo secret que User Service)
jwt.secret=myVerySecretKeyForCineVortexUsersService2024
jwt.expiration=86400000
```

---

## 13. DEPENDENCIAS PRINCIPALES

### Comunes:
- spring-boot-starter-webflux
- spring-boot-starter-data-r2dbc
- spring-boot-starter-security
- r2dbc-postgresql
- flyway-core
- lombok
- mapstruct
- jjwt (JWT)

### Específicas User Service:
- spring-security-crypto (BCrypt)

### Específicas Core Service:
- spring-boot-starter-validation

---

## 14. PATRONES DE DISEÑO UTILIZADOS

1. **Hexagonal Architecture**: Separación de capas
2. **Dependency Injection**: Spring IoC
3. **Repository Pattern**: Acceso a datos
4. **DTO Pattern**: Transferencia de datos
5. **Builder Pattern**: Construcción de objetos (Lombok)
6. **Strategy Pattern**: Casos de uso intercambiables
7. **Adapter Pattern**: Adaptadores de infraestructura

---

## 15. RECOMENDACIONES PARA FRONTEND

### 15.1 Gestión de Estado
- Guardar token JWT en localStorage/sessionStorage
- Guardar información del usuario (id, email, role)
- Limpiar al hacer logout

### 15.2 Interceptores HTTP
- Agregar token automáticamente en headers
- Manejar errores 401 (redirigir a login)
- Manejar errores 403 (sin permisos)

### 15.3 Rutas Protegidas
- Validar role antes de mostrar rutas de admin
- Redirigir a login si no hay token
- Validar token al cargar la aplicación

### 15.4 UX
- Mostrar loading durante peticiones
- Mostrar mensajes de error claros
- Confirmar acciones destructivas (delete)
- Validar formularios antes de enviar

---

## 16. DIAGRAMA DE ARQUITECTURA

```
┌─────────────────────────────────────────────────────────────┐
│                        FRONTEND                              │
│              (React/Angular/Vue - Puerto 3000/4200)          │
└────────────────────┬────────────────────────────────────────┘
                     │ HTTP/REST + JWT
                     │
        ┌────────────┴────────────┐
        │                         │
        ▼                         ▼
┌──────────────────┐    ┌──────────────────┐
│  USER SERVICE    │    │   CORE SERVICE   │
│   Puerto 8081    │    │   Puerto 8085    │
│                  │    │                  │
│ - Autenticación  │    │ - Películas      │
│ - Usuarios       │    │ - Compras        │
│ - JWT            │    │ - Tickets        │
│                  │    │ - Pagos          │
└────────┬─────────┘    └────────┬─────────┘
         │                       │
         │                       │
         ▼                       ▼
┌──────────────────┐    ┌──────────────────┐
│   PostgreSQL     │    │   PostgreSQL     │
│ cinevortex_users │    │   cinevortex     │
└──────────────────┘    └──────────────────┘
```

---

## 17. LOGS Y DEBUGGING

### Niveles de Log:
- **DEBUG**: Spring Security, Web, R2DBC
- **INFO**: Aplicación, Flyway
- **ERROR**: Excepciones

### Para Debugging:
```properties
logging.level.org.springframework.security=DEBUG
logging.level.org.springframework.web=DEBUG
logging.level.com.cinema.vortex=DEBUG
```

---

## 18. TESTING

### Herramientas Recomendadas:
- **Postman**: Colecciones de endpoints
- **curl**: Pruebas rápidas
- **HTTPie**: Alternativa más legible
- **JMeter**: Pruebas de carga

### Datos de Prueba:
- Usuario regular: user@test.com / password123
- Usuario admin: admin@test.com / password123 (actualizar rol en BD)
- Película de prueba: Oppenheimer, Barbie, etc.

---

**Documento generado**: 2026-02-07
**Versión**: 1.0
**Autor**: Arquitecto Senior - Amazon Q
