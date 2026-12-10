DROP DATABASE IF EXISTS course_db;
CREATE DATABASE course_db;
USE course_db;

CREATE TABLE student (
                         student_id     INT PRIMARY KEY,
                         student_name   VARCHAR(100) NOT NULL,
                         department     VARCHAR(50)  NOT NULL,
                         email          VARCHAR(100) NOT NULL UNIQUE,
                         admission_date DATE         NOT NULL
);

CREATE TABLE course (
                        course_id   INT PRIMARY KEY,
                        course_name VARCHAR(100) NOT NULL,
                        category    VARCHAR(50),
                        course_fee  DECIMAL(10,2) NOT NULL,
                        CONSTRAINT chk_course_fee CHECK (course_fee > 0)
);

CREATE TABLE enrollment (
                            enrollment_id   INT PRIMARY KEY,
                            student_id      INT NOT NULL,
                            course_id       INT NOT NULL,
                            enrollment_date DATE NOT NULL,
                            status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                            CONSTRAINT fk_enr_student FOREIGN KEY (student_id) REFERENCES student(student_id)
                                ON DELETE CASCADE,
                            CONSTRAINT fk_enr_course  FOREIGN KEY (course_id)  REFERENCES course(course_id)
                                ON DELETE CASCADE,
                            CONSTRAINT chk_enr_status CHECK (status IN ('ACTIVE','COMPLETED','CANCELLED'))
);

CREATE TABLE payment (
                         payment_id     INT PRIMARY KEY,
                         enrollment_id  INT NOT NULL,
                         amount         DECIMAL(10,2) NOT NULL,
                         payment_date   DATE,
                         payment_status VARCHAR(20) NOT NULL,
                         CONSTRAINT fk_pay_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollment(enrollment_id)
                             ON DELETE CASCADE,
                         CONSTRAINT chk_pay_amount CHECK (amount >= 0),
                         CONSTRAINT chk_pay_status CHECK (payment_status IN ('SUCCESS','PENDING','FAILED'))
);


INSERT INTO student VALUES
                        (1,  'Arun Kumar',   'CSE',   'arun@mail.com',    '2023-06-15'),
                        (2,  'Bhavana R',    'CSE',   'bhavana@mail.com', '2023-06-15'),
                        (3,  'Charan S',     'IT',    'charan@mail.com',  '2023-06-16'),
                        (4,  'Divya M',      'IT',    'divya@mail.com',   '2023-06-16'),
                        (5,  'Elango P',     'ECE',   'elango@mail.com',  '2023-06-17'),
                        (6,  'Farhana B',    'ECE',   'farhana@mail.com', '2023-06-17'),
                        (7,  'Gokul V',      'AI&DS', 'gokul@mail.com',   '2023-06-18'),
                        (8,  'Harini K',     'AI&DS', 'harini@mail.com',  '2023-06-18'),
                        (9,  'Ishwar T',     'EEE',   'ishwar@mail.com',  '2023-06-19'),
                        (10, 'Janani L',     'CSE',   'janani@mail.com',  '2023-06-19');

INSERT INTO course VALUES
                       (101, 'Java Full Stack',     'Programming', 15000.00),
                       (102, 'Python for Data',     'Data',        12000.00),
                       (103, 'Cloud Fundamentals',  'Cloud',        8000.00),
                       (104, 'Machine Learning',    'Data',        25000.00),
                       (105, 'Web Design Basics',   'Design',       4000.00);

INSERT INTO enrollment VALUES
                           (1,  1, 101, '2024-01-05', 'ACTIVE'),
                           (2,  1, 102, '2024-01-06', 'COMPLETED'),
                           (3,  2, 101, '2024-01-07', 'ACTIVE'),
                           (4,  3, 101, '2024-01-08', 'ACTIVE'),
                           (5,  3, 103, '2024-01-09', 'ACTIVE'),
                           (6,  4, 102, '2024-01-10', 'CANCELLED'),
                           (7,  5, 103, '2024-01-11', 'ACTIVE'),
                           (8,  5, 101, '2024-01-12', 'COMPLETED'),
                           (9,  6, 104, '2024-01-13', 'ACTIVE'),
                           (10, 7, 104, '2024-01-14', 'ACTIVE'),
                           (11, 7, 101, '2024-01-15', 'ACTIVE'),
                           (12, 8, 102, '2024-01-16', 'ACTIVE'),
                           (13, 8, 105, '2024-01-17', 'COMPLETED'),
                           (14, 9, 101, '2024-01-18', 'ACTIVE'),
                           (15, 9, 103, '2024-01-19', 'ACTIVE');

