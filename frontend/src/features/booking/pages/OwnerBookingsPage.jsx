import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router'
import HomeHeader from '../../facility/components/HomeHeader.jsx'
import { getOwnerBookings } from '../services/bookingService.js'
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

export default function OwnerBookingsPage() {
  const [bookings, setBookings] = useState([])
  const [selectedDate, setSelectedDate] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    getOwnerBookings({ signal: controller.signal })
      .then((result) => setBookings(Array.isArray(result) ? result : []))
      .catch((requestError) => {
        if (requestError.name !== 'AbortError') setError(requestError.message)
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })
    return () => controller.abort()
  }, [])

  const filteredBookings = useMemo(() => bookings.filter((booking) => (
    !selectedDate || booking.startDateTime?.slice(0, 10) === selectedDate
  )), [bookings, selectedDate])

  const bookingsByCourt = useMemo(() => filteredBookings.reduce((groups, booking) => {
    const key = booking.courtID
    if (!groups.has(key)) groups.set(key, [])
    groups.get(key).push(booking)
    return groups
  }, new Map()), [filteredBookings])

  return (
    <div className="home">
      <HomeHeader />
      <main className="bookings-page">
        <Link className="booking-link" to="/partner/facilities">Kthehu te objektet e mia</Link>
        <h1>Rezervimet e objekteve të mia</h1>
        <label className="owner-bookings-date" htmlFor="owner-bookings-date">
          Filtro sipas datës
          <input
            id="owner-bookings-date"
            type="date"
            value={selectedDate}
            onChange={(event) => setSelectedDate(event.target.value)}
          />
        </label>

        {loading && <p role="status">Duke ngarkuar rezervimet…</p>}
        {error && <p className="bookings-error" role="alert">Rezervimet nuk u ngarkuan: {error}</p>}
        {!loading && !error && filteredBookings.length === 0 && (
          <p className="bookings-empty">
            {selectedDate ? 'Nuk ka rezervime për datën e zgjedhur.' : 'Nuk ka ende rezervime për fushat e tua.'}
          </p>
        )}

        {!loading && !error && [...bookingsByCourt.entries()].map(([courtID, courtBookings]) => (
          <section className="owner-court-bookings" key={courtID} aria-labelledby={`court-bookings-${courtID}`}>
            <h2 id={`court-bookings-${courtID}`}>Fusha #{courtID}</h2>
            <ul className="booking-list">
              {courtBookings.map((booking) => (
                <li className="booking-card" key={booking.bookingID}>
                  <div className="booking-card-heading">
                    <h3>Rezervimi #{booking.bookingID}</h3>
                    <span className={`booking-status booking-status-${booking.status?.toLowerCase()}`}>
                      {statusLabels[booking.status] ?? booking.status}
                    </span>
                  </div>
                  <p>Sportisti: #{booking.userID}</p>
                  <p>Fillimi: <strong>{formatDateTime(booking.startDateTime)}</strong></p>
                  <p>Përfundimi: <strong>{formatDateTime(booking.endDateTime)}</strong></p>
                </li>
              ))}
            </ul>
          </section>
        ))}
      </main>
    </div>
  )
}
