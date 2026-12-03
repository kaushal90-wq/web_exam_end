# Web Exam – backend
Original Gradle wrapper and Spring Boot 4.2.0 retained; Java toolchain changed to 24 to match your working machine. MySQL database exam_db. Minimal HTML views are integration placeholders, not final agency design.

## Run in PowerShell
Create database once: `CREATE DATABASE IF NOT EXISTS exam_db;`
```powershell
$env:DB_PASSWORD="your actual MySQL password"
$env:ADMIN_PASSWORD="choose-a-local-password-at-least-12-characters"
.\gradlew.bat bootRun
```
Admin username: admin. First startup creates a BCrypt-hashed admin in MySQL if absent; changing the environment variable later does not reset an existing account. Use localhost for HTTP Basic testing; production requires HTTPS. Do not commit passwords. Existing incompatible database rows may need migration; back up before changing schema.

## Test
Open http://localhost:8080/contact and submit a test inquiry. Open /admin with admin credentials. SQL: SELECT * FROM inquiry;
Postman POST /api/inquiries JSON: {"name":"Demo","email":"demo@example.com","message":"Website inquiry"}. Expect 201; invalid email 400. GET /api/admin/inquiries uses Basic Auth. Unauthenticated admin requests must fail.
For admin POST/PUT/DELETE, first GET /api/admin/csrf with Basic Auth, retain session cookie in Postman, then send returned token in returned headerName with Basic Auth. Do not disable CSRF for admin writes.
POST /api/admin/case-studies JSON: {"title":"Demo","slug":"demo","category":"Web","description":"Example project"}. PUT and DELETE /api/admin/case-studies/{id}. GET /api/work?category=Web and /api/work/demo. MVC pages /work and /work/demo.
POST /api/admin/services JSON: {"name":"Web Design","description":"Website design"}. PUT and DELETE /api/admin/services/{id}. GET /api/services.

Build and integration tests require your installed JDK 24, Gradle dependencies and MySQL. This archive has not been executed in the creation environment. Use .\gradlew.bat build after setting both environment variables. Frontend design, full admin editing UI, production security and accessibility testing remain team tasks. API CRUD is available via Postman.

