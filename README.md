# Lend IT Book Kiosk — P2

A Redbox-style book lending kiosk: hourly billing, library card auth, donations, reservations, and email notifications.

This is a fresh, independent build based on a refined UML design (3 actors, 11 use cases, 11 classes). It's not an iteration of any earlier prototype — it stands alone.

## Quick start

```bash
# Backend
cd backend
mvn spring-boot:run         # http://localhost:8080

# Frontend (in a second terminal)
cd frontend
npm install
npm run dev                 # http://localhost:5173
```

Test accounts (auto-seeded on first run):

| Card ID | Password | Role |
|---|---|---|
| `2024001` | `password123` | STUDENT |
| `2024002` | `password123` | STAFF |

For full details — architecture, domain model rationale, API surface, suggested features, deployment notes, and tools you might be missing — see [GUIDE.md](GUIDE.md).

## Project layout

```
lendit-p2/
├── GUIDE.md          full build guide and design notes (start here)
├── README.md         you are here
├── backend/          Spring Boot 3 + Java 21
└── frontend/         React 18 + Vite
```

## What's different about this design

This isn't a generic library system. It's modeled as a **kiosk**, which changes things:

- **Hourly rentals**, not 2-week loans. Late fees accumulate by the hour.
- **Library cards** as the primary identifier, not email/username.
- **Donations** as a real workflow with staff review, not just inventory transfers.
- **Reservations** with a 24-hour pickup window when a book becomes available.
- **Notifications** persisted as records for an audit trail, not fire-and-forget emails.
- **Monthly reports** as artifacts, not live dashboards.

Read GUIDE.md section "Domain model: a tour" for the reasoning behind each entity.

## Stack at a glance

- **Backend:** Spring Boot 3.3, Java 21, Spring Data JPA, H2 (dev) / Postgres (prod), BCrypt
- **Frontend:** React 18, Vite 5, React Router 6, Axios
- **Build:** Maven (backend), npm (frontend)
