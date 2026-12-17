import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import HomeHeader from '../../facility/components/HomeHeader.jsx'
import { cancelBooking, getBooking } from '../services/bookingService.js'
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

export default function BookingDetailsPage() {
  const { bookingID } = useParams()
  const [bookingResult, setBookingResult] = useState({ bookingID: null, booking: null, error: '' })
  const [reason, setReason] = useState('')
  const [cancelError, setCancelError] = useState('')
  const [notice, setNotice] = useState('')
  const [cancelling, setCancelling] = useState(false)
  const validID = /^\d+$/.test(bookingID ?? '') && Number(bookingID) > 0

  useEffect(() => {
    if (!validID) return undefined

    const controller = new AbortController()
    getBooking(bookingID, { signal: controller.signal })
      .then((booking) => setBookingResult({ bookingID, booking, error: '' }))
      .catch((requestError) => {
        if (requestError.name !== 'AbortError') {
          setBookingResult({ bookingID, booking: null, error: requestError.message })
        }
      })
    return () => controller.abort()
  }, [bookingID, validID])

  const loading = validID && bookingResult.bookingID !== bookingID
  const booking = bookingResult.bookingID === bookingID ? bookingResult.booking : null
  const error = bookingResult.bookingID === bookingID ? bookingResult.error : ''

  const submitCancellation = async (event) => {
    event.preventDefault()
    setCancelError('')
    setNotice('')
    const trimmedReason = reason.trim()
    if (!trimmedReason) {
      setCancelError('Shkruaj arsyen e anulimit.')
      return
    }

    setCancelling(true)
    try {
      const updatedBooking = await cancelBooking(bookingID, trimmedReason)
      setBookingResult({ bookingID, booking: updatedBooking, error: '' })
      setNotice('Rezervimi u anulua.')
      setReason('')
    } catch (requestError) {
      setCancelError(requestError.message || 'Rezervimi nuk mund të anulohej.')
    } finally {
      setCancelling(false)
    }
  }

  const canCancel = ['PENDING', 'CONFIRMED'].includes(booking?.status)

  return (
    <div className="home">
      <HomeHeader />
      <main className="booking-details-page">
        <Link className="details-back" to="/bookings">Kthehu te rezervimet</Link>
        <h1>Detajet e rezervimit</h1>
        {!validID && <p className="bookings-error" role="alert">Numri i rezervimit nuk është i vlefshëm.</p>}
        {loading && <p role="status">Duke ngarkuar detajet…</p>}
        {error && <p className="bookings-error" role="alert">Detajet nuk u ngarkuan: {error}</p>}
        {notice && <p className="bookings-notice" role="status">{notice}</p>}

        {booking && (
          <>
            <section className="booking-detail-card">
              <div className="booking-card-heading">
                <h2>Rezervimi #{booking.bookingID}</h2>
                <span className={`booking-status booking-status-${booking.status?.toLowerCase()}`}>
                  {statusLabels[booking.status] ?? booking.status}
                </span>
              </div>
              <dl>
                <div><dt>Fusha</dt><dd>#{booking.courtID}</dd></div>
                <div><dt>Fillimi</dt><dd>{formatDateTime(booking.startDateTime)}</dd></div>
                <div><dt>Përfundimi</dt><dd>{formatDateTime(booking.endDateTime)}</dd></div>
                <div><dt>Krijuar më</dt><dd>{formatDateTime(booking.createdAt)}</dd></div>
              </dl>
            </section>

            {booking.status === 'COMPLETED' && (
              <Link className="booking-action-link" to={`/reviews/bookings/${booking.bookingID}/new`}>
                Vlerëso këtë rezervim
              </Link>
            )}

            {canCancel && (
              <form className="booking-cancel-form" onSubmit={submitCancellation}>
                <h2>Anulo rezervimin</h2>
                <label htmlFor="cancellation-reason">Arsyeja e anulimit</label>
                <textarea
                  id="cancellation-reason"
                  value={reason}
                  onChange={(event) => setReason(event.target.value)}
                  maxLength={500}
                  rows={4}
                  required
                />
                <small>{reason.length}/500 karaktere</small>
                {cancelError && <p className="bookings-error" role="alert">{cancelError}</p>}
                <button type="submit" disabled={cancelling}>
                  {cancelling ? 'Duke anuluar…' : 'Anulo rezervimin'}
                </button>
              </form>
            )}
          </>
        )}
      </main>
    </div>
  )
}