INSERT INTO payment VALUES
                        (1,  1,  15000.00, '2024-01-05', 'SUCCESS'),
                        (2,  2,  12000.00, '2024-01-06', 'SUCCESS'),
                        (3,  3,  15000.00, '2024-01-07', 'SUCCESS'),
                        (4,  4,  15000.00, NULL,         'PENDING'),
                        (5,  5,   8000.00, '2024-01-09', 'SUCCESS'),
                        (6,  6,  12000.00, '2024-01-10', 'FAILED'),
                        (7,  7,   8000.00, NULL,         'PENDING'),
                        (8,  8,  15000.00, '2024-01-12', 'SUCCESS'),
                        (9,  9,  25000.00, '2024-01-13', 'SUCCESS'),
                        (10, 10, 25000.00, NULL,         'PENDING'),
                        (11, 11, 15000.00, '2024-01-15', 'SUCCESS'),
                        (12, 12, 12000.00, '2024-01-16', 'SUCCESS'),
                        (13, 13,  4000.00, '2024-01-17', 'SUCCESS'),
                        (14, 14, 15000.00, NULL,         'PENDING'),
                        (15, 15,  8000.00, '2024-01-19', 'SUCCESS');

SELECT * FROM student WHERE department = 'CSE';


SELECT course_id, course_name, course_fee
FROM course
WHERE course_fee BETWEEN 5000 AND 20000;


SELECT s.student_id, s.student_name, COUNT(e.course_id) AS courses_enrolled
FROM student s
         INNER JOIN enrollment e ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(e.course_id) > 1;

SELECT s.student_id, s.student_name, e.course_id, e.status
FROM student s
         LEFT JOIN enrollment e ON s.student_id = e.student_id
ORDER BY s.student_id;

SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS total_enrollments
FROM course c
         LEFT JOIN enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY total_enrollments DESC;


SELECT c.course_name, COUNT(e.enrollment_id) AS total_enrollments
FROM course c
         JOIN enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3;

SELECT SUM(amount) AS total_revenue
FROM payment
WHERE payment_status = 'SUCCESS';

CREATE VIEW vw_enrollment_details AS
SELECT s.student_name,
       c.course_name,
       e.enrollment_date,
       p.payment_status
FROM enrollment e
         JOIN student s ON s.student_id    = e.student_id
         JOIN course  c ON c.course_id     = e.course_id
         LEFT JOIN payment p ON p.enrollment_id = e.enrollment_id;

SELECT * FROM vw_enrollment_details;

CREATE INDEX idx_enrollment_student ON enrollment(student_id);

START TRANSACTION;
INSERT INTO enrollment VALUES (16, 10, 105, '2024-02-01', 'ACTIVE');
INSERT INTO payment    VALUES (16, 16, 4000.00, '2024-02-01', 'SUCCESS');
COMMIT;

START TRANSACTION;
INSERT INTO enrollment VALUES (17, 2, 104, '2024-02-02', 'ACTIVE');
UPDATE payment SET payment_status = 'FAILED' WHERE payment_id = 1;
ROLLBACK;

SELECT * FROM enrollment WHERE enrollment_id = 17;
SELECT payment_id, payment_status FROM payment WHERE payment_id = 1;

SELECT DISTINCT s.student_id, s.student_name, c.course_name, p.payment_status
FROM student s
         JOIN enrollment e ON s.student_id    = e.student_id
         JOIN course     c ON c.course_id     = e.course_id
         JOIN payment    p ON p.enrollment_id = e.enrollment_id
WHERE p.payment_status <> 'SUCCESS';

SELECT student_id, student_name
FROM student
WHERE student_id IN (
    SELECT e.student_id
    FROM enrollment e
    WHERE e.enrollment_id NOT IN (
        SELECT enrollment_id FROM payment WHERE payment_status = 'SUCCESS'
    )
);