# Referencia Rápida API - CineVortex Frontend

## URLs Base
```
MS-USERS: http://localhost:8082
MS-CORE:  http://localhost:8085
```

## Autenticación
```javascript
// Header para endpoints protegidos
Authorization: Bearer {token}
```

---

## ENDPOINTS PÚBLICOS (Sin Token)

### Login
```javascript
POST http://localhost:8082/api/auth/login
Body: { email, password }
Response: { token, type, email }
```

### Registro
```javascript
POST http://localhost:8082/api/users/register
Body: { email, password, firstName, lastName, phoneNumber, documentType, documentNumber, role }
Response: UserResponse
```

### Listar Películas
```javascript
GET http://localhost:8085/api/movies
GET http://localhost:8085/api/movies?status=ACTIVE
GET http://localhost:8085/api/movies?title=Inception
GET http://localhost:8085/api/movies?genre=Sci-Fi
Response: MovieResponse[]
```

### Detalle de Película
```javascript
GET http://localhost:8085/api/movies/{id}
Response: MovieResponse
```

---

## ENDPOINTS AUTENTICADOS (Requieren Token)

### Perfil de Usuario
```javascript
GET http://localhost:8082/api/users/{id}
Headers: { Authorization: Bearer {token} }
Response: UserResponse
```

### Crear Compra
```javascript
POST http://localhost:8085/api/purchases
Headers: { Authorization: Bearer {token} }
Body: {
  movieId,
  totalTickets,
  paymentMethod,
  cardHolderName,
  cardLastFourDigits,
  cardType
}
Response: PurchaseResponse
```

### Historial de Compras
```javascript
GET http://localhost:8085/api/purchases/user/{userId}
Headers: { Authorization: Bearer {token} }
Response: PurchaseResponse[]
```

### Tickets de una Compra
```javascript
GET http://localhost:8085/api/purchases/{purchaseId}/tickets
Headers: { Authorization: Bearer {token} }
Response: TicketResponse[]
```

---

## ENDPOINTS ADMIN (Requieren Token + Role ADMIN)

### Crear Película
```javascript
POST http://localhost:8085/api/movies
Headers: { Authorization: Bearer {token} }
Body: { title, originalTitle, description, genre, releaseDate, director, rating, language, imageUrl, status }
Response: MovieResponse
```

### Actualizar Película
```javascript
PUT http://localhost:8085/api/movies/{id}
Headers: { Authorization: Bearer {token} }
Body: { title, originalTitle, description, genre, releaseDate, director, rating, language, imageUrl, status }
Response: MovieResponse
```

### Desactivar Película
```javascript
DELETE http://localhost:8085/api/movies/{id}
Headers: { Authorization: Bearer {token} }
Response: 200 OK
```

### Listar Usuarios (Admin)
```javascript
GET http://localhost:8082/api/admin/users
Headers: { Authorization: Bearer {token} }
Response: UserResponse[]
```

### Desactivar Usuario (Admin)
```javascript
PUT http://localhost:8082/api/admin/users/{id}/deactivate
Headers: { Authorization: Bearer {token} }
Response: 200 OK
```

---

## MODELOS DE DATOS

### UserResponse
```typescript
{
  id: number
  email: string
  firstName: string
  lastName: string
  phoneNumber: string
  documentType: string
  documentNumber: string
  role: "USER" | "ADMIN"
  status: "ACTIVE" | "INACTIVE"
  createdAt: string (ISO DateTime)
  lastLogin: string (ISO DateTime) | null
}
```

### AuthResponse
```typescript
{
  token: string
  type: "Bearer"
  email: string
}
```

### MovieResponse
```typescript
{
  id: number
  title: string
  originalTitle: string
  description: string
  genre: string
  releaseDate: string (YYYY-MM-DD)
  director: string
  rating: string
  language: string
  imageUrl: string
  status: "ACTIVE" | "INACTIVE" | "COMING_SOON"
  createdAt: string (ISO DateTime)
}
```

### PurchaseResponse
```typescript
{
  id: number
  userId: number
  movieId: number
  purchaseDate: string (ISO DateTime)
  totalTickets: number
  unitPrice: number (decimal)
  totalAmount: number (decimal)
  status: "PENDING" | "CONFIRMED" | "CANCELLED"
  createdAt: string (ISO DateTime)
}
```

### TicketResponse
```typescript
{
  id: number
  purchaseId: number
  ticketNumber: string
  seatNumber: string
  status: "VALID" | "USED" | "CANCELLED"
  qrCode: string
  createdAt: string (ISO DateTime)
  updatedAt: string (ISO DateTime)
}
```

---

## ENUMERACIONES

### Roles
- `USER`: Usuario regular
- `ADMIN`: Administrador

### Estados de Usuario
- `ACTIVE`: Activo
- `INACTIVE`: Inactivo

### Estados de Película
- `ACTIVE`: En cartelera
- `INACTIVE`: Inactiva
- `COMING_SOON`: Próximamente

