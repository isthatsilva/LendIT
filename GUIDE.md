# Lend IT Book Kiosk — P2 Build Guide

A Redbox-style kiosk for borrowing physical books. **Hourly billing**, library card authentication, donations accepted, reservations supported, automated email notifications.

This is a **fresh build** based on a refined UML model (3 actors, 11 use cases, 11 classes). Independent from any previous prototype.

---

## What this project is and how it differs from a typical library system

This is a **Redbox for books**. That framing actually changes the design more than it sounds. A traditional library lends books for two weeks and tracks late fees by the day. The kiosk model in this UML is built around:

- **Hourly rentals**, not multi-week loans. The `Loan` entity stores `borrowDateTime` and `dueDateTime` as timestamps, and tracks `hourlyRate` and `dueAmount`. Late fees accumulate by the hour.
- **Library card authentication**, not username/password registration. Users identify themselves with a `cardID` — the system maps that to a stored profile with a password for the web component.
- **Donations as a feature**, not just inventory transfers. Students donate physical books; staff reviews and accepts them into the catalog.
- **Reservations with a waitlist**. A book that's checked out can be reserved; the system notifies the next person in line on return.
- **Notifications as persisted records**, not fire-and-forget. Every alert is stored as a `Notification` row so admins can audit what went out.
- **Monthly reports as artifacts**, not live dashboards. Reports are generated on a schedule and stored.

### Use cases (11)

- **FindBooks** — search/browse the catalog (no auth required for browsing)
- **BorrowBook** — check out (includes AuthenticateUser, Send Notif)
- **ReturnBook** — return with possible late fee (includes Send Notif)
- **ReserveBook** — reserve a checked-out book (includes AuthenticateUser, Send Notif)
- **DonateBook** — give a book to the kiosk (includes AuthenticateUser, Send Notif)
- **ViewInstructions** — show how-to guide
- **AuthenticateUser** — shared utility, included by other use cases
- **Send Notif/Alert** — shared utility, sends email and stores record
- **MaintainInventory** — staff: physically restock
- **UpdateCatalog** — staff: add/edit/remove book listings
- **GenerateMonthlyReport** — staff: produce monthly stats

### Actors (3)

- **Student** — primary user with a library card
- **Library Staff** — manages inventory, catalog, reports
- **Email System** — secondary/automated actor; in code, an external service the backend calls

---

## Tech stack and why

**Backend: Spring Boot 3 + Java 21.** Industry standard, mature ecosystem, the framework most likely to be on a job description.

**Frontend: React 18 + Vite.** Component model maps to kiosk screens; Vite for fast dev server.

**Database: H2 in-memory for dev, Postgres in production.** Same JPA entities work on both. H2 means zero install to start.

**HTTP: Axios** with interceptors for auth.

**Routing: React Router 6.**

**Auth: BCrypt-hashed passwords + opaque tokens.** Library card as identifier. JWT is a future upgrade.

**Email: stubbed in dev (logs), SMTP-ready for production.** A `NotificationService` interface lets you swap implementations.

---

## Tools to install

