# Database notes (for developers and AI tools)

The full schema is in `database/schema.sql` (MySQL 8, database `integrated_business_db`). Do not change tables or
columns without asking the student. Spring Boot uses `spring.jpa.hibernate.ddl-auto=validate`.

## Tables (13)
roles, users, jobs, candidates, candidate_skills, job_applications, interviews, clients, leads, followups,
credit_card_applications, loan_applications, documents.

## Relationships (parent 1 : N child)
- roles : users (users.role_id)
- jobs : job_applications (job_id); candidates : job_applications (candidate_id); unique (job_id, candidate_id)
- job_applications : interviews (application_id)
- candidates : candidate_skills (candidate_id)
- clients : leads (leads.client_id, nullable until the lead is converted)
- users : leads (assigned_user_id); users : followups (assigned_user_id)
- leads : followups (lead_id)
- candidates / credit_card_applications / loan_applications : documents (exactly one owner column filled)
- users : documents (uploaded_by)

## Enum values (use exactly these)
- jobs.status: OPEN, CLOSED
- job_applications.status: APPLIED, SELECTED, REJECTED, ON_HOLD
- interviews.interview_status: SCHEDULED, COMPLETED
- interviews.interview_result: PENDING, SELECTED, REJECTED, ON_HOLD
- clients.status: ACTIVE, INACTIVE
- leads.status: NEW, IN_PROGRESS, CONVERTED, LOST
- followups.status: SCHEDULED, COMPLETED
- credit_card_applications.status: NEW, DOCUMENTS_PENDING, SUBMITTED, UNDER_PROCESS, APPROVED, REJECTED, CLOSED
- loan_applications.status: NEW_ENQUIRY, DOCUMENTS_PENDING, APPLICATION_SUBMITTED, UNDER_PROCESS, APPROVED, REJECTED, CLOSED
- employment_type: SALARIED, SELF_EMPLOYED, BUSINESS, OTHER
- loan_type: PERSONAL, BUSINESS, VEHICLE, OTHER
- documents.document_type: RESUME, ID_PROOF, ADDRESS_PROOF, INCOME_PROOF, OTHER
- documents.verification_status: RECEIVED, VERIFIED (not a KYC approval)
- roles.name: ADMIN, RECRUITER, BUSINESS_EXECUTIVE, FINANCE_EXECUTIVE

## Derived values (not stored)
- Follow-up Upcoming = SCHEDULED and followup_date >= today; Pending = SCHEDULED and followup_date < today.
- Recruitment "Pending Applications" = job_applications with status APPLIED.
- Active Leads = leads with status NEW or IN_PROGRESS.

## Rules
- Passwords: store only a BCrypt hash in users.password_hash.
- Dummy data only. The Financial Services tables only track status; the system never decides approval.
