import { useEffect, useState } from 'react';
import api from '../api/client.js';

function fmtDt(s) { return s ? new Date(s).toLocaleString() : '—'; }

function LoanRow({ loan, onReturn, returningId }) {
  const isActive = loan.status === 'ACTIVE';
  const due = new Date(loan.dueDateTime);
  const overdue = isActive && due < new Date();

  return (
    <div className={`loan-row ${overdue ? 'loan-overdue' : ''}`}>
      <div className="loan-info">
        <h3>{loan.bookTitle}</h3>
        <p className="muted">by {loan.bookAuthor}</p>
        <p className="muted">
          Borrowed {fmtDt(loan.borrowDateTime)} · Due {fmtDt(loan.dueDateTime)}
          {loan.returnDateTime && ` · Returned ${fmtDt(loan.returnDateTime)}`}
          {overdue && ` · OVERDUE`}
        </p>
        {loan.dueAmount > 0 && (
          <p className="late-fee">Late fee: ${Number(loan.dueAmount).toFixed(2)}</p>
        )}
      </div>
      <div className="loan-action">
        <span className={`chip ${overdue ? 'chip-warn' : 'chip-ok'}`}>{loan.status}</span>
        {isActive && (
          <button className="btn btn-primary" disabled={returningId === loan.id}
                  onClick={() => onReturn(loan.id)}>
            {returningId === loan.id ? 'Returning…' : 'Return'}
          </button>
        )}
      </div>
    </div>
  );
}

export default function MyLoans() {
  const [loans, setLoans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [returningId, setReturningId] = useState(null);

  const fetchLoans = async () => {
    setLoading(true); setError('');
    try {
      const { data } = await api.get('/loans/me');
      setLoans(data);
    } catch (err) {
      setError('Could not load your loans.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchLoans(); }, []);

  const handleReturn = async (id) => {
    setReturningId(id);
    try {
      await api.post(`/loans/${id}/return`);
      await fetchLoans();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not return.');
    } finally {
      setReturningId(null);
    }
  };

  const active = loans.filter((l) => l.status === 'ACTIVE');
  const past = loans.filter((l) => l.status !== 'ACTIVE');

  return (
    <div className="page">
      <div className="page-header"><h1>My loans</h1></div>
      {loading && <p className="muted">Loading…</p>}
      {error && <div className="error">{error}</div>}
      {!loading && loans.length === 0 && <p className="muted">No loans yet.</p>}

      {active.length > 0 && <>
        <h2>Active ({active.length})</h2>
        <div className="loan-list">
          {active.map((l) => <LoanRow key={l.id} loan={l} onReturn={handleReturn} returningId={returningId}/>)}
        </div>
      </>}

      {past.length > 0 && <>
        <h2>History</h2>
        <div className="loan-list">
          {past.map((l) => <LoanRow key={l.id} loan={l} onReturn={handleReturn} returningId={returningId}/>)}
        </div>
      </>}
    </div>
  );
}