| Tool | Why | Where |
|---|---|---|
| **JDK 21** | Backend | [adoptium.net](https://adoptium.net/) |
| **Node.js 20+** | Frontend | [nodejs.org](https://nodejs.org/) (LTS) |
| **Maven 3.9+** | Build | [maven.apache.org](https://maven.apache.org/) — IntelliJ bundles it |
| **IntelliJ IDEA** | Java IDE | Community is free; Ultimate is free for students |
| **VS Code** | Frontend editor | [code.visualstudio.com](https://code.visualstudio.com/) |
| **Git** | Version control | [git-scm.com](https://git-scm.com/) |
| **Postman / Bruno** | API testing | Either |

After installation, verify with `java --version` (should show 21), `node --version` (20+), `npm --version`, `git --version`.

---

## Running it locally

### Backend

```bash
cd backend
mvn spring-boot:run
```

Or in IntelliJ: open `backend/pom.xml` as a project → run `P2Application`.

You should see:

```
Started P2Application in 3.x seconds
Seeded library card: 2024001 (Test Student)
Seeded library card: 2024002 (Test Staff)
Seeded N books in catalog
```

API is at `http://localhost:8080`. H2 console at `http://localhost:8080/h2-console` (URL: `jdbc:h2:mem:lenditp2`, user: `sa`, no password).

### Frontend

```bash
cd frontend
npm install
npm run dev
```

App opens at `http://localhost:5173`.

### Test the full flow

1. Log in: card `2024001`, password `password123`
2. Browse the catalog
3. Borrow a book — note the hourly rate on confirmation
4. My Loans page — see countdown to due time
5. Return — if past due, see the calculated late fee

---

## Domain model: a tour

This explains why each entity looks the way it does.

### User

```
cardID       primary identifier (library card number)
name
email
password     BCrypt-hashed
role         STUDENT or STAFF
```

The unusual choice: `cardID` is a meaningful business identifier, not just a database row id. The internal `id` (Long) still exists for foreign keys, but `cardID` is what users type at the kiosk.

### Book

```
id, title, author, category
availabilityStatus    enum: AVAILABLE, CHECKED_OUT, RESERVED, MAINTENANCE
```

`availabilityStatus` is a four-state enum, not a boolean. RESERVED means "returned but waiting for the person who reserved it." MAINTENANCE means damaged or being processed — nobody can borrow.

### Loan

```
id, user, book
borrowDateTime, dueDateTime, returnDateTime
hourlyRate     snapshot at borrow time
dueAmount      calculated late fee
status         ACTIVE, RETURNED, OVERDUE
```

**Why timestamps:** kiosk billing is by the hour. Precise late fee = "6 hours 23 minutes overdue at $0.50/hour."

**Why snapshot the hourly rate:** if pricing changes next month, existing loans still bill at the rate they were created at. Same reason invoices store the price at sale time, not a foreign key to a current-price table. This pattern is called **denormalization for auditability**.

### Reservation

```
id, user, book
reservationDateTime
status        PENDING, AVAILABLE, FULFILLED, CANCELLED, EXPIRED
expiresAt     when status moves to AVAILABLE, set 24 hours out
```

The state machine: PENDING → AVAILABLE → FULFILLED (you borrowed it), or EXPIRED (you didn't show up), or CANCELLED (you bailed).

### Donation

```
id, user (donor)
title, author, condition
status         RECEIVED, ACCEPTED_TO_CATALOG, REJECTED
donatedAt
```

Donations are **not** automatically added to the catalog. Staff reviews each one. This audit trail matters because real libraries get donations they can't accept.

### Notification

```
id, user (recipient)
type           LOAN_CONFIRM, DUE_REMINDER, OVERDUE, RESERVATION_AVAILABLE, ...
subject, message
sentAt, deliveryStatus
```

Persisting every notification means admins can answer "did our system actually email this user?" Critical for any real customer support.

### Report

```
id, type, generateDate
periodStart, periodEnd
contentJson    serialized data
```

Storing reports as artifacts (not regenerating live) gives you a paper trail.

---

## API surface

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/login` | No | Log in with cardID + password |
| POST | `/api/auth/register` | No | Create student account |
| POST | `/api/auth/logout` | Yes | End session |
| GET | `/api/books` | No | List/search catalog |
| GET | `/api/books/{id}` | No | One book |
| GET | `/api/loans/me` | Yes | My loans |
| POST | `/api/loans` | Yes | Borrow |
| POST | `/api/loans/{id}/return` | Yes | Return (late fee calculated) |
| GET | `/api/reservations/me` | Yes | My reservations |
| POST | `/api/reservations` | Yes | Reserve a checked-out book |
| DELETE | `/api/reservations/{id}` | Yes | Cancel |
| POST | `/api/donations` | Yes | Submit a donation |
| GET | `/api/donations/mine` | Yes | My donation history |
| GET | `/api/donations` | Staff | All pending donations |
| POST | `/api/donations/{id}/accept` | Staff | Accept and add to catalog |
| POST | `/api/donations/{id}/reject` | Staff | Reject |
| POST | `/api/books` | Staff | Add to catalog |
| DELETE | `/api/books/{id}` | Staff | Remove from catalog |
| GET | `/api/reports/monthly` | Staff | Monthly summary |

---

## Test accounts

| Card ID | Password | Role |
|---|---|---|
| `2024001` | `password123` | STUDENT |
| `2024002` | `password123` | STAFF |

Catalog is seeded with books; one is pre-checked-out so reservations are testable.

---

## Suggested features and roadmap

Ordered by ROI:

### High value, low effort

- More search filters: `?category=`, `?author=`. The repository methods already exist.
- Real-time due-time countdown on My Loans (`setInterval` + `useState`).
- Late fee preview when overdue — show current accumulated fee.
- Email reminders 30 min before due time (Spring `@Scheduled` job).

### Medium effort

- Reservation pickup window enforcement — cron job marks expired reservations.
- Donation review queue UI for staff with accept/reject buttons.
- Monthly report PDF export (OpenPDF or headless Chrome).
- Kiosk mode UI — fullscreen, large-button variant for touchscreens.

### High effort

- Real card scanner integration (Web NFC or hardware bridge).
- Payment integration for late fees (Stripe test mode is free).
- Recommendation engine.
- Mobile app (React Native reuses ~80% of web code).

### Architectural upgrades

- JWT + refresh tokens (replace in-memory token store)
- Spring Security + `@PreAuthorize`
- Flyway migrations (replace `ddl-auto=update`)
- Integration tests with Testcontainers + real Postgres
- Springdoc OpenAPI for live API docs

### Skip

- Real-time chat
- Microservices (this fits comfortably in a monolith for years)
- Custom auth — use Auth0 or Clerk if you outgrow the basics

---

## Tools you might be missing

You said intermediate, so flagging tools that punch above their weight:

- **Postman or Bruno** — saves hours testing endpoints. Bruno is free and stores collections as files (Git-friendly).
- **DBeaver** — multi-database GUI; works for H2 and Postgres. Faster than the H2 console.
- **HTTPie** — `curl` replacement: `http POST localhost:8080/api/auth/login cardID=2024001 password=password123`.
- **Make / Just** — define common commands once: `make dev`, `make test`. Saves typing.
- **Pre-commit hooks** (Husky on Node, Maven plugin on Java) — auto-format and lint before each commit.
- **A linter and formatter** — Spotless on backend, ESLint + Prettier on frontend. Configure once, never argue style again.
- **Windows Terminal + Git Bash or WSL2** if you're on Windows. Massive productivity bump over cmd.exe.
- **GitHub Copilot or Cursor** — even on top of Claude. The autocomplete inline as you type is a different lever than chat-based AI. Free with the GitHub Student Pack.
- **An ADR template** — record decisions as you make them. [adr.github.io](https://adr.github.io/) has good templates.

---

## Deployment notes

**Frontend → Netlify or Vercel.** Connect the repo, set base directory to `frontend`, build `npm run build`, publish `frontend/dist`, env var `VITE_API_BASE_URL`.

**Backend → Render or Railway** to start. Both detect Spring Boot automatically. Add managed Postgres. Set DB env vars.

**When you outgrow that → AWS.** Elastic Beanstalk is the most beginner-friendly. RDS for the database. SES for email when you go live. Don't jump to AWS first; you'll spend more time on infrastructure than code.

**Custom domain** — Cloudflare or Namecheap, point CNAME at your provider. HTTPS is automatic on all the above.
