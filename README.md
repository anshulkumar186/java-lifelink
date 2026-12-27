# LifeLink – Blood Donation Management System

A complete **Advanced Java MVC** college project built with **Java 17, Java Servlets (`javax.servlet`), JSP/JSTL, JDBC, MySQL 8.0, HTML5/CSS3/JavaScript, Maven, and Apache Tomcat 9**.

---

## Key Features

1. **Modern Landing Page (`/home`)**: Red-and-white medical theme with live donor statistics, blood group availability counts, quick donor search, and an interactive blood compatibility guide.
2. **Donor & Requester Registration (`/register/donor`, `/register/requester`)**: Atomic JDBC registration across `users` and `donors`, client + server-side validation, and salted PBKDF2 password hashing.
3. **Unified Authentication (`/auth/login`, `/auth/logout`)**: Session-fixation protection, role-based redirects (`ADMIN`, `DONOR`, `REQUESTER`), and CSRF token protection on all state-changing `POST` forms.
4. **Live Donor Search (`/donors/search`)**: Dynamic `PreparedStatement` search by blood group, city, and availability with a direct **"Request Blood"** workflow.
5. **Donor Portal (`/donor/dashboard`, `/donor/profile`, `/donor/history`)**: 90-day donation eligibility countdown, quick availability toggle, matching urgent blood requests, profile editor, and printable personal donation history.
6. **Blood Requests & Tracking (`/requester/dashboard`, `/requests/new`, `/requests/track`)**: Submit targeted or general requests, track status by Request ID, view admin notes, and cancel open requests.
7. **Admin Console (`/admin/dashboard`, `/admin/donors`, `/admin/requests`, `/admin/donations`)**:
   - Real-time KPIs & blood-group distribution bars
   - Donor management (filter, toggle availability, activate/deactivate, delete)
   - Request review (Approve / Reject / Fulfill)
   - **Transactional Fulfillment**: Fulfilling a request atomically updates `blood_requests.status`, inserts a row into `donations`, and updates `donors.last_donation_date`
   - Complete printable donation ledger + manual voluntary donation logging

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 (`javax.servlet` APIs) |
| Web Tier | Java Servlets 4.0, JSP 2.3, JSTL 1.2 |
| Persistence | JDBC + MySQL Connector/J 8.0.33 |
| Database | MySQL 8.0 (`lifelink`) |
| Frontend | HTML5, CSS3 (Responsive Red-and-White Theme), Vanilla JS |
| Build Tool | Apache Maven (`war` packaging) |
| Server | Apache Tomcat 9.x |

---

## Prerequisites

1. **JDK 17+** (or JDK 21 targeting Java 17)
2. **Apache Maven 3.8+**
3. **MySQL Server 8.0**
4. **Apache Tomcat 9.x** (important: Tomcat 9 uses `javax.servlet`; Tomcat 10+ uses `jakarta.servlet`)

---

## Quick Setup Instructions

### Step 1: Import the MySQL Database
Open MySQL Workbench or run from terminal (`C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe`):

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

This creates the `lifelink` database with 4 relational tables (`users`, `donors`, `blood_requests`, `donations`) and realistic sample records.

### Step 2: Configure JDBC Credentials
Edit `src/main/resources/db.properties` and set your local MySQL password:

