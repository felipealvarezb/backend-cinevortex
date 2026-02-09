# Modelo Entidad-Relación - Sistema de Compra de Entradas de Cine

## 1. Microservicio de Usuarios (User Service)

### Entidades:

#### USERS (Usuarios)
```
users
├── id (PK, UUID/BIGINT)
├── email (UNIQUE, NOT NULL)
├── password_hash (NOT NULL)
├── first_name (NOT NULL)
├── last_name (NOT NULL)
├── phone_number
├── document_type (VARCHAR) - CC, CE, Pasaporte
├── document_number (UNIQUE)
├── role (ENUM: USER, ADMIN) - DEFAULT: USER
├── status (ENUM: ACTIVE, INACTIVE) - DEFAULT: ACTIVE
├── created_at (TIMESTAMP)
├── updated_at (TIMESTAMP)
└── last_login (TIMESTAMP)
```

**Índices:**
- PRIMARY KEY (id)
- UNIQUE INDEX (email)
- UNIQUE INDEX (document_number)
- INDEX (status)
- INDEX (role)

---

## 2. Microservicio Core (Movies & Tickets Service)

### Entidades:

#### MOVIES (Películas)
```
movies
├── id (PK, UUID/BIGINT)
├── title (NOT NULL)
├── original_title
├── description (TEXT)
├── genre (VARCHAR) - Acción, Drama, Comedia, etc.
├── release_date (DATE)
├── director
├── rating (VARCHAR) - Todo público, +13, +18, etc.
├── language (VARCHAR)
├── image_url (VARCHAR) - URL de la imagen en storage
├── status (ENUM: ACTIVE, INACTIVE, COMING_SOON) - DEFAULT: ACTIVE
├── created_at (TIMESTAMP)
└── updated_at (TIMESTAMP)
```

**Índices:**
- PRIMARY KEY (id)
- INDEX (title)
- INDEX (genre)
- INDEX (status)
- INDEX (release_date)

---

#### PURCHASES (Compras)
```
purchases
├── id (PK, UUID/BIGINT)
├── user_id (FK → users.id en User Service) - NOT NULL
├── movie_id (FK → movies.id) - NOT NULL
├── purchase_date (TIMESTAMP) - DEFAULT: NOW()
├── total_tickets (INT) - NOT NULL
├── unit_price (DECIMAL(10,2)) - NOT NULL
├── total_amount (DECIMAL(10,2)) - NOT NULL
├── status (ENUM: PENDING, CONFIRMED, CANCELLED) - DEFAULT: PENDING
├── created_at (TIMESTAMP)
└── updated_at (TIMESTAMP)
```

**Índices:**
- PRIMARY KEY (id)
- INDEX (user_id)
- INDEX (movie_id)
- INDEX (purchase_date)
- INDEX (status)

**Relaciones:**
- FOREIGN KEY (movie_id) REFERENCES movies(id)
- user_id es una referencia lógica al User Service (no FK física)

---

#### TICKETS (Entradas/Boletos)
```
tickets
├── id (PK, UUID/BIGINT)
├── purchase_id (FK → purchases.id) - NOT NULL
├── ticket_number (VARCHAR, UNIQUE) - Número único del ticket
├── seat_number (VARCHAR) - Opcional para MVP
├── status (ENUM: VALID, USED, CANCELLED) - DEFAULT: VALID
├── qr_code (TEXT) - Código QR para validación
├── created_at (TIMESTAMP)
└── updated_at (TIMESTAMP)
```

**Índices:**
- PRIMARY KEY (id)
- INDEX (purchase_id)
- UNIQUE INDEX (ticket_number)
- INDEX (status)

**Relaciones:**
- FOREIGN KEY (purchase_id) REFERENCES purchases(id) ON DELETE CASCADE

---

#### PAYMENTS (Pagos)
```
payments
├── id (PK, UUID/BIGINT)
├── purchase_id (FK → purchases.id) - NOT NULL, UNIQUE
├── payment_method (ENUM: CREDIT_CARD, DEBIT_CARD, PSE) - NOT NULL
├── card_holder_name (VARCHAR)
├── card_last_four_digits (VARCHAR(4))
├── card_type (VARCHAR) - Visa, Mastercard, etc.
├── payment_date (TIMESTAMP) - DEFAULT: NOW()
├── amount (DECIMAL(10,2)) - NOT NULL
├── status (ENUM: PENDING, APPROVED, REJECTED) - DEFAULT: PENDING
├── transaction_id (VARCHAR, UNIQUE) - ID interno de transacción
├── created_at (TIMESTAMP)
└── updated_at (TIMESTAMP)
```

**Índices:**
- PRIMARY KEY (id)
- UNIQUE INDEX (purchase_id)
- UNIQUE INDEX (transaction_id)
- INDEX (status)
- INDEX (payment_date)

**Relaciones:**
- FOREIGN KEY (purchase_id) REFERENCES purchases(id) ON DELETE CASCADE

---

## 3. Diagrama Entidad-Relación

