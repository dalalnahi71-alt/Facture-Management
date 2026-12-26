# InvoiceFlow Auth Service

Authentication microservice for the InvoiceFlow project.

## Requirements
- Java 21
- Maven 3.9+
- PostgreSQL running locally
- Existing database: `Facture_management_db`

## 1. Create the schema

Open pgAdmin Query Tool for database `Facture_management_db` and execute:

```sql
CREATE SCHEMA IF NOT EXISTS auth_schema;
```

Or execute `database/create-auth-schema.sql` against that database.

## 2. Configure database credentials

In the same PowerShell window used to start this service, set the PostgreSQL password:

```powershell
$env:DB_PASSWORD = Read-Host "Enter your PostgreSQL password"
```

Optional overrides:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/Facture_management_db"
$env:DB_USERNAME = "postgres"
```

The project includes a fixed development-only JWT key so local testing can start without secret configuration. Before deployment, replace it with a private Base64-encoded random key of at least 32 bytes using `JWT_SECRET`. Never commit production secrets.

## 3. Start the service

From this folder:

```powershell
mvn clean
mvn spring-boot:run
```

The service listens on `http://localhost:8084`.

Health check: `http://localhost:8084/actuator/health`

## 4. Test registration

```powershell
$body = @{
  name = "Dalal"
  email = "dalal.test@example.com"
  password = "password123"
} | ConvertTo-Json

$register = Invoke-RestMethod -Method POST `
  -Uri "http://localhost:8084/auth/register" `
  -ContentType "application/json" `
  -Body $body

$register
```

Expected HTTP status: `201 Created`. The response includes `accessToken`.

Use a new email address for each first registration. Repeating the same email should return `409 Conflict`.

## 5. Test login

```powershell
$loginBody = @{
  email = "dalal.test@example.com"
  password = "password123"
} | ConvertTo-Json

$login = Invoke-RestMethod -Method POST `
  -Uri "http://localhost:8084/auth/login" `
  -ContentType "application/json" `
  -Body $loginBody

$token = $login.accessToken
```

Expected: a JWT access token.

## 6. Test the protected endpoint

```powershell
Invoke-RestMethod -Method GET `
  -Uri "http://localhost:8084/auth/me" `
  -Headers @{ Authorization = "Bearer $token" }
```

Expected: the authenticated user's id, name, email, and role.

Without the Authorization header, `/auth/me` should return `401 Unauthorized`.

## Endpoints

| Method | Endpoint | Access |
|---|---|---|
| POST | `/auth/register` | Public |
| POST | `/auth/login` | Public |
| GET | `/auth/me` | JWT required |
| GET | `/actuator/health` | Public |

Registration always assigns `USER`; the request cannot choose its role.