```properties
db.url=jdbc:mysql://localhost:3306/lifelink?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata&characterEncoding=UTF-8
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

Alternatively, you can override credentials using environment variables without editing the file:
- `LIFELINK_DB_URL`
- `LIFELINK_DB_USER`
- `LIFELINK_DB_PASSWORD`

### Step 3: Build the WAR File with Maven
From inside the `LifeLink` project root:

```bash
mvn clean package
```

This generates:
```text
target/lifelink.war
```

### Step 4: Deploy to Apache Tomcat 9
1. Copy `target/lifelink.war` into Tomcat 9's `webapps/` folder (e.g., `C:\apache-tomcat-9.0.xx\webapps\lifelink.war`).
2. Start Tomcat 9:
   - Windows: run `bin\startup.bat`
   - Linux/macOS: run `./bin/startup.sh`
3. Open your browser and visit:
   ```text
   http://localhost:8080/lifelink/
   ```

> **Note:** On **Eclipse / IntelliJ IDEA**, import as a **Maven Project**, attach **Apache Tomcat 9** as the server runtime, and click **Run on Server**.

---

## Demo Login Accounts (from `database/seed.sql`)

| Role | Email | Password |
|---|---|---|
| **Admin** | `admin@lifelink.org` | `Admin@123` |
| **Donor** | `aarav.sharma@example.com` (and all other sample donors) | `Donor@123` |
| **Requester** | `rohit.kapoor@example.com` (and all other sample requesters) | `Requester@123` |

To generate additional PBKDF2 hashes manually:
```bash
java -cp target/classes com.lifelink.util.PasswordHashGenerator MyNewPass@123
```

---

## Architecture Overview (MVC)

```text
Browser Request
   │
   ▼
EncodingFilter (UTF-8)
   │
   ▼
SecurityHeadersFilter (X-Content-Type-Options, X-Frame-Options, No-Cache)
   │
   ▼
AuthFilter (Session Check + Role-Based Access Control + CSRF Token)
   │
   ▼
Servlet Controller (com.lifelink.controller.*)
   │  ├── ValidationUtil (Server-side validation)
   │  ├── CsrfUtil (POST token validation & flash messages)
   │  └── DAO Layer (com.lifelink.dao.* via PreparedStatement + Transactions)
   │            └── DBConnection -> MySQL 8 (lifelink)
   ▼
JSP View (/WEB-INF/views/**/*.jsp + JSTL <c:out/> XSS escaping)
```

### Key Package Summary
- **`com.lifelink.model`**: Plain JavaBeans (`User`, `Donor`, `BloodRequest`, `Donation`, `DashboardStats`). Note that `Donor` also computes the 90-day donation eligibility rule.
- **`com.lifelink.util`**: `DBConnection` (JDBC config), `PasswordUtil` (salted `PBKDF2WithHmacSHA256`), `ValidationUtil` (shared validation rules), `CsrfUtil` (synchronizer token & session flash alerts), `PasswordHashGenerator` (CLI helper for seed SQL).
- **`com.lifelink.dao`**: Pure JDBC CRUD & search queries with `try-with-resources`, parameterized `PreparedStatement`, and transactional commits/rollbacks.
- **`com.lifelink.filter`**: Global request encoding, security headers, and strict RBAC protecting `/donor/*`, `/requester/*`, `/requests/*`, and `/admin/*`.
- **`com.lifelink.controller`**: 14 focused Servlets using `@WebServlet` annotations implementing Post-Redirect-Get (PRG) for safe form submissions.
- **`WEB-INF/views/`**: All JSPs are placed inside `WEB-INF` so users can never bypass controllers to open views directly.
- **`assets/`**: Responsive red-and-white CSS design system (`style.css`) and vanilla JS helpers (`main.js`).

---

## Moving to `D:\LifeLink`
If you want the project at `D:\LifeLink`, simply copy or move the entire `LifeLink` folder from `d:\New folder (2)\Downloads\New folder\LifeLink` to `D:\LifeLink`. All Maven paths and configs are relative and portable.

---

## Security Highlights (Great for Viva / Project Review)
- **No Plaintext Passwords**: `PBKDF2WithHmacSHA256` with 120,000 iterations, random 16-byte salt per user, and constant-time comparison (`MessageDigest.isEqual`).
- **SQL Injection Defense**: 100% `PreparedStatement` queries with bound parameters.
- **XSS Defense**: Output escaped using JSTL `<c:out/>` and safe `data-*` attributes instead of raw string interpolation in JS.
- **CSRF Defense**: Per-session random token verified on every state-changing `POST`.
- **Session Fixation Defense**: Old session invalidated and fresh session created on login; `HttpOnly` and `SameSite=Lax` cookies configured.
- **Atomic Transactions**: Donor registration (`users` + `donors`), request fulfillment (`blood_requests` + `donations` + `donors`), and profile edits all run inside explicit JDBC transactions with rollback on error.
