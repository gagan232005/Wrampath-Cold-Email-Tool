
# WRAMPATH — *Your path to the right people.*

WRAMPATH is an AI-powered cold-emailing and Indian startup discovery platform built with **React + Vite + Tailwind CSS**, **Java Spring Boot**, **MySQL**, **Apache PDFBox**, **JavaMailSender**, and **Ollama** (with deterministic Java fallback).


<img width="1915" height="962" alt="image" src="https://github.com/user-attachments/assets/1fc56b52-5fdf-4d25-9964-0b4995f8b089" />


> **Assignment Safety Guarantee:** WRAMPATH **never** sends emails to real founders and **never** fabricates founder email addresses or mutual connections. Test-send emails are strictly restricted to the authenticated user's own verified email address.

---

## Key Features

- **JWT Authentication:** Registration, login, BCrypt password hashing, protected frontend routes, and stateless Spring Security endpoints.
- **Tell Us About Yourself & PDF Resume Parsing:** Upload a PDF CV (parsed via Apache PDFBox), inspect extracted suggestions with explicit uncertainty warnings, edit freely, and save approved profile data with live profile completion percentage.
- **Curated Indian Startup Database (32 Startups, 34 Founders):** Real Indian startups across Bengaluru, Mumbai, Delhi NCR, Chennai, Pune, and Hyderabad with official websites, tech stacks, verified source URLs, and transparent email verification statuses (`VERIFIED`, `UNVERIFIED`, `UNAVAILABLE`). Includes CSV bulk import and Startup/Founder management pages.
- **Explainable Founder Matching Engine:** Weighted Java scoring algorithm (`Skills 30% + Industry 20% + Projects 20% + Role 15% + Education/Experience 10% + Location 5%`) with per-factor breakdowns and data-backed match explanations.
- **AI Personalized Email Generator:** Generates 80–150 word emails in *Professional*, *Friendly*, and *Short & Direct* tones via local Ollama (`llama3.2:latest`) with automatic deterministic Java fallback if Ollama is unavailable.
- **Email Editor, Preview & Safe Test-Send:** Edit subject/body, preview formatted email, approve drafts, and test-send via Gmail SMTP (`JavaMailSender`) **only** to your own authenticated email.
- **Outreach Tracker & Recharts Analytics Dashboard:** Track statuses (`DRAFT`, `APPROVED`, `SENT`, `FAILED`, `REPLIED`, `FOLLOW_UP_REQUIRED`), notes, follow-up dates, and real-time analytics charts.
- **Swagger / OpenAPI Documentation:** Interactive API docs at `/swagger-ui.html`.

---

## Project Structure

```
WRAMPATH/
├── frontend/                  # React + Vite + Tailwind CSS + Recharts
├── backend/                   # Java Spring Boot + JPA + Security + PDFBox + Mail
├── database/
│   ├── schema.sql             # Normalized 12-table MySQL schema
│   └── startup_data.sql       # Curated 32 Indian startups & 34 founders seed
├── documentation/
│   └── methodology.md         # Complete 9-section methodology document
├── .env.example               # Environment variables template (no hardcoded secrets)
├── .gitignore
└── README.md
```

---

## Windows Setup & Execution Guide

### 1. Prerequisites
- **Java 21+** (tested on JDK 21/25)
- **Apache Maven 3.9+**
- **Node.js 20+** and **npm**
- **MySQL 8.0** running locally on port `3306`
- *(Optional)* **Ollama** running locally on `http://localhost:11434` (`ollama pull llama3.2:latest`)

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
$env:OLLAMA_BASE_URL = "http://localhost:11434"
$env:OLLAMA_MODEL = "llama3.2:latest"

# Optional: Gmail App Password for Safe Test-Send (Test mode stays enforced)
$env:MAIL_USERNAME = ""
$env:MAIL_PASSWORD = ""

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
