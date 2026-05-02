CREATE DATABASE IF NOT EXISTS shopping_db;
USE shopping_db;




CREATE TABLE IF NOT EXISTS product (
    product_id   INT PRIMARY KEY AUTO_INCREMENT,
    name         VARCHAR(100) NOT NULL,
    price        DECIMAL(10, 2) NOT NULL,
    quantity     INT NOT NULL DEFAULT 0         
);


CREATE TABLE IF NOT EXISTS customer (
    customer_id  INT PRIMARY KEY AUTO_INCREMENT,
    name         VARCHAR(100) NOT NULL,
    wallet       DECIMAL(12, 2) NOT NULL DEFAULT 0.00
);


CREATE TABLE IF NOT EXISTS cartitem (
    cart_id      INT PRIMARY KEY AUTO_INCREMENT,
    customer_id  INT NOT NULL,
    product_id   INT NOT NULL,
    quantity     INT NOT NULL DEFAULT 1,
    UNIQUE KEY unique_cart_entry (customer_id, product_id)
);


CREATE TABLE IF NOT EXISTS orders (
    order_id     INT PRIMARY KEY AUTO_INCREMENT,
    customer_id  INT NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL,
    order_date   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS order_item (
    order_item_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id      INT NOT NULL,
    product_id    INT NOT NULL,
    quantity      INT NOT NULL,
    price         DECIMAL(10, 2) NOT NULL       
);







ALTER TABLE cartitem ADD FOREIGN KEY (customer_id) REFERENCES customer(customer_id);
ALTER TABLE cartitem ADD FOREIGN KEY (product_id)  REFERENCES product(product_id);

ALTER TABLE orders ADD FOREIGN KEY (customer_id) REFERENCES customer(customer_id);

ALTER TABLE order_item ADD FOREIGN KEY (order_id)   REFERENCES orders(order_id);
ALTER TABLE order_item ADD FOREIGN KEY (product_id) REFERENCES product(product_id);






INSERT INTO product (name, price, quantity) VALUES
    ('Laptop',       65000.00,  10),
    ('Mouse',          500.00,  50),
    ('Keyboard',      1500.00,  30),
    ('Monitor',      18000.00,  15),
    ('USB Cable',      200.00, 100),
    ('Headphones',    2500.00,  25),
    ('Webcam',        3500.00,  20),
    ('Mousepad',       300.00,  60);

INSERT INTO customer (name, wallet) VALUES
    ('Rahul',  100000.00),
    ('Priya',   50000.00);

SELECT 'Setup complete!' AS status;
