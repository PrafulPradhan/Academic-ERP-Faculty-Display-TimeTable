# Academic ERP — 3.4 Faculty Display TimeTable

Enterprise Software Development (CSE513B) Mini Project implementing slice **3.4 Faculty Display TimeTable** with **Google OAuth 2.0 + Role-Based Access Control (RBAC)** (`ADMIN` and `FACULTY`), strict validation & exception handling (no unhandled `500` errors on expected errors), modular MySQL DDL/DML scripts, and a React + TypeScript frontend.

---

## 1. Problem Statement & Deliverables Coverage

**Allocated Slice (3.4 Faculty Display TimeTable):**
> *"Ask the faculty to login and then display his timetable for all the courses (including specialization and room number) he teaches. If a faculty selects a particular course, then display all the students enrolled for that course."*

| Deliverable | Requirement | Implementation |
|---|---|---|
| **#1a** | Web frontend implementing assigned functionality | React 18 + TypeScript + Vite SPA in [frontend/](file:///C:/IIITB/ESD%20project/frontend) |
| **#1b** | Backend software as per class design | Spring Boot 3.5.5 layered architecture (`entity`, `repository`, `dto`, `mapper`, `service`, `controller`, `exception`, `security`) in [backend/](file:///C:/IIITB/ESD%20project/backend) |
| **#1c & #1d** | Google OAuth with RBAC (`Admin` & `Normal User`) using separate emails | `ADMIN`: `pcaps.personal@gmail.com` · `FACULTY` (Normal User): `praful0124@gmail.com` |
| **#1e & #1f** | Full error handling beyond happy path (no `500` on expected errors) | `@RestControllerAdvice` in [GlobalExceptionHandler.java](file:///C:/IIITB/ESD%20project/backend/src/main/java/com/iiitb/erp/exception/GlobalExceptionHandler.java), Bean Validation, room/faculty clash detection, capacity checks, horizontal access checks |
| **#2** | Single PDF with Class Diagram, OR Mapping, SQL Scripts | [Deliverable_2_Database_Design.pdf](file:///C:/IIITB/ESD%20project/deliverables/Deliverable_2_Database_Design.pdf) and SQL scripts in [database/](file:///C:/IIITB/ESD%20project/database) |
| **#3** | Demo flows + Viva architecture modification guide | [VIVA_NOTES.md](file:///C:/IIITB/ESD%20project/docs/VIVA_NOTES.md) |

---

## 2. Project Structure

```
ESD project/
├── database/
│   ├── create_faculty_timetable.sql      # Tables, PKs, column types, NOT NULL & CHECK constraints
│   ├── alter_faculty_timetable.sql       # Foreign keys, composite UNIQUE constraints & indexes
│   └── insert_faculty_timetable.sql      # Seed data (Admin + Faculty accounts + edge cases)
├── backend/                              # Spring Boot 3.5.5 + Java 17 + Maven
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/iiitb/erp/
│       │   ├── config/                   # CORS configuration
│       │   ├── controller/               # AuthController, FacultyTimetableController, AdminController
│       │   ├── dto/                      # Request/response records & ApiError
│       │   ├── entity/                   # 11 JPA entities matching Academic-ERP schema
│       │   ├── exception/                # Custom 4xx exceptions + GlobalExceptionHandler
│       │   ├── mapper/                   # TimetableMapper (Entity -> DTO)
│       │   ├── repository/               # 11 Spring Data JPA repositories with JOIN FETCH queries
│       │   ├── security/                 # Google OAuth2 handlers, JWT service/filter, RBAC config
│       │   └── service/                  # AuthService, FacultyTimetableService, AdminManagementService, TimeSlotUtils
│       └── test/                         # Unit + MockMvc RBAC & exception integration tests
├── frontend/                             # React 18 + TypeScript + Vite
│   └── src/
│       ├── api/client.ts                 # Fetch wrapper with Bearer JWT & ApiRequestError
│       ├── components/                   # Navbar, ProtectedRoute, TimetableGrid, CourseRosterPanel
│       ├── context/AuthContext.tsx       # Auth state & profile resolution
│       └── pages/                        # LoginPage, OAuthCallbackPage, FacultyDashboardPage, AdminDashboardPage
├── deliverables/
│   └── Deliverable_2_Database_Design.pdf # Conceptual UML + OR Mapping + SQL Scripts (Single PDF)
├── docs/
│   └── VIVA_NOTES.md                     # Detailed demo script & viva modification guide
├── .env.example                          # Environment template
└── README.md
```

---

## 3. Setup Guide

### Step A: MySQL 8.0 Database Setup
1. Ensure MySQL 8.0 (`MySQL80` service) is running.
2. Create the database user (`ESD` / `ESD`) or use your MySQL credentials, then run the three SQL scripts **in order**:
   ```sql
   CREATE USER IF NOT EXISTS 'ESD'@'localhost' IDENTIFIED BY 'ESD';
   CREATE DATABASE IF NOT EXISTS academic_erp;
   GRANT ALL PRIVILEGES ON academic_erp.* TO 'ESD'@'localhost';
   FLUSH PRIVILEGES;
   ```
   ```powershell
   mysql -u ESD -pESD < "database\create_faculty_timetable.sql"
   mysql -u ESD -pESD < "database\alter_faculty_timetable.sql"
   mysql -u ESD -pESD < "database\insert_faculty_timetable.sql"
   ```

