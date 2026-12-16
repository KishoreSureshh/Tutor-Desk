# TutorDesk — Multi-Branch Tuition Management System

A role-based, multi-branch tuition management platform built with **Spring Boot 4.2.0 (Java 17)**, **React 19 + Vite**, and **MySQL + Flyway**, deployed on **Railway**.

## Live Deployment

- **Web App (Frontend):** [TutorDesk — Tuition Management System](https://tutordesk-web-production.up.railway.app/login)
- **API Server (Backend):** [tutordesk-api-production.up.railway.app](https://tutordesk-api-production.up.railway.app/)

## Final Year Project Presentation

- **PDF:** [TutorDesk_FYP_Presentation.pdf](./TutorDesk_FYP_Presentation.pdf)
- **PowerPoint:** [TutorDesk_FYP_Presentation.pptx](./TutorDesk_FYP_Presentation.pptx)

## Portals & Core Features

- **Owner Portal (`/owner`):** Multi-branch management (`FIXED` / `PERCENTAGE` owner shares), 1:1 branch manager provisioning, master subjects (Class 1–12), syllabus study materials, master test templates, and monthly revenue share verification.
- **Manager Portal (`/manager`):** Branch-scoped teacher & student management, batch creation and enrollments, weekly timetable scheduling with 409 overlap clash guard, teacher attendance, attendance-linked payroll (`FIXED_MONTHLY`, `PER_SESSION`, `ATTENDANCE_PRORATED`), student fee invoicing/payments, and owner revenue share submission.
- **Teacher Portal (`/teacher`):** Assigned batches and weekly timetable, student attendance marking, batch tests (custom or master-linked) with marks entry and 35% pass evaluation, plus self-attendance and salary slip history.

## Tech Stack

- **Backend (`tutordesk-api`):** Spring Boot 4.2.0 (Java 17), Spring Web, Spring Security, JJWT 0.12.6, Spring Data JPA, Bean Validation, Flyway, MySQL Connector/J, Lombok, AWS SDK S3
- **Frontend (`tutordesk-web`):** React 19, React Router v7, Vite 6
- **Database & Hosting:** MySQL 8 (18 Flyway-managed tables) on Railway

## Documentation

See [LEARNING_GUIDE.md](./LEARNING_GUIDE.md) for architecture details, request flow, and local setup instructions.
