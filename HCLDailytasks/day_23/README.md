
# Day 23 - AI Integration (Modern Java + SQL)

## Objective

Use AI-generated Java Stream pipelines and SQL reports,
validate their correctness using known test datasets,
identify errors, and document corrections.

## 1. Java Stream Pipeline Validation

### Pipeline 1 - Employee Filtering and Sorting

Requirement:
- Filter employees earning above 40000.
- Extract employee names.
- Sort alphabetically.
- Collect into a List.

AI-generated code was correct.

Validation:
- Original employee list remained unchanged.
- No unnecessary side effects.
- toList() was suitable for collecting the result.

Status: Validated successfully.

### Pipeline 2 - Salary Increment

Requirement:
- Filter employees earning above 30000.
- Increase their salary by 10%.

AI-generated issue:
- Used forEach() with setSalary().
- Modified original employee objects.
- Introduced an unintended side effect.

Correction:
- Replaced mutation with map().
- Created new Employee objects.
- Preserved original employee data.

Status: Corrected and validated.

### Pipeline 3 - Average Salary

Requirement:
- Calculate average salary of IT employees.

AI-generated issue:
- Used reduce(0.0, Double::sum).
- Calculated total salary instead of average salary.

Correction:
- Used mapToDouble().
- Used average().
- Used orElse(0.0) for empty results.

Status: Corrected and validated.

## 2. SQL Report Validation

### Report 1 - Employee Department Report

Requirement:
Display all employees with their department names,
including employees without departments.

AI-generated issue:
- Used INNER JOIN.
- Excluded employees without matching departments.

Correction:
- Replaced INNER JOIN with LEFT JOIN.

Status: Corrected and validated.

### Report 2 - Department Employee Count

Requirement:
Display every department with its employee count,
including departments without employees.

AI-generated issues:
- Used INNER JOIN.
- Excluded departments with zero employees.

Correction:
- Used LEFT JOIN.
- Used COUNT(employee_id) instead of COUNT(*).
- COUNT(employee_id) ignores NULL values.

Status: Corrected and validated.

### Report 3 - Department Average Salary

Requirement:
Display departments whose average salary is above 40000.

AI-generated issue:
- Used AVG() inside WHERE.
- Aggregate functions cannot be used directly in WHERE.

Correction:
- Used GROUP BY.
- Applied the aggregate condition using HAVING.

Status: Corrected and validated.

## 3. Test Dataset

Employees:
- Arun - IT - 40000
- Bala - IT - 50000
- Divya - IT - 45000
- Kavin - HR - 35000
- Priya - HR - 30000

Departments:
- IT
- HR
- Finance
- Marketing

## 4. Key Learnings

### Java
- Stream filter(), map(), sorted() and toList().
- Avoiding side effects in stream operations.
- Understanding reduce() versus average().
- Creating new objects instead of modifying original data.

### SQL
- INNER JOIN versus LEFT JOIN.
- COUNT(*) versus COUNT(column).
- GROUP BY and aggregate functions.
- WHERE versus HAVING.
- Validating query results against expected row counts.

## 5. Final Validation Summary

| Category | Completed |
|----------|-----------|
| Java Stream Pipelines | 3 |
| SQL Reports | 3 |
| Java Corrections | 2 |
| SQL Corrections | 3 |
| Test Dataset Validation | Completed |
| Documentation | Completed |

## Conclusion

AI-generated code should never be accepted blindly.
Every Java stream pipeline and SQL query must be
validated against written requirements and known
test results before being used in a project.
