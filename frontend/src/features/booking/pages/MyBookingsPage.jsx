import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router'
import { getMyBookings } from '../services/bookingService.js'
import './BookingsPages.css'

const statusLabels = {
  PENDING: 'Në pritje të pagesës',
  CONFIRMED: 'E konfirmuar',
  CANCELLED: 'E anuluar',
  COMPLETED: 'E përfunduar',
}

function formatDateTime(value) {
  if (!value) return '—'
  const [date, time] = value.split('T')
  return `${date.split('-').reverse().join('.')} · ${time?.slice(0, 5) ?? ''}`
}

export default function MyBookingsPage() {
  const location = useLocation()
  const [bookings, setBookings] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    getMyBookings({ signal: controller.signal })
      .then((result) => setBookings(Array.isArray(result) ? result : []))
      .catch((requestError) => {
        if (requestError.name !== 'AbortError') setError(requestError.message)
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })
    return () => controller.abort()
  }, [])

  return (
    <div className="home">
      <main className="bookings-page">
        <h1>Rezervimet e mia</h1>
        {location.state?.notice && <p className="bookings-notice" role="status">{location.state.notice}</p>}
        {loading && <p role="status">Duke ngarkuar rezervimet…</p>}
        {error && <p className="bookings-error" role="alert">Rezervimet nuk u ngarkuan: {error}</p>}
        {!loading && !error && bookings.length === 0 && (
          <p className="bookings-empty">Nuk ke ende rezervime.</p>
        )}
        {!loading && !error && bookings.length > 0 && (
          <ul className="booking-list">
            {bookings.map((booking) => (
              <li className="booking-card" key={booking.bookingID}>
                <div className="booking-card-heading">
                  <h2>Rezervimi #{booking.bookingID}</h2>
                  <span className={`booking-status booking-status-${booking.status?.toLowerCase()}`}>
                    {statusLabels[booking.status] ?? booking.status}
                  </span>
                </div>
                <p>Fusha #{booking.courtID}</p>
                <p>Fillimi: <strong>{formatDateTime(booking.startDateTime)}</strong></p>
                <p>Përfundimi: <strong>{formatDateTime(booking.endDateTime)}</strong></p>
                <Link className="booking-link" to={`/bookings/${booking.bookingID}`}>
                  Shiko detajet
                </Link>
                {booking.status === 'PENDING' && (
                  <Link className="booking-action-link" to={`/payments/${booking.bookingID}`}>
                    Vazhdo te pagesa
                  </Link>
                )}
                {booking.status === 'COMPLETED' && (
                  <Link className="booking-action-link" to={`/reviews/bookings/${booking.bookingID}/new`}>
                    Vlerëso rezervimin
                  </Link>
                )}
              </li>
            ))}
          </ul>
        )}
      </main>
    </div>
  )
}
