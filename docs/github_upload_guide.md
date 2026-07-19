# GitHub Upload Guide

## Suggested Repository Details

**Repository name:**
```
online-complaint-management-system-java
```

**Description (for the GitHub "About" box):**
```
Java Spring Boot REST API for complaint/ticket management — role-based access (user/admin), status workflow with enforced transitions, and clean layered architecture.
```

**Topics/tags:**
```
java, spring-boot, rest-api, backend, complaint-management, ticketing-system,
role-based-access, java17, layered-architecture, portfolio-project
```

---

## One-Time Setup

```bash
cd Online-Complaint-Management-System-Java
git init
git add .
git commit -m "Initial commit: project scaffold"
git branch -M main
git remote add origin https://github.com/<your-username>/online-complaint-management-system-java.git
git push -u origin main
```

(Create the empty repository on GitHub first — same name as above — and
do **not** initialize it with a README since you already have one
locally.)

---

## Day-wise Proof-Building Commit Plan

| Day | What to build | Files to commit | Commit message |
|---|---|---|---|
| 1 | Project setup and class design | `pom.xml`, `model/*.java` (User, Session, enums), `.gitignore`, draft `README.md` | `Day 1: project setup and domain model` |
| 2 | User registration and login | `repository/UserRepository.java`, `repository/SessionRepository.java`, `service/UserService.java`, `service/AuthService.java`, `utility/TokenGenerator.java`, `controller/UserController.java`, `controller/AuthController.java` | `Day 2: user registration and token-based login` |
| 3 | Complaint submission and ID generation | `model/Complaint.java`, `repository/ComplaintRepository.java`, `service/ComplaintService.java` (create only), `controller/ComplaintController.java` (create + get) | `Day 3: complaint submission and ID generation` |
| 4 | Admin complaint handling | `assign()`/`search()` in `ComplaintService`, corresponding controller endpoints | `Day 4: admin assignment and search` |
| 5 | Status, priority, and resolution workflow | `changeStatus()` in `ComplaintService`, `model/Comment.java`, `repository/CommentRepository.java`, comment endpoint | `Day 5: status workflow and comments` |
| 6 | Exception handling and validation | `exception/*.java`, `dto/Requests.java` validation annotations | `Day 6: custom exceptions and request validation` |
| 7 | Testing and bug fixes | `docs/testing.md`, any fixes found | `Day 7: manual testing pass and bug fixes` |
| 8 | README and GitHub documentation | `README.md`, `docs/`, `screenshots/` | `Day 8: documentation, screenshots, and interview prep` |

For each day, capture a `curl` request/response screenshot of that day's
working feature once you build it locally — doubles as test evidence and
GitHub proof.

---

## What NOT to Upload

- `target/` build output (covered by `.gitignore`)
- IDE-specific config (`.idea/`, `.vscode/`) unless intentionally shared
- Real user passwords or emails — only the pre-seeded demo credentials
  documented in the README, or clearly-fictional test data
- Any real session tokens captured during your own local testing

---

## Good Commit Message Style

- ✅ `Implement status-transition rules in ComplaintService`
- ✅ `Add GlobalExceptionHandler for consistent JSON error responses`
- ✅ `Fix: assignee must be validated as an admin before assignment`
- ❌ `updates`
- ❌ `fixed bug`
