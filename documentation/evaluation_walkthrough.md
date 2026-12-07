# WRAMPATH — Evaluator Walkthrough

This walkthrough follows the supplied evaluation criteria and uses a safe sample. Do not email real founders or company contacts during the assignment.

## End-to-end demo path

1. Register a new account and sign in.
2. Complete the profile with a small, truthful sample of skills, education, and one project. If uploading a resume, review extracted fields before saving.
3. Open Discover Startups. Search by a company name or filter by industry/city.
4. Open a startup, inspect the founder list, and open a founder profile.
5. Explain the match score using the six displayed factors. Point out that the score is a deterministic ranking aid, not a hiring prediction.
6. Inspect the founder email field and company contact separately. A company role inbox must not be presented as the founder's email. Check the official source and checked date.
7. Generate an email draft, edit it to remove unsupported claims, save it, and preview it.
8. If demonstrating delivery, use only the signed-in user's own verified address and the explicit self-test flow. Never use a founder or company address.
9. Open Outreach Tracker and Dashboard to explain how test sends and manual updates are recorded.

## Evaluation mapping

| Evaluation dimension | What to demonstrate | Evidence / trade-off |
|---|---|---|
| Working tool | Register → profile → discover → match → draft → save → self-test | Full-stack React, Spring Boot, MySQL flow; test-send is deliberately self-only |
| Judgment | Explain why a founder email is unavailable instead of guessing | Founder email and company contact are separate fields |
| Data and founder emails | Show source URL, contact function, verification state and date | No personal founder email is seeded as verified; only company contacts with official evidence may be populated |
| Engineering and frugality | Explain weighted deterministic matching and Java fallback | No paid email-enrichment service or bulk scraping; optional Gemini generation falls back to Java templates |
| Product thinking | Explain safe outreach workflow and future contact-data governance | Future improvement: periodic source re-checks, change history, and role-specific contact routing |
| UI/UX | Show responsive pages, loading states, filters, profile explanation and email status | Short-lived in-memory GET caching is used for faster repeat navigation and cleared on mutations |
| Methodology | Explain sourcing, uncertainty, privacy and limits | See `methodology.md`; do not claim email ownership based only on DNS/MX or inferred patterns |

## Contact-data state rules

- `VERIFIED`: an address is explicitly published for that named founder and a source is recorded.
- `UNVERIFIED`: an address has been found but ownership is not sufficiently confirmed. Do not treat it as send-ready.
- `UNAVAILABLE`: no public founder address is available; keep `public_email` empty.
- Company contact: a separately sourced role inbox, labelled by its real function (for example, company secretary, careers, press, or general enquiries). It is never the founder's email.

## Current dataset limitation

The supplied seed SQL contains 32 startup records and 34 founder records, with no email-like values in the seed file. This update does not invent personal founder addresses. It adds a separate company-contact field and one source-backed Razorpay company-secretary contact, labelled as such. Other company contacts remain blank until their official source is checked.
