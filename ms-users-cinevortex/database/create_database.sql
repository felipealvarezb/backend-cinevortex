-- Script de creación de base de datos para CineVortex Users Service
-- Ejecutar como superusuario de PostgreSQL

-- Conectar a la base de datos cinevortex (debe existir)
\c cinevortex;

-- Crear tabla de usuarios
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    document_type VARCHAR(20) NOT NULL,
    document_number VARCHAR(50) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP,
    last_login TIMESTAMP
);

-- Crear índices para optimizar consultas
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_status ON users(status);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);
CREATE INDEX IF NOT EXISTS idx_users_document ON users(document_number);

-- Insertar usuario administrador por defecto (solo si no existe)
INSERT INTO users (email, password_hash, first_name, last_name, document_type, document_number, role, status)
SELECT 'admin@cinevortex.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9tYoWPrRvhj8jSG', 'Admin', 'CineVortex', 'CC', '00000000', 'ADMIN', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@cinevortex.com');

-- Mostrar información de la tabla creada
SELECT 'Tabla users configurada con ' || COUNT(*) || ' registros' as resultado FROM users;