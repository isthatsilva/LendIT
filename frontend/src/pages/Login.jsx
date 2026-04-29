import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [cardId, setCardId] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await login(cardId, password);
      navigate('/books');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid card ID or password.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <form className="card auth-form" onSubmit={handleSubmit}>
        <h1>Welcome back</h1>
        <p className="muted">Tap your library card or enter your card number to sign in.</p>

        <label>
          Library Card ID
          <input type="text" value={cardId} onChange={(e) => setCardId(e.target.value)}
                 required autoFocus placeholder="e.g. 2024001" />
        </label>

        <label>
          Password
          <input type="password" value={password}
                 onChange={(e) => setPassword(e.target.value)} required />
        </label>

        {error && <div className="error">{error}</div>}

        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? 'Signing in…' : 'Sign in'}
        </button>

        <p className="muted center">
          New here? <Link to="/register">Register a card</Link>
        </p>
      </form>
    </div>
  );
}
