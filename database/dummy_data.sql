-- =====================================================================
-- Integrated Business Management System: DUMMY / TEST DATA ONLY
-- All names, numbers, emails and companies below are fictional.
-- Run after schema.sql on an empty database (ids start from 1).
-- password_hash holds a placeholder, not a real password hash.
-- Replace it with real BCrypt hashes when login is implemented.
-- =====================================================================

USE integrated_business_db;

INSERT INTO roles (name, description) VALUES
  ('ADMIN', 'Full access to all modules, Admin Panel and users'),
  ('RECRUITER', 'Recruiter / HR: Recruitment module'),
  ('BUSINESS_EXECUTIVE', 'CRM module'),
  ('FINANCE_EXECUTIVE', 'Financial Services module');

INSERT INTO users (full_name, email, username, password_hash, role_id) VALUES
  ('Demo Admin',     'admin@example.com',   'admin',   'DUMMY_HASH_REPLACE_WITH_BCRYPT', 1),
  ('Demo Recruiter', 'hr@example.com',      'hr',      'DUMMY_HASH_REPLACE_WITH_BCRYPT', 2),
  ('Demo Executive', 'sales@example.com',   'sales',   'DUMMY_HASH_REPLACE_WITH_BCRYPT', 3),
  ('Demo Finance',   'finance@example.com', 'finance', 'DUMMY_HASH_REPLACE_WITH_BCRYPT', 4);

-- Recruitment ---------------------------------------------------------
INSERT INTO jobs (title, description, qualification, required_experience, salary_min, salary_max, location, status) VALUES
  ('Java Developer',  'Build and maintain Spring Boot services.', 'B.E. / B.Sc. IT / MCA', '2-4 years', 400000, 700000, 'Mumbai', 'OPEN'),
  ('HR Executive',    'Handle hiring coordination and records.',  'Any graduate',          '1-3 years', 250000, 400000, 'Pune',   'OPEN'),
  ('Sales Associate', 'Generate and follow up business leads.',   'Any graduate',          '0-2 years', 200000, 350000, 'Mumbai', 'CLOSED');

INSERT INTO candidates (full_name, email, phone, qualification, experience_years) VALUES
  ('Test Candidate One',   'candidate1@example.com', '9000000001', 'MCA',      3.0),
  ('Test Candidate Two',   'candidate2@example.com', '9000000002', 'B.Sc. IT', 1.5),
  ('Test Candidate Three', 'candidate3@example.com', '9000000003', 'MBA HR',   2.0),
  ('Test Candidate Four',  'candidate4@example.com', '9000000004', 'B.Com',    0.5);

INSERT INTO candidate_skills (candidate_id, skill_name) VALUES
  (1, 'Java'), (1, 'Spring Boot'), (1, 'MySQL'),
  (2, 'React'), (2, 'JavaScript'),
  (3, 'Recruitment'), (3, 'Communication'),
  (4, 'Sales'), (4, 'Excel');

INSERT INTO job_applications (job_id, candidate_id, status) VALUES
  (1, 1, 'SELECTED'),
  (1, 2, 'APPLIED'),
  (2, 3, 'ON_HOLD'),
  (3, 4, 'REJECTED');

INSERT INTO interviews (application_id, interview_date, interview_time, interviewer_name, interviewer_contact, interview_status, interview_result, remarks) VALUES
  (1, '2026-12-15', '11:00:00', 'Dummy Interviewer A', 'interviewer.a@example.com', 'COMPLETED', 'SELECTED', 'Good technical round'),
  (3, '2026-12-16', '15:30:00', 'Dummy Interviewer B', 'interviewer.b@example.com', 'COMPLETED', 'ON_HOLD',  'Waiting for second round'),
  (4, '2026-12-17', '10:00:00', 'Dummy Interviewer B', 'interviewer.b@example.com', 'COMPLETED', 'REJECTED', 'Not a fit for this role'),
  (2, '2026-12-22', '12:00:00', 'Dummy Interviewer A', 'interviewer.a@example.com', 'SCHEDULED', 'PENDING',  NULL);

INSERT INTO documents (file_name, file_type, document_type, storage_path, candidate_id, uploaded_by) VALUES
  ('candidate1_resume_dummy.pdf', 'pdf', 'RESUME', 'uploads/resumes/candidate1_resume_dummy.pdf', 1, 2),
  ('candidate2_resume_dummy.pdf', 'pdf', 'RESUME', 'uploads/resumes/candidate2_resume_dummy.pdf', 2, 2);

