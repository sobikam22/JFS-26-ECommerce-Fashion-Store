
CREATE DATABASE IF NOT EXISTS day_23;
USE day_23;

DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

CREATE TABLE departments (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(50)
);

CREATE TABLE employees (
    employee_id INT PRIMARY KEY,
    name VARCHAR(50),
    department_id INT,
    salary DECIMAL(10,2),
    FOREIGN KEY (department_id) REFERENCES departments(department_id)
);

INSERT INTO departments VALUES
(10, 'IT'),
(20, 'HR'),
(30, 'Finance'),
(40, 'Marketing');

INSERT INTO employees VALUES
(1, 'Arun', 10, 40000),
(2, 'Bala', 20, 50000),
(3, 'Divya', 10, 45000),
(4, 'Kavin', 30, 35000),
(5, 'Priya', NULL, 30000);

-- Report 1: All employees with department names
-- LEFT JOIN includes employees without a department

SELECT e.name, d.department_name
FROM employees e
LEFT JOIN departments d
ON e.department_id = d.department_id;

-- Report 2: Employee count for every department
-- COUNT(employee_id) ignores NULL values

SELECT d.department_name,
       COUNT(e.employee_id) AS total_employees
FROM departments d
LEFT JOIN employees e
ON d.department_id = e.department_id
GROUP BY d.department_id, d.department_name;

-- Report 3: Departments with average salary above 40000
-- HAVING filters aggregated results

SELECT d.department_name,
       AVG(e.salary) AS average_salary
FROM departments d
INNER JOIN employees e
ON d.department_id = e.department_id
GROUP BY d.department_id, d.department_name
HAVING AVG(e.salary) > 40000;