### Step B: Google Cloud Console OAuth 2.0 Credentials
1. Open [Google Cloud Console — Credentials](https://console.cloud.google.com/apis/credentials).
2. Create or select a project, then configure **OAuth consent screen** (External -> Testing, add `pcaps.personal@gmail.com` and `praful0124@gmail.com` under **Test users**).
3. Click **Create Credentials -> OAuth client ID -> Web application**.
4. Add:
   - **Authorized JavaScript origins:**
     - `http://localhost:5173`
     - `http://localhost:8080`
   - **Authorized redirect URIs:**
     - `http://localhost:8080/login/oauth2/code/google`
5. Copy the **Client ID** and **Client Secret** into a `.env` file (or PowerShell environment variables) based on `.env.example`.

### Step C: Run Backend (`http://localhost:8080`)
```powershell
cd "C:\IIITB\ESD project\backend"
$env:DB_USERNAME="ESD"
$env:DB_PASSWORD="ESD"
$env:GOOGLE_CLIENT_ID="YOUR_CLIENT_ID"
$env:GOOGLE_CLIENT_SECRET="YOUR_CLIENT_SECRET"
mvn spring-boot:run
```

### Step D: Run Frontend (`http://localhost:5173`)
```powershell
cd "C:\IIITB\ESD project\frontend"
npm install
npm run dev
```

---

## 4. Automated Test Suite

Run unit and MockMvc integration tests (covers RBAC, horizontal faculty isolation, Google OAuth status, empty courses/rosters, room/faculty timetable clash detection, capacity limits, and Bean Validation):

```powershell
cd "C:\IIITB\ESD project\backend"
mvn test
```

Frontend typecheck & production bundle check:
```powershell
cd "C:\IIITB\ESD project\frontend"
npm run build
```

---

## 5. REST API & Exception Matrix

| Method | Endpoint | Allowed Role | Purpose |
|---|---|---|---|
| `GET` | `/api/auth/status` | Public | Checks whether `GOOGLE_CLIENT_ID` & `GOOGLE_CLIENT_SECRET` are configured |
| `GET` | `/api/auth/me` | Authenticated | Returns logged-in user's profile & RBAC role |
| `GET` | `/api/faculty/timetable` | `FACULTY` | Returns logged-in faculty's courses, specialisations, rooms & weekly schedule |
| `GET` | `/api/faculty/courses/{courseId}/students` | `FACULTY` | Returns enrolled students for a course taught by the logged-in faculty (`403` otherwise) |
| `GET` | `/api/admin/overview` | `ADMIN` | Returns all faculty, courses, schedules, students & OAuth users |
| `GET` | `/api/admin/faculty/{employeeId}/timetable` | `ADMIN` | Inspects any faculty member's timetable |
| `GET` | `/api/admin/courses/{courseId}/students` | `ADMIN` | Inspects any course's enrolled students |
| `POST` | `/api/admin/schedules` | `ADMIN` | Adds a course schedule slot with room & faculty clash detection (`409` on overlap) |
| `DELETE` | `/api/admin/schedules/{scheduleId}` | `ADMIN` | Deletes a schedule slot |
| `POST` | `/api/admin/faculty-courses` | `ADMIN` | Assigns a faculty member to a course (`409` on duplicate or schedule clash) |
| `POST` | `/api/admin/enrollments` | `ADMIN` | Enrolls a student in a course (`409` on duplicate or capacity exceeded) |
| `POST` | `/api/admin/users` | `ADMIN` | Provisions a new Google OAuth email & RBAC role |
| `PATCH` | `/api/admin/users/{userId}` | `ADMIN` | Updates role or active status (prevents Admin self-lockout with `400`) |

**Standardized Error Codes (All return JSON `ApiError`, never `500`):**
- `400`: `VALIDATION_FAILED`, `INVALID_DAY`, `INVALID_TIME_SLOT`, `INVALID_TIME_RANGE`, `INVALID_PARAMETER_TYPE`, `MALFORMED_REQUEST_BODY`, `EMPLOYEE_ID_REQUIRED`, `SELF_LOCKOUT_PREVENTED`
- `401`: `UNAUTHORIZED` (missing/expired/tampered JWT or disabled user)
- `403`: `FORBIDDEN` (role mismatch), `COURSE_ACCESS_DENIED` (faculty requesting another faculty's course), `FACULTY_PROFILE_MISSING`
- `404`: `COURSE_NOT_FOUND`, `FACULTY_NOT_FOUND`, `STUDENT_NOT_FOUND`, `SCHEDULE_NOT_FOUND`, `USER_NOT_FOUND`, `ENDPOINT_NOT_FOUND`
- `409`: `ROOM_TIME_CONFLICT`, `FACULTY_TIME_CONFLICT`, `ALREADY_ASSIGNED`, `ALREADY_ENROLLED`, `COURSE_CAPACITY_EXCEEDED`, `EMAIL_ALREADY_EXISTS`, `DATA_INTEGRITY_CONFLICT`
