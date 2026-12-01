# STE Dimassi sign-in API

The API stores company users in MySQL, hashes passwords with BCrypt, and issues signed bearer tokens after successful authentication. There is no public registration endpoint.

## Setup

1. Run `DB/schema.sql` against your MySQL server.
2. In PowerShell, set the MySQL credentials, initial company account, and a random JWT key:

   ```powershell
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "your-mysql-password"
   $env:APP_BOOTSTRAP_USER_NAME = "Company Administrator"
   $env:APP_BOOTSTRAP_USER_EMAIL = "admin@example.com"
   $env:APP_BOOTSTRAP_USER_PASSWORD = "replace-with-a-long-password"
   $bytes = [byte[]]::new(32)
   $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   $rng.GetBytes($bytes)
   $rng.Dispose()
   $env:APP_JWT_SECRET = [Convert]::ToBase64String($bytes)
   ```

   Replace the example database password and account values locally. The initial account password must be at least 12 characters and is BCrypt-hashed before storage. On later starts, omit all three `APP_BOOTSTRAP_USER_*` variables; set them again with a new email to add another account.
3. From `back`, run `.\mvnw.cmd spring-boot:run`. The Maven Wrapper downloads Maven automatically if it is not installed.
4. From `Front/app`, run `npm start` and open `http://localhost:4200/login`.

The Angular app calls `POST http://localhost:8080/api/auth/login`. Tokens expire after eight hours and stay in browser memory, so a page refresh requires signing in again. Configure `APP_CORS_ALLOWED_ORIGINS` for the deployed frontend origin and use HTTPS outside local development.

