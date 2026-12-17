-- Bank Transfer Lab

DROP DATABASE IF EXISTS BankDB;
CREATE DATABASE BankDB;
USE BankDB;

-- Create Accounts table

CREATE TABLE Accounts (
    AccountID INT PRIMARY KEY,
    AccountHolder VARCHAR(50),
    Balance DECIMAL(10,2)
);

-- Insert sample data

INSERT INTO Accounts VALUES
(101,'Alice',10000),
(102,'Bob',5000);

SELECT * FROM Accounts;

-- Money Transfer using COMMIT

START TRANSACTION;

UPDATE Accounts
SET Balance = Balance - 2000
WHERE AccountID = 101;

UPDATE Accounts
SET Balance = Balance + 2000
WHERE AccountID = 102;

COMMIT;

SELECT * FROM Accounts;

-- Reset data

UPDATE Accounts
SET Balance = 10000
WHERE AccountID = 101;

UPDATE Accounts
SET Balance = 5000
WHERE AccountID = 102;

SELECT * FROM Accounts;

-- Money Transfer using ROLLBACK

START TRANSACTION;

UPDATE Accounts
SET Balance = Balance - 3000
WHERE AccountID = 101;

ROLLBACK;

SELECT * FROM Accounts;

-- Reset data again

UPDATE Accounts
SET Balance = 10000
WHERE AccountID = 101;

UPDATE Accounts
SET Balance = 5000
WHERE AccountID = 102;

SELECT * FROM Accounts;

-- Lost Update Example
-- Run the following in two different MySQL sessions

-- Session 1

USE BankDB;

SET autocommit = 0;

START TRANSACTION;

SELECT Balance
FROM Accounts
WHERE AccountID = 101;

UPDATE Accounts
SET Balance = 9000
WHERE AccountID = 101;

COMMIT;

-- Session 2

USE BankDB;

SET autocommit = 0;

START TRANSACTION;

SELECT Balance
FROM Accounts
WHERE AccountID = 101;

UPDATE Accounts
SET Balance = 8000
WHERE AccountID = 101;

COMMIT;

SELECT * FROM Accounts;

-- Reset balance

UPDATE Accounts
SET Balance = 10000
WHERE AccountID = 101;

UPDATE Accounts
SET Balance = 5000
WHERE AccountID = 102;

-- Prevent Lost Update using FOR UPDATE
-- Run in two MySQL sessions

-- Session 1

USE BankDB;

SET autocommit = 0;

START TRANSACTION;

SELECT *
FROM Accounts
WHERE AccountID = 101
FOR UPDATE;

UPDATE Accounts
SET Balance = Balance - 1000
WHERE AccountID = 101;

-- Don't commit yet

-- Session 2

USE BankDB;

SET autocommit = 0;

START TRANSACTION;

SELECT *
FROM Accounts
WHERE AccountID = 101
FOR UPDATE;

UPDATE Accounts
SET Balance = Balance - 2000
WHERE AccountID = 101;

COMMIT;

-- Back to Session 1

COMMIT;

SELECT * FROM Accounts;
