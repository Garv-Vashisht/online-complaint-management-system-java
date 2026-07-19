# Interview Preparation

### 1. Explain your project.
I built a REST API in Java with Spring Boot for managing complaints — the
kind of workflow behind IT help desks or campus grievance portals. Users
register, log in to get a token, submit complaints with a category and
priority, and track their status. Admins can assign a complaint to
themselves, move it through a status workflow (`OPEN` → `IN_PROGRESS` →
`RESOLVED` → `CLOSED`), and both sides can add comments. I structured it
in layers — controllers handle only HTTP concerns, a service layer holds
all the business rules like role checks and valid status transitions, and
repositories abstract the storage, currently in-memory but swappable for a
real database without touching the service layer. Every error — whether a
validation failure or a business-rule violation like a non-admin trying an
admin action — comes back as a consistent JSON error shape with the
correct HTTP status code, via a global exception handler.

### 2. What problem does this project solve?
It replaces informal, hard-to-track complaint handling (emails, verbal
requests, spreadsheets) with a structured system where every complaint has
a unique ID, a clear owner, an enforced status workflow, and a visible
history — improving accountability and resolution time.

### 3. Which Java/Spring concepts did you use?
Java 17 records for immutable DTOs, enums for status/category/priority/
role, Jakarta Bean Validation annotations for request validation,
constructor-based dependency injection, custom exception types mapped to
HTTP status codes via `@RestControllerAdvice`, and `ConcurrentHashMap`/
`AtomicLong` for thread-safe in-memory storage.

### 4. How did you implement role-based access control?
Every authenticated request resolves to a `Session` carrying the caller's
role. Service methods that require elevated privilege — like assigning a
complaint or searching all complaints — call a `requireAdmin()` check
that throws a `ForbiddenException` (mapped to HTTP 403) if the caller
isn't an admin. Status changes have more nuanced rules: an admin can move
a complaint forward through any status except back to `OPEN`, while a
regular user can only close their *own* complaint, and only once it's
already `RESOLVED`.

### 5. How does the status workflow enforce valid transitions?
`ComplaintService.changeStatus()` branches on the caller's role. For an
admin, any target status is accepted except `OPEN` — status is meant to
only move forward once assigned. For a regular user, the method checks
two things: that the complaint belongs to them, and that its *current*
status is `RESOLVED` before allowing a transition to `CLOSED`. Any other
combination throws a specific exception with a clear message, so a client
always knows exactly why a transition was rejected.

### 6. How did you design your REST endpoints?
Around resources, not actions — `/api/complaints` for the collection,
`/api/complaints/{id}` for a specific one, and sub-resources like
`/api/complaints/{id}/comments`. State-changing operations that don't fit
a REST-y resource path (like assign or status change) use `PATCH` on a
sub-path (`/assign`, `/status`) rather than inventing new verbs, which
keeps the API predictable to a client that already knows REST
conventions.

### 7. How did you handle validation and errors consistently?
Field-level validation (minimum lengths, required fields, email format)
lives declaratively on the request DTOs using Jakarta Bean Validation
annotations, triggered automatically by `@Valid`. Business-rule violations
that aren't simple field checks — like an invalid status transition or an
unauthorized action — are custom exceptions I defined (`ForbiddenException`,
`InvalidRequestException`, etc.). Both paths converge in one
`@RestControllerAdvice` class, `GlobalExceptionHandler`, which turns
either kind of failure into the same JSON error shape with the correct
HTTP status — so no controller method needs its own try/catch block.

### 8. Why is your service layer separate from your controllers?
So the business logic doesn't depend on Spring MVC types at all —
`ComplaintService` methods take a `Session` and plain parameters, and
return domain objects or throw plain exceptions. That makes it directly
unit-testable without spinning up a web server or mocking HTTP objects,
and means the same logic could sit behind a different transport later
(a CLI, a message queue consumer) with zero changes to the service itself.

### 9. What challenges did you face?
Getting the status-transition rules exactly right for both roles took
care — it would have been easy to let a user close a complaint that wasn't
actually resolved yet, or let an admin accidentally send something back to
`OPEN`. I also had to think through what "assign" should mean and enforce
that the assignee is actually an admin, not just any existing user ID.

### 10. How would you extend this toward production?
Replace the in-memory repositories with Spring Data JPA and a real
database — the repository interfaces are already designed so that's a
localized change. Add real authentication (Spring Security with hashed
passwords, JWT tokens instead of a hand-rolled token scheme), pagination
on the search endpoint, email notifications on status changes, and
automated integration tests with `@SpringBootTest` and `MockMvc` covering
the full HTTP layer.
