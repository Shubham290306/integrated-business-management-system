# Integrated Business Management System

Internal business management web application for Benefit Business Solutions Pvt. Ltd.
(internship project). Modules: Recruitment, Business / CRM, Financial Services, Admin Panel, dashboards.

**Stack:** React.js (frontend), Spring Boot (backend), MySQL (database).

## Folders
- `frontend/` React application
- `backend/` Spring Boot application
- `database/` `schema.sql` (tables) and `dummy_data.sql` (test records)
- `docs/` task documents, ER diagrams, wireframes

## Database setup
```
mysql -u root -p < database/schema.sql
mysql -u root -p < database/dummy_data.sql
```
Database name: `integrated_business_db`. Dummy data only.

## Configuration
Database credentials are read from the environment variables `DB_USERNAME` and `DB_PASSWORD`.
Never commit passwords or credentials.
