# WRAMPATH — Methodology & Technical Architecture Document

**Product:** WRAMPATH — *Your path to the right people.*  
**Category:** AI-Powered Cold Email Outreach & Startup Discovery Platform for Indian Startups  
**Date:** December 2026

---

## 1. Approach

### Problem Statement
Students, fresh graduates, and early-career software developers in India frequently struggle to break into high-growth startups through generic job boards alone. Cold outreach directly to founders and engineering leaders can create high-signal conversations, but candidates face three friction points:
1. Identifying relevant Indian startups across cities and technical stacks.
2. Finding the right founder or decision-maker and articulating *why* there is a genuine fit.
3. Writing concise, personalized, non-spammy cold emails without inventing connections or overclaiming experience.

### Product Concept & User Journey
WRAMPATH solves this through a transparent, end-to-end workflow:
1. **Authentication:** The user registers and signs in via JWT-secured authentication.
2. **Profile & Resume Onboarding ("Tell us about yourself"):** The user uploads a PDF resume parsed locally with Apache PDFBox. Extracted fields (education, skills, projects, experience) are presented strictly as *editable suggestions* requiring user verification before saving to MySQL.
3. **Startup Discovery:** The user browses, searches, and filters a curated dataset of 32 real Indian startups by industry, city, funding stage, team size, technology stack, and role fit.
4. **Explainable Founder Matching:** A deterministic Java scoring engine ranks founders from 0–100 with transparent sub-scores and data-backed explanations.
5. **AI Email Personalization & Editing:** Using the configured Google Gemini API (with a deterministic Java template fallback), WRAMPATH drafts 80–150 word cold emails in three tones (*Professional*, *Friendly*, and *Short & Direct*).
6. **Safe Test-Send & Outreach Tracking:** To uphold ethical assignment guardrails, outbound email delivery is locked in **Test Mode**—emails can only be dispatched to the authenticated user's own verified email via the Resend REST API, and every test-send or manual outreach update is tracked in the Outreach Tracker and Dashboard analytics.

### MVP Scope & Development Decisions
- **Implemented in MVP:** Full-stack React + Spring Boot + MySQL platform, 32 curated Indian startups and 34 founders, PDFBox CV extraction with human-in-the-loop approval, weighted Java matching engine, Gemini API + deterministic Java fallback email generation, safe self-test SMTP delivery, outreach tracker, Recharts analytics, CSV startup import, and Swagger/OpenAPI docs.
- **Intentionally Excluded / Deferred:** Automated web scraping of personal founder emails, bulk email blasting to external founders, automated email open-tracking pixels, and paid third-party LLM APIs.

---

## 2. Data sourcing

### How Indian Startups Were Identified
The curated seed dataset (`database/startup_data.sql` and `SeedDataService.java`) comprises **32 real Indian startups** and **34 founders** spanning major Indian startup hubs:
- **Cities:** Bengaluru, Mumbai, Delhi NCR (Gurugram/Noida), Chennai, Pune, and Hyderabad.
- **Industries:** FinTech, SaaS, AI, Developer Tools, Enterprise Software, E-commerce, Logistics, EdTech, HealthTech, and Cybersecurity.

### Sources Used
Every startup and founder record was compiled from publicly accessible primary sources:
- Official company websites and `/about` or `/company` pages (e.g., `razorpay.com/about/`, `postman.com`, `sarvam.ai`, `hasura.io`).
- Official company careers pages (e.g., `zerodha.com/careers/`, `freshworks.com/company/careers/`).
- Public company and founder LinkedIn pages.
- Public market disclosures for listed companies (e.g., NASDAQ: FRSH, PUBM; NSE: DELHIVERY, NYKAA) and publicly known incubator/accelerator backgrounds (e.g., IIT Madras Research Park, Y Combinator directory).

### Selection Criteria & Record Validation
1. **Active Indian Presence:** Startups founded in India or operating core engineering/product teams in Indian tech hubs.
2. **Traceability:** Every `Startup` and `Founder` record requires a `source_url` and `last_verified_date` (or `verification_date`).
3. **No Fabricated Data:** Founder names, designations, backgrounds, and funding categories (e.g., *Bootstrapped*, *Public (NSE/NASDAQ)*, *Growth / Late Stage*) reflect publicly verifiable facts. Undisclosed funding figures are never guessed.
4. **Extensibility:** Users and curators can add records or bulk-import additional startups via CSV (`POST /api/startups/import`).

