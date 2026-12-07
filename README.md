
# WRAMPATH — *Your path to the right people.*

WRAMPATH is an AI-powered cold-emailing and Indian startup discovery platform built with **React + Vite + Tailwind CSS**, **Java Spring Boot**, **MySQL**, **Apache PDFBox**, **Google Gemini API (optional)**, and **Resend (safe test delivery)** with deterministic Java fallback.




<img width="1915" height="962" alt="image" src="https://github.com/user-attachments/assets/1fc56b52-5fdf-4d25-9964-0b4995f8b089" />

Landing Page 





> **Assignment Safety Guarantee:** WRAMPATH **never** sends emails to real founders and **never** fabricates founder email addresses or mutual connections. Test-send emails are strictly restricted to the authenticated user's own verified email address.

---

## Key Features

- **JWT Authentication:** Registration, login, BCrypt password hashing, protected frontend routes, and stateless Spring Security endpoints.
- **Tell Us About Yourself & PDF Resume Parsing:** Upload a PDF CV (parsed via Apache PDFBox), inspect extracted suggestions with explicit uncertainty warnings, edit freely, and save approved profile data with live profile completion percentage.
- **Curated Indian Startup Database (32 Startups, 34 Founders):** Real Indian startups across Bengaluru, Mumbai, Delhi NCR, Chennai, Pune, and Hyderabad with official websites, tech stacks, verified source URLs, and transparent email verification statuses (`VERIFIED`, `UNVERIFIED`, `UNAVAILABLE`). Includes CSV bulk import and Startup/Founder management pages.
- **Explainable Founder Matching Engine:** Weighted Java scoring algorithm (`Skills 30% + Industry 20% + Projects 20% + Role 15% + Education/Experience 10% + Location 5%`) with per-factor breakdowns and data-backed match explanations.
- **AI Personalized Email Generator:** Generates 80–150 word emails in *Professional*, *Friendly*, and *Short & Direct* tones via the configured Gemini model (`gemini-2.5-flash` by default), with automatic deterministic Java fallback when the API key is absent, the request times out, or the provider fails.
- **Email Editor, Preview & Safe Test-Send:** Edit subject/body, preview formatted email, approve drafts, and test-send via Resend **only** to your own authenticated, verified email; external founder/company delivery is blocked by the backend.
- **Outreach Tracker & Recharts Analytics Dashboard:** Track statuses (`DRAFT`, `APPROVED`, `SENT`, `FAILED`, `REPLIED`, `FOLLOW_UP_REQUIRED`), notes, follow-up dates, and real-time analytics charts.
- **Swagger / OpenAPI Documentation:** Interactive API docs at `/swagger-ui.html`.

---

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


## Deployment notes for contact transparency update

The founder email field is reserved for publicly published, attributable founder addresses. Company-level contact details are stored separately and are labelled with their role/function and official source. Do not copy a company inbox into `founders.public_email`.

For an existing MySQL/TiDB deployment:
1. Deploy the updated backend and frontend. Hibernate `ddl-auto=update` adds the four nullable company-contact columns on startup.
2. In TiDB Cloud SQL Editor, select the `wrampath` database and run `database/seed_company_contact_updates.sql` to add the one currently documented official company contact (Razorpay Company Secretary & Compliance Officer). This is a company role inbox, not a founder email and not a general sales inbox.
3. Do not reset or drop the database. The migration only adds nullable columns and the seed update only updates Razorpay's company contact metadata.

The remaining company contact fields intentionally stay empty until an official source is checked and recorded. The product displays that unavailable state instead of guessing.