### Métodos de Pago
- `CREDIT_CARD`: Tarjeta de crédito
- `DEBIT_CARD`: Tarjeta de débito
- `PSE`: PSE

### Estados de Compra
- `PENDING`: Pendiente
- `CONFIRMED`: Confirmada
- `CANCELLED`: Cancelada

### Estados de Ticket
- `VALID`: Válido
- `USED`: Usado
- `CANCELLED`: Cancelado

---

## CÓDIGOS HTTP

- `200`: OK
- `201`: Created
- `400`: Bad Request (validación fallida)
- `401`: Unauthorized (sin token o token inválido)
- `403`: Forbidden (sin permisos)
- `404`: Not Found
- `500`: Internal Server Error

---

## EJEMPLO DE USO CON FETCH

### Login
```javascript
const login = async (email, password) => {
  const response = await fetch('http://localhost:8082/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password })
  });
  
  if (response.ok) {
    const data = await response.json();
    localStorage.setItem('token', data.token);
    return data;
  }
  throw new Error('Login failed');
};
```

### Obtener Películas
```javascript
const getMovies = async (status = null) => {
  const url = status 
    ? `http://localhost:8085/api/movies?status=${status}`
    : 'http://localhost:8085/api/movies';
    
  const response = await fetch(url);
  return await response.json();
};
```

### Crear Compra
```javascript
const createPurchase = async (purchaseData) => {
  const token = localStorage.getItem('token');
  
  const response = await fetch('http://localhost:8085/api/purchases', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(purchaseData)
  });
  
  if (response.ok) {
    return await response.json();
  }
  throw new Error('Purchase failed');
};
```

### Crear Película (Admin)
```javascript
const createMovie = async (movieData) => {
  const token = localStorage.getItem('token');
  
  const response = await fetch('http://localhost:8085/api/movies', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(movieData)
  });
  
  if (response.ok) {
    return await response.json();
  }
  throw new Error('Create movie failed');
};
```

---

## EJEMPLO DE USO CON AXIOS

### Configuración Base
```javascript
import axios from 'axios';

const apiUsers = axios.create({
  baseURL: 'http://localhost:8082/api'
});

const apiCore = axios.create({
  baseURL: 'http://localhost:8085/api'
});

// Interceptor para agregar token
apiUsers.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiCore.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});
```

### Login
```javascript
const login = async (email, password) => {
  const { data } = await apiUsers.post('/auth/login', { email, password });
  localStorage.setItem('token', data.token);
  return data;
};
```

### Obtener Películas
```javascript
const getMovies = async (filters = {}) => {
  const { data } = await apiCore.get('/movies', { params: filters });
  return data;
};
```

### Crear Compra
```javascript
const createPurchase = async (purchaseData) => {
  const { data } = await apiCore.post('/purchases', purchaseData);
  return data;
};
```

---

## DECODIFICAR TOKEN JWT

```javascript
const decodeToken = (token) => {
  const base64Url = token.split('.')[1];
  const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
  const jsonPayload = decodeURIComponent(
    atob(base64)
      .split('')
      .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
      .join('')
  );
  return JSON.parse(jsonPayload);
};

// Uso
const token = localStorage.getItem('token');
const payload = decodeToken(token);
console.log(payload.userId);  // ID del usuario
console.log(payload.email);   // Email
console.log(payload.role);    // USER o ADMIN
```

---

## VALIDAR EXPIRACIÓN DE TOKEN

```javascript
const isTokenExpired = (token) => {
  const payload = decodeToken(token);
  const now = Date.now() / 1000;
  return payload.exp < now;
};

// Uso
const token = localStorage.getItem('token');
if (isTokenExpired(token)) {
  // Redirigir a login
  localStorage.removeItem('token');
  window.location.href = '/login';
}
```

---

## MANEJO DE ERRORES

```javascript
const handleApiError = (error) => {
  if (error.response) {
    switch (error.response.status) {
      case 400:
        return 'Datos inválidos';
      case 401:
        localStorage.removeItem('token');
        window.location.href = '/login';
        return 'Sesión expirada';
      case 403:
        return 'No tienes permisos';
      case 404:
        return 'Recurso no encontrado';
      case 500:
        return 'Error del servidor';
      default:
        return 'Error desconocido';
    }
  }
  return 'Error de conexión';
};
```

---

## PRECIO DE TICKETS

```javascript
const TICKET_PRICE = 15000; // Precio fijo por ticket en COP
```

---

## TIPS DE IMPLEMENTACIÓN

1. **Almacenar Token**: Usar `localStorage` o `sessionStorage`
2. **Limpiar Token**: Al hacer logout o cuando expire
3. **Validar Rol**: Verificar `role` del token antes de mostrar opciones de ADMIN
4. **Manejo de Fechas**: Usar `new Date()` para parsear fechas ISO
5. **Validación Frontend**: Validar datos antes de enviar al backend
6. **Loading States**: Mostrar indicadores de carga durante peticiones
7. **Error Handling**: Manejar todos los códigos de error HTTP
8. **CORS**: En desarrollo, los microservicios tienen CORS deshabilitado
