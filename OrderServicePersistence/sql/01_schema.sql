CREATE DATABASE IF NOT EXISTS order_service;
USE order_service;

DROP VIEW IF EXISTS vw_order_summary;
DROP PROCEDURE IF EXISTS sp_place_order;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;

CREATE TABLE products (
  product_id INT PRIMARY KEY AUTO_INCREMENT,
  product_name VARCHAR(100) NOT NULL,
  stock INT NOT NULL CHECK (stock >= 0),
  unit_price DECIMAL(10,2) NOT NULL
);

CREATE TABLE orders (
  order_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  customer_name VARCHAR(100) NOT NULL,
  product_id INT NOT NULL,
  quantity INT NOT NULL CHECK (quantity > 0),
  total_amount DECIMAL(12,2) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PLACED',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_orders_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

INSERT INTO products(product_name, stock, unit_price) VALUES
 ('Keyboard', 1000, 850.00),
 ('Mouse', 1000, 450.00),
 ('Monitor', 1000, 9500.00);

CREATE VIEW vw_order_summary AS
SELECT o.order_id, o.customer_name, p.product_name, o.quantity,
       o.total_amount, o.status, o.created_at
FROM orders o JOIN products p ON p.product_id = o.product_id;
