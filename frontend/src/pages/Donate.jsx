import { useEffect, useState } from 'react';
import api from '../api/client.js';

const EMPTY = { title: '', author: '', isbn: '', condition: 'GOOD' };

export default function Donate() {
  const [form, setForm] = useState(EMPTY);
  const [history, setHistory] = useState([]);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const update = (f) => (e) => setForm({ ...form, [f]: e.target.value });

  const fetchHistory = async () => {
    try {
      const { data } = await api.get('/donations/mine');
      setHistory(data);
    } catch (err) { /* ignore */ }
  };

  useEffect(() => { fetchHistory(); }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(''); setSuccess(''); setSubmitting(true);
    try {
      const { data } = await api.post('/donations', form);
      setSuccess(`Thanks for donating "${data.title}". Staff will review it.`);
      setForm(EMPTY);
      await fetchHistory();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not submit donation.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1>Donate a book</h1>
          <p className="muted">Drop the book at the kiosk, then submit this form. Staff reviews each donation before adding to the catalog.</p>
        </div>
      </div>

      {error && <div className="error">{error}</div>}
      {success && <div className="success">{success}</div>}

      <section className="card" style={{ marginBottom: 24 }}>
        <h2 style={{ marginTop: 0 }}>Submit a donation</h2>
        <form onSubmit={handleSubmit} className="staff-form">
          <label>
            Title *
            <input type="text" value={form.title} onChange={update('title')} required />
          </label>
          <label>
            Author *
            <input type="text" value={form.author} onChange={update('author')} required />
          </label>
          <label>
            ISBN
            <input type="text" value={form.isbn} onChange={update('isbn')} placeholder="optional" />
          </label>
          <label>
            Condition *
            <select value={form.condition} onChange={update('condition')}>
              <option value="NEW">New</option>
              <option value="GOOD">Good</option>
              <option value="FAIR">Fair</option>
              <option value="POOR">Poor</option>
            </select>
          </label>
          <div className="full-width">
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Submitting…' : 'Submit donation'}
            </button>
          </div>
        </form>
      </section>

      <h2>Your donation history</h2>
      {history.length === 0 ? (
        <p className="muted">No donations yet.</p>
      ) : (
        <div className="loan-list">
          {history.map((d) => (
            <div className="loan-row" key={d.id}>
              <div className="loan-info">
                <h3>{d.title}</h3>
                <p className="muted">by {d.author} · {d.condition}</p>
                <p className="muted">Donated {new Date(d.donatedAt).toLocaleString()}</p>
              </div>
              <span className={`chip ${d.status === 'ACCEPTED_TO_CATALOG' ? 'chip-ok' : d.status === 'REJECTED' ? 'chip-warn' : ''}`}>
                {d.status.replace(/_/g, ' ')}
              </span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
