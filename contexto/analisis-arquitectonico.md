# Análisis Arquitectónico - Sistema de Compra de Entradas de Cine

## 1. Visión General del Sistema

Sistema web para la compra de entradas de películas en cartelera, dirigido a salas de cine en Colombia. Permite a usuarios registrados comprar tickets y a administradores gestionar películas y clientes.

## 2. Arquitectura Propuesta: Microservicios

### 2.1 Microservicio de Usuarios (User Service)
**Responsabilidades:**
- Gestión de registro y autenticación de clientes
- Administración de perfiles de usuario
- Control de acceso y autorización
- Consulta e inhabilitación de clientes (para administradores)

**Funcionalidades principales:**
- Registro de nuevos clientes
- Login/Logout
- Gestión de perfil de usuario
- Consulta de usuarios (admin)
- Inhabilitación de usuarios (admin)
- Validación de tokens/sesiones

### 2.2 Microservicio Core (Movies & Tickets Service)
**Responsabilidades:**
- Gestión completa de películas (CRUD)
- Gestión de compras de entradas
- Búsqueda y filtrado de películas
- Procesamiento de pagos (registro en BD)
- Notificaciones por correo

**Funcionalidades principales:**
- CRUD de películas con imágenes
- Búsqueda y filtrado de películas
- Compra de entradas (múltiples tickets)
- Registro de información de pago
- Consulta de compras realizadas
- Envío de confirmación por correo

## 3. Justificación de la Separación

### Ventajas de esta arquitectura:
1. **Separación de responsabilidades**: Usuarios vs. Lógica de negocio core
2. **Escalabilidad independiente**: El servicio de películas/compras puede escalar más que usuarios
3. **Despliegue independiente**: Cambios en películas no afectan autenticación
4. **Seguridad**: Aislamiento de datos sensibles de usuarios
5. **Mantenibilidad**: Equipos pueden trabajar independientemente

### Consideraciones:
- **Comunicación entre servicios**: REST API o mensajería asíncrona
- **Consistencia de datos**: Eventual consistency para operaciones no críticas
- **Autenticación**: JWT tokens generados por User Service, validados por ambos
- **Base de datos**: Cada microservicio con su propia BD (patrón Database per Service)

## 4. Componentes Adicionales Necesarios

### 4.1 API Gateway
- Punto de entrada único para clientes
- Enrutamiento a microservicios
- Autenticación centralizada
- Rate limiting y throttling

### 4.2 Servicio de Almacenamiento
- AWS S3 / Azure Blob Storage / Google Cloud Storage
- Almacenamiento de imágenes de películas
- URLs públicas para acceso

### 4.3 Servicio de Email
- AWS SES / SendGrid / Mailgun
- Envío de confirmaciones de compra
- Templates de correo

### 4.4 Base de Datos
- **User Service**: PostgreSQL/MySQL (datos relacionales de usuarios)
- **Core Service**: PostgreSQL/MySQL (películas, compras, tickets)

## 5. Flujos Principales

### 5.1 Flujo de Registro y Login
1. Usuario se registra → User Service
2. User Service valida y almacena datos
3. Retorna token JWT
4. Cliente usa token para operaciones autenticadas

### 5.2 Flujo de Compra de Entradas
1. Usuario autenticado busca película → Core Service
2. Selecciona película y cantidad de tickets
3. Ingresa información de pago
4. Core Service valida con User Service (token)
5. Core Service registra compra y pago
6. Core Service envía email de confirmación
7. Retorna confirmación al usuario

### 5.3 Flujo de Administración
1. Admin se autentica → User Service
2. Admin gestiona películas → Core Service
3. Admin consulta/inhabilita usuarios → User Service
4. Admin consulta compras → Core Service

## 6. Consideraciones de Seguridad

- **Autenticación**: JWT con refresh tokens
- **Autorización**: Roles (USER, ADMIN)
- **Encriptación**: HTTPS en todas las comunicaciones
- **Datos sensibles**: Hash de contraseñas (bcrypt)
- **Validación**: Input validation en todos los endpoints
- **CORS**: Configuración adecuada para frontend

## 7. Consideraciones de Rendimiento

- **Caché**: Redis para datos frecuentes (películas en cartelera)
- **Paginación**: En listados de películas y compras
- **Índices**: En campos de búsqueda frecuente
- **CDN**: Para imágenes de películas
- **Compresión**: Gzip en respuestas API

## 8. Stack Tecnológico Recomendado

### Backend:
- **Lenguaje**: Java (Spring Boot) / Node.js (Express/NestJS) / Python (FastAPI)
- **Base de datos**: PostgreSQL
- **Cache**: Redis
- **Message Queue**: RabbitMQ / Apache Kafka (opcional para eventos)

### Infraestructura:
- **Contenedores**: Docker
- **Orquestación**: Kubernetes / Docker Compose
- **Cloud**: AWS / Azure / GCP
- **Storage**: S3 / Azure Blob
- **Email**: AWS SES / SendGrid

### Monitoreo:
- **Logs**: ELK Stack (Elasticsearch, Logstash, Kibana)
- **Métricas**: Prometheus + Grafana
- **Tracing**: Jaeger / Zipkin

## 9. Fases de Implementación (MVP)

### Fase 1: Fundamentos
- Setup de proyectos y bases de datos
- User Service: Registro y login
- Core Service: CRUD películas básico

### Fase 2: Funcionalidad Core
- Búsqueda y filtrado de películas
- Compra de entradas
- Integración entre servicios

### Fase 3: Completar MVP
- Gestión de imágenes
- Envío de emails
- Panel de administración
- Testing y ajustes

## 10. Riesgos y Mitigaciones

| Riesgo | Impacto | Mitigación |
|--------|---------|------------|
| Complejidad de microservicios | Alto | Documentación clara, contratos API bien definidos |
| Latencia entre servicios | Medio | Caché, optimización de queries |
| Consistencia de datos | Medio | Transacciones distribuidas, eventos |
| Curva de aprendizaje | Medio | Capacitación, pair programming |
| Costos de infraestructura | Bajo | Empezar con servicios gratuitos/económicos |
