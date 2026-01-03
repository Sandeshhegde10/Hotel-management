-- Hotel Management System Database Schema

-- Create database
CREATE DATABASE IF NOT EXISTS hotel_management;
USE hotel_management;

-- Admin/User table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) DEFAULT 'ADMIN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Room table
CREATE TABLE IF NOT EXISTS rooms (
    room_id INT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(10) UNIQUE NOT NULL,
    room_type VARCHAR(50) NOT NULL,
    price_per_night DECIMAL(10, 2) NOT NULL,
    capacity INT NOT NULL,
    status VARCHAR(20) DEFAULT 'AVAILABLE',
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Customer table
CREATE TABLE IF NOT EXISTS customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20) NOT NULL,
    address TEXT,
    id_proof_type VARCHAR(50),
    id_proof_number VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Booking table
CREATE TABLE IF NOT EXISTS bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    room_id INT NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE,
    expected_check_out_date DATE NOT NULL,
    number_of_guests INT NOT NULL,
    total_amount DECIMAL(10, 2),
    advance_payment DECIMAL(10, 2) DEFAULT 0,
    status VARCHAR(20) DEFAULT 'BOOKED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE
);

-- Insert default admin user (password: admin123)
INSERT INTO users (username, password, full_name, role) 
VALUES ('admin', 'admin123', 'System Administrator', 'ADMIN');

-- Insert sample rooms
INSERT INTO rooms (room_number, room_type, price_per_night, capacity, status, description) VALUES
('101', 'Standard Single', 1500.00, 1, 'AVAILABLE', 'Cozy single room with basic amenities'),
('102', 'Standard Double', 2500.00, 2, 'AVAILABLE', 'Comfortable double bed room'),
('103', 'Deluxe', 3500.00, 2, 'AVAILABLE', 'Spacious room with premium amenities'),
('104', 'Suite', 5000.00, 4, 'AVAILABLE', 'Luxury suite with living area'),
('201', 'Standard Single', 1500.00, 1, 'AVAILABLE', 'Cozy single room with basic amenities'),
('202', 'Standard Double', 2500.00, 2, 'AVAILABLE', 'Comfortable double bed room'),
('203', 'Deluxe', 3500.00, 2, 'AVAILABLE', 'Spacious room with premium amenities'),
('204', 'Suite', 5000.00, 4, 'AVAILABLE', 'Luxury suite with living area');

-- Insert sample customers
INSERT INTO customers (first_name, last_name, email, phone, address, id_proof_type, id_proof_number) VALUES
('John', 'Doe', 'john.doe@email.com', '+1234567890', '123 Main St, City', 'Passport', 'P123456789'),
('Jane', 'Smith', 'jane.smith@email.com', '+1234567891', '456 Oak Ave, Town', 'Driver License', 'DL987654321');
