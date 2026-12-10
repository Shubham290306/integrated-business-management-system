# Project rules: Integrated Business Management System

You are helping a student build an internship project for Benefit Business Solutions Pvt. Ltd.
Read this file first, then `PROJECT_BRIEF.md`, `docs/requirements.md`, `docs/database-notes.md` and `PROGRESS.md`
before writing any code. Full details: @[Requirements](docs/requirements.md)

## What we are building
An internal, login-based business management web application (not a public website) with
three modules, an Admin Panel and an integrated dashboard:
1. Recruitment Management: jobs, candidates (with resume upload, search, filter), interviews, recruitment dashboard.
2. Business / CRM Management: clients, leads, follow-ups, CRM dashboard.
3. Financial Services Management: credit card and loan enquiries/applications, document tracking, status tracking.
Plus: Admin Panel, login with role-based access, integrated dashboard and reports.

## Tech stack (fixed, do not change)
- Frontend: React.js with Bootstrap (HTML, CSS, JavaScript)
- Backend: Java with Spring Boot, REST APIs (JSON)
- Database: MySQL
- Tools: Git, GitHub, VS Code or STS, Postman, Figma
- Folders: `frontend/` (React), `backend/` (Spring Boot), `database/` (SQL scripts), `docs/` (documents, diagrams, wireframes).
- Database: MySQL, database name `integrated_business_db`, 13 tables. Spring Boot uses `ddl-auto=validate`. Credentials come from the environment variables `DB_USERNAME` and `DB_PASSWORD`, never from code.

## Roles (from the Task 1 document)
ADMIN, RECRUITER (Recruiter / HR), BUSINESS_EXECUTIVE, FINANCE_EXECUTIVE.
Admin sees everything including the Admin Panel and user management. The other three see only their own module and its dashboard.
There is no separate customer role or customer portal.

## Rules you must follow
1. Core (mandatory) features only. Do NOT build optional features: customer portal, email/SMS/WhatsApp notifications, resume parsing, AI matching, automated reminders, analytics dashboard, Excel/PDF export.
2. Work on ONE module or feature at a time, the one the student names in the current request. Do not start other modules.
3. The database schema is in `database/schema.sql` and is explained in `docs/database-notes.md`. Follow it exactly (table names, columns, enum values). Ask the student before changing tables or endpoints. Wireframes are in `docs/wireframes/` and ER diagrams in `docs/diagrams/`.
4. Use dummy / test data only. Never real customer, financial, or KYC data.
5. The Financial Services module only records enquiries, applications, documents and status. It must never decide eligibility, KYC, credit or approval. Approved / Rejected only records the bank's decision.
6. Security basics: passwords stored hashed (never plain text), no hardcoded passwords or secrets in code (use configuration files kept out of Git), input validation on frontend and backend, check file type and size on upload, role checks on backend endpoints.
7. Keep code simple and readable. The student must be able to explain every file in a viva. Add short comments where logic is not obvious.
8. Match the status values in `docs/requirements.md` exactly.
9. After finishing a feature: tell the student how to run and test it, and update `PROGRESS.md`.
10. If a requirement is unclear, ask a short question instead of guessing.

## End-of-session summary
When asked for a summary, list: what was built, files changed, database tables used, API endpoints added, how to run it, and what is left. The student will share this summary with Claude for the internship log and final report.
