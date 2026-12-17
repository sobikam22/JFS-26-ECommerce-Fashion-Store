#!/usr/bin/env bash
# End-to-end evidence against a running server:  ./scripts/smoke-test.sh | tee docs/test-evidence.txt
BASE="${BASE:-http://localhost:8080/api/v1/students}"
H='Content-Type: application/json'
show() { echo; echo "### $1"; shift; "$@" -s -i -w '\n[HTTP %{http_code}]\n'; }

show "1. POST create (expect 201)" curl -X POST "$BASE" -H "$H" -d '{"firstName":"Asha","lastName":"Kumar","email":"asha.kumar@example.com","dateOfBirth":"2004-05-17","course":"Computer Science","gpa":3.75}'
show "2. POST invalid (expect 400)" curl -X POST "$BASE" -H "$H" -d '{"firstName":"","lastName":"K","email":"bad","dateOfBirth":"2999-01-01","course":"CS","gpa":9}'
show "3. POST duplicate email (expect 409)" curl -X POST "$BASE" -H "$H" -d '{"firstName":"Asha","lastName":"Kumar","email":"asha.kumar@example.com","dateOfBirth":"2004-05-17","course":"CS"}'
show "4. GET list (expect 200)" curl "$BASE?page=0&size=5"
show "5. GET by id (expect 200)" curl "$BASE/1"
show "6. GET unknown id (expect 404)" curl "$BASE/9999"
show "7. PUT replace (expect 200)" curl -X PUT "$BASE/1" -H "$H" -d '{"firstName":"Asha","lastName":"Kumar","email":"asha.kumar@example.com","dateOfBirth":"2004-05-17","course":"Mathematics","gpa":3.5}'
show "8. PATCH partial (expect 200)" curl -X PATCH "$BASE/1" -H "$H" -d '{"gpa":3.9}'
show "9. PATCH invalid (expect 400)" curl -X PATCH "$BASE/1" -H "$H" -d '{"email":"nope"}'
show "10. DELETE (expect 204)" curl -X DELETE "$BASE/1"
show "11. GET after delete (expect 404)" curl "$BASE/1"
