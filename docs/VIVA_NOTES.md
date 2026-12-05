# Viva Voce Notes & Demo Walkthrough — 3.4 Faculty Display TimeTable

This guide is organized around **Deliverable #3 (Individual Demo & Viva Voce)** from `CSE513B_ESD_Project_Deliverables.pdf`.

---

## 1. Architecture Summary (What We Built & Why)

### Backend (`com.iiitb.erp`) — Layered Spring Boot Design
1. **Entities (`entity/`)**: 11 JPA entities mapped 1-to-1 to the Academic-ERP schema (`Department`, `Employee`, `UserAccount`, `Domain`, `Specialisation`, `Course`, `FacultyCourse`, `CourseSchedule`, `SpecialisationCourse`, `Student`, `StudentCourse`).
   - *Key Hibernate 6 detail*: Enum `Role` in `UserAccount` uses `@JdbcTypeCode(SqlTypes.VARCHAR)` so `ddl-auto=validate` matches MySQL `VARCHAR(20)` + `CHECK (role IN ('ADMIN','FACULTY'))` cleanly.
2. **Repositories (`repository/`)**: Spring Data JPA interfaces using explicit `JOIN FETCH` JPQL queries to eliminate N+1 selects and `LazyInitializationException`.
3. **DTOs & Mapper (`dto/`, `mapper/TimetableMapper.java`)**: Java `record` DTOs decouple API JSON contracts from database entities (preventing accidental entity exposure or circular JSON serialization).
4. **Services (`service/`)**:
   - `FacultyTimetableService`: Resolves the authenticated faculty's `employeeId` from JWT `AuthenticatedUser`, aggregates courses, specializations, room schedules, and enrollment counts, and enforces **course ownership** before returning enrolled students.
   - `AdminManagementService`: Reuses `FacultyTimetableService` builders (zero duplicated logic) and enforces business invariants: room/building overlap check, faculty schedule clash detection, course capacity check, duplicate prevention, and self-lockout prevention.
   - `TimeSlotUtils`: Validates `MONDAY..SATURDAY` and `HH:mm - HH:mm` (`start < end`) and computes interval overlaps (`a.start < b.end && b.start < a.end`).
5. **Security & Google OAuth2 RBAC (`security/`)**:
   - `CustomAuthorizationRequestResolver`: Appends `prompt=select_account` so Google shows the account chooser every login (crucial to switch between `pcaps.personal@gmail.com` and `praful0124@gmail.com` during demo).
   - `OAuth2LoginSuccessHandler`: Verifies `email_verified`, checks `user_accounts`, checks `is_active`, invalidates the temporary OAuth handshake session, mints a signed HS256 JWT (`JwtService`), and redirects to `http://localhost:5173/oauth/callback#token=...` (or `/login?error=...` on unauthorized email).
   - `JwtAuthenticationFilter`: Validates `Bearer` JWT on `/api/**`, reloads `UserAccount` so disabled accounts/role changes apply immediately, and binds `ROLE_ADMIN` or `ROLE_FACULTY`.
   - `RestAuthenticationEntryPoint` (`401`) & `RestAccessDeniedHandler` (`403`): Return structured JSON `ApiError` instead of HTML redirects.
6. **Exception Handling (`exception/GlobalExceptionHandler.java`)**: `@RestControllerAdvice` maps all custom domain exceptions and Spring MVC/Validation/Jackson/JPA errors to clean `400`, `401`, `403`, `404`, `405`, `409`, `415` JSON responses.

### Database Scripts (`database/`) — Class Best-Practice Split
1. `create_faculty_timetable.sql`: Creates tables, PKs, column types, `NOT NULL`, `UNIQUE`, and `CHECK` constraints without inline FKs (avoids ordering issues).
2. `alter_faculty_timetable.sql`: Adds all `FOREIGN KEY` constraints (`ON UPDATE CASCADE` / `ON DELETE CASCADE|RESTRICT|SET NULL`), composite `UNIQUE` keys (`uq_faculty_course`, `uq_schedule_room_slot`, `uq_spec_course`, `uq_student_course`), and query indexes.
3. `insert_faculty_timetable.sql`: Seeds realistic data including edge cases (`CS705` with 0 students, `Prof. Meera Iyer` with 0 courses, `CS513` & `CS602` with multiple specializations, and `disabled.faculty@iiitb.ac.in`).

---

## 2. Live Demo Script (Deliverable #3a, #3b, #3c)

