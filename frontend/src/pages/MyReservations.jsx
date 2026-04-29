import { useEffect, useState } from 'react';
import api from '../api/client.js';

const STATUS_INFO = {
  PENDING: { label: 'In line', tone: 'chip-ok' },
  AVAILABLE: { label: 'Ready for pickup', tone: 'chip-warn' },
  FULFILLED: { label: 'Picked up', tone: '' },
  CANCELLED: { label: 'Cancelled', tone: '' },
  EXPIRED: { label: 'Expired', tone: '' }
};

export default function MyReservations() {
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const fetch = async () => {
    setLoading(true);
    try {
      const { data } = await api.get('/reservations/me');
      setList(data);
    } catch (err) {
      setError('Could not load reservations.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetch(); }, []);

  const handleCancel = async (id) => {
    if (!window.confirm('Cancel this reservation?')) return;
    try {
      await api.delete(`/reservations/${id}`);
      await fetch();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not cancel.');
    }
  };

  return (
    <div className="page">
      <div className="page-header"><h1>My reservations</h1></div>
      {loading && <p className="muted">Loading…</p>}
      {error && <div className="error">{error}</div>}
      {!loading && list.length === 0 && <p className="muted">No reservations.</p>}

      <div className="loan-list">
        {list.map((r) => {
          const info = STATUS_INFO[r.status] || { label: r.status, tone: '' };
          const cancellable = r.status === 'PENDING' || r.status === 'AVAILABLE';
          return (
            <div className="loan-row" key={r.id}>
              <div className="loan-info">
                <h3>{r.bookTitle}</h3>
                <p className="muted">by {r.bookAuthor}</p>
                <p className="muted">
                  Reserved {new Date(r.reservationDateTime).toLocaleString()}
                  {r.expiresAt && ` · Pickup by ${new Date(r.expiresAt).toLocaleString()}`}
                </p>
              </div>
              <div className="loan-action">
                <span className={`chip ${info.tone}`}>{info.label}</span>
                {cancellable && (
                  <button className="btn btn-ghost" onClick={() => handleCancel(r.id)}>Cancel</button>
                )}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
