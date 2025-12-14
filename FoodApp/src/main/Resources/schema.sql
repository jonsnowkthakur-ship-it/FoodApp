CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  current_jti VARCHAR(255)
);

--Passwords: shivam1234, aman1234, raj1234 (BCrypt cost 12)
INSERT INTO users (username, password_hash, role, current_jti) VALUES
('shivam','$2a$12$/N0G41uWplZ/7GhwiCMtIORKnFTh/gIgTA9qOgkKYypHn/bkLgBT6','ADMIN',NULL),
('aman','$2a$12$n9FQQF0I9wEWq9FWqQTuX.JGCMyS0eM9SmZNXbLnAuRHwGvNikLl6','USER',NULL),
('rajdeep','$2a$12$FCX7St1e6n/oFIQnjuyHE.5SE4/Hxql0M0UbOnA7colzu3Q/NzdNe','ADMIN',NULL);


CREATE TABLE food_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  description VARCHAR(1000),
  price DECIMAL(10,2) NOT NULL,
  created_by BIGINT,
  FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
);

INSERT INTO food_items(name,description,price)
VALUES
('PIZZA','Bread with panner and tossed with cheese in Ovan',150.00),
('BURGER','Round bread with mashed potato,tomato & onion',175.00),
('COMBOS','Fried rice with Manchurian/Chicken/Paneer',199.00);

CREATE TABLE cart_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  food_item_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (food_item_id) REFERENCES food_items(id) ON DELETE CASCADE
);

INSERT INTO cart_items (user_id, food_item_id, quantity)
VALUES (1, 2, 1);

CREATE TABLE orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  order_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  total_price DECIMAL(10,2) NOT NULL,
  status VARCHAR(50) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

INSERT INTO orders (user_id, total_price, status)
VALUES (1, 175.00, 'PENDING');

INSERT INTO orders (user_id, total_price, status)
VALUES (1, 199.00, 'CONFIRMED');

CREATE TABLE order_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL,
  food_item_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  price_at_order DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  FOREIGN KEY (food_item_id) REFERENCES food_items(id) ON DELETE CASCADE
);

INSERT INTO order_items (order_id, food_item_id, quantity, price_at_order)
VALUES (1, 2,1,499.00);

CREATE TABLE transactions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  order_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  status VARCHAR(50) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

INSERT INTO transactions (user_id, order_id, amount, status)
VALUES (1, 2, 199.00, 'SUCCESS');