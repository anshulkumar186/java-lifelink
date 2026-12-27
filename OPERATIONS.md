# LifeLink – Operations Guide

Operational runbook for setting up, building, deploying, verifying, and maintaining the **LifeLink – Blood Donation Management System** (Java 17 · Servlets · JSP · JDBC · MySQL 8 · Apache Tomcat 9 · Maven).

---

## 1. Repository Structure

```text
LifeLink/
├── database/
│   ├── schema.sql                # Creates `lifelink` database and 4 relational tables
│   └── seed.sql                  # Sample data with PBKDF2-hashed demo accounts
├── src/
│   └── main/
│       ├── java/com/lifelink/
│       │   ├── controller/       # 14 @WebServlet MVC controllers
│       │   ├── dao/              # 4 JDBC DAO classes (PreparedStatement + transactions)
│       │   ├── filter/           # Encoding, SecurityHeaders, and Auth/RBAC filters
│       │   ├── model/            # 5 JavaBean models
│       │   └── util/             # DBConnection, PasswordUtil, ValidationUtil, CsrfUtil
│       ├── resources/
│       │   ├── db.properties.example   # Safe template (copy to db.properties)
│       │   └── db.properties           # Local credentials (git-ignored)
│       └── webapp/
│           ├── assets/           # CSS (style.css) and JS (main.js)
│           ├── META-INF/         # Tomcat 9 context.xml (SameSite=Lax)
│           └── WEB-INF/
│               ├── web.xml       # Filter order, session config, error pages
│               └── views/        # Protected JSP views (strict MVC)
├── .gitignore
├── OPERATIONS.md
├── README.md
├── pom.xml
├── build-and-deploy.bat
├── start-tomcat.bat
└── stop-tomcat.bat
```

---

## 2. Database Operations (MySQL 8.0)

### Verify MySQL service (Windows)
```powershell
Get-Service MySQL80
```

### Initialize schema and sample data
```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source database/schema.sql"
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source database/seed.sql"
```

### Configure credentials
```powershell
Copy-Item "src\main\resources\db.properties.example" "src\main\resources\db.properties"
```
Edit `src/main/resources/db.properties` and set `db.password`, **or** provide environment variables:
- `LIFELINK_DB_URL`
- `LIFELINK_DB_USER`
- `LIFELINK_DB_PASSWORD`

### Tables & Relationships
| Table | Primary Key | Foreign Keys / Constraints | Purpose |
|---|---|---|---|
| `users` | `user_id` | `UNIQUE(email)`, `role ENUM` | Authentication & base profile |
| `donors` | `donor_id` | `user_id → users`, `CHECK(age 18..65)`, `CHECK(weight ≥ 45)` | Medical eligibility & blood group |
| `blood_requests` | `request_id` | `requester_id → users`, `donor_id → donors (nullable)` | Patient requests & status tracking |
| `donations` | `donation_id` | `donor_id → donors`, `request_id → blood_requests`, `recorded_by → users` | Completed donation history |

---

## 3. Build & Deployment Operations

### Build WAR (Maven)
```powershell
mvn clean package
```
Output artifact: `target/lifelink.war`

### Deploy to Apache Tomcat 9
1. Copy `target/lifelink.war` to `<TOMCAT_9_HOME>/webapps/lifelink.war`.
2. Start Tomcat 9: `<TOMCAT_9_HOME>\bin\startup.bat`
3. Access application: `http://localhost:8080/lifelink/`
4. Stop Tomcat 9: `<TOMCAT_9_HOME>\bin\shutdown.bat`

Or use the included one-click scripts inside `LifeLink/`:
- `build-and-deploy.bat`
- `start-tomcat.bat`
- `stop-tomcat.bat`

---

## 4. Servlet Routes & Access Control Matrix

