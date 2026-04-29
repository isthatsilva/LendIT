export default function Instructions() {
  return (
    <div className="page">
      <div className="page-header"><h1>How to use the kiosk</h1></div>

      <section className="card" style={{ marginBottom: 16 }}>
        <h2 style={{ marginTop: 0 }}>1. Find a book</h2>
        <p>Browse the catalog from the home page. Use the search bar to find a title or author. Toggle <em>Available now</em> to see only books you can take immediately.</p>
      </section>

      <section className="card" style={{ marginBottom: 16 }}>
        <h2 style={{ marginTop: 0 }}>2. Borrow it</h2>
        <p>Tap any book to see its details. If it's available, click <strong>Borrow</strong>. The kiosk dispenses the book and your loan starts immediately.</p>
        <p className="muted">Loans run for 24 hours by default. After that, an hourly late fee applies until you return the book.</p>
      </section>

      <section className="card" style={{ marginBottom: 16 }}>
        <h2 style={{ marginTop: 0 }}>3. Reserve a checked-out book</h2>
        <p>If a book is already taken, click <strong>Reserve</strong>. We'll notify you by email when it's your turn — you'll have 24 hours to pick it up before the reservation expires.</p>
      </section>

      <section className="card" style={{ marginBottom: 16 }}>
        <h2 style={{ marginTop: 0 }}>4. Return a book</h2>
        <p>Drop the book in the kiosk's return slot, open <strong>My Loans</strong>, and click <strong>Return</strong>. If you're past the due time, the late fee shows on the confirmation.</p>
      </section>

      <section className="card" style={{ marginBottom: 16 }}>
        <h2 style={{ marginTop: 0 }}>5. Donate a book</h2>
        <p>Have a book to give? Drop it at the kiosk and use the <strong>Donate</strong> page to register it. Staff reviews donations and adds accepted ones to the catalog.</p>
      </section>

      <section className="card">
        <h2 style={{ marginTop: 0 }}>Need help?</h2>
        <p>Contact library staff at the front desk or check your email for kiosk notifications and reminders.</p>
      </section>
    </div>
  );
}