---

## 3. Email-finding method

### Public-Source Email Discovery (Concept & Practice)
In a production outreach workflow, founder contact discovery follows a strict hierarchy of public sources:
1. Official company contact/press/team pages and public GitHub commits or personal blogs where a founder explicitly publishes an email address.
2. Pattern inference (e.g., `first@domain.com`, `first.last@domain.com`) combined with domain MX verification—used *only* if explicitly labeled as unverified/inferred and permitted by policy.

**In WRAMPATH MVP:** Personal founder email addresses are **never invented or guessed**. Where no personal founder email is published on official company pages, the record stores `public_email = NULL` and `verification_status = UNAVAILABLE` (`email_source = "Not publicly listed"`). The data model explicitly separates three states: `VERIFIED`, `UNVERIFIED`, and `UNAVAILABLE`.

### How Verification Works: DNS/MX vs. SMTP Checks
- **Syntax & Disposable Domain Validation:** Checks RFC-compliant formatting and filters disposable domains.
- **DNS & MX Record Lookup:** Queries DNS `MX` (Mail Exchange) records for the startup's domain (e.g., `razorpay.com`). **What this establishes:** It proves only that the domain is configured to accept incoming email and identifies the mail provider (e.g., Google Workspace, Microsoft 365). It does **not** prove that a specific individual's mailbox exists.
- **SMTP Handshake (`RCPT TO`) Limitations:** Attempting to probe mailboxes via `EHLO` / `MAIL FROM` / `RCPT TO` without sending an email has major real-world limitations:
  1. **Catch-all (Accept-All) Servers:** Many startups configure catch-all domains that return `250 OK` for any username, producing false positives.
  2. **Silent Rejection & Anti-Spam Policies:** Major providers (Google Workspace, Microsoft 365) often block or throttle `VRFY`/`RCPT TO` probes from residential/cloud IPs or accept at SMTP time and bounce later.
  3. **Greylisting & IP Reputation Risks:** Repeated SMTP probing can temporarily greylist or blacklist the probing IP.

### Estimated Cost per 1,000 Founders
- **Implemented MVP Approach (Manual Public-Source Curation + Free Local DNS/MX Lookup):** **$0** in software/API fees (requires only manual verification time).
- **Production Third-Party Enrichment / Verification (Future Option):** Commercial B2B verification APIs typically charge per verified lookup/credit; exact pricing varies by vendor plan and volume, and is avoided in the current zero-cost MVP.

---

## 4. Matching and personalisation

### Explainable Weighted Scoring Formula
The matching engine (`MatchingService.java`) computes a transparent score in `[0, 100]` for every `(UserProfile, Founder, Startup)` tuple:

$$\text{Score} = (S \times 0.30) + (I \times 0.20) + (P \times 0.20) + (R \times 0.15) + (E \times 0.10) + (L \times 0.05)$$

Where each component is normalized to `0–100`:
- **Skills Similarity (`30%`):** Case-insensitive token overlap between user skills/languages/frameworks and the startup's technology stack + founder's technical focus.
- **Industry Interest (`20%`):** Direct match against `preferredIndustries` (100), match in free-text `interests` (75), or baseline adjacency (20).
- **Project Relevance (`20%`):** Scans user `UserProject` titles, descriptions, and technologies against the startup's technologies and industry.
- **Career Role Relevance (`15%`):** Compares `preferredJobRoles` (e.g., Backend Engineer, Product) against technical stack signals and founder roles.
- **Education & Experience (`10%`):** Checks alignment across college/branch, internships, previous companies, and founder background.
- **Location Preference (`5%`):** Matches `preferredCities` (or Remote) against the startup's primary city.

### Factual Personalisation & Anti-Hallucination Safeguards
- Every match returns concrete `sharedSkills`, `relevantProjects`, `industryConnection`, and a human-readable `matchReason`.
- When generating emails, the prompt explicitly passes **only** verified user profile fields and database startup/founder facts, accompanied by strict instructions: *never invent shared alumni ties, mutual connections, or unverified founder achievements*. If no shared tie exists, the email uses an honest, domain-focused introduction.

---

## 5. Tools and AI used

