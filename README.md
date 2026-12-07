
# WRAMPATH — Where Talent Meets Opportunity.

**WRAMPATH** is an intelligent startup discovery and personalized outreach platform designed to bridge the gap between aspiring professionals and India's startup ecosystem. It combines resume-driven profile insights, explainable founder matching, and AI-assisted cold email generation to help users discover relevant opportunities and build meaningful professional connections.

Built using **React, Vite, Tailwind CSS, Java Spring Boot, MySQL, and Apache PDFBox**, WRAMPATH integrates the **Google Gemini API** and **Ollama** for personalized email generation, with a deterministic Java fallback for reliable operation. **Resend** enables controlled email testing through a safety-focused delivery workflow.


## 🏠 Landing Page
🌐 **Live Demo:** [Explore WRAMPATH](https://wrampath-mail.vercel.app/)



<img width="1915" height="962" alt="image" src="https://github.com/user-attachments/assets/1fc56b52-5fdf-4d25-9964-0b4995f8b089" />







> **Assignment Safety Guarantee:** WRAMPATH **never** sends emails to real founders and **never** fabricates founder email addresses or mutual connections. Test-send emails are strictly restricted to the authenticated user's own verified email address.

## 🚀 Key Features

- **JWT-Based User Authentication:** Secure user registration and login using Spring Security, JWT authentication, BCrypt password encryption, and protected application routes.

- **Resume Upload & Profile Management:** Upload PDF resumes and extract relevant information using Apache PDFBox. Review, edit, and save extracted profile details with profile completion tracking.

- **Indian Startup & Founder Database:** Curated database containing 32 Indian startups and 34 founders across major startup hubs, including Bengaluru, Mumbai, Delhi NCR, Chennai, Pune, and Hyderabad. Includes company details, official websites, technology stacks, and founder contact information.

- **CSV-Based Bulk Import:** Import startup and founder information using CSV files, making database management and updates easier.

- **Explainable Founder Matching:** Java-based weighted matching algorithm that evaluates skills, industry interests, projects, role preferences, education, experience, and location to identify suitable founders. Displays individual factor scores and match explanations.

- **AI-Powered Personalized Cold Email Generation:** Generates customized cold emails using the configured Gemini AI model. Supports Professional, Friendly, and Short & Direct writing tones, with a deterministic Java fallback when the AI service is unavailable.

- **Email Editing & Preview:** Review generated emails, modify subject lines and message content, and approve drafts before testing email delivery.

- **Safe Email Testing with Resend:** Integrates the Resend API for controlled email testing. Backend restrictions ensure test emails are sent only to the authenticated and verified user's email address.

- **Outreach Tracking:** Manage and monitor email outreach through statuses such as DRAFT, APPROVED, SENT, FAILED, REPLIED, and FOLLOW_UP_REQUIRED. Maintain notes and follow-up dates.

- **Analytics Dashboard:** Visualize outreach activities, matching results, and application statistics through interactive charts powered by Recharts.

- **Forgot Password & Password Reset:** Supports account password recovery through a secure email-based password reset workflow.

- **Swagger / OpenAPI Documentation:** Provides interactive REST API documentation through Swagger UI for exploring and testing backend endpoints.

- **Cloud Database Integration:** Uses MySQL-compatible TiDB Cloud for persistent storage of user profiles, startups, founders, generated emails, and outreach records.

## Project Structure

# WRAMPATH – AI-Powered Cold Email Generation Tool

## 📁 Project Structure

```text
WRAMPATH-Cold-Email-Tool/
│
├── backend/
│   └── Spring Boot backend source code
│
├── frontend/
│   └── React frontend source code
│
├── database/
│   ├── schema.sql
│   ├── startup_data.sql
│   ├── migration_company_contact_email.sql
│   └── seed_company_contact_updates.sql
│
├── documentation/
│   ├── evaluation_walkthrough.md
│   └── methodology.md
│
├── .git/
│
├── .env.example
├── .gitignore
├── README.md
└── README_FORGOT_PASSWORD_SETUP
```

## 📂 Folder and File Description

### 1. backend/
Contains the backend implementation developed using Java and Spring Boot. It handles application APIs, business logic, database operations, authentication, and email generation.

### 2. frontend/
Contains the React-based user interface. It provides the interface for users to interact with the WRAMPATH application.

### 3. database/
Contains SQL scripts required to create and initialize the database.

| File | Description |
|---|---|
| `schema.sql` | Database schema and table definitions |
| `startup_data.sql` | Initial database data |
| `migration_company_contact_email.sql` | Database migration for company contact email changes |
| `seed_company_contact_updates.sql` | Seed data for company contact updates |

### 4. documentation/
Contains project documentation and evaluation-related materials.

| File | Description |
|---|---|
| `methodology.md` | Project methodology and implementation approach |
| `evaluation_walkthrough.md` | Project evaluation walkthrough |

### 5. Root Configuration Files

| File | Description |
|---|---|
| `.env.example` | Example environment variables required to configure the application |
| `.gitignore` | Specifies files and folders excluded from Git tracking |
| `README.md` | Main project documentation |
| `README_FORGOT_PASSWORD_SETUP` | Setup instructions for the forgot-password functionality |

## 🛠️ Technology Stack

- **Frontend:** React.js, JavaScript, HTML, CSS
- **Backend:** Java, Spring Boot
- **Database:** MySQL / TiDB Cloud
- **AI Integration:** Ollama and configured AI fallback services
- **Email Integration:** Resend API
- **Version Control:** Git and GitHub

## 🚀 Getting Started

1. Clone the repository.
2. Configure the backend environment variables using `.env.example`.
3. Configure the database using the SQL scripts in the `database/` folder.
4. Start the Spring Boot backend.
5. Install frontend dependencies and start the React application.

## 📚 Documentation

Refer to the `documentation/` folder for the project methodology and evaluation walkthrough.

For forgot-password configuration, refer to `README_FORGOT_PASSWORD_SETUP`.

## 🔐 Environment Configuration

Create your local environment configuration using `.env.example`.

Do not commit actual passwords, API keys, database credentials, or other secrets to GitHub.

---

**Project:** WRAMPATH – AI-Powered Cold Email Generation Tool

## Windows Setup & Execution Guide

### 1. Prerequisites
- **Java 21+** (tested on JDK 21/25)
- **Apache Maven 3.9+**
- **Node.js 20+** and **npm**
- **MySQL 8.0** running locally on port `3306`

### 2. Database Setup (MySQL)
1. Copy `.env.example` to `.env` and fill in your local MySQL password and JWT secret.
2. You can initialize the schema manually or let Spring Boot + `SeedDataService` auto-create tables and seed the 32 startups on first launch:
   ```powershell
   mysql -u root -p < database\schema.sql
   mysql -u root -p < database\startup_data.sql
   ```

### 3. Run the Spring Boot Backend (PowerShell)
Set environment variables in your PowerShell session (never hardcode credentials in `application.properties`):

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/wrampath?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
$env:JWT_SECRET = "replace-with-a-32-plus-char-secret-key-for-wrampath"
# Optional hosted AI generation; without this key, deterministic Java templates are used
$env:GEMINI_API_KEY = "YOUR_GEMINI_API_KEY"
$env:GEMINI_MODEL = "gemini-2.5-flash"

# Optional safe test-send via Resend; keep MAIL_TEST_MODE=true
$env:MAIL_TEST_MODE = "true"
$env:RESEND_API_KEY = "YOUR_RESEND_API_KEY"
$env:RESEND_FROM = "onboarding@resend.dev"
$env:RESEND_TEST_RECIPIENT = "YOUR_VERIFIED_RESEND_TEST_RECIPIENT"
$env:FRONTEND_URL = "http://localhost:5173"

cd backend
mvn spring-boot:run
```

Backend runs at `http://localhost:8080`  
Swagger UI available at `http://localhost:8080/swagger-ui.html`

### 4. Run the React Frontend (PowerShell)
```powershell
cd frontend
npm install
npm run dev
```

Frontend runs at `http://localhost:5173`.

### 5. Run Automated Tests
Backend integration & unit tests (runs against isolated in-memory H2 in MySQL mode):
```powershell
cd backend
mvn test
```

Frontend production build check:
```powershell
cd frontend
npm run build
```

---

## Core API Endpoints

- `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me`
- `GET /api/profile`, `PUT /api/profile`, `POST /api/profile/resume`
- `GET /api/startups`, `GET /api/startups/{id}`, `POST /api/startups`, `POST /api/startups/import`
- `GET /api/founders`, `GET /api/founders/{id}`
- `GET /api/matches`, `GET /api/matches/top`
- `POST /api/emails/generate/{founderId}`, `GET /api/emails`, `PUT /api/emails/{id}`, `POST /api/emails/{id}/regenerate`, `POST /api/emails/{id}/test-send`
- `GET /api/outreach`, `POST /api/outreach`, `PUT /api/outreach/{id}/status`
- `GET /api/dashboard/stats`
=======
# Wrampath-Cold-Email-Tool
Your path to the right people


## 🔐 Deployment Guide – Founder & Company Contact Data Transparency

WRAMPATH maintains a clear distinction between publicly attributable founder email addresses and official company-level contact information. This ensures that contact details are represented accurately, with their intended purpose and source clearly identified.

### Contact Data Policy

- **Founder Email Addresses:** The `founders.public_email` field is reserved exclusively for publicly published founder-specific email addresses supported by attributable sources.
- **Company Contact Information:** Company-level contact details are maintained separately, with their associated role or function and official source documented.
- **Data Integrity:** Company inboxes, departmental addresses, and corporate role-based email addresses must not be misrepresented as personal founder email addresses.

### Database Deployment Procedure

For an existing MySQL/TiDB deployment, follow these steps:

**1. Deploy Application Updates**

Deploy the updated backend and frontend. On backend startup, Hibernate's `ddl-auto=update` configuration automatically adds the four new nullable company-contact columns to the existing database schema.

**2. Apply Company Contact Seed Data**

Open the TiDB Cloud SQL Editor, select the `wrampath` database, and execute:

```text
database/seed_company_contact_updates.sql
```

This script adds the currently documented official company contact for Razorpay, identified as the **Company Secretary & Compliance Officer**. This is a company-level role contact, not a founder's personal email address or a general sales contact.

**3. Preserve Existing Database Records**

No database reset, table deletion, or full schema recreation is required. The deployment update is designed to be non-destructive:

- The schema update adds nullable columns without intentionally removing existing data.
- The seed script updates only Razorpay's company contact metadata.
- Existing founder records and their public email information remain separate from company-level contact details.

### Deployment Considerations

Maintain source attribution when adding or updating contact information. Only populate founder-specific email fields with publicly attributable founder addresses, and retain company contact details under their appropriate company-level fields.

**Objective:** Improve contact-data accuracy, preserve source transparency, and maintain a clear separation between founder identities and official corporate communication channels.
The remaining company contact fields intentionally stay empty until an official source is checked and recorded. The product displays that unavailable state instead of guessing.


## 📧 Evaluation Access & Contact Information

The WRAMPATH application is available for project evaluation and demonstration.


**Evaluation Login**
- **Application URL:** `https://wrampath-mail.vercel.app/`
- **Demo Account Email:** `gagan232005@gmail.com`
- **Password:** Govinda@21

Evaluators are welcome to explore the application's features, test the available workflows, and review the project documentation.

For evaluation assistance, access-related queries, or technical clarification, please contact the developer using the email address above.

*Note: Demo access is intended exclusively for project evaluation. Sensitive credentials are shared separately and are not stored in this public repository.*
