# Microservicio de Usuarios - CineVortex

## Descripción
Microservicio responsable de la gestión de usuarios del sistema CineVortex, incluyendo registro, autenticación y administración de usuarios.

## Tecnologías
- Java 21
- Spring Boot 3.4.4
- Spring WebFlux (Reactive)
- Spring Data R2DBC
- PostgreSQL
- JWT para autenticación
- MapStruct para mapeo
- Flyway para migraciones

## Funcionalidades

### Usuarios
- Registro de nuevos usuarios
- Consulta de usuarios por ID y email
- Actualización de perfil de usuario
- Desactivación de usuarios

### Autenticación
- Login con email y contraseña
- Generación de tokens JWT
- Validación de tokens

### Administración
- Consulta de todos los usuarios (solo admin)
- Desactivación de usuarios (solo admin)

## Endpoints

### Autenticación
- `POST /api/auth/login` - Iniciar sesión
- `POST /api/auth/validate` - Validar token

### Usuarios
- `POST /api/users/register` - Registrar usuario
- `GET /api/users/{id}` - Obtener usuario por ID
- `GET /api/users/email/{email}` - Obtener usuario por email
- `DELETE /api/users/{id}` - Desactivar usuario

### Administración
- `GET /api/admin/users` - Listar todos los usuarios
- `PUT /api/admin/users/{id}/deactivate` - Desactivar usuario

## Configuración

### Base de datos
```properties
spring.r2dbc.url=r2dbc:postgresql://localhost:5432/cinevortex_users
spring.r2dbc.username=postgres
spring.r2dbc.password=password
```

### JWT
```properties
jwt.secret=myVerySecretKeyForCineVortexUsersService2024
jwt.expiration=86400000
```

## Ejecución

1. Crear base de datos PostgreSQL: `cinevortex_users`
2. Ejecutar: `mvn spring-boot:run`
3. El servicio estará disponible en: `http://localhost:8081`

## Modelo de Usuario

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
  "createdAt": "2024-01-01T10:00:00",
  "lastLogin": "2024-01-01T10:00:00"
}
```

## Roles
- `USER`: Usuario regular
- `ADMIN`: Administrador del sistema

## Estados
- `ACTIVE`: Usuario activo
- `INACTIVE`: Usuario desactivado