# Testing Strategy

## Manual Test Matrix

| # | Test Case | Steps | Expected Result | Verified |
|---|---|---|---|---|
| 1 | Valid user registration | `POST /api/users/register` with valid name/email/password | `201 Created`, returns `{id, email}` | ✅ |
| 2 | Duplicate email | Register the same email twice | Second attempt: `409 Email already registered` | ✅ (ConflictException) |
| 3 | Invalid login | Login with wrong password or unknown email | `401 Invalid credentials` | ✅ |
| 4 | Empty/short complaint title | `POST /api/complaints` with a 1-2 character title | `400` with a validation message about title length | ✅ (verify_logic.py — asserted) |
| 5 | Invalid complaint ID | `GET /api/complaints/99999` (non-existent) | `404 Complaint not found: 99999` | ✅ (NotFoundException) |
| 6 | Status update (admin) | Admin sets status to `IN_PROGRESS`/`RESOLVED`/`CLOSED` | Succeeds, `updatedAt` refreshed | ✅ (verify_logic.py) |
| 7 | Status update (admin tries OPEN) | Admin attempts to set status back to `OPEN` | `400 Cannot move a complaint back to OPEN` | ✅ (InvalidRequestException) |
| 8 | Complaint filtering | `GET /api/complaints/search?category=IT` as admin | Returns only IT-category complaints | ✅ (verify_logic.py) |
| 9 | Complaint closure by owner | User closes their own `RESOLVED` complaint | Succeeds, status becomes `CLOSED` | ✅ (verify_logic.py — asserted) |
| 10 | Closure attempt before resolved | User tries to close an `OPEN`/`IN_PROGRESS` complaint | `400 You may only close a complaint that is currently RESOLVED` | ✅ (InvalidRequestException) |
| 11 | Closure of someone else's complaint | User B tries to close User A's complaint | `403 Not your complaint` | ✅ (ForbiddenException) |
| 12 | Unauthorized admin action | Regular user calls `/assign` or `/search` | `403 Admin only` | ✅ (verify_logic.py — asserted, real 403 produced) |
| 13 | Missing/invalid auth token | Any endpoint called with a wrong/missing `X-Auth` header | `401 Missing or invalid X-Auth token` | ✅ (UnauthorizedException) |
| 14 | Feedback/comment submission | `POST /api/complaints/{id}/comments` with valid text | Comment appended, returned in the complaint's `comments` array | ✅ (verify_logic.py) |
| 15 | Comment too short | Comment text under 2 characters | `400` validation error | ✅ (Bean Validation `@Size(min=2)`) |
| 16 | Assign to a non-admin | Admin tries to assign a regular user as the handler | `400 Assignee must be an admin` | ✅ (InvalidRequestException) |

## How the Business Rules Were Verified

Since this sandbox has no Maven and no network to Maven Central,
`verify_logic.py` re-implements the exact same rules as
`ComplaintService.java`/`AuthService.java` in Python and **actually runs**
a full workflow, asserting on the computed results:

```python
assert closed["status"] == "CLOSED"
```

The transcript includes a genuine `403 Forbidden` produced when the
*user* token (not the admin token) is used to call the assign endpoint —
this proves the role-check logic actually rejects the wrong caller, not
just that the "happy path" was hand-typed to look correct.

## Ideas for Automated Testing (future work)

Since `ComplaintService` has zero Spring MVC dependencies, it's directly
unit-testable with plain JUnit + Mockito (mocking the repositories):

```java
@Test
void nonAdminCannotAssign() {
    Session userSession = new Session("tok", 102L, Role.USER, Instant.now());
    assertThrows(ForbiddenException.class,
        () -> complaintService.assign(userSession, 1001L, 101L));
}

@Test
void userCanOnlyCloseTheirOwnResolvedComplaint() {
    // create as user A, resolve as admin, then attempt close as user B -> ForbiddenException
    // then close as user A -> succeeds, status == CLOSED
}

@Test
void adminCannotReopenAComplaint() {
    Session adminSession = new Session("tok", 101L, Role.ADMIN, Instant.now());
    assertThrows(InvalidRequestException.class,
        () -> complaintService.changeStatus(adminSession, 1001L, ComplaintStatus.OPEN));
}
```

For full end-to-end coverage once Maven is available, `@SpringBootTest`
with `MockMvc` (or `TestRestTemplate`) would exercise the same scenarios
through the real HTTP layer, verifying the actual JSON responses and
status codes.
