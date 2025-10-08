-- Hospital Appointment System Database Schema

-- Drop existing database if exists
DROP DATABASE IF EXISTS hospital_appointment_db;

-- Create database
CREATE DATABASE hospital_appointment_db;
USE hospital_appointment_db;

-- Users table (common for all user types)
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'DOCTOR', 'PATIENT') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Admin table
CREATE TABLE admin (
    admin_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Doctor table
CREATE TABLE doctors (
    doctor_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    qualification VARCHAR(200),
    phone VARCHAR(20),
    availability_start TIME,
    availability_end TIME,
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Patient table
CREATE TABLE patients (
    patient_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    age INT,
    gender ENUM('MALE', 'FEMALE', 'OTHER'),
    phone VARCHAR(20),
    address TEXT,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Appointments table
CREATE TABLE appointments (
    appointment_id INT PRIMARY KEY AUTO_INCREMENT,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'DECLINED', 'COMPLETED') DEFAULT 'PENDING',
    reason TEXT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_doctor_specialization ON doctors(specialization);
CREATE INDEX idx_appointment_patient ON appointments(patient_id);
CREATE INDEX idx_appointment_doctor ON appointments(doctor_id);
CREATE INDEX idx_appointment_date ON appointments(appointment_date);
CREATE INDEX idx_appointment_status ON appointments(status);

-- Insert default admin user
-- Password: admin123 (hashed with BCrypt)
INSERT INTO users (email, password_hash, role) VALUES 
('admin@hospital.com', '$2a$10$rZYd8sPrfKcqJQIJQdKkZeDvjQ3mwOQv1sMZ8V5K7YNkjQKZ0yPHW', 'ADMIN');

INSERT INTO admin (user_id, full_name, phone) VALUES 
(1, 'System Administrator', '1234567890');

-- Insert sample doctors
-- Password for all: doctor123
INSERT INTO users (email, password_hash, role) VALUES 
('dr.smith@hospital.com', '$2a$10$rZYd8sPrfKcqJQIJQdKkZeDvjQ3mwOQv1sMZ8V5K7YNkjQKZ0yPHW', 'DOCTOR'),
('dr.jones@hospital.com', '$2a$10$rZYd8sPrfKcqJQIJQdKkZeDvjQ3mwOQv1sMZ8V5K7YNkjQKZ0yPHW', 'DOCTOR'),
('dr.kumar@hospital.com', '$2a$10$rZYd8sPrfKcqJQIJQdKkZeDvjQ3mwOQv1sMZ8V5K7YNkjQKZ0yPHW', 'DOCTOR');

INSERT INTO doctors (user_id, full_name, specialization, qualification, phone, availability_start, availability_end, status) VALUES 
(2, 'Dr. John Smith', 'Cardiology', 'MD, FACC', '9876543210', '09:00:00', '17:00:00', 'ACTIVE'),
(3, 'Dr. Sarah Jones', 'Dermatology', 'MD, FAAD', '9876543211', '10:00:00', '18:00:00', 'ACTIVE'),
(4, 'Dr. Raj Kumar', 'Orthopedics', 'MBBS, MS Ortho', '9876543212', '08:00:00', '16:00:00', 'ACTIVE');

-- Insert sample patient
-- Password: patient123
INSERT INTO users (email, password_hash, role) VALUES 
('patient@example.com', '$2a$10$rZYd8sPrfKcqJQIJQdKkZeDvjQ3mwOQv1sMZ8V5K7YNkjQKZ0yPHW', 'PATIENT');

INSERT INTO patients (user_id, full_name, age, gender, phone, address) VALUES 
(5, 'John Doe', 30, 'MALE', '9876543213', '123 Main Street, City');
