# STE Dimassi sign-in API

The API looks up company users in MySQL and checks submitted passwords against their BCrypt hashes. There is no public registration endpoint or token-based authentication.

## Setup

1. Run `DB/schema.sql` against your MySQL server.
   The schema seeds two local development accounts: `sami@stedimassi.local` / `sami123` and `zied@stedimassi.local` / `zied123`. Passwords are stored as BCrypt hashes. These short example passwords are for local testing only; change them before using the app with real company data.
2. With XAMPP MySQL running on port `3306`, start the backend from the `back` folder:

   ```powershell
   .\run-local.ps1
   ```

   The script defaults to XAMPP's `root` account with a blank password and port `8081`. If your MySQL root account has a password, set `$env:DB_PASSWORD` before starting.
3. From `Front/app`, run `npm start` and open `http://localhost:4200/login`.

The API listens on port `8081` by default because Oracle Listener may already use port `8080`. The Angular app calls `POST http://localhost:8081/api/auth/login`. Override the backend port with `APP_PORT` if needed. The frontend keeps the signed-in user in memory, so a page refresh requires signing in again. Configure `APP_CORS_ALLOWED_ORIGINS` for the deployed frontend origin and use HTTPS outside local development.

