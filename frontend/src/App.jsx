import { Routes, Route, Navigate } from 'react-router-dom';
import Navbar from './components/Navbar.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import Browse from './pages/Browse.jsx';
import BookDetail from './pages/BookDetail.jsx';
import MyLoans from './pages/MyLoans.jsx';
import MyReservations from './pages/MyReservations.jsx';
import Donate from './pages/Donate.jsx';
import Instructions from './pages/Instructions.jsx';
import Staff from './pages/Staff.jsx';
import { useAuth } from './context/AuthContext.jsx';

function ProtectedRoute({ children, requireRole }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (requireRole && user.role !== requireRole) return <Navigate to="/" replace />;
  return children;
}

export default function App() {
  return (
    <div className="app">
      <Navbar />
      <main className="main">
        <Routes>
          <Route path="/" element={<Navigate to="/books" replace />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/instructions" element={<Instructions />} />
          <Route path="/books" element={<Browse />} />
          <Route path="/books/:id" element={<BookDetail />} />
          <Route path="/my-loans" element={<ProtectedRoute><MyLoans /></ProtectedRoute>} />
          <Route path="/my-reservations" element={<ProtectedRoute><MyReservations /></ProtectedRoute>} />
          <Route path="/donate" element={<ProtectedRoute><Donate /></ProtectedRoute>} />
          <Route path="/staff" element={<ProtectedRoute requireRole="STAFF"><Staff /></ProtectedRoute>} />
          <Route path="*" element={<p style={{ padding: 24 }}>Page not found.</p>} />
        </Routes>
      </main>
    </div>
  );
}
