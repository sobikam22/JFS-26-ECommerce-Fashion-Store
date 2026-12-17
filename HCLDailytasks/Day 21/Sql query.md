# Database Constraints, Indexing, Views, and Cascading Deletes

## 1. Add Constraints and Verify They Reject Invalid Data

### Create Tables with Constraints

```sql
CREATE TABLE Customers (
    CustomerID INT PRIMARY KEY,
    CustomerName VARCHAR(100) NOT NULL,
    Email VARCHAR(100) UNIQUE,
    Age INT CHECK (Age >= 18)
);

CREATE TABLE Orders (
    OrderID INT PRIMARY KEY,
    CustomerID INT,
    OrderDate DATE NOT NULL,
    TotalAmount DECIMAL(10,2) CHECK (TotalAmount >= 0),
    FOREIGN KEY (CustomerID)
        REFERENCES Customers(CustomerID)
);
```

### Test NOT NULL Constraint

```sql
INSERT INTO Customers (CustomerID, CustomerName, Email, Age)
VALUES (1, NULL, 'john@example.com', 25);
```

**Expected Result:** Rejected because `CustomerName` cannot be NULL.

---

### Test UNIQUE Constraint

```sql
INSERT INTO Customers VALUES
(1, 'John', 'john@example.com', 25);

INSERT INTO Customers VALUES
(2, 'Alice', 'john@example.com', 22);
```

**Expected Result:** Second insert fails because the email already exists.

---

### Test CHECK Constraint

```sql
INSERT INTO Customers VALUES
(3, 'Bob', 'bob@example.com', 16);
```

**Expected Result:** Rejected because `Age` must be at least 18.

---

### Test FOREIGN KEY Constraint

```sql
INSERT INTO Orders VALUES
(101, 999, '2026-12-09', 1500.00);
```

**Expected Result:** Rejected because CustomerID 999 does not exist.

---

## 2. Create a Composite Index

```sql
CREATE INDEX idx_customer_orderdate
ON Orders(CustomerID, OrderDate);
```

---

## 3. Compare EXPLAIN Before and After Creating the Index

### Query

```sql
EXPLAIN
SELECT *
FROM Orders
WHERE CustomerID = 1
AND OrderDate = '2026-12-09';
```

### Before Index

```
Full Table Scan
```

### After Index

```
Uses idx_customer_orderdate
```

**Result:** Query executes more efficiently using the composite index.

---

## 4. Create a Reporting View

```sql
CREATE VIEW CustomerOrderSummary AS
SELECT
    c.CustomerID,
    c.CustomerName,
    COUNT(o.OrderID) AS TotalOrders,
    SUM(o.TotalAmount) AS TotalSpent
FROM Customers c
LEFT JOIN Orders o
ON c.CustomerID = o.CustomerID
GROUP BY c.CustomerID, c.CustomerName;
```

### View Usage

```sql
SELECT * FROM CustomerOrderSummary;
```

---

## 5. Test Cascading Deletes

### Create Tables with ON DELETE CASCADE

```sql
CREATE TABLE Customers (
    CustomerID INT PRIMARY KEY,
    CustomerName VARCHAR(100)
);

CREATE TABLE Orders (
    OrderID INT PRIMARY KEY,
    CustomerID INT,
    FOREIGN KEY (CustomerID)
        REFERENCES Customers(CustomerID)
        ON DELETE CASCADE
);
```

### Insert Sample Data

```sql
INSERT INTO Customers VALUES
(1, 'John');

INSERT INTO Orders VALUES
(101, 1);

INSERT INTO Orders VALUES
(102, 1);
```

### Delete Parent Record

```sql
DELETE FROM Customers
WHERE CustomerID = 1;
```

### Verify Child Records

```sql
SELECT * FROM Orders;
```

**Expected Result:** All orders belonging to CustomerID 1 are automatically deleted because of `ON DELETE CASCADE`.
