-- ============================================================================
-- MODELO DE BASE DE DATOS - SISTEMA DE COMPRA DE ENTRADAS DE CINE
-- ============================================================================

-- ============================================================================
-- USER SERVICE DATABASE
-- ============================================================================

-- Tabla: USERS
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    document_type VARCHAR(20),
    document_number VARCHAR(50) UNIQUE,
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    
    INDEX idx_email (email),
    INDEX idx_status (status),
    INDEX idx_role (role),
    INDEX idx_document (document_number)
);

-- ============================================================================
-- CORE SERVICE DATABASE
-- ============================================================================

-- Tabla: MOVIES
CREATE TABLE movies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    original_title VARCHAR(255),
    description TEXT,
    genre VARCHAR(100),
    duration_minutes INT,
    release_date DATE,
    director VARCHAR(255),
    cast TEXT,
    rating VARCHAR(20),
    language VARCHAR(50),
    country VARCHAR(100),
    image_url VARCHAR(500),
    trailer_url VARCHAR(500),
    status ENUM('ACTIVE', 'INACTIVE', 'COMING_SOON') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_title (title),
    INDEX idx_genre (genre),
    INDEX idx_status (status),
    INDEX idx_release_date (release_date)
);

-- Tabla: PURCHASES
CREATE TABLE purchases (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    purchase_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_tickets INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    confirmation_code VARCHAR(50) NOT NULL UNIQUE,
    email_sent BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE RESTRICT,
    
    INDEX idx_user_id (user_id),
    INDEX idx_movie_id (movie_id),
    INDEX idx_purchase_date (purchase_date),
    INDEX idx_status (status),
    INDEX idx_confirmation_code (confirmation_code)
);

-- Tabla: TICKETS
CREATE TABLE tickets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    purchase_id BIGINT NOT NULL,
    ticket_number VARCHAR(50) NOT NULL UNIQUE,
    seat_number VARCHAR(20),
    status ENUM('VALID', 'USED', 'CANCELLED') NOT NULL DEFAULT 'VALID',
    qr_code TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (purchase_id) REFERENCES purchases(id) ON DELETE CASCADE,
    
    INDEX idx_purchase_id (purchase_id),
    INDEX idx_ticket_number (ticket_number),
    INDEX idx_status (status)
);

-- Tabla: PAYMENTS
CREATE TABLE payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    purchase_id BIGINT NOT NULL UNIQUE,
    payment_method ENUM('CREDIT_CARD', 'DEBIT_CARD', 'PSE') NOT NULL,
    card_holder_name VARCHAR(255),
    card_last_four_digits VARCHAR(4),
    card_type VARCHAR(50),
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    amount DECIMAL(10,2) NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    transaction_id VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (purchase_id) REFERENCES purchases(id) ON DELETE CASCADE,
    
    INDEX idx_purchase_id (purchase_id),
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_status (status),
    INDEX idx_payment_date (payment_date)
);

-- ============================================================================
-- DATOS DE EJEMPLO (OPCIONAL)
-- ============================================================================

-- Usuario administrador de ejemplo
INSERT INTO users (email, password_hash, first_name, last_name, document_type, document_number, role, status)
VALUES ('admin@cinema.com', '$2a$10$examplehash', 'Admin', 'Sistema', 'CC', '1234567890', 'ADMIN', 'ACTIVE');

-- Usuario cliente de ejemplo
INSERT INTO users (email, password_hash, first_name, last_name, phone_number, document_type, document_number, role, status)
VALUES ('cliente@example.com', '$2a$10$examplehash', 'Juan', 'Pérez', '3001234567', 'CC', '9876543210', 'USER', 'ACTIVE');

-- Películas de ejemplo
INSERT INTO movies (title, original_title, description, genre, duration_minutes, release_date, director, rating, language, country, image_url, status)
VALUES 
('Oppenheimer', 'Oppenheimer', 'La historia del físico J. Robert Oppenheimer y su papel en el desarrollo de la bomba atómica.', 'Drama', 180, '2023-07-21', 'Christopher Nolan', '+13', 'Inglés', 'USA', 'https://example.com/oppenheimer.jpg', 'ACTIVE'),
('Barbie', 'Barbie', 'Barbie y Ken viven en el colorido y aparentemente perfecto mundo de Barbie Land.', 'Comedia', 114, '2023-07-21', 'Greta Gerwig', 'Todo público', 'Inglés', 'USA', 'https://example.com/barbie.jpg', 'ACTIVE');
