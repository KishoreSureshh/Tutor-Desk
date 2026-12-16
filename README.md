# Adaptarchy — Adaptive 3-Level Hierarchy & Operations Platform

**Adaptarchy** is a role-based, multi-unit administrative platform supporting up to **3 hierarchy levels** (`Level 1` → `Level 2` → `Level 3`). Built on a Spring Boot 4.2 + React 19 + MySQL 8 foundation, any organization can adapt its UI terminology using built-in presets (**Adaptarchy Admin**, **Corporate**, **School / Tuition**, **Hospital / Clinic**, or **Custom Labels**) and run verifiable task checklists alongside unit operations, scheduling, attendance, payroll, and revenue-share audits.

## Live Links

- **Frontend:** [Adaptarchy / TutorDesk Web App](https://tutordesk-web-production.up.railway.app/login)
- **Backend:** [tutordesk-api-production.up.railway.app](https://tutordesk-api-production.up.railway.app/)

## Presentation & Documentation

- **Interactive Presentation (PPTX):** [Adaptarchy_FYP_Presentation.pptx](./Adaptarchy_FYP_Presentation.pptx)
- **Presentation (PDF):** [Adaptarchy_FYP_Presentation.pdf](./Adaptarchy_FYP_Presentation.pdf)
- **Project Documentation:** [docs/ADAPTARCHY_PROJECT_DOC.md](./docs/ADAPTARCHY_PROJECT_DOC.md)

## Key Capabilities

- **Adaptive 3-Level Hierarchy:** Dynamic frontend label customization (`HierarchyContext`) supporting up to 3 levels (`OWNER` → `MANAGER` → `TEACHER` internally) without changing core database tables.
- **Verifiable Task Checklists (`V3`):** Level 1 creates tasks scoped to a unit (or all units) and target level (`Level 2` / `Level 3`); assigned users mark tasks `COMPLETED` with notes, and one level up verifies or reopens (`403` self-verification guard).
- **Operations & Financial Automation:** Timetable 409 clash guard, 3-mode attendance-linked payroll (`FIXED_MONTHLY`, `PER_SESSION`, `PRORATED`), partial/full fee collection, and audited unit-to-top revenue shares.
