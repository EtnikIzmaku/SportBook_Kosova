import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router'
import { getBooking } from '../../booking/services/bookingService.js'
import { getQuote, simulatePayment } from '../services/paymentService.js'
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
  return <PaymentContent key={bookingID} bookingID={bookingID} />
}

function PaymentContent({ bookingID }) {
  const location = useLocation()
  const navigate = useNavigate()
  const [details, setDetails] = useState({ booking: null, quote: null, error: '' })
  const [simulateFailure, setSimulateFailure] = useState(false)
  const [payment, setPayment] = useState(null)
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const validID = /^\d+$/.test(bookingID ?? '') && Number(bookingID) > 0
  const { booking, quote, error: detailsError } = details

  useEffect(() => {
    if (!validID) return undefined
    const controller = new AbortController()
    const options = { signal: controller.signal }
    getBooking(bookingID, options)
      .then(async (result) => {
        if (controller.signal.aborted) return
        const previous = String(location.state?.booking?.bookingID) === bookingID ? location.state : null
        const currentBooking = { ...result, courtName: previous?.booking?.courtName }
        if (previous?.quote || result.status !== 'PENDING') {
          setDetails({ booking: currentBooking, quote: previous?.quote ?? null, error: '' })
          return
        }
        let currentQuote = null
        try {
          currentQuote = await getQuote(result.courtID, result.startDateTime, result.endDateTime, options)
        } catch {
          // The payment endpoint calculates the final amount on the server.
        }
        if (!controller.signal.aborted) setDetails({ booking: currentBooking, quote: currentQuote, error: '' })
      })
      .catch((requestError) => {
        if (requestError.name !== 'AbortError') setDetails({ booking: null, quote: null, error: requestError.message })
      })
    return () => controller.abort()
  }, [bookingID, validID, location.state])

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

        {!validID && <p className="payment-error" role="alert">Numri i rezervimit nuk është i vlefshëm.</p>}
        {detailsError && <p className="payment-error" role="alert">Rezervimi nuk u ngarkua: {detailsError}</p>}
        {validID && !booking && !detailsError && <p role="status">Duke ngarkuar rezervimin…</p>}
        {booking && booking.status !== 'PENDING' && !payment && (
          <p role="status">Ky rezervim nuk është në pritje të pagesës. Statusi aktual është {booking.status}.</p>
        )}
        {booking?.status === 'PENDING' && !payment && (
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
            <button className="payment-button" type="button" onClick={() => navigate('/bookings', {
              state: { notice: payment.status === 'SUCCESS' ? 'Pagesa u krye dhe rezervimi u konfirmua.' : 'Pagesa dështoi dhe rezervimi u anulua.' },
            })}>
              Shko te rezervimet e mia
            </button>
          </div>
        )}
        {(!validID || detailsError || (booking && booking.status !== 'PENDING' && !payment)) && (
          <Link className="payment-back-link" to="/bookings">Kthehu te rezervimet e mia</Link>
        )}
      </section>
    </main>
  )
}