-- CRM -----------------------------------------------------------------
INSERT INTO clients (company_name, business_type, address, contact_person, contact_phone, contact_email, business_requirements, status) VALUES
  ('Sample Traders Pvt Ltd', 'Trading',       'Dummy Street 1, Mumbai', 'Dummy Contact A', '9000000011', 'contact.a@example.com', 'Needs 3 sales staff', 'ACTIVE'),
  ('Demo Tech Solutions',    'IT Services',   'Dummy Street 2, Pune',   'Dummy Contact B', '9000000012', 'contact.b@example.com', 'Software development support', 'ACTIVE'),
  ('Test Foods Ltd',         'Food Industry', 'Dummy Street 3, Thane',  'Dummy Contact C', '9000000013', 'contact.c@example.com', 'Business loan assistance', 'INACTIVE');

INSERT INTO leads (client_id, lead_name, contact_person, phone, email, lead_source, product_service, status, assigned_user_id, remarks) VALUES
  (1,    'Sample Traders Pvt Ltd', 'Dummy Contact A', '9000000011', 'contact.a@example.com', 'Referral', 'Recruitment services', 'CONVERTED',   3, 'Converted to client'),
  (NULL, 'Dummy Retail Co',        'Dummy Contact D', '9000000014', 'contact.d@example.com', 'Website',  'IT support',           'IN_PROGRESS', 3, 'Asked for a quote'),
  (NULL, 'Mock Logistics',         'Dummy Contact E', '9000000015', 'contact.e@example.com', 'Call',     'Business loan',        'NEW',         3, NULL),
  (NULL, 'Example Exports',        'Dummy Contact F', '9000000016', 'contact.f@example.com', 'Event',    'Recruitment services', 'LOST',        3, 'Not interested');

INSERT INTO followups (lead_id, assigned_user_id, followup_date, next_followup_date, status, remarks) VALUES
  (1, 3, '2026-12-05', NULL,         'COMPLETED', 'Agreement discussed'),
  (2, 3, '2026-12-08', '2026-12-18', 'COMPLETED', 'Quote sent, waiting for reply'),
  (2, 3, '2026-12-18', NULL,         'SCHEDULED', 'Call to discuss quote'),
  (3, 3, '2026-12-20', NULL,         'SCHEDULED', 'First introduction call'),
  (4, 3, '2026-12-07', NULL,         'COMPLETED', 'Closed as lost');

-- Financial Services ----------------------------------------------------
INSERT INTO credit_card_applications (customer_name, mobile, email, employment_type, monthly_income, city, required_card, status) VALUES
  ('Dummy Customer One',   '9000000021', 'cust1@example.com', 'SALARIED',      55000, 'Mumbai', 'Dummy Rewards Card', 'NEW'),
  ('Dummy Customer Two',   '9000000022', 'cust2@example.com', 'SELF_EMPLOYED', 80000, 'Pune',   'Dummy Travel Card',  'DOCUMENTS_PENDING'),
  ('Dummy Customer Three', '9000000023', 'cust3@example.com', 'SALARIED',      42000, 'Thane',  'Dummy Basic Card',   'APPROVED');

INSERT INTO loan_applications (customer_name, mobile, email, loan_type, employment_type, monthly_income, loan_amount, purpose, city, status) VALUES
  ('Dummy Borrower One',   '9000000031', 'borrower1@example.com', 'PERSONAL', 'SALARIED',      60000,  300000, 'Home repair',       'Mumbai', 'UNDER_PROCESS'),
  ('Dummy Borrower Two',   '9000000032', 'borrower2@example.com', 'BUSINESS', 'BUSINESS',      150000, 1500000, 'Shop expansion',   'Pune',   'APPLICATION_SUBMITTED'),
  ('Dummy Borrower Three', '9000000033', 'borrower3@example.com', 'VEHICLE',  'SELF_EMPLOYED', 90000,  600000, 'Vehicle purchase',  'Nashik', 'REJECTED');

INSERT INTO documents (file_name, file_type, document_type, storage_path, credit_card_application_id, uploaded_by) VALUES
  ('cust2_income_proof_dummy.pdf', 'pdf', 'INCOME_PROOF', 'uploads/finance/cust2_income_proof_dummy.pdf', 2, 4);

INSERT INTO documents (file_name, file_type, document_type, storage_path, loan_application_id, uploaded_by) VALUES
  ('borrower1_id_proof_dummy.pdf', 'pdf', 'ID_PROOF', 'uploads/finance/borrower1_id_proof_dummy.pdf', 1, 4);
