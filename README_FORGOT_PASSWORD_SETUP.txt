WRAMPATH - Forgot Password setup

This archive is based on the uploaded Assignment.zip project.

1) Extract the archive.
2) Backend:
   cd Assignment\backend
   Set your existing DB_URL, DB_USERNAME, DB_PASSWORD and JWT_SECRET.
   Set MAIL_USERNAME to the Gmail sender account.
   Set MAIL_PASSWORD to a Google App Password (not the normal Gmail password).
   Set FRONTEND_URL=http://localhost:5174
   Run: mvn clean compile
   Then: mvn spring-boot:run

3) Frontend (open a second CMD window):
   cd Assignment\frontend
   npm install
   npm run dev

Forgot-password routes:
POST /api/auth/forgot-password  JSON: {"email":"registered@example.com"}
POST /api/auth/reset-password   JSON: {"token":"token-from-email-link","password":"new-password"}

The reset link expires after 30 minutes and is single-use.
Hibernate ddl-auto=update creates the password_reset_tokens table automatically.

Security:
- Do not use or share your normal Gmail password.
- MAIL_PASSWORD must be a Google App Password if using Gmail SMTP.
- Never commit SMTP credentials into application.properties.