### Flow A — Google OAuth Login as Normal User (`FACULTY`: `praful0124@gmail.com`)
1. Open `http://localhost:5173/login`, click **Continue with Google**, select `praful0124@gmail.com`.
2. Observe redirect to `/faculty/timetable` with `FACULTY` badge in navbar.
3. Show **Weekly Grid** & **Courses & Rooms** toggle:
   - Shows `CS513` (`TS-CS`, `AI-DS`, Room `C-101`, `Ramanujan Block`), `CS511` (`TS-CS`, Room `A-204`), `CS602` (`TS-CS`, `NC`, Room `L-302`), `CS705` (`TS-CS`, Room `S-105`).
   - Demonstrate **Specialisation filter dropdown** (`TS-CS`, `AI-DS`, `NC`).
4. Click **`CS513 — Enterprise Software Development`**:
   - Displays all 12 enrolled students with roll numbers, emails, domain/batch, specialisation, CGPA, credits.
   - Use search filter (`MT2026001` or `AI-DS`) and **Export CSV**.
5. Click **`CS705 — Seminar in Software Architecture`**:
   - Shows clean empty state (`0 / 25`, *"No students are currently enrolled in CS705"*) — no error!

### Flow B — Google OAuth Login as Admin (`ADMIN`: `pcaps.personal@gmail.com`)
1. Click **Sign Out**, click **Continue with Google**, choose `pcaps.personal@gmail.com`.
2. Observe redirect to `/admin` with `ADMIN` badge.
3. Show **Faculty Timetables** tab: inspect `Prof. Praful Pradhan`, `Prof. Ananya Rao`, and `Prof. Meera Iyer` (0 courses edge case).

### Flow C — Exception & Non-Happy-Path Flows (Deliverable #3b — Zero 500 Errors!)
Demonstrate at least 4–5 exception cases live:
1. **Unregistered Google Email Login**: Sign in with a non-seeded Google email -> redirected to `/login?error=UNREGISTERED_EMAIL` with clear red banner (no crash/500).
2. **RBAC Enforcement (403)**:
   - While logged in as `FACULTY` (`praful0124@gmail.com`), manually navigate to `http://localhost:5173/admin` -> shows `403 — Role Access Restricted`.
   - Or call `GET /api/admin/overview` with Faculty JWT -> `403 Forbidden` JSON (`code: "FORBIDDEN"`).
3. **Horizontal Access Control (403)**:
   - Logged in as `praful0124@gmail.com`, call `GET /api/faculty/courses/5/students` (`AI501` taught by Prof. Ananya) -> `403 Forbidden` (`code: "COURSE_ACCESS_DENIED"`).
4. **Invalid / Nonexistent Course ID (400 / 404)**:
   - `GET /api/faculty/courses/99999/students` -> `404 Not Found` (`COURSE_NOT_FOUND`).
   - `GET /api/faculty/courses/abc/students` -> `400 Bad Request` (`INVALID_PARAMETER_TYPE`).
5. **Room & Faculty Time Clash Detection in Admin Schedule Manager (409)**:
   - In **Schedule Manager**, try adding `AI501` on `MONDAY`, `10:00 - 11:30`, `C-101`, `Ramanujan Block` -> backend rejects with **`409 ROOM_TIME_CONFLICT`** (overlaps `CS513` `09:30 - 11:00`).
   - Try adding `CS511` on `MONDAY`, `10:00 - 11:30`, `Z-999`, `Innovation Lab` -> backend rejects with **`409 FACULTY_TIME_CONFLICT`** (Praful already teaches `CS513` then).
   - Try invalid time `14:00 - 12:00` -> **`400 INVALID_TIME_RANGE`**.
6. **Duplicate Enrollment / Capacity Exceeded (409)**:
   - In **Assignments & Enrollments**, try enrolling `MT2026001` into `CS513` again -> **`409 ALREADY_ENROLLED`**.

---

## 3. Deliverable #3d — "Where to Change the Software?" Viva Cheat Sheet

Examiners frequently ask: *"If we ask you to add or modify X feature right now, every single place in the codebase you must touch?"* Use this table:

### Scenario 1: Add a new column/field to Student Roster (e.g., `attendance_percentage` or `grade_letter`)
1. **SQL Scripts**:
   - `database/create_faculty_timetable.sql`: Add column to `student_courses` (or `students`) + `CHECK` constraint if needed.
   - `database/insert_faculty_timetable.sql`: Update sample `INSERT` rows.
