DROP DATABASE IF EXISTS company_db;
CREATE DATABASE company_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE company_db;

CREATE TABLE departments (
                             dept_id    INT            NOT NULL AUTO_INCREMENT,
                             dept_name  VARCHAR(50)    NOT NULL,
                             location   VARCHAR(50)    NOT NULL,
                             budget     DECIMAL(12,2)  NOT NULL DEFAULT 0.00,
                             CONSTRAINT pk_departments PRIMARY KEY (dept_id),
                             CONSTRAINT uq_dept_name   UNIQUE (dept_name)
) ENGINE = InnoDB;

CREATE TABLE employees (
                           emp_id      INT            NOT NULL AUTO_INCREMENT,
                           first_name  VARCHAR(50)    NOT NULL,
                           last_name   VARCHAR(50)    NOT NULL,
                           email       VARCHAR(100)   NOT NULL,
                           phone       VARCHAR(15)    NULL,
                           hire_date   DATE           NOT NULL,
                           job_title   VARCHAR(60)    NOT NULL,
                           salary      DECIMAL(10,2)  NOT NULL,
                           is_active   BOOLEAN        NOT NULL DEFAULT TRUE,
                           dept_id     INT            NOT NULL,
                           created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           CONSTRAINT pk_employees   PRIMARY KEY (emp_id),
                           CONSTRAINT uq_emp_email   UNIQUE (email),
                           CONSTRAINT chk_emp_salary CHECK (salary > 0),
                           CONSTRAINT fk_emp_dept    FOREIGN KEY (dept_id) REFERENCES departments (dept_id)
) ENGINE = InnoDB;