### Implemented in WRAMPATH
- **AI Inference:** Google Gemini REST API using `GEMINI_MODEL` (default `gemini-2.5-flash`) with structured JSON output. When `GEMINI_API_KEY` is absent or the request fails/times out, the deterministic Java fallback is used.
- **Deterministic Fallback Generator:** Rule-based Java email template engine (`EmailGenerationService.generateFallback`) supporting *Professional*, *Friendly*, and *Short & Direct* tones whenever the Gemini API key is missing, the provider is unavailable, or the request times out.
- **Resume Text Extraction:** **Apache PDFBox 3.0.3** (`Loader.loadPDF` + `PDFTextStripper`) with deterministic regex/keyword extraction for skills, degrees, graduation years, internships, and projects.
- **Semantic matching:** Dense embeddings are deferred; MVP ranking uses the deterministic Java weighted scorer to keep cost and latency predictable.
- **Development & Open-Source Software:** Visual Studio Code / IDE, OpenJDK 21/25, Apache Maven, Node.js, Vite, Tailwind CSS, SpringDoc OpenAPI (Swagger UI), MySQL 8.0, and H2 (for automated integration tests).

---

## 6. Tech stack and architecture

### Layered Full-Stack Architecture
- **Frontend (React + Vite + Tailwind CSS):**
  - SPA built with React 18, React Router DOM, Axios (with JWT request/401 interceptors), Lucide React icons, and Recharts (Bar, Area, and Pie charts).
  - Clean SaaS layout featuring a fixed/collapsible sidebar, loading skeletons, toast notifications, empty states, and responsive mobile drawer.
- **Backend (Java Spring Boot 3.5):**
  - **Controllers:** `AuthController`, `UserProfileController`, `ResumeController`, `StartupController`, `FounderController`, `MatchingController`, `EmailController`, `OutreachController`, `DashboardController`.
  - **Services:** Single-responsibility business logic (`MatchingService`, `ResumeParserService`, `EmailGenerationService`, `EmailSendingService`, etc.) using separate Request/Response DTOs so JPA entities are never exposed directly over REST.
  - **Security:** Stateless JWT (`jjwt 0.12.7`) + BCrypt password hashing + Spring Security filter chain + CORS configuration + global `@RestControllerAdvice` exception handling.
  - **Email Delivery:** Resend REST API with `MAIL_TEST_MODE=true`; the backend independently enforces that test-send recipients equal the authenticated user’s verified email. Password-reset delivery is restricted to the configured verified Resend test recipient while test mode is enabled.
- **Database (MySQL 8.0):**
  - 12 normalized tables (`users`, `user_profiles`, `user_education`, `user_skills`, `user_projects`, `startups`, `founders`, `startup_technologies`, `founder_skills`, `startup_matches`, `email_drafts`, `outreach_history`) with foreign keys, unique constraints, and indexes.

---

## 7. Costs

| Cost Category | Implemented MVP (Local / Assignment) | Illustrative Small-Scale Cloud Deployment |
|---|---|---|
| **Development & Frameworks** | **$0** (Open-source Java, Spring Boot, React, Tailwind, MySQL, PDFBox) | **$0** |
| **AI Inference** | **$0 without a Gemini key** (Java rule-based fallback); Gemini usage is provider-priced | **$0** on self-hosted CPU/GPU VM, or pay-as-you-go if switching to hosted LLM APIs |
| **Database & App Hosting** | **$0** (Local MySQL 8.0 + localhost Vite/Spring Boot) | Managed cloud VM + MySQL instance (e.g., entry-tier cloud hosting, typically ~$10–$25/month depending on provider) |
| **Email Sending (Test Mode)** | **Provider-dependent** (Resend plan and current quotas) | **$0** (free tier transactional SMTP / Gmail) up to low daily limits |
| **Email Verification** | **$0** (Manual public-source curation; no paid enrichment APIs) | Scales per external verification credit if third-party B2B APIs are added later |

---

## 8. Limitations and trade-offs

