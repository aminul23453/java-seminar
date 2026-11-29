CREATE TABLE IF NOT EXISTS ps_category (
    name VARCHAR(60) PRIMARY KEY,
    price INT NOT NULL CHECK (price >= 0)
);

CREATE TABLE IF NOT EXISTS ps_pizza (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    category_name VARCHAR(60) NOT NULL,
    vegetarian BOOLEAN NOT NULL,
    FOREIGN KEY (category_name) REFERENCES ps_category(name)
);

CREATE TABLE IF NOT EXISTS ps_order_line (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pizza_id BIGINT NOT NULL,
    amount INT NOT NULL CHECK (amount > 0),
    taken DATETIME NOT NULL,
    dispatched DATETIME NOT NULL,
    FOREIGN KEY (pizza_id) REFERENCES ps_pizza(id)
);

CREATE TABLE IF NOT EXISTS ps_dataset_import (
    id INT PRIMARY KEY
);