2. **Backend Entity**:
   - `backend/src/main/java/com/iiitb/erp/entity/StudentCourse.java` (or `Student.java`): Add JPA field + `@Column` + getter/setter.
3. **Backend DTO & Mapper**:
   - `backend/src/main/java/com/iiitb/erp/dto/EnrolledStudentDto.java`: Add field to the Java `record`.
   - `backend/src/main/java/com/iiitb/erp/mapper/TimetableMapper.java`: Map entity field inside `toEnrolledStudent(...)`.
4. **Frontend Type & UI**:
   - `frontend/src/types/erp.ts`: Add field to `EnrolledStudent` interface.
   - `frontend/src/components/CourseRosterPanel.tsx`: Add `<th>` / `<td>` column in table and include in `exportCsv()`.
5. **Tests**:
   - `backend/src/test/resources/test-data.sql` & `FacultyTimetableIntegrationTest.java`: Assert the new field in `jsonPath`.

### Scenario 2: Add a new RBAC Role (e.g., `STUDENT` or `DEAN`)
1. **SQL Script**: `database/create_faculty_timetable.sql` -> update `chk_user_accounts_role CHECK (role IN ('ADMIN', 'FACULTY', 'STUDENT'))`.
2. **Security Enum**: `backend/src/main/java/com/iiitb/erp/security/Role.java` -> add `STUDENT`.
3. **OAuth Login Handler**: `backend/src/main/java/com/iiitb/erp/security/OAuth2LoginSuccessHandler.java` -> verify student profile linkage if `role == STUDENT`.
4. **Security URL Rules**: `backend/src/main/java/com/iiitb/erp/security/SecurityConfig.java` -> add `.requestMatchers("/api/student/**").hasRole("STUDENT")`.
5. **Controller & Service**: Create `StudentController` (`@PreAuthorize("hasRole('STUDENT')")`) and service method.
6. **Frontend**:
   - `frontend/src/types/erp.ts`: Update `export type Role = 'ADMIN' | 'FACULTY' | 'STUDENT'`.
   - `frontend/src/App.tsx` & `OAuthCallbackPage.tsx` & `LoginPage.tsx`: Add route `<ProtectedRoute allowedRoles={['STUDENT']}>` and post-login redirect.

### Scenario 3: Add a new Timetable Feature (e.g., Filter Timetable by `term` / `year` or Add `slot_type` like `LECTURE` / `LAB`)
1. **SQL & Entity**: Add `slot_type` to `course_schedule` in `create_faculty_timetable.sql` and `CourseSchedule.java`.
2. **DTOs & Mapper**: Add `slotType` to `ScheduleSlotDto.java`, `TimetableEntryDto.java`, `CreateScheduleRequest.java`, `TimetableMapper.java`, and `FacultyTimetableService.java`.
3. **Controller & Service Filter**: Add `@RequestParam(required = false) String term` to `FacultyTimetableController.getMyTimetable(...)` and filter inside `FacultyTimetableService`.
4. **Frontend**: Update `types/erp.ts`, `TimetableGrid.tsx` (filter dropdown + badge), and `AdminDashboardPage.tsx` (schedule form input).

### Scenario 4: Add a new Custom Business Exception (e.g., `422` or `409` when deleting a course that still has students)
1. **Exception Class**: Reuse `ConflictException` (409) or create new exception in `backend/src/main/java/com/iiitb/erp/exception/`.
2. **Global Handler**: Register `@ExceptionHandler(...)` inside `GlobalExceptionHandler.java` returning `ResponseEntity<ApiError>` with HTTP status & error code.
3. **Service Validation**: Throw the exception inside `AdminManagementService` or `FacultyTimetableService`.
4. **Frontend Handling**: `apiFetch` in `frontend/src/api/client.ts` automatically parses `ApiError` into `ApiRequestError`, so UI displays `err.code: err.message` without crashing.

### Scenario 5: Change Database Credentials / OAuth Client / Ports
1. **Backend Config**: `backend/src/main/resources/application.properties` (overridable via `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `FRONTEND_URL`, `JWT_SECRET`).
2. **CORS**: `backend/src/main/java/com/iiitb/erp/config/CorsConfig.java`.
3. **Frontend API Base URL**: `frontend/src/api/client.ts` (`VITE_API_BASE_URL`).
4. **Google Cloud Console**: Authorized JavaScript origins & Authorized redirect URI (`http://localhost:8080/login/oauth2/code/google`).
