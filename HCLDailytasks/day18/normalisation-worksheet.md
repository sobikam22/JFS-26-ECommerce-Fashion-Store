# Day 18: Relational Database Concepts — Normalisation Worksheet

## 1. Core Relational Concepts Overview
* **Keys:**
    * **Candidate Key:** Minimal attribute or set of attributes that uniquely identifies a tuple (e.g., `student_id` or `student_email`).
    * **Primary Key (PK):** The selected candidate key (`NOT NULL`, unique) used to uniquely identify each row in a table.
    * **Foreign Key (FK):** Column(s) referencing a primary or unique key in another (or the same) table to enforce referential integrity.
* **Relationship Cardinalities:**
    * **1:1 (One-to-One):** One row in Table A maps to at most one row in Table B (enforced via a unique FK).
    * **1:N (One-to-Many):** One row in Table A maps to many rows in Table B (FK placed on the "many" side).
    * **M:N (Many-to-Many):** Rows in Table A map to multiple rows in Table B and vice versa, resolved using a junction/associative table containing FKs to both entities.
* **RDBMS vs. NoSQL:**
    * **RDBMS:** Best when strict schemas, ACID transactions, joins, and strong relational integrity are critical (e.g., orders, inventory stock deductions, payments, carts).
    * **NoSQL:** Best for flexible/evolving schemas, high-throughput event/log streams, unstructured documents, or horizontal scale-out workloads where eventual consistency is acceptable.

---

## 2. Step-by-Step Normalisation of `college_registrations`

### Unnormalised / Flat Spreadsheet (`college_registrations`)

| reg_id | student_id | student_name | student_email | dept_name | dept_hod | course_code | course_title | course_credits | faculty_id | faculty_name | faculty_email | semester_fee | paid_amount | payment_status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :-: | :--- | :--- | :--- | :-: | :-: | :--- |
| R1 | S101 | Ananya Rao | ananya@col.edu | IT | Dr. S. Nair | CS301, DB204 | DBMS, OS | 4, 3 | F11, F14 | Prof. K. Das, Dr. M. Sen | kdas@col.edu, msen@col.edu | 65000 | 65000 | PAID |
| R2 | S101 | Ananya Rao | ananya@col.edu | IT | Dr. S. Nair | NW305 | Comp. Networks | 4 | F19 | Prof. R. Iyer | riyer@col.edu | 65000 | 65000 | PAID |
| R3 | S102 | Karthik V | karthik@col.edu | CSE | Dr. A. Menon | CS301 | DBMS | 4 | F11 | Prof. K. Das | kdas@col.edu | 70000 | 45000 | PARTIAL |

**Anomalies in Flat Design:**
* **Update Anomaly:** Updating `dept_hod` or `faculty_email` requires editing multiple rows; missing one causes inconsistent records.
* **Insertion Anomaly:** Adding a standalone course or faculty member is awkward without student enrollment rows.
* **Deletion Anomaly:** Removing a student's enrollment rows can erase course or payment details tied to that row.

---

### Step 1: First Normal Form (1NF)
* **Rule Applied:** Eliminate repeating groups and multi-valued comma-separated cells so every column holds a single atomic value, and define a clear primary key.
* **Result (`registrations_1nf`):** Split comma-separated course and faculty values into individual rows with composite PK `(student_id, course_code)`.

---

### Step 2: Second Normal Form (2NF)
* **Rule Applied:** Satisfy 1NF and remove **partial dependencies** where non-key columns depend on only part of the composite primary key `(student_id, course_code)`.
* **Resulting 2NF Tables:**
    * `students_2nf (student_id [PK], student_name, student_email, dept_name, dept_hod, semester_fee, paid_amount, payment_status)`
    * `courses_2nf (course_code [PK], course_title, course_credits, faculty_id, faculty_name, faculty_email)`
    * `enrollments_2nf (student_id [PK, FK], course_code [PK, FK], enrolled_at)`

---

### Step 3: Third Normal Form (3NF)
* **Rule Applied:** Satisfy 2NF and remove **transitive dependencies** where non-key attributes depend on other non-key attributes rather than directly on the primary key (`dept_name -> dept_hod` and `faculty_id -> faculty_name, faculty_email`), while isolating fee payments into their own table.

### Final 3NF Design & Key Justifications

| Table | Primary Key | Foreign & Unique Keys | Justification |
| :--- | :--- | :--- | :--- |
| `departments` | `dept_id` | `UNIQUE(dept_name)` | Surrogate PK keeps FKs compact; `dept_hod` depends only on `dept_id`, eliminating transitive dependency. |
| `faculty` | `faculty_id` | `dept_id` (`FK -> departments`), `UNIQUE(faculty_email)` | Stores instructor details once per faculty member and links them to a department (`N:1`). |
| `students` | `student_id` | `dept_id` (`FK -> departments`), `UNIQUE(student_email)` | Holds student identity and department reference without repeating HOD or fee transaction rows. |
| `courses` | `course_code` | `faculty_id` (`FK -> faculty`) | Uniquely identifies each course and links to its assigned instructor (`N:1`). |
| `enrollments` | `(student_id, course_code)` | `student_id` (`FK -> students`), `course_code` (`FK -> courses`) | Junction table modeling the `M:N` relationship between students and courses cleanly. |
| `fee_payments` | `payment_id` | `student_id` (`FK -> students`) | Captures individual payment installments, amounts, status, and timestamps (`1:N` per student). |