-- Create Databases
CREATE DATABASE IF NOT EXISTS user_db;
CREATE DATABASE IF NOT EXISTS customer_db;
CREATE DATABASE IF NOT EXISTS account_db;
CREATE DATABASE IF NOT EXISTS payment_db;

-- =====================================================
-- USER DATABASE
-- =====================================================
USE user_db;

-- Roles Table
CREATE TABLE IF NOT EXISTS roles (
    role_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255)
);

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone_number VARCHAR(20),
    role_id BIGINT NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES roles(role_id)
);

-- OAuth Tokens Table
CREATE TABLE IF NOT EXISTS oauth_tokens (
    token_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    access_token VARCHAR(500) NOT NULL,
    refresh_token VARCHAR(500),
    token_type VARCHAR(20) DEFAULT 'Bearer',
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Insert Roles
INSERT INTO roles (role_name, description) VALUES 
('ROLE_ADMIN', 'Administrator with full access'),
('ROLE_CUSTOMER', 'Customer with limited access')
ON DUPLICATE KEY UPDATE description=VALUES(description);

-- Insert Users (Password: password123 - BCrypt hashed)
-- Note: These are sample passwords. Use actual BCrypt hashed passwords in production
INSERT INTO users (username, password, email, first_name, last_name, phone_number, role_id) VALUES
('admin', '$2a$10$XH.Nd1RGdWdHE/OQ7/1cMu5h5xj7xKlqLZGxH0yJEK5Xpl5uqr3.K', 'admin@gmail.com', 'Admin', 'User', '1234567890', 1),
('customer', '$2a$10$XH.Nd1RGdWdHE/OQ7/1cMu5h5xj7xKlqLZGxH0yJEK5Xpl5uqr3.K', 'customer@gmail.com', 'Customer', 'User', '9876543210', 2),
('customer', '$2a$10$XH.Nd1RGdWdHE/OQ7/1cMu5h5xj7xKlqLZGxH0yJEK5Xpl5uqr3.K', 'customer1@email.com', 'Customer', 'User', '5551234567', 2)
ON DUPLICATE KEY UPDATE email=VALUES(email);

-- =====================================================
-- CUSTOMER DATABASE
-- =====================================================
USE customer_db;

-- Customers Table
CREATE TABLE IF NOT EXISTS customers (
    customer_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE NOT NULL,
    customer_number VARCHAR(20) UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(10),
    nationality VARCHAR(50),
    occupation VARCHAR(100),
    employer_name VARCHAR(100),
    annual_income DECIMAL(15,2),
    verified BOOLEAN DEFAULT FALSE,
    kyc_status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Addresses Table
CREATE TABLE IF NOT EXISTS addresses (
    address_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    street VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    zip_code VARCHAR(20) NOT NULL,
    country VARCHAR(100) NOT NULL,
    address_type VARCHAR(20) DEFAULT 'PERMANENT',
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE
);

-- KYC Documents Table
CREATE TABLE IF NOT EXISTS kyc_documents (
    document_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    document_number VARCHAR(100) NOT NULL,
    document_path VARCHAR(500),
    verification_status VARCHAR(20) DEFAULT 'PENDING',
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE
);

-- Insert Sample Customers
INSERT INTO customers (user_id, customer_number, full_name, date_of_birth, gender, nationality, occupation, verified, kyc_status) VALUES
(2, 'CUST00001', 'Customer User', '1990-05-15', 'Male', 'USA', 'Software Engineer', TRUE, 'VERIFIED'),
(3, 'CUST00002', 'Customer1 User', '1985-08-22', 'Female', 'USA', 'Business Analyst', TRUE, 'VERIFIED')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name);

-- Insert Sample Addresses
INSERT INTO addresses (customer_id, street, city, state, zip_code, country) VALUES
(1, '123 Main St', 'New York', 'NY', '10001', 'USA'),
(2, '456 Oak Ave', 'Los Angeles', 'CA', '90001', 'USA')
ON DUPLICATE KEY UPDATE street=VALUES(street);

-- =====================================================
-- ACCOUNT DATABASE
-- =====================================================
USE account_db;

-- Accounts Table
CREATE TABLE IF NOT EXISTS accounts (
    account_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    balance DECIMAL(15,2) DEFAULT 0.00,
    currency VARCHAR(10) DEFAULT 'USD',
    status VARCHAR(20) DEFAULT 'ACTIVE',
    minimum_balance DECIMAL(15,2) DEFAULT 0.00,
    interest_rate DECIMAL(5,2) DEFAULT 0.00,
    open_date DATE NOT NULL,
    close_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Account Types Table
CREATE TABLE IF NOT EXISTS account_types (
    type_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type_name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255),
    minimum_balance DECIMAL(15,2),
    interest_rate DECIMAL(5,2)
);

-- Insert Account Types
INSERT INTO account_types (type_name, description, minimum_balance, interest_rate) VALUES
('SAVINGS', 'Savings Account with Interest', 500.00, 2.5),
('CHECKING', 'Checking Account for Daily Transactions', 0.00, 0.0),
('FIXED_DEPOSIT', 'Fixed Deposit Account with Higher Interest', 1000.00, 5.0)
ON DUPLICATE KEY UPDATE description=VALUES(description);

-- Insert Sample Accounts
INSERT INTO accounts (customer_id, account_number, account_type, balance, status, minimum_balance, interest_rate, open_date) VALUES
(1, 'ACC1000000001', 'SAVINGS', 5000.00, 'ACTIVE', 500.00, 2.5, '2024-01-01'),
(1, 'ACC1000000002', 'CHECKING', 2500.00, 'ACTIVE', 0.00, 0.0, '2024-01-01'),
(2, 'ACC1000000003', 'SAVINGS', 8000.00, 'ACTIVE', 500.00, 2.5, '2024-01-15')
ON DUPLICATE KEY UPDATE balance=VALUES(balance);

-- =====================================================
-- PAYMENT DATABASE
-- =====================================================
USE payment_db;

-- Payments Table
CREATE TABLE IF NOT EXISTS payments (
    payment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    from_account_id BIGINT,
    to_account_id BIGINT,
    amount DECIMAL(15,2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'USD',
    transaction_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    description VARCHAR(500),
    reference_number VARCHAR(50) UNIQUE NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Transactions Table
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_id BIGINT NOT NULL,
    payment_id BIGINT,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    balance_before DECIMAL(15,2) NOT NULL,
    balance_after DECIMAL(15,2) NOT NULL,
    description VARCHAR(500),
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (payment_id) REFERENCES payments(payment_id) ON DELETE SET NULL
);

-- Insert Sample Payments
INSERT INTO payments (from_account_id, to_account_id, amount, transaction_type, status, description, reference_number) VALUES
(NULL, 1, 5000.00, 'DEPOSIT', 'COMPLETED', 'Initial Deposit', 'REF1000000001'),
(NULL, 2, 2500.00, 'DEPOSIT', 'COMPLETED', 'Initial Deposit', 'REF1000000002'),
(1, 2, 500.00, 'TRANSFER', 'COMPLETED', 'Transfer to checking', 'REF1000000003'),
(NULL, 3, 8000.00, 'DEPOSIT', 'COMPLETED', 'Initial Deposit', 'REF1000000004')
ON DUPLICATE KEY UPDATE status=VALUES(status);

-- =====================================================
-- Create Indexes for Performance
-- =====================================================

-- User Database Indexes
USE user_db;
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role_id);

-- Customer Database Indexes
USE customer_db;
CREATE INDEX idx_customers_user ON customers(user_id);
CREATE INDEX idx_customers_number ON customers(customer_number);
CREATE INDEX idx_addresses_customer ON addresses(customer_id);

-- Account Database Indexes
USE account_db;
CREATE INDEX idx_accounts_customer ON accounts(customer_id);
CREATE INDEX idx_accounts_number ON accounts(account_number);
CREATE INDEX idx_accounts_status ON accounts(status);

-- Payment Database Indexes
USE payment_db;
CREATE INDEX idx_payments_from ON payments(from_account_id);
CREATE INDEX idx_payments_to ON payments(to_account_id);
CREATE INDEX idx_payments_ref ON payments(reference_number);
CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_transactions_account ON transactions(account_id);
CREATE INDEX idx_transactions_payment ON transactions(payment_id);

-- =====================================================
-- Views for Reporting
-- =====================================================

-- Account Balance Summary View
USE account_db;
CREATE OR REPLACE VIEW vw_account_summary AS
SELECT 
    customer_id,
    COUNT(*) as total_accounts,
    SUM(balance) as total_balance,
    AVG(balance) as avg_balance
FROM accounts
WHERE status = 'ACTIVE'
GROUP BY customer_id;

-- Transaction History View
USE payment_db;
CREATE OR REPLACE VIEW vw_transaction_history AS
SELECT 
    p.payment_id,
    p.from_account_id,
    p.to_account_id,
    p.amount,
    p.transaction_type,
    p.status,
    p.reference_number,
    p.transaction_date
FROM payments p
ORDER BY p.transaction_date DESC;