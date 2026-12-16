# Adaptarchy — Project Documentation

## 1. Overview

**Adaptarchy** is a full-stack multi-unit administration platform designed around a strict **3-level hierarchy** (`Level 1` → `Level 2` → `Level 3`). Originating from the TutorDesk tuition platform, the codebase keeps a single, validated 19-table MySQL schema while allowing any administration to customize hierarchy terminology in the React frontend and run cross-level **Task Checklists** with completion and verification sign-off.

- **Live Web App:** https://tutordesk-web-production.up.railway.app/login
- **Live API Server:** https://tutordesk-api-production.up.railway.app/
- **Presentation Deck:** [Adaptarchy_FYP_Presentation.pptx](../Adaptarchy_FYP_Presentation.pptx) | [Adaptarchy_FYP_Presentation.pdf](../Adaptarchy_FYP_Presentation.pdf)

---

## 2. 3-Level Hierarchy Model & Domain Presets

Every deployment supports a maximum of **3 operational user levels** backed by Spring Security roles (`OWNER`, `MANAGER`, `TEACHER`), mapped dynamically on the frontend via `tutordesk-web/src/context/HierarchyContext.jsx` (`localStorage` key `adaptarchy_hierarchy_v1`):

| Preset | Level 1 (`OWNER`) | Level 2 (`MANAGER`) | Level 3 (`TEACHER`) | Unit (`branches`) | Group (`batches`) | Member (`students`) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Adaptarchy (Default)** | Admin | Unit Head | Staff | Unit | Team | Member |
| **Corporate / Office** | Director | Dept Manager | Executive | Department | Project | Client |
| **School / Tuition** | Owner | Manager | Teacher | Branch | Batch | Student |
| **Hospital / Clinic** | Medical Director | Ward Manager | Practitioner | Clinic | Care Group | Patient |
| **Custom** | Editable | Editable | Editable | Editable | Editable | Editable |

```mermaid
flowchart TD
    L1["Level 1: Owner / Admin\n(Multi-Unit Governance & Checklists)"] --> L2["Level 2: Unit Head / Manager\n(1:1 Unit Operations & L3 Verification)"]
    L2 --> L3["Level 3: Staff / Teacher\n(Execution, Attendance & Task Completion)"]
```

---

## 3. Core Architecture & Codebase Footprint

| Layer | Technology | Verified Count / Details |
| :--- | :--- | :--- |
| **Backend (`tutordesk-api`)** | Spring Boot `4.2.0` (Java 17), Maven | **16** REST Controllers, **20** Service Classes, **17** JPA Entities, **17** Repositories |
| **Security** | Spring Security + JJWT `0.12.6` + BCrypt | Stateless JWT filter (`JwtAuthenticationFilter`), `@PreAuthorize` RBAC, `CurrentUserService` tenant isolation |
| **Database** | MySQL 8 + Flyway (`ddl-auto: validate`) | **19** InnoDB tables across `V1__init_schema.sql` (18 tables), `V2__seed_owner.sql`, and `V3__add_task_checklists.sql` (1 table) |
| **Frontend (`tutordesk-web`)** | React 19 + React Router v7 + Vite 6 | **24** role-guarded React pages across `/owner`, `/manager`, and `/teacher` |
| **File Storage** | Local Disk (`uploads/`) + HMAC-SHA256 | Up to `20MB` uploads with 15-minute expiring signed download URLs (`/api/files/download`); optional S3 adapter (`S3StorageService`) |

### Request Lifecycle
```mermaid
flowchart LR
    SPA["React 19 SPA\n(Auth + HierarchyContext)"] --> Filter["JwtAuthenticationFilter\n(Verify Bearer JWT)"]
    Filter --> Ctrl["16 REST Controllers\n(@PreAuthorize + @Valid)"]
    Ctrl --> Svc["20 Services\n(CurrentUserService + @Transactional)"]
    Svc --> DB["MySQL 8 (19 Flyway Tables)\n+ Signed Local Uploads"]
```

---

## 4. Verifiable Task Checklist Feature (`V3`)

Added via `tutordesk-api/src/main/resources/db/migration/V3__add_task_checklists.sql` (`task_checklists` table), `TaskChecklistController`, `TaskChecklistService`, and the shared frontend component `tutordesk-web/src/pages/TaskChecklistsPage.jsx`.

### Lifecycle & Authorization Rules
```mermaid
stateDiagram-v2
    [*] --> PENDING : "Level 1 (OWNER) creates\nfor Unit / All Units -> L2 or L3"
    PENDING --> COMPLETED : "Assigned Level 2 or Level 3\nPATCH /api/checklists/{id}/complete"
    COMPLETED --> VERIFIED : "1 Level Up verifies\nPATCH /api/checklists/{id}/verify"
    COMPLETED --> PENDING : "1 Level Up reopens\nPATCH /api/checklists/{id}/reopen"
```

- **Creation (`POST /api/checklists`):** `OWNER` only. Can target a specific unit (`branchId`) or broadcast across all active units (`branchId = null`), targeting `MANAGER` (Level 2) or `TEACHER` (Level 3) and optionally a specific user.
- **Completion (`PATCH /api/checklists/{id}/complete`):** Only the matching target role/user within the same unit can mark a `PENDING` task `COMPLETED` (with an optional `completionNote`).
- **Verification & Reopen (`PATCH /api/checklists/{id}/verify`, `.../reopen`):**
  - `MANAGER` (Level 2) can verify/reopen `COMPLETED` Level 3 (`TEACHER`) tasks in their own unit. Attempting to self-verify a Level 2 task returns `403 Forbidden`.
  - `OWNER` (Level 1) can verify/reopen any `COMPLETED` task.
- **Deletion (`DELETE /api/checklists/{id}`):** `OWNER` only.

---

## 5. Existing Operational Modules

- **Schedule Clash Guard (`409 Conflict`):** `TimetableService` checks same-day overlap (`existing.start < newEnd && newStart < existing.end`) for the assigned Level 3 staff member before saving.
- **Attendance & 3-Mode Payroll:** `TeacherAttendanceService` records daily `PRESENT` (`1.0`), `HALF_DAY` (`0.5`), or `ABSENT`; `TeacherSalaryService` calculates `FIXED_MONTHLY`, `PER_SESSION`, or `ATTENDANCE_PRORATED` payroll and locks `PAID` records.
- **Fees & Revenue Share Audit:** `StudentFeeService` manages monthly invoices (`PENDING` → `PARTIAL` → `PAID`), and `RevenueShareService` computes `FIXED` or `PERCENTAGE` payouts (`PENDING` → `SUBMITTED` → `VERIFIED`).
- **Assessments & Resources:** `MasterTestService` / `BatchTestService` support template-linked assessments with automatic `35%` pass evaluation (`StudentMark`), and `StudyMaterialService` serves signed file downloads.

---

## 6. Local Setup & Verification

### Backend (`tutordesk-api`)
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-26.0.2"
cd tutordesk-api
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```
- Runs on `http://localhost:8085` (requires MySQL 8 on `:3306`; Flyway auto-runs `V1`–`V3`).
- Seeded Level 1 (`OWNER`) login: `admin@tutordesk.com` / `Admin@123`.

### Frontend (`tutordesk-web`)
```powershell
cd tutordesk-web
npm install
npm run dev
```
- Runs on `http://localhost:5000` (configured in `vite.config.js`) and proxies `/api/*` to `http://localhost:8085`.
