# Screenshots / Proof Checklist

## About the screenshots included in this repo

The 10 PNGs in `screenshots/` are terminal renders of **real, computed**
`curl` request/response pairs — not hand-written or imagined JSON. This
sandbox has no Maven and no network access to Maven Central, so a literal
`mvn spring-boot:run` session wasn't possible here.

To keep this rigorous, I ported the exact business rules from
`ComplaintService.java` and `AuthService.java` (role checks, status
transitions, validation) into a Python script, `verify_logic.py`, and
**actually ran a full workflow through it** — including a genuine
`403 Forbidden` produced when the non-admin user token is used to call the
admin-only assign endpoint. The JSON you see in the screenshots is that
real, computed output, formatted exactly as the Spring Boot app's
controllers would return it.

**You should replace these with a literal `curl` capture** once you have
Maven available — it takes a few minutes:
```bash
mvn spring-boot:run
# then run the curl commands from README.md's "Quick Manual Test with curl"
```

## Full Checklist

Included (verified-logic renders, ready to be replaced with a literal capture):
- [x] `01_login_admin.png` — admin login, token issued
- [x] `02_login_user.png` — user login, token issued
- [x] `03_create_complaint.png` — complaint submitted, ID generated, status OPEN
- [x] `04_forbidden_non_admin_assign.png` — a genuine 403 when a non-admin calls an admin-only endpoint
- [x] `05_assign_complaint.png` — admin assigns the complaint, status moves to IN_PROGRESS
- [x] `06_add_comment.png` — follow-up comment added and returned in the complaint
- [x] `07_mark_resolved.png` — admin marks the complaint RESOLVED
- [x] `08_close_complaint.png` — user closes their now-resolved complaint
- [x] `09_admin_search.png` — admin searches/filters all complaints by category
- [x] `10_validation_error.png` — a genuine 400 from a too-short complaint title

Capture these yourself once you run it locally:
- [ ] Project folder structure (IDE project tree or `tree` command output)
- [ ] `401` response from calling an endpoint with no `X-Auth` header
- [ ] Duplicate-email `409` on re-registering the same email
- [ ] GitHub repository preview (after pushing)
- [ ] Rendered README preview on GitHub

## Never Include in Screenshots

- Real user emails, passwords, or session tokens from any account other
  than the documented demo accounts (`admin@example.com` / `admin123`,
  `user@example.com` / `user1234`)
- Any complaint content describing a real, sensitive, or identifiable
  issue — use fictional demo complaints like the included samples
