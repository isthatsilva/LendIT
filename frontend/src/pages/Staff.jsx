import { useEffect, useState } from 'react';
import api from '../api/client.js';

const EMPTY = { title: '', author: '', isbn: '', category: '', description: '' };

export default function Staff() {
  const [tab, setTab] = useState('catalog');
  return (
    <div className="page">
      <div className="page-header"><h1>Staff dashboard</h1></div>

      <div className="tabs">
        <button className={`tab ${tab==='catalog'?'tab-active':''}`} onClick={() => setTab('catalog')}>Manage catalog</button>
        <button className={`tab ${tab==='donations'?'tab-active':''}`} onClick={() => setTab('donations')}>Pending donations</button>
        <button className={`tab ${tab==='reports'?'tab-active':''}`} onClick={() => setTab('reports')}>Monthly report</button>
      </div>

      {tab === 'catalog' && <CatalogPanel />}
      {tab === 'donations' && <DonationsPanel />}
      {tab === 'reports' && <ReportPanel />}
    </div>
  );
}

function CatalogPanel() {
  const [books, setBooks] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [deletingId, setDeletingId] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const update = (f) => (e) => setForm({ ...form, [f]: e.target.value });

  const fetch = async () => {
    setLoading(true);
    try {
      const { data } = await api.get('/books');
      setBooks(data);
    } finally { setLoading(false); }
  };

  useEffect(() => { fetch(); }, []);

  const handleAdd = async (e) => {
    e.preventDefault();
    setError(''); setSuccess(''); setSubmitting(true);
    try {
      const { data } = await api.post('/books', form);
      setSuccess(`Added "${data.title}".`);
      setForm(EMPTY);
      await fetch();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not add book.');
    } finally { setSubmitting(false); }
  };

  const handleDelete = async (book) => {
    if (!window.confirm(`Delete "${book.title}"?`)) return;
    setDeletingId(book.id); setError(''); setSuccess('');
    try {
      await api.delete(`/books/${book.id}`);
      setSuccess(`Deleted "${book.title}".`);
      await fetch();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not delete.');
    } finally { setDeletingId(null); }
  };

  return (
    <>
      {error && <div className="error">{error}</div>}
      {success && <div className="success">{success}</div>}

      <section className="card" style={{ marginBottom: 24 }}>
        <h2 style={{ marginTop: 0 }}>Add a new book</h2>
        <form onSubmit={handleAdd} className="staff-form">
          <label>Title * <input type="text" value={form.title} onChange={update('title')} required /></label>
          <label>Author * <input type="text" value={form.author} onChange={update('author')} required /></label>
          <label>Category <input type="text" value={form.category} onChange={update('category')} /></label>
          <label>ISBN <input type="text" value={form.isbn} onChange={update('isbn')} /></label>
          <label className="full-width">Description
            <textarea value={form.description} onChange={update('description')} rows={3} />
          </label>
          <div className="full-width">
            <button className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Adding…' : 'Add book'}
            </button>
          </div>
        </form>
      </section>

      <h2>Catalog ({books.length})</h2>
      {loading ? <p className="muted">Loading…</p> : (
        <div className="loan-list">
          {books.map((b) => (
            <div key={b.id} className="loan-row">
              <div className="loan-info">
                <strong>{b.title}</strong>
                <p className="muted">by {b.author} {b.category && `· ${b.category}`}</p>
                <span className={`chip chip-status-${b.availabilityStatus.toLowerCase()}`}>
                  {b.availabilityStatus.replace('_',' ')}
                </span>
              </div>
              <button className="btn btn-ghost" disabled={deletingId === b.id}
                      onClick={() => handleDelete(b)}
                      style={{ color: '#b91c1c', borderColor: '#fecaca' }}>
                {deletingId === b.id ? 'Deleting…' : 'Delete'}
              </button>
            </div>
          ))}
        </div>
      )}
    </>
  );
}

function DonationsPanel() {
  const [pending, setPending] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);

  const fetch = async () => {
    setLoading(true);
    try {
      const { data } = await api.get('/donations');
      setPending(data);
    } catch (err) {
      setError('Could not load donations.');
    } finally { setLoading(false); }
  };

  useEffect(() => { fetch(); }, []);

  const decide = async (id, action) => {
    setBusyId(id);
    try {
      await api.post(`/donations/${id}/${action}`);
      await fetch();
    } catch (err) {
      setError(err.response?.data?.message || 'Action failed.');
    } finally { setBusyId(null); }
  };

  return (
    <>
      {error && <div className="error">{error}</div>}
      <h2>Pending donations ({pending.length})</h2>
      {loading ? <p className="muted">Loading…</p> :
        pending.length === 0 ? <p className="muted">No pending donations.</p> :
        <div className="loan-list">
          {pending.map((d) => (
            <div className="loan-row" key={d.id}>
              <div className="loan-info">
                <h3>{d.title}</h3>
                <p className="muted">by {d.author} · {d.condition}</p>
                <p className="muted">From {d.donorName} · {new Date(d.donatedAt).toLocaleString()}</p>
              </div>
              <div className="loan-action" style={{ gap: 8 }}>
                <button className="btn btn-primary" disabled={busyId === d.id}
                        onClick={() => decide(d.id, 'accept')}>Accept</button>
                <button className="btn btn-ghost" disabled={busyId === d.id}
                        onClick={() => decide(d.id, 'reject')}>Reject</button>
              </div>
            </div>
          ))}
        </div>}
    </>
  );
}

function ReportPanel() {
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const generate = async () => {
    setLoading(true); setError('');
    try {
      const { data } = await api.get('/reports/monthly');
      setReport(data);
    } catch (err) {
      setError('Could not generate report.');
    } finally { setLoading(false); }
  };

  return (
    <>
      <button className="btn btn-primary" onClick={generate} disabled={loading}>
        {loading ? 'Generating…' : 'Generate this month\'s report'}
      </button>
      {error && <div className="error" style={{ marginTop: 12 }}>{error}</div>}

      {report && (
        <div style={{ marginTop: 24 }}>
          <p className="muted">Period: {report.periodStart} to {report.periodEnd}</p>
          <div className="stat-grid">
            <Stat label="Total books" value={report.totalBooks} />
            <Stat label="Active loans" value={report.activeLoans} />
            <Stat label="Completed (this month)" value={report.completedLoans} />
            <Stat label="Overdue" value={report.overdueLoans} accent={report.overdueLoans > 0 ? '#991b1b' : null}/>
            <Stat label="New reservations" value={report.newReservations} />
            <Stat label="Donations accepted" value={report.acceptedDonations} />
            <Stat label="Late fees collected" value={`$${Number(report.totalLateFees).toFixed(2)}`} />
          </div>

          <h3>Most borrowed this month</h3>
          {report.mostBorrowed.length === 0 ? <p className="muted">No loans yet this month.</p> :
            <ol>
              {report.mostBorrowed.map((b) => (
                <li key={b.bookId}>
                  <strong>{b.title}</strong> <span className="muted">by {b.author}</span> — {b.borrowCount} borrows
                </li>
              ))}
            </ol>}
        </div>
      )}
    </>
  );
}

function Stat({ label, value, accent }) {
  return (
    <div className="stat-card">
      <div className="stat-value" style={accent ? { color: accent } : null}>{value}</div>
      <div className="stat-label">{label}</div>
    </div>
  );
}
