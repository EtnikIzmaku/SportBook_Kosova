import { useEffect, useState } from 'react'
import { getCurrentPrice, getQuote } from '../services/paymentService.js'
import './PriceQuote.css'

const NO_PRICE_MESSAGE = 'Çmimi nuk është caktuar për këtë fushë ose termin.'

function formatPrice(amount, currency = 'EUR') {
  return new Intl.NumberFormat('sq-XK', {
    style: 'currency',
    currency,
    minimumFractionDigits: 2,
  }).format(amount)
}

export default function PriceQuote({ courtID, start, end }) {
  const [price, setPrice] = useState(null)
  const [currency, setCurrency] = useState('EUR')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const hasSelectedTime = Boolean(start && end)
  const hasPartialTime = Boolean(start || end) && !hasSelectedTime

  useEffect(() => {
    if (!courtID) {
      setLoading(false)
      return undefined
    }

    if (hasPartialTime) {
      setLoading(false)
      setError('')
      setPrice(null)
      return undefined
    }

    const controller = new AbortController()
    setLoading(true)
    setError('')
    setPrice(null)

    const request = hasSelectedTime
      ? getQuote(courtID, start, end, { signal: controller.signal })
      : getCurrentPrice(courtID, { signal: controller.signal })

    request
      .then((result) => {
        if (hasSelectedTime) {
          setPrice(result?.amount ?? null)
          setCurrency(result?.currency ?? 'EUR')
        } else {
          setPrice(result ?? null)
          setCurrency('EUR')
        }
      })
      .catch((requestError) => {
        if (controller.signal.aborted) return
        const message = requestError.message ?? ''
        if (/no active price rule|no price rule|çmim/i.test(message)) {
          setPrice(null)
        } else {
          setError(message || 'Çmimi nuk mund të ngarkohej.')
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })

    return () => controller.abort()
  }, [courtID, start, end, hasSelectedTime, hasPartialTime])

  return (
    <section className="price-quote" aria-live="polite" aria-busy={loading}>
      <h2 className="price-quote-title">{hasSelectedTime ? 'Çmimi për termin' : 'Çmimi aktual'}</h2>
      {loading && <p className="price-quote-message">Duke llogaritur çmimin…</p>}
      {!loading && hasPartialTime && (
        <p className="price-quote-message">Zgjidh orarin e fillimit dhe të përfundimit për kuotën.</p>
      )}
      {!loading && error && <p className="price-quote-error" role="alert">{error}</p>}
      {!loading && !hasPartialTime && !error && price === null && (
        <p className="price-quote-message">{NO_PRICE_MESSAGE}</p>
      )}
      {!loading && !hasPartialTime && !error && price !== null && (
        <p className="price-quote-amount">{formatPrice(price, currency)}</p>
      )}
    </section>
  )
}
