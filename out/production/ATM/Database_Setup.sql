CREATE DATABASE IF NOT EXISTS ATM_db;
USE ATM_db;

CREATE TABLE accounts (
    account_number VARCHAR(20) PRIMARY KEY,
    account_holder_name VARCHAR(100),
    balance DECIMAL(12,2) DEFAULT 0.00
);


CREATE TABLE user_cards (
    card_number VARCHAR(16) PRIMARY KEY,
    pin VARCHAR(6) NOT NULL,
    account_number VARCHAR(20),
    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
);

CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20),
    type VARCHAR(20),
    amount DECIMAL(12,2),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
);

INSERT INTO accounts (account_number, account_holder_name, balance)
VALUES
('1111222233334444', 'Garvit Soni', 10000.00),
('5555666677778888', 'Deepak Sharma', 5000.00),
('9999000011112222', 'Riya Mehta', 2000.00);

INSERT INTO user_cards (card_number, pin, account_number)
VALUES
('1234123412341234', '1234', '1111222233334444'),
('5678567856785678', '5678', '5555666677778888'),
('9999999999999999', '0000', '9999000011112222');

