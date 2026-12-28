# Student Grade Service

Assignment 8: Backend Testing and Code Quality. Java 17+, JUnit 5, Mockito, JaCoCo.
The REST API uses the JDK's built-in HTTP server (no Spring).

## Grading rule
| Mark | Grade |
|---|---|
| 0-49 | FAIL |
| 50-74 | PASS |
| 75-100 | DISTINCTION |

## Run
    mvn verify                      # tests + coverage (target/site/jacoco/index.html)
    mvn compile
    java -cp target/classes com.example.grades.App

    curl -X POST -d "id=S1&name=Asha&mark=75" http://localhost:8080/students
    curl http://localhost:8080/students/S1

## Where each requirement is met
| # | Requirement | Location |
|---|---|---|
| 1 | JUnit 5 unit tests | `GradeCalculatorTest`, `StudentServiceTest` |
| 2 | Boundaries 0, 49, 50, 74, 75, 100 | `GradeCalculatorTest.gradesBoundaryMarks` |
| 3 | Mocked repository | `StudentServiceTest` |
| 4 | REST integration test (real HTTP) | `StudentApiIntegrationTest` |
| 5 | Coverage report and explanation | `reports/coverage/index.html`, `docs/QUALITY_SUMMARY.md` |
| 6 | Scan and severity classification | `reports/`, `docs/QUALITY_SUMMARY.md` |

## Committed reports
The files in `reports/` are a snapshot generated with JDK 21 (`--release 17`), the JUnit console launcher,
Mockito 2.23, JaCoCo 0.8.12, PMD 7.7.0, SpotBugs 4.8.6 and Checkstyle 8.36.1.
The Maven build pins newer JUnit and Mockito versions; its own reports go to `target/`.

- `tests-console.txt`, `tests/*.xml`: test results
- `coverage/index.html`, `coverage.csv`: coverage
- `pmd.txt`, `spotbugs.txt`, `checkstyle-sun.txt`: scans (`spotbugs-before-fix.txt` is the first result)
