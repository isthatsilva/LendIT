import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';

export default function BookDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [book, setBook] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [busy, setBusy] = useState(false);

  const fetchBook = async () => {
    setLoading(true);
    try {
      const { data } = await api.get(`/books/${id}`);
      setBook(data);
    } catch (err) {
      setError('Book not found.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchBook(); /* eslint-disable-next-line */ }, [id]);

  const handleBorrow = async () => {
    if (!user) return navigate('/login');
    setBusy(true); setError(''); setSuccess('');
    try {
      const { data } = await api.post('/loans', { bookId: Number(id) });
      setSuccess(`Borrowed! Due ${new Date(data.dueDateTime).toLocaleString()}. Late fee: $${data.hourlyRate}/hr.`);
      await fetchBook();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not borrow.');
    } finally {
      setBusy(false);
    }
  };

  const handleReserve = async () => {
    if (!user) return navigate('/login');
    setBusy(true); setError(''); setSuccess('');
    try {
      await api.post('/reservations', { bookId: Number(id) });
      setSuccess(`Reserved. We'll notify you when it's your turn.`);
    } catch (err) {
      setError(err.response?.data?.message || 'Could not reserve.');
    } finally {
      setBusy(false);
    }
  };

  if (loading) return <div className="page"><p className="muted">Loading…</p></div>;
  if (error && !book) return <div className="page"><div className="error">{error}</div></div>;
  if (!book) return null;

  const isAvailable = book.availabilityStatus === 'AVAILABLE';
  const isCheckedOut = book.availabilityStatus === 'CHECKED_OUT';
  const isMaintenance = book.availabilityStatus === 'MAINTENANCE';

  return (
    <div className="page">
      <button className="btn btn-ghost" onClick={() => navigate('/books')}>← Back to catalog</button>

      <div className="detail-layout">
        <div className="detail-cover">{book.title.charAt(0)}</div>
        <div className="detail-body">
          <h1>{book.title}</h1>
          <p className="detail-author">by {book.author}</p>
          <div className="chip-row">
            {book.category && <span className="chip">{book.category}</span>}
            <span className={`chip chip-status-${book.availabilityStatus.toLowerCase()}`}>
              {book.availabilityStatus.replace('_',' ')}
            </span>
            {book.isbn && <span className="chip">ISBN {book.isbn}</span>}
          </div>
          {book.description && <p className="detail-description">{book.description}</p>}

          {success && <div className="success">{success}</div>}
          {error && <div className="error">{error}</div>}

          <div className="detail-actions">
            {isAvailable && (
              <button className="btn btn-primary btn-lg" disabled={busy} onClick={handleBorrow}>
                {busy ? 'Processing…' : 'Borrow this book'}
              </button>
            )}
            {isCheckedOut && (
              <button className="btn btn-primary btn-lg" disabled={busy} onClick={handleReserve}>
                {busy ? 'Processing…' : 'Reserve this book'}
              </button>
            )}
            {isMaintenance && (
              <p className="muted">This book is in maintenance. It will be back in the catalog soon.</p>
            )}
            {!user && !isMaintenance && <p className="muted">You'll need to log in first.</p>}
          </div>
        </div>
      </div>
    </div>
  );
}
