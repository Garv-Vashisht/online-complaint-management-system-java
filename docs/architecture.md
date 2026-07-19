# Architecture & API Reference

## Endpoints

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/api/users/register` | none | Register a new USER account |
| POST | `/api/auth/login` | none | Login, returns an `X-Auth` token |
| GET | `/api/complaints/mine` | any | List the caller's own complaints |
| POST | `/api/complaints` | any | Create a new complaint |
| GET | `/api/complaints/{id}` | any | View a complaint by ID |
| POST | `/api/complaints/{id}/comments` | any | Add a comment to a complaint |
| PATCH | `/api/complaints/{id}/assign` | ADMIN | Assign an admin handler, moves status to `IN_PROGRESS` |
| PATCH | `/api/complaints/{id}/status` | any (rules differ by role) | Change complaint status |
| GET | `/api/complaints/search` | ADMIN | Search/filter all complaints |

## Complaint Status State Machine

```
                     create()
                        │
                        ▼
                     OPEN
                        │
              admin: assign() or
              admin: status -> IN_PROGRESS
                        │
                        ▼
                 IN_PROGRESS
                        │
              admin: status -> RESOLVED
                        │
                        ▼
                  RESOLVED
                        │
     owning user: status -> CLOSED  (only allowed from RESOLVED)
                        │
                        ▼
                   CLOSED
```

**Rules enforced in `ComplaintService.changeStatus()`:**
- An **admin** may set status to `IN_PROGRESS`, `RESOLVED`, or `CLOSED` at
  any time, but is explicitly blocked from setting it back to `OPEN`
  (`InvalidRequestException`) — status only moves forward.
- A **regular user** may only close their **own** complaint
  (`ForbiddenException` otherwise), and only when its current status is
  already `RESOLVED` (`InvalidRequestException` otherwise) — this models
  "the user confirms the fix worked" as a distinct step from "the admin
  says it's fixed."

This means a user can never self-close a still-open or in-progress
complaint, and an admin can never accidentally reopen a closed one through
this endpoint — both are deliberate business rules, not just validation
noise.

## Request/Response Shapes

All request DTOs live in `dto/Requests.java`, response DTOs in
`dto/Responses.java`. Every request DTO carries Jakarta Bean Validation
annotations (`@NotBlank`, `@Email`, `@Size`, `@NotNull`), validated
automatically by Spring when a controller parameter is annotated
`@Valid` — a failure short-circuits into `GlobalExceptionHandler`'s
`MethodArgumentNotValidException` handler, which returns a 400 with a
field-specific message, before the controller method body even runs.

**Example — CreateComplaintRequest:**
```java
public record CreateComplaintRequest(
        @Size(min = 3) String title,
        @Size(min = 10) String description,
        @NotNull ComplaintCategory category,
        @NotNull ComplaintPriority priority
) {}
```

**Example — ComplaintResponse (what every complaint-related endpoint returns):**
```json
{
  "id": 1001,
  "userId": 102,
  "title": "Projector not working",
  "description": "...",
  "category": "IT",
  "priority": "HIGH",
  "status": "IN_PROGRESS",
  "createdAt": "2026-07-19T05:57:45.387439Z",
  "updatedAt": "2026-07-19T05:57:45.387693Z",
  "assigneeId": 101,
  "resolutionNote": null,
  "comments": [ { "id": 5001, "authorId": 102, "authorName": "Student", "text": "...", "createdAt": "..." } ]
}
```

## Auth Flow

```
POST /api/auth/login {email, password}
        │
        ▼
AuthService.login()
   - looks up User by email (UserRepository)
   - checks password match (plaintext comparison — see Security Notes)
   - generates an opaque token (TokenGenerator, SecureRandom-based)
   - stores a Session{token, userId, role} (SessionRepository)
        │
        ▼
Client stores the token, sends it as the X-Auth header on every
subsequent request
        │
        ▼
AuthService.requireSession(token)
   - looks up the Session by token
   - throws UnauthorizedException (401) if missing/unknown
   - returns the Session, which every service method uses to know
     "who is calling, and what's their role"
```

Sessions are held in an in-memory `ConcurrentHashMap` and are lost on
restart — acceptable for a demo/teaching project, not for production (see
Security Notes in the README).

## Error Response Shape

Every error — whether a custom `ApiException` subtype or a Bean
Validation failure — is normalized by `GlobalExceptionHandler` into the
same JSON shape:
```json
{
  "error": "Admin only",
  "status": 403,
  "timestamp": "2026-07-19T05:57:45.387676+00:00"
}
```
This means API clients only need to handle one error shape regardless of
which validation or business rule failed — they don't need special-case
parsing for different failure types.

## Why In-Memory Storage (and How to Swap It Later)

Every `*Repository` class only exposes plain method signatures (`save`,
`findById`, `findByEmail`, etc.) — no `ConcurrentHashMap` type ever
leaks out to the `service` or `controller` layers. That means swapping
these for Spring Data JPA repositories backed by a real database is a
localized change: the method signatures stay the same, only the `@Repository`
implementation changes from "map lookups" to "JPA queries." This is a
common, deliberate pattern for exactly this kind of "start simple, scale
the persistence layer later" project.
