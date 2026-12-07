USE company_db;


ALTER TABLE employees ADD COLUMN bonus DECIMAL(8,2) NOT NULL DEFAULT 0.00;
DESCRIBE employees;
ALTER TABLE employees DROP COLUMN bonus;

SELECT COUNT(*) AS total_departments FROM departments;
SELECT COUNT(*) AS total_employees   FROM employees;

SELECT emp_id, first_name, last_name, salary
FROM employees
WHERE salary BETWEEN 50000 AND 80000
ORDER BY salary;

SELECT emp_id, first_name, last_name
FROM employees
WHERE first_name LIKE 'A%'
ORDER BY first_name;

SELECT emp_id, first_name, job_title, dept_id
FROM employees
WHERE dept_id IN (1, 3)
ORDER BY dept_id, first_name;

SELECT emp_id, first_name, last_name, phone
FROM employees
WHERE phone IS NULL;

SELECT emp_id, first_name, hire_date
FROM employees
WHERE hire_date >= '2023-01-01'
ORDER BY hire_date DESC;

SELECT emp_id, first_name, last_name, salary
FROM employees
ORDER BY salary DESC
    LIMIT 5;

SELECT emp_id, first_name, last_name, is_active
FROM employees
WHERE is_active = FALSE;

SELECT emp_id, first_name, job_title, salary
FROM employees
WHERE job_title = 'Sales Executive'
  AND salary < 46000;

SELECT emp_id, first_name, job_title
FROM employees
WHERE job_title LIKE '%Manager'
ORDER BY job_title;

SELECT emp_id, first_name, hire_date
FROM employees
WHERE hire_date BETWEEN '2020-01-01' AND '2021-12-31'
ORDER BY hire_date;

SELECT emp_id, first_name, dept_id, salary
FROM employees
WHERE dept_id NOT IN (1, 6)
  AND salary > 60000
ORDER BY salary DESC;

SELECT emp_id, first_name, dept_id, salary
FROM employees
ORDER BY dept_id ASC, salary DESC
    LIMIT 10 OFFSET 10;

SELECT d.dept_name, e.first_name, e.salary
FROM employees e
         JOIN departments d ON d.dept_id = e.dept_id
WHERE d.dept_name IN ('Engineering', 'Finance')
ORDER BY d.dept_name, e.salary DESC;



START TRANSACTION;

INSERT INTO departments (dept_name, location, budget)
VALUES ('Legal', 'Pune', 900000.00);

INSERT INTO employees (first_name, last_name, email, phone, hire_date, job_title, salary, dept_id)
VALUES
    ('Rohit',  'Menon', 'rohit.menon@company.com',  '9876500031', '2026-01-05', 'Legal Advisor',   78000.00, (SELECT dept_id FROM departments WHERE dept_name = 'Legal')),
    ('Swathi', 'Rao',   'swathi.rao@company.com',   NULL,         '2026-01-12', 'Paralegal',       41000.00, (SELECT dept_id FROM departments WHERE dept_name = 'Legal'));

SELECT COUNT(*) AS employees_after_insert FROM employees;

ROLLBACK;

SELECT COUNT(*) AS employees_after_rollback FROM employees;



START TRANSACTION;

SELECT emp_id, first_name, salary FROM employees WHERE dept_id = 4;

UPDATE employees
SET salary = salary * 1.10
WHERE dept_id = 4;

SELECT emp_id, first_name, salary FROM employees WHERE dept_id = 4;

ROLLBACK;

SELECT emp_id, first_name, salary FROM employees WHERE dept_id = 4;

SET SQL_SAFE_UPDATES = 0;

START TRANSACTION;

UPDATE employees SET is_active = FALSE;

SELECT COUNT(*) AS inactive_after_mistake FROM employees WHERE is_active = FALSE;

ROLLBACK;

SELECT COUNT(*) AS inactive_after_rollback FROM employees WHERE is_active = FALSE;

SET SQL_SAFE_UPDATES = 1;

START TRANSACTION;

SELECT * FROM employees WHERE emp_id = 26;

DELETE FROM employees WHERE emp_id = 26;

SELECT COUNT(*) AS employees_after_delete FROM employees;

ROLLBACK;

SELECT COUNT(*) AS employees_after_rollback FROM employees;

START TRANSACTION;

UPDATE employees
SET job_title = 'Senior Software Engineer', salary = 82000.00
WHERE emp_id = 1;

SELECT emp_id, first_name, job_title, salary FROM employees WHERE emp_id = 1;

COMMIT;

SELECT emp_id, first_name, job_title, salary FROM employees WHERE emp_id = 1;