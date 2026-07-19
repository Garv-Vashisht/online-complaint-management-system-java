# 🎫 Online Complaint Management System (Java Spring Boot)

A REST API for submitting, tracking, assigning, and resolving complaints —
built with Java 17 and Spring Boot, with role-based access (user vs.
admin), a token-based demo auth scheme, request validation, and a clean
layered architecture (controller → service → repository).

![login as admin](screenshots/01_login_admin.png)

> **Note on the screenshots in this repo:** this project was built in a
> sandboxed environment with **no Maven and no network access to Maven
> Central**, so `mvn spring-boot:run` couldn't literally be executed here.
> Instead of guessing at output, I ported the exact same business rules
> (role checks, status-transition rules, validation) from
> `ComplaintService.java`/`AuthService.java` into a Python verification
> harness (`verify_logic.py`), **actually ran a full workflow through it**,
> and asserted the key rules hold — including a genuine 403 when a
> non-admin tries an admin-only action. The screenshots are terminal
> renders of that real, computed output. See
> [`docs/screenshots_checklist.md`](docs/screenshots_checklist.md) and
> [How to Run](#️-how-to-run) to get a live capture once you have Maven.

---

## 📌 Project Overview

**Simple explanation:** a user submits a complaint (like a broken
projector or a billing issue), gets a tracking ID, and can follow its
progress. An admin sees all complaints, assigns them, updates status, and
closes them once resolved — the same workflow behind IT help desks,
campus grievance portals, and customer support ticketing systems.

**Technical explanation:** a Spring Boot REST API backed by in-memory
storage (`ConcurrentHashMap`-based repositories — easy to later swap for
JPA/a real database without touching the service layer). Auth is a simple
opaque-token scheme: login returns a token, and every subsequent request
sends it in an `X-Auth` header, which resolves to a `Session` carrying the
caller's user ID and role. Role checks and status-transition rules live in
`ComplaintService`, completely decoupled from HTTP concerns, which sit in
the `controller` package.

### Complaint Lifecycle
```
Registration / Login (X-Auth token issued)
            │
            ▼
   Complaint Submission (title, description, category, priority)
            │
            ▼
    Complaint ID Generated (auto-incrementing, starts at 1001)
            │
            ▼
       Status: OPEN
            │
            ▼
   Admin Assigns a Handler  ──►  Status: IN_PROGRESS
            │
            ▼
  Comments exchanged (either party)
            │
            ▼
   Admin marks Resolved  ──►  Status: RESOLVED
            │
            ▼
  User closes their own resolved complaint  ──►  Status: CLOSED
```

---

## 🏭 Industry Relevance

| Concept here | Where it shows up |
|---|---|
| Ticket/complaint lifecycle with role-gated transitions | IT service desks, campus grievance portals, banking/telecom customer support, housing society complaint systems |
| REST API design (resource paths, HTTP verbs, status codes) | Any modern backend service |
| Token-based auth + role checks | The simplified core of what production auth (Spring Security, OAuth2, JWT) builds on |
| Layered architecture (controller/service/repository) | Standard enterprise Java backend structure — testable, swappable persistence |
| Search/filter endpoint | Admin dashboards, reporting tools |

Ticketing and workflow systems remain foundational even as AI features
(auto-categorization, chatbot triage) get layered on top — something still
has to reliably store the ticket, enforce who can do what, and track its
state. Java + Spring Boot continues to be a dominant stack for exactly
this kind of enterprise backend.

---

## 🧠 Java & Spring Concepts Demonstrated

| Concept | Where |
|---|---|
| Classes & encapsulation | `Complaint` (mutable lifecycle fields, private setters via methods), `User`/`Session` (immutable records) |
| Enums | `Role`, `ComplaintStatus`, `ComplaintCategory`, `ComplaintPriority` |
| Records (Java 17) | Concise immutable DTOs — `User`, `Session`, all request/response shapes in `dto/` |
| Collections (`ConcurrentHashMap`, `AtomicLong`) | Thread-safe in-memory repositories with atomic ID generation |
| Bean Validation (`jakarta.validation`) | `@NotBlank`, `@Email`, `@Size`, `@NotNull` on request DTOs — validated automatically via `@Valid` |
| Custom exceptions + `@RestControllerAdvice` | `UnauthorizedException`/`ForbiddenException`/`NotFoundException`/`ConflictException`/`InvalidRequestException` mapped to clean JSON errors with correct HTTP status codes |
| Layered architecture | `controller` (HTTP only) → `service` (business rules, no HTTP types) → `repository` (storage, swappable) |
| Role-based access control | `ComplaintService.requireAdmin()`, per-endpoint role checks in status/assign logic |
| Dependency injection | Constructor injection throughout (`@Service`, `@Repository`, `@RestController`) |

---

## 🏗️ Architecture

```
src/main/java/com/complaintapp/
├── ComplaintManagementApplication.java   Spring Boot entry point
│
├── model/            User, Session, Complaint, Comment,
│                      Role, ComplaintStatus, ComplaintCategory, ComplaintPriority
│
├── dto/               Requests.java (validated request records)
│                      Responses.java (response records)
│
├── repository/        UserRepository, SessionRepository,
│                      ComplaintRepository, CommentRepository
│                      (all in-memory; swap for JPA later with no service-layer changes)
│
├── service/           UserService (register, seed demo users)
│                      AuthService (login, session resolution)
│                      ComplaintService (all complaint business rules)
│
├── exception/          Custom exception types + GlobalExceptionHandler
│                       (converts them to consistent JSON error responses)
│
├── utility/            TokenGenerator (SecureRandom-based opaque tokens)
│
└── controller/         UserController, AuthController, ComplaintController
                        (HTTP-only: headers, path/query params, status codes —
                         zero business logic)
```

**Why this structure:** `ComplaintService` has no dependency on Spring
MVC types (no `HttpServletRequest`, no `ResponseEntity`) — it just takes a
`Session` and plain parameters, and returns domain objects or throws a
plain exception. That means it's fully unit-testable without spinning up
a web server, and the exact same service could sit behind a different
transport (a message queue consumer, a CLI) with no changes.

Full endpoint list, request/response formats, and the status-transition
rules: [`docs/architecture.md`](docs/architecture.md)

---

## 📂 Folder Structure

```
Online-Complaint-Management-System-Java/
│
├── src/main/java/com/complaintapp/   (see Architecture above)
├── src/main/resources/
│   └── application.properties
│
├── data/
│   └── sample_complaints.json         sample data reflecting the verified demo run
├── logs/
│   └── api_session_transcript.json    raw verified request/response pairs
├── screenshots/                        terminal-style renders (see note above)
├── docs/
│   ├── architecture.md
│   ├── testing.md
│   ├── interview_prep.md
│   ├── github_upload_guide.md
│   └── screenshots_checklist.md
│
├── verify_logic.py                     logic-verification harness (see note above)
├── render_screenshots.py
├── pom.xml
├── README.md
└── .gitignore
```

> Note: the original project brief asked for a flat `src/model, service,
> repository, ...` layout. Since this project is a Maven/Spring Boot app,
> it uses Maven's standard `src/main/java/<package>/...` convention
> instead (required for Spring's component scanning to work), with the
> same `model / service / repository / utility / exception` folders
> nested underneath, plus a `controller` package (replacing the brief's
> plain `main` folder, since a REST API's entry points are its
> controllers) and a `dto` package for request/response shapes.

---

## ✨ Features

**Mandatory**
- ✅ User registration, login (admin accounts are pre-seeded, not self-registrable — see below)
- ✅ Submit a complaint, auto-generated complaint ID
- ✅ Category and priority assignment
- ✅ View complaint details, track status
- ✅ Admin: assign complaint, update status
- ✅ Add resolution via comments
- ✅ Close complaint (by the submitting user, once resolved)

**Recommended (implemented)**
- ✅ Statuses: `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`
- ✅ Priorities: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`
- ✅ Categories: `FACILITY`, `IT`, `ACADEMIC`, `FINANCE`, `OTHER`
- ✅ Complaint history via comments + `createdAt`/`updatedAt` timestamps
- ✅ Search/filter by status, category, and free-text query (admin only)
- ✅ Role-based access control (user vs. admin)

**Optional / future improvements**
- ⬜ JDBC/JPA + MySQL instead of in-memory storage
- ⬜ Swing/JavaFX or web frontend
- ⬜ Email notifications
- ⬜ SLA tracking / escalation
- ⬜ AI-based auto-categorization

---

## ▶️ How to Run

Requires **JDK 17+** and **Maven 3.6+** (needs internet access the first
time, to download Spring Boot dependencies from Maven Central).

```bash
mvn spring-boot:run
```
The API starts on `http://localhost:8080`. Two demo accounts are seeded
automatically on startup:

| Role | Email | Password |
|---|---|---|
| Admin | `admin@example.com` | `admin123` |
| User | `user@example.com` | `user1234` |

### Package as a runnable JAR
```bash
mvn clean package
java -jar target/online-complaint-management-system-1.0.0.jar
```

### IntelliJ IDEA / Eclipse
Import as a Maven project (File → Open/Import → select `pom.xml`), let it
resolve dependencies, then run `ComplaintManagementApplication.java`.

---

## 🧪 Quick Manual Test with curl

```bash
# 1. Login as admin
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"admin123"}'
# copy the "token" field -> ADMIN_TOKEN

# 2. Login as user
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"user1234"}'
# copy the "token" field -> USER_TOKEN

# 3. Create a complaint as user
curl -s -X POST http://localhost:8080/api/complaints \
  -H "X-Auth: USER_TOKEN" -H "Content-Type: application/json" \
  -d '{"title":"Projector not working","description":"Projector in Lab 3 is not turning on after power cycle, tried two different cables","category":"IT","priority":"HIGH"}'
# copy the "id" field -> COMPLAINT_ID

# 4. Assign it as admin (also moves status to IN_PROGRESS)
curl -s -X PATCH http://localhost:8080/api/complaints/COMPLAINT_ID/assign \
  -H "X-Auth: ADMIN_TOKEN" -H "Content-Type: application/json" \
  -d '{"assigneeId":101}'

# 5. Add a comment
curl -s -X POST http://localhost:8080/api/complaints/COMPLAINT_ID/comments \
  -H "X-Auth: USER_TOKEN" -H "Content-Type: application/json" \
  -d '{"text":"Please update by evening"}'

# 6. Mark resolved as admin
curl -s -X PATCH http://localhost:8080/api/complaints/COMPLAINT_ID/status \
  -H "X-Auth: ADMIN_TOKEN" -H "Content-Type: application/json" \
  -d '{"status":"RESOLVED"}'

# 7. Close it as the user (only allowed once RESOLVED)
curl -s -X PATCH http://localhost:8080/api/complaints/COMPLAINT_ID/status \
  -H "X-Auth: USER_TOKEN" -H "Content-Type: application/json" \
  -d '{"status":"CLOSED"}'

# 8. Admin search
curl -s -G http://localhost:8080/api/complaints/search \
  -H "X-Auth: ADMIN_TOKEN" --data-urlencode "category=IT"
```

### Common errors & fixes
| Response | Cause | Fix |
|---|---|---|
| `401 Missing or invalid X-Auth token` | No/expired `X-Auth` header | Log in again and use the fresh token |
| `403 Admin only` | A regular user called an admin-only endpoint (`/assign`, `/search`) | Use the admin token |
| `403 Not your complaint` | A user tried to close someone else's complaint | Only the submitting user can close their own complaint |
| `400 You may only close a complaint that is currently RESOLVED` | Tried to close before an admin marked it RESOLVED | Wait for admin resolution first |
| `409 Email already registered` | Registering with an email already in use | Use a different email or log in instead |
| `400 title must be at least 3 characters` (or similar) | Bean Validation failed | Check the field length/format requirements in `dto/Requests.java` |

---

## 🖼️ Screenshots

Full walkthrough (10 screens) covering login, complaint creation, a
genuine 403 on an unauthorized action, assignment, commenting, resolution,
closing, admin search, and a validation error. See
[`docs/screenshots_checklist.md`](docs/screenshots_checklist.md) for the
complete list and how they were generated.

| | |
|---|---|
| ![create](screenshots/03_create_complaint.png) | ![forbidden](screenshots/04_forbidden_non_admin_assign.png) |
| ![resolve](screenshots/07_mark_resolved.png) | ![search](screenshots/09_admin_search.png) |

---

## 🧪 Testing

Full manual test matrix (duplicate email, invalid login, empty title,
unauthorized admin action, invalid status transitions, etc.) is in
[`docs/testing.md`](docs/testing.md). `verify_logic.py` also runs and
**asserts** the most safety-critical rules automatically: a non-admin is
correctly blocked from assigning, and status transitions follow the
documented state machine.

---

## 🔒 Security Notes & Limitations

- Passwords are stored in plaintext in memory for demo simplicity — a real
  deployment must hash them (e.g. BCrypt via Spring Security) before
  going anywhere near production
- The token scheme is a minimal custom implementation for teaching
  purposes, not a replacement for Spring Security/OAuth2/JWT in a real
  system
- All data is in-memory — restarting the app clears everything (no
  persistence layer yet)
- Any authenticated user can view any complaint by ID (matches the
  reference implementation's scope) — a stricter version would restrict
  viewing to the submitter or an admin

## 🔮 Future Improvements
- Replace in-memory repositories with Spring Data JPA + a real database
- Spring Security with hashed passwords and proper JWT-based auth
- Pagination on the search endpoint
- Email notifications on status changes
- A small frontend (React/Vue) or a Swing desktop client

## 🎯 Learning Outcomes
- Designing a clean layered REST API (controller/service/repository)
- Bean Validation + a global exception handler for consistent error responses
- Implementing role-based access control from scratch
- Modeling a real workflow's state machine and enforcing valid transitions
- Working with Java 17 records for concise, immutable DTOs

## 🎤 Interview Prep
[`docs/interview_prep.md`](docs/interview_prep.md) — 10 predicted questions
with model answers, including "Explain your project."

## 👤 Author
Built as a Java Spring Boot backend/API design portfolio project.
