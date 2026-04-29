import { Link } from 'react-router-dom';

const STATUS_LABELS = {
  AVAILABLE: 'Available',
  CHECKED_OUT: 'Checked out',
  RESERVED: 'Reserved',
  MAINTENANCE: 'Maintenance'
};

export default function BookCard({ book }) {
  return (
    <Link to={`/books/${book.id}`} className="book-card">
      <div className="book-card-cover">{book.title.charAt(0)}</div>
      <div className="book-card-body">
        <h3>{book.title}</h3>
        <p className="book-author">by {book.author}</p>
        {book.category && <span className="chip">{book.category}</span>}
        <span className={`chip chip-status-${book.availabilityStatus.toLowerCase()}`}>
          {STATUS_LABELS[book.availabilityStatus] || book.availabilityStatus}
        </span>
      </div>
    </Link>
  );
}
