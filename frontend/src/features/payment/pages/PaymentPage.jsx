import { useState } from 'react'
import { useLocation, useNavigate, useParams } from 'react-router'
import { simulatePayment } from '../services/paymentService.js'
import './PaymentPage.css'

const paymentStatusLabels = {
  SUCCESS: 'Pagesa u krye me sukses',
  FAILED: 'Pagesa dështoi',
}

function formatPrice(amount, currency = 'EUR') {
  if (amount == null) return null
  return new Intl.NumberFormat('sq-XK', {
    style: 'currency',
    currency,
    minimumFractionDigits: 2,
  }).format(amount)
}

export default function PaymentPage() {
  const { bookingID } = useParams()
  const location = useLocation()
  const navigate = useNavigate()
  const booking = location.state?.booking
  const quote = location.state?.quote
  const [simulateFailure, setSimulateFailure] = useState(false)
  const [payment, setPayment] = useState(null)
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      const result = await simulatePayment(bookingID, 'CARD', simulateFailure)
      setPayment(result)
    } catch (requestError) {
      setError(requestError.message || 'Pagesa nuk mund të përpunohej.')
    } finally {
      setSubmitting(false)
    }
  }

  const statusLabel = paymentStatusLabels[payment?.status]

  return (
    <main className="payment-page">
      <section className="payment-card" aria-live="polite">
        <p className="payment-eyebrow">SportBook Kosova</p>
        <h1>{payment ? 'Rezultati i pagesës' : 'Përfundo pagesën'}</h1>

        {!payment && (
          <>
            <div className="payment-summary">
              <h2>Përmbledhja e rezervimit</h2>
              <p>Rezervimi: <strong>#{bookingID}</strong></p>
              {booking?.courtName && <p>Fusha: <strong>{booking.courtName}</strong></p>}
              {booking?.startDateTime && (
                <p>Fillimi: <strong>{new Date(booking.startDateTime).toLocaleString('sq-XK')}</strong></p>
              )}
              {booking?.endDateTime && (
                <p>Përfundimi: <strong>{new Date(booking.endDateTime).toLocaleString('sq-XK')}</strong></p>
              )}
              <p>Shuma: <strong>{formatPrice(quote?.amount, quote?.currency) ?? 'Konfirmohet nga serveri'}</strong></p>
            </div>

            <form onSubmit={handleSubmit} className="payment-form">
              <p>Metoda e pagesës: <strong>Kartë (simulim)</strong></p>
              <label className="payment-failure-option">
                <input
                  type="checkbox"
                  checked={simulateFailure}
                  onChange={(event) => setSimulateFailure(event.target.checked)}
                />
                Simulo pagesë të dështuar për testim
              </label>
              {error && <p className="payment-error" role="alert">{error}</p>}
              <button className="payment-button" type="submit" disabled={submitting}>
                {submitting ? 'Duke përpunuar…' : 'Paguaj tani'}
              </button>
            </form>
          </>
        )}

        {payment && (
          <div className={`payment-result payment-result-${payment.status?.toLowerCase()}`}>
            <p className="payment-result-status" role="status">
              {statusLabel ?? `Statusi i pagesës: ${payment.status}`}
            </p>
            <p>Rezervimi: <strong>#{payment.bookingID}</strong></p>
            <p>Shuma: <strong>{formatPrice(payment.amount, payment.currency)}</strong></p>
            <button className="payment-button" type="button" onClick={() => navigate('/bookings')}>
              Shko te rezervimet e mia
            </button>
          </div>
        )}
      </section>
    </main>
  )
}
