CREATE DATABASE IF NOT EXISTS assignment5;
USE assignment5;
CREATE TABLE IF NOT EXISTS users (
  user_id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(80) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL
);
INSERT INTO users(username,password) VALUES ('demo','demo123')
ON DUPLICATE KEY UPDATE password=VALUES(password);

CREATE TABLE IF NOT EXISTS bus_pass (
  pass_id VARCHAR(20) PRIMARY KEY,
  register_no VARCHAR(30) NOT NULL,
  student_name VARCHAR(100) NOT NULL,
  route_no INT NOT NULL,
  boarding_stop VARCHAR(100),
  validity_date DATE,
  amount_paid DECIMAL(10,2) NOT NULL
);
CREATE TABLE IF NOT EXISTS wallet (
  wallet_id INT PRIMARY KEY,
  balance DECIMAL(12,2) NOT NULL
);
