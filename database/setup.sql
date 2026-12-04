CREATE DATABASE IF NOT EXISTS delivery;
CREATE USER IF NOT EXISTS 'delivery_user'@'localhost' IDENTIFIED BY '';
GRANT ALL PRIVILEGES ON delivery.* TO 'delivery_user'@'localhost';
FLUSH PRIVILEGES;