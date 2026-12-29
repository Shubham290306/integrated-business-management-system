# Progress tracker

Update this file after every finished feature. Newest notes at the bottom of each section.

## Tasks
- [x] Task 1: Requirement analysis, planning and system design (PDF in docs/)
- [ ] Task 2: UI/UX, database design and project setup (design, SQL and project scaffolding done; screenshots pending)
- [ ] Task 3: Recruitment Management
- [ ] Task 4: Business / CRM Management
- [ ] Task 5: Financial Services Management
- [ ] Task 6: Admin Panel, authentication and integrated dashboard
- [ ] Task 7: Testing, debugging, reports and improvements
- [ ] Task 8: Deployment, documentation and final demonstration

## Current task
Task 2: wireframes, ER diagrams, SQL and React/Spring Boot project scaffolding are ready. Still to do: create GitHub repo, run SQL in MySQL, take screenshots

## Done so far
- Task 1 document completed
- Task 2 design done: navigation, 22 wireframes, 3 ER diagrams, database/schema.sql and dummy_data.sql (docs/ has the Task 2 Word file)
- Task 2 project setup done: Vite React app installed in frontend/; Spring Boot Maven project (Java 17, Jar) generated in backend/ with Spring Web, Spring Data JPA, MySQL Driver and Validation
- Task 3 backend implementation in progress: recruitment job, candidate, resume, application, interview and dashboard APIs are implemented
- Task 3 frontend implemented: React dashboard, jobs, candidates, resume handling and interviews are connected to Spring Boot APIs
- Spring Boot DevTools added for automatic backend restart in development
- - Task 3 Word submission evidence template created in docs/Task_3_Recruitment_Submission_Evidence.docx with screenshot placeholders and final page-placement chart
- Task 4 backend implemented: Client, Lead, Followup, User, Role entities, repositories, services, DTOs and REST controllers (/api/clients, /api/leads, /api/followups, /api/crm/dashboard, /api/crm/executives)
- Task 4 frontend implemented: CRM Dashboard, Clients (list, register/edit, detail with related leads), Leads (list, add/edit, executive assignment, status & conversion to client, detail with follow-up history) and Follow-ups (Upcoming, Pending, Completed tabs, schedule & complete with next follow-up date)
- Task 5 backend implemented: CreditCardApplication, LoanApplication, EmploymentType, CreditCardStatus, LoanType, LoanStatus, repositories, services (CreditCardApplicationService, LoanApplicationService, FinanceDocumentService, FinanceDashboardService), DTOs and REST controllers (/api/credit-cards, /api/loans, /api/finance/documents, /api/finance/dashboard)
- Task 5 frontend implemented: Finance Dashboard, Credit Card Applications (list, create/edit, detail with document upload/download/file-check and manual status lifecycle), Loan Applications (list, create/edit, detail with document upload/download/file-check and manual status lifecycle)
- Task 5 Word submission evidence template created in docs/Task_5_Finance_Submission_Evidence.docx with screenshot placeholders, checklists, and page-placement chart

## Next steps
- Task 2: run the SQL in MySQL, create React and Spring Boot projects, connect MySQL, push to GitHub, take screenshots

## How to run (fill in once the projects exist)
- Backend: from backend/, run .\mvnw.cmd spring-boot:run (requires Java 17 and DB_USERNAME / DB_PASSWORD environment variables)
- Frontend: from frontend/, run npm run dev
- Database name: integrated_business_db (run database/schema.sql then database/dummy_data.sql)

## Decisions and notes
- Core features only; optional features skipped for now.
- Roles: Admin, Recruiter / HR, Business Executive, Finance Executive (as in Task 1 document).