```
┌─────────────────────────────────────────────────────────────────┐
│                    USER SERVICE DATABASE                        │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                        USERS                              │  │
│  │  - id (PK)                                               │  │
│  │  - email (UNIQUE)                                        │  │
│  │  - password_hash                                         │  │
│  │  - first_name                                            │  │
│  │  - last_name                                             │  │
│  │  - phone_number                                          │  │
│  │  - document_type                                         │  │
│  │  - document_number (UNIQUE)                              │  │
│  │  - role (USER/ADMIN)                                     │  │
│  │  - status (ACTIVE/INACTIVE)                              │  │
│  │  - created_at, updated_at, last_login                    │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │ (Referencia lógica via user_id)
                              │
┌─────────────────────────────────────────────────────────────────┐
│                    CORE SERVICE DATABASE                         │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                       MOVIES                              │  │
│  │  - id (PK)                                               │  │
│  │  - title                                                 │  │
│  │  - original_title                                        │  │
│  │  - description                                           │  │
│  │  - genre                                                 │  │
│  │  - release_date                                          │  │
│  │  - director, rating                                      │  │
│  │  - language                                              │  │
│  │  - image_url                                             │  │
│  │  - status (ACTIVE/INACTIVE/COMING_SOON)                  │  │
│  │  - created_at, updated_at                                │  │
│  └──────────────────────────────────────────────────────────┘  │
│                              │                                   │
│                              │ 1:N                               │
│                              ▼                                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                     PURCHASES                             │  │
│  │  - id (PK)                                               │  │
│  │  - user_id (Ref → users.id)                              │  │
│  │  - movie_id (FK)                                         │  │
│  │  - purchase_date                                         │  │
│  │  - total_tickets                                         │  │
│  │  - unit_price, total_amount                              │  │
│  │  - status (PENDING/CONFIRMED/CANCELLED)                  │  │
│  │  - created_at, updated_at                                │  │
│  └──────────────────────────────────────────────────────────┘  │
│                    │                    │                        │
│                    │ 1:N                │ 1:1                    │
│                    ▼                    ▼                        │
│  ┌─────────────────────────┐  ┌─────────────────────────────┐  │
│  │       TICKETS           │  │        PAYMENTS              │  │
│  │  - id (PK)              │  │  - id (PK)                   │  │
│  │  - purchase_id (FK)     │  │  - purchase_id (FK, UNIQUE)  │  │
│  │  - ticket_number (UQ)   │  │  - payment_method            │  │
│  │  - seat_number          │  │  - card_holder_name          │  │
│  │  - status (VALID/USED)  │  │  - card_last_four_digits     │  │
│  │  - qr_code              │  │  - card_type                 │  │
│  │  - created_at           │  │  - payment_date              │  │
│  │  - updated_at           │  │  - amount                    │  │
│  └─────────────────────────┘  │  - status (APPROVED/etc)     │  │
│                                │  - transaction_id (UNIQUE)   │  │
│                                │  - created_at, updated_at    │  │
│                                └─────────────────────────────┘  │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

## 4. Relaciones y Cardinalidades

### User Service:
- **USERS**: Entidad independiente

### Core Service:
- **MOVIES** 1:N **PURCHASES** - Una película puede tener muchas compras
- **PURCHASES** 1:N **TICKETS** - Una compra puede tener múltiples tickets
- **PURCHASES** 1:1 **PAYMENTS** - Una compra tiene un único pago
- **USERS** (externo) 1:N **PURCHASES** - Un usuario puede tener muchas compras (referencia lógica)

## 5. Reglas de Negocio en el Modelo

1. **Usuarios**:
   - Email debe ser único
   - Documento debe ser único
   - Status ACTIVE para poder realizar compras
   - Password debe estar hasheado (bcrypt)

2. **Películas**:
   - Solo películas ACTIVE pueden ser compradas
   - image_url es obligatorio para mostrar en catálogo

3. **Compras**:
   - total_amount = unit_price * total_tickets
   - Solo usuarios autenticados pueden crear compras
   - Status CONFIRMED solo si payment.status = APPROVED

4. **Tickets**:
   - Se crean automáticamente según total_tickets de la compra
   - ticket_number debe ser único globalmente
   - qr_code se genera para cada ticket (puede contener ticket_number)
   - Status VALID al crear, USED al validar entrada

5. **Pagos**:
   - Relación 1:1 con compra
   - card_last_four_digits para seguridad (no guardar número completo)
   - transaction_id único para trazabilidad
   - amount debe coincidir con purchase.total_amount

## 6. Consideraciones de Implementación

### Integridad Referencial:
- **Dentro de Core Service**: FK físicas con ON DELETE CASCADE/RESTRICT
- **Entre servicios**: Referencias lógicas (user_id), validación via API

### Soft Delete:
- Considerar usar status INACTIVE en lugar de DELETE físico
- Mantener histórico de compras y tickets

### Auditoría:
- created_at y updated_at en todas las tablas
- Considerar tabla de auditoría para cambios críticos

### Escalabilidad:
- Usar UUID para IDs si se prevé sharding futuro
- Índices en campos de búsqueda frecuente
- Particionamiento de purchases por fecha si crece mucho

### Seguridad:
- No almacenar números de tarjeta completos
- Encriptar datos sensibles en BD
- Hash de passwords con bcrypt (factor 10-12)
