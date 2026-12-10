# Requirements (from the Task 1 document)

## Roles and access
| Area | Admin | Recruiter / HR | Business Executive | Finance Executive |
|---|---|---|---|---|
| Recruitment (jobs, candidates, interviews) | Full | Full | No access | No access |
| CRM (clients, leads, follow-ups) | Full | No access | Full | No access |
| Financial applications | Full | No access | No access | Full |
| Documents | Full | Own module | Own module | Own module |
| Users and roles | Full | No access | No access | No access |
| Module dashboard | All | Recruitment | CRM | Finance |
| Integrated dashboard and reports | Full | No access | No access | No access |

## 1. Recruitment Management
**Jobs (REC-J):** add vacancy, job description, qualification, experience, salary range (min and max), job location, job status (for example Open / Closed). View, edit, delete.
**Candidates (REC-C):** registration, personal details, qualification, experience, skills, resume upload, search and filter.
**Interviews (REC-I):** scheduling, date and time, interviewer details, interview status: Selected / Rejected / On Hold.
**Relationships (REC-R):**
- A candidate can be linked (applied) to one or more jobs; a job can have many candidates.
- An interview is scheduled for one candidate against one job; one application can have many interviews.
- The interview result is saved against that candidate and job.
**Recruitment dashboard:** Total Jobs, Total Candidates, Interviews Scheduled, Selected Candidates, Pending Applications (candidate linked to a job whose interview result is not yet decided).

## 2. Business / CRM Management
**Clients (CRM-C):** registration, company details (name, type of business, address), contact person, contact information (phone, email), business requirements, client status (for example Active / Inactive).
**Leads (CRM-L):** add lead, lead source (for example referral, website, call), product / service required, lead status (New / In Progress / Converted / Lost), assigned executive, follow-up date, remarks.
**Follow-ups (CRM-F):** upcoming, pending (date passed and not completed), completed, next follow-up date.
**Flow:** New Lead, Follow-up Scheduled, Follow-up Done, then Client Conversion, or Lead Closed / Lost, or set the next follow-up date and repeat.
**CRM dashboard:** Total Leads, Active Leads (not Converted or Lost), Converted Leads, Pending Follow-ups, Client Statistics.

## 3. Financial Services Management
**Credit card enquiry / application (FIN-CC):** name, mobile number, email, employment type, monthly income, city, required card / product, required documents (with received / pending).
**Credit card statuses:** New, Documents Pending, Submitted, Under Process, Approved, Rejected, Closed.
**Loan enquiry / application (FIN-L):** products: Personal Loan, Business Loan, Vehicle Loan, other. Name, contact details, employment / business type, income, loan amount requested, purpose of loan, city, required documents.
**Loan statuses:** New Enquiry, Documents Pending, Application Submitted, Under Process, Approved, Rejected, Closed. Status is changed manually by the Finance Executive.
**Finance dashboard (shown to the Finance Executive; also part of the integrated dashboard):** number of credit card applications, number of loan applications, applications by status, applications with documents pending.
**Boundary:** the system only tracks enquiries, applications, documents and status. It does NOT assess eligibility, verify KYC, make credit decisions or approve. Approved / Rejected only records the decision of the bank or financial institution.

## 4. Admin Panel
Manage: candidates, jobs, clients, leads, financial applications, follow-ups, documents, users (create, assign role, disable), reports.

## 5. Integrated dashboard
Recruitment (jobs, candidates), Interviews (scheduled, completed), CRM (leads, clients), Follow-ups (pending, completed), Finance (loan applications, credit card applications), Reports (business and application statistics).

## 6. Security and data privacy
- Dummy / test data only.
- Secure login, hashed passwords, role-based access, input validation, secure document handling, limited database access.

## 7. Skipped for now (do not build)
Customer portal, email / SMS / WhatsApp notifications, automated follow-up reminders, resume parsing, AI job-candidate matching, analytics dashboard, export to Excel / PDF, advanced search and filters.
