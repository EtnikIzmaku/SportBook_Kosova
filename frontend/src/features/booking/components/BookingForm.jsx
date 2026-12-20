import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { useAuth } from '../../auth/context/AuthContext.jsx'
import PriceQuote from '../../payment/components/PriceQuote.jsx'
import { getQuote } from '../../payment/services/paymentService.js'
import { createBooking } from '../services/bookingService.js'
import './BookingForm.css'

function minuteBound(dateTime, roundUp) {
  const hour = Number(dateTime.slice(11, 13))
  const minute = Number(dateTime.slice(14, 16))
  const seconds = Number(dateTime.slice(17, 19) || 0)
  const totalMinutes = hour * 60 + minute + (roundUp && seconds > 0 ? 1 : 0)
  return `${String(Math.floor(totalMinutes / 60) % 24).padStart(2, '0')}:${String(totalMinutes % 60).padStart(2, '0')}`
}

function formatDate(date) {
  return date.split('-').reverse().join('.')
}

export default function BookingForm({ courtID, courtName, slot }) {
  const { user } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const windowStart = minuteBound(slot.startDateTime, true)
  const windowEnd = minuteBound(slot.endDateTime, false)
  const date = slot.startDateTime.slice(0, 10)
  const [startTime, setStartTime] = useState(windowStart)
  const [endTime, setEndTime] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [hasPrice, setHasPrice] = useState(false)

  const validRange = Boolean(startTime && endTime && startTime >= windowStart
    && endTime <= windowEnd && endTime > startTime)
  const startDateTime = startTime ? `${date}T${startTime}:00` : ''
  const endDateTime = endTime ? `${date}T${endTime}:00` : ''
  const quoteStart = validRange ? startDateTime : (startTime ? startDateTime : undefined)
  const quoteEnd = validRange ? endDateTime : (startTime ? undefined : endDateTime)
  const isPlayer = user?.roles?.includes('PLAYER')

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    if (!validRange) {
      setError('Zgjidh një interval të vlefshëm brenda kohës së lirë.')
      return
    }
    if (!hasPrice) return

    setSubmitting(true)
    try {
      const quote = await getQuote(courtID, startDateTime, endDateTime)
      const booking = await createBooking({ courtID, startDateTime, endDateTime })
      if (!booking?.bookingID) throw new Error('Rezervimi u krijua pa ID të vlefshme.')
      navigate(`/payments/${booking.bookingID}`, {
        state: { booking: { ...booking, courtName }, quote },
      })
    } catch (requestError) {
      setError(requestError.message || 'Rezervimi nuk mund të krijohej.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <section className="booking-form-section" aria-labelledby="booking-form-title">
      <h2 id="booking-form-title">Rezervo këtë interval</h2>
      <p className="booking-form-summary">
        {courtName} · {formatDate(date)} · {windowStart}–{windowEnd}
      </p>

      {!isPlayer && (
        <p className="booking-form-login">
          Për të rezervuar duhet të kyçesh me llogari Sportisti.{' '}
          <Link to="/login" state={{ from: { pathname: location.pathname, state: { selectedSlot: slot } } }}>
            Hyr në llogari
          </Link>
        </p>
      )}

      {isPlayer && (
        <form className="booking-form" onSubmit={handleSubmit}>
          <label>
            Fillimi
            <input
              type="time"
              value={startTime}
              min={windowStart}
              max={windowEnd}
              onChange={(event) => {
                setHasPrice(false)
                setStartTime(event.target.value)
                if (endTime && event.target.value >= endTime) setEndTime('')
              }}
              required
            />
          </label>
          <label>
            Përfundimi
            <input
              type="time"
              value={endTime}
              min={startTime || windowStart}
              max={windowEnd}
              onChange={(event) => {
                setHasPrice(false)
                setEndTime(event.target.value)
              }}
              required
            />
          </label>

          <PriceQuote courtID={courtID} start={quoteStart} end={quoteEnd} onPriceChange={setHasPrice} />
          {error && <p className="booking-form-error" role="alert">{error}</p>}
          <button className="booking-form-submit" type="submit" disabled={submitting || !validRange || !hasPrice}>
            {submitting ? 'Duke krijuar rezervimin…' : 'Vazhdo te pagesa'}
          </button>
        </form>
      )}
    </section>
  )
}