| Route | Method | Access Role | Controller |
|---|---|---|---|
| `/`, `/home` | GET | Public | `HomeServlet` |
| `/donors/search` | GET | Public | `DonorSearchServlet` |
| `/auth/login` | GET, POST | Public | `AuthServlet` |
| `/auth/logout` | POST | Authenticated | `AuthServlet` |
| `/register/donor` | GET, POST | Public | `DonorRegisterServlet` |
| `/register/requester` | GET, POST | Public | `RequesterRegisterServlet` |
| `/donor/dashboard` | GET | `DONOR` | `DonorDashboardServlet` |
| `/donor/profile` | GET, POST | `DONOR` | `DonorProfileServlet` |
| `/donor/history` | GET | `DONOR` | `DonorHistoryServlet` |
| `/requester/dashboard` | GET | `REQUESTER` | `RequesterDashboardServlet` |
| `/requests/new` | GET, POST | Authenticated | `BloodRequestServlet` |
| `/requests/track` | GET | Authenticated | `BloodRequestServlet` |
| `/requests/cancel` | POST | Authenticated (owner) | `BloodRequestServlet` |
| `/admin/dashboard` | GET | `ADMIN` | `AdminDashboardServlet` |
| `/admin/donors` | GET, POST | `ADMIN` | `AdminDonorServlet` |
| `/admin/requests` | GET, POST | `ADMIN` | `AdminRequestServlet` |
| `/admin/donations` | GET, POST | `ADMIN` | `AdminDonationServlet` |

---

## 5. Demo Accounts (`database/seed.sql`)

| Role | Email | Password |
|---|---|---|
| `ADMIN` | `admin@lifelink.org` | `Admin@123` |
| `DONOR` | `aarav.sharma@example.com` *(and all sample donors)* | `Donor@123` |
| `REQUESTER` | `rohit.kapoor@example.com` *(and all sample requesters)* | `Requester@123` |

Generate new PBKDF2 password hashes:
```powershell
java -cp target/classes com.lifelink.util.PasswordHashGenerator YourPasswordHere
```

---

## 6. Smoke-Test Checklist

```powershell
curl.exe -s -o NUL -w "ROOT=%{http_code}`n" http://localhost:8080/lifelink/
curl.exe -s -o NUL -w "HOME=%{http_code}`n" http://localhost:8080/lifelink/home
curl.exe -s -o NUL -w "SEARCH=%{http_code}`n" "http://localhost:8080/lifelink/donors/search?bloodGroup=O%2B&city=Delhi"
curl.exe -s -o NUL -w "ADMIN_UNAUTH=%{http_code}`n" http://localhost:8080/lifelink/admin/dashboard
```
Expected: `ROOT=200`, `HOME=200`, `SEARCH=200`, `ADMIN_UNAUTH=302` (redirect to `/auth/login`).

---

## 7. Security Controls

- **Password hashing:** `PBKDF2WithHmacSHA256`, 120,000 iterations, random 16-byte salt, constant-time compare.
- **SQL injection defense:** All DAO queries use `PreparedStatement` with bound parameters.
- **CSRF defense:** Per-session synchronizer token verified on all state-changing `POST` forms.
- **XSS defense:** JSP output escaped via JSTL `<c:out />` and `data-*` attributes.
- **Session hardening:** Session invalidated & regenerated on login; `HttpOnly` and `SameSite=Lax` cookies.
- **Atomicity:** Multi-table updates (donor registration, profile edit, request fulfillment) run inside JDBC transactions with rollback.
- **Secret hygiene:** `src/main/resources/db.properties` is excluded by `.gitignore`.

---

## 8. Troubleshooting

| Issue | Resolution |
|---|---|
| `Communications link failure` | Start the `MySQL80` Windows service (`services.msc`). |
| `Access denied for user 'root'` | Fix `db.password` in `src/main/resources/db.properties`, rebuild, and redeploy WAR. |
| `404` at `http://localhost:8080/` | Open `http://localhost:8080/lifelink/` (with `/lifelink/` context path). |
| `ClassNotFoundException: javax.servlet.*` | Use **Apache Tomcat 9** (not Tomcat 10/11 which uses `jakarta.servlet`). |
| Port `8080` in use | Change `<Connector port="8080">` in `<TOMCAT_9_HOME>/conf/server.xml`. |
