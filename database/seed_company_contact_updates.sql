-- Optional, evidence-backed company-level contact update.
-- This is NOT a founder email and must never be displayed as one.
-- Source: Razorpay official Investor Relations / Governance page.
-- Contact function: Company Secretary and Compliance Officer.
UPDATE startups
SET company_contact_email = 'company-secretary@razorpay.com',
    company_contact_type = 'Company Secretary & Compliance Officer',
    company_contact_source = 'https://razorpay.com/investor-relations/governance/',
    company_contact_verified_date = '2026-12-07'
WHERE name = 'Razorpay';