1. **Unavailable Personal Founder Emails:** Most Indian startup founders do not publish personal email addresses on official websites. WRAMPATH refuses to fabricate emails and marks them `UNAVAILABLE`, prioritizing data integrity over vanity contact counts.
2. **PDF Parsing Heuristics:** Resume layouts vary widely (multi-column PDFs, tables, scanned images). Apache PDFBox extracts linear text well for standard text-based PDFs, but scanned PDFs require OCR and column-heavy layouts can misgroup lines—hence WRAMPATH treats all extracted resume fields as *unverified suggestions* requiring human approval.
3. **Rule-Based Matching vs. Deep Semantic Matching:** Deterministic Java keyword/token matching is fast, explainable, and 100% reproducible, though it can miss synonyms (e.g., "distributed caching" vs. "Redis") compared to dense vector embeddings.
4. **Local LLM Latency & Hardware Constraints:** Gemini generation depends on network/provider availability and configured quotas; when unavailable, WRAMPATH degrades gracefully to the deterministic Java fallback.
5. **Test-Mode & Manual Outreach Tracking:** Because sending real cold emails to founders is strictly disabled for the assignment, deliverability metrics (bounces, open rates, reply rates) cannot be automatically measured; replies and follow-ups are recorded manually in the Outreach Tracker.

---

## 9. Beyond the product (brownie points)

The following enhancements represent **future product proposals** beyond the current implemented MVP:

1. **Semantic Vector Matching (`nomic-embed-text`):** Store dense embeddings of user projects and startup descriptions to capture conceptual similarity beyond exact keyword overlap, blended with the existing explainable weighted formula.
2. **Automated Startup Discovery Pipeline:** Scheduled ingestion from public Startup India registries, incubator portfolios (IITM Incubation Cell, NSRCEL, T-Hub), and Y Combinator company feeds with human review queues and periodic link-health checks.
3. **Founder Intelligence & Trigger Signals:** Track public hiring signals (new engineering roles on careers pages), recent product launches, or open-source releases so users can reference timely, verifiable context in outreach.
4. **Optional DNS/MX Health Checker:** Built-in Java JNDI DNS `MX` lookup utility in the Dataset Manager to verify whether a startup domain has active mail servers before flagging email patterns.
5. **Follow-up Sequences & Gmail/OAuth Integration:** User-authorized Gmail OAuth2 draft creation (`gmail.compose`) so candidates can send approved emails directly from their own Gmail account with automated thread reply detection and scheduled follow-up nudges.
6. **Multi-User Analytics & Cohort Benchmarking:** Aggregated anonymized insights showing which skills and project archetypes generate the highest match scores across Indian FinTech, AI, and SaaS startups.


## 8. Evaluation-readiness and contact-data integrity

WRAMPATH is designed around the evaluation dimensions supplied for the assignment: an end-to-end working sample, credible founder/contact data, engineering frugality, product judgment, UI/UX, and an explainable methodology. The implementation should be demonstrated with one registered user, a completed profile, a matched startup/founder, a generated draft, a saved draft, and a self-test email only.

### Founder email versus company contact
- `founders.public_email` is reserved for an email address explicitly published for that named founder. It must never contain a guessed address, a role inbox, a generic support inbox, or an address belonging to another employee.
- `startups.company_contact_email` is a separate company-level contact channel. The UI labels it as a company contact and displays its function, official source URL, and last-checked date. It is never described as the founder's email.
- If no founder email is publicly verified, the UI says **“No publicly verified founder email found.”** If no official company contact email is verified either, it says so and directs the user to the official company website. No fabricated fallback is shown.
- A published company email is not automatically appropriate for job outreach. The displayed contact function (for example, careers, press, investor relations, compliance, or general enquiries) must be respected.
- The dataset currently contains no verified personal founder email addresses. A company-level address is added only when an official source explicitly publishes it; otherwise the field remains `NULL`.

### Assignment safety and demonstration
The assignment explicitly says not to email real founders. WRAMPATH therefore keeps external founder delivery disabled. The test-send endpoint checks that the recipient is the authenticated, verified user's own email and requires explicit confirmation. The evaluator walkthrough should use the saved draft preview and self-test path only; it must not send to a founder or company contact.

### Evidence and maintenance
Each company-level email record must include an official source URL, contact function, and verification date. Third-party directories and inferred email patterns are not sufficient evidence for a `VERIFIED` company contact. Contacts that are role-specific (such as legal, grievance, investor relations, or press) must retain that exact label rather than being represented as a general inbox.

### Evaluation checklist
1. Register, log in, refresh a protected deep link, and log out.
2. Complete/edit profile and verify the resume parser output before saving.
3. Search and filter startups; open a founder profile and inspect the match explanation.
4. Inspect founder email and company contact separately, including the unavailable state.
5. Generate, edit, save, and preview an email draft.
6. Confirm test-send is restricted to the user's own verified inbox.
7. Inspect the methodology, source links, and contact verification dates.
