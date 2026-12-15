# TutorDesk — Learn & Implement Guide

This guide explains how the Spring Boot backend (`tutordesk-api`), MySQL schema (`V1__init_schema.sql`), and React frontend (`tutordesk-web`) work together.

---

## 1. How a Request Flows Through the Backend

Every API endpoint follows the same simple 5-step flow:

1. **JWT Filter (`config/JwtAuthenticationFilter.java`):**
   Reads `Authorization: Bearer <token>`, verifies the signature via `JwtService`, and puts `userId` + `ROLE_<ROLE>` into Spring Security's `SecurityContextHolder`.
2. **Controller (`controller/*Controller.java`):**
   Checks the caller's role with `@PreAuthorize("hasRole('...')")`, validates JSON input with `@Valid`, and passes the DTO to a Service.
3. **Tenant Scoping (`service/CurrentUserService.java`):**
   Resolves the logged-in `User`, Manager's `Branch`, or `Teacher` strictly from the JWT `userId`—never from client-supplied IDs.
4. **Service (`service/*Service.java`):**
   Contains straightforward `if/else` business rules (e.g., timetable clash checks, partial fee updates, attendance-prorated salary math) inside `@Transactional` methods.
5. **Repository & Entity (`repository/*.java`, `entity/*.java`):**
   Maps 1-to-1 to the 18 Flyway-managed MySQL tables (`spring.jpa.hibernate.ddl-auto=validate`).

---

## 2. Key Architecture Decisions

- **DTOs (`dto/*Dtos.java`):** Java `record` classes separate API JSON from JPA entities so sensitive fields like `User.passwordHash` are never serialized.
- **Global Errors (`exception/GlobalExceptionHandler.java`):** Converts validation, missing-record (`404`), conflict (`409`), and permission (`403`) errors into one uniform JSON `{ status, error, message, fieldErrors }` response.
- **File Storage (`service/StorageService.java`):**
  - Default local mode (`tutordesk.storage.mode=local`) saves files in `uploads/` and generates HMAC-signed download URLs (`/api/files/download`).
  - AWS S3 mode (`tutordesk.storage.mode=s3`) uses `S3Client` + `S3Presigner` to serve private S3 objects via short-lived pre-signed URLs without storing `BLOB`s in MySQL.

---

## 3. Running Locally

### Backend (`tutordesk-api`)
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-26.0.2"
cd tutordesk-api
.\mvnw.cmd spring-boot:run
```
Runs on `http://localhost:8085`. Seeded Owner login: `admin@tutordesk.com` / `Admin@123`.

### Frontend (`tutordesk-web`)
```powershell
cd tutordesk-web
npm install
npm run dev
```
Runs on `http://localhost:5173` and proxies `/api/*` requests to `http://localhost:8085`.
