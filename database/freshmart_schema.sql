CREATE DATABASE IF NOT EXISTS freshmart_db;
USE freshmart_db;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'CUSTOMER') NOT NULL,
    nic VARCHAR(20) UNIQUE,
    contact_number VARCHAR(20),
    delivery_address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    delivery_fee DECIMAL(10,2) NOT NULL,
    minimum_order DECIMAL(10,2) NOT NULL,
    discount_rate DECIMAL(5,2) NOT NULL,
    tax_rate DECIMAL(5,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    product_name VARCHAR(120) NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    stock_status ENUM(
        'IN_STOCK',
        'LOW_STOCK',
        'OUT_OF_STOCK'
    ) NOT NULL DEFAULT 'OUT_OF_STOCK',
    FOREIGN KEY (category_id)
        REFERENCES categories(category_id)
);

CREATE TABLE IF NOT EXISTS orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    delivery_date DATE NOT NULL,
    time_slot VARCHAR(50) NOT NULL,
    status ENUM(
        'PLACED',
        'OUT_FOR_DELIVERY',
        'DELIVERED',
        'CANCELLED'
    ) NOT NULL DEFAULT 'PLACED',
    product_total DECIMAL(10,2) NOT NULL,
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    delivery_fee DECIMAL(10,2) NOT NULL,
    tax_amount DECIMAL(10,2) NOT NULL,
    final_amount DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id)
        REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    product_name VARCHAR(120) NOT NULL,
    category_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    line_total DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id)
        REFERENCES orders(order_id),
    FOREIGN KEY (product_id)
        REFERENCES products(product_id)
);

CREATE TABLE IF NOT EXISTS invoices (
    invoice_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL UNIQUE,
    invoice_number VARCHAR(50) NOT NULL UNIQUE,
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id)
        REFERENCES orders(order_id)
);

CREATE TABLE IF NOT EXISTS notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_id INT NOT NULL,
    message VARCHAR(255) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id)
        REFERENCES users(user_id),
    FOREIGN KEY (order_id)
        REFERENCES orders(order_id)
);

INSERT INTO categories
(category_name, delivery_fee, minimum_order, discount_rate, tax_rate)
SELECT 'Vegetables', 300, 2000, 5, 5
WHERE NOT EXISTS (
    SELECT 1 FROM categories WHERE category_name = 'Vegetables'
);

INSERT INTO categories
(category_name, delivery_fee, minimum_order, discount_rate, tax_rate)
SELECT 'Fruits', 350, 2500, 5, 5
WHERE NOT EXISTS (
    SELECT 1 FROM categories WHERE category_name = 'Fruits'
);

INSERT INTO categories
(category_name, delivery_fee, minimum_order, discount_rate, tax_rate)
SELECT 'Dairy', 400, 3000, 8, 8
WHERE NOT EXISTS (
    SELECT 1 FROM categories WHERE category_name = 'Dairy'
);

INSERT INTO categories
(category_name, delivery_fee, minimum_order, discount_rate, tax_rate)
SELECT 'Household Essentials', 500, 4000, 10, 10
WHERE NOT EXISTS (
    SELECT 1 FROM categories WHERE category_name = 'Household Essentials'
);

INSERT INTO users
(full_name, email, password_hash, role, nic, contact_number, delivery_address)
SELECT 'System Administrator', 'admin@freshmart.lk', 'admin123', 'ADMIN', NULL, NULL, NULL
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'admin@freshmart.lk'
);
