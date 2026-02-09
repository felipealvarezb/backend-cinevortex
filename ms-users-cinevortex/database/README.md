# Scripts de Base de Datos - CineVortex Users

## Archivos incluidos

- `create_database.sql` - Script principal para crear la base de datos y tablas
- `run_database_setup.bat` - Script ejecutable para Windows

## Instrucciones de ejecución

### Opción 1: Ejecutar script batch (Windows)
```bash
run_database_setup.bat
```

### Opción 2: Ejecutar directamente con psql
```bash
psql -U postgres -f create_database.sql
```

### Opción 3: Desde pgAdmin o cliente SQL
1. Abrir pgAdmin
2. Conectar como superusuario (postgres)
3. Ejecutar el contenido de `create_database.sql`

## Requisitos previos

- PostgreSQL instalado y ejecutándose
- Usuario `postgres` con permisos de superusuario
- Cliente `psql` disponible en PATH (para scripts batch)

## Resultado esperado

- Base de datos `cinevortex_users` creada
- Tabla `users` con índices optimizados
- Usuario administrador por defecto:
  - Email: admin@cinevortex.com
  - Password: admin123