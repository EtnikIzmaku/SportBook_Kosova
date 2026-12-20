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

export default function PriceQuote({ courtID, start, end, onPriceChange }) {
  const [result, setResult] = useState(null)
  const hasSelectedTime = Boolean(start && end)
  const hasPartialTime = Boolean(start || end) && !hasSelectedTime
  const key = JSON.stringify([courtID, start, end])
  const current = result?.key === key ? result : null
  const loading = Boolean(courtID && !hasPartialTime && !current)

  useEffect(() => {
    onPriceChange?.(false)
    if (!courtID || hasPartialTime) return undefined

    const controller = new AbortController()
    const request = hasSelectedTime
      ? getQuote(courtID, start, end, { signal: controller.signal })
      : getCurrentPrice(courtID, { signal: controller.signal })

    request
      .then((response) => {
        if (controller.signal.aborted) return
        const price = hasSelectedTime ? response?.amount ?? null : response ?? null
        setResult({ key, price, currency: hasSelectedTime ? response?.currency ?? 'EUR' : 'EUR', error: '' })
        onPriceChange?.(hasSelectedTime && price !== null)
      })
      .catch((requestError) => {
        if (controller.signal.aborted) return
        const message = requestError.message ?? ''
        const noPrice = /no active price rule|no price rule|çmim/i.test(message)
        setResult({ key, price: null, currency: 'EUR', error: noPrice ? '' : message || 'Çmimi nuk mund të ngarkohej.' })
        onPriceChange?.(false)
      })

    return () => controller.abort()
  }, [courtID, start, end, hasSelectedTime, hasPartialTime, key, onPriceChange])

  return (
    <section className="price-quote" aria-live="polite" aria-busy={loading}>
      <h2 className="price-quote-title">{hasSelectedTime ? 'Çmimi për termin' : 'Çmimi aktual'}</h2>
      {loading && <p className="price-quote-message">Duke llogaritur çmimin…</p>}
      {hasPartialTime && <p className="price-quote-message">Zgjidh orarin e fillimit dhe të përfundimit për kuotën.</p>}
      {!loading && current?.error && <p className="price-quote-error" role="alert">{current.error}</p>}
      {!loading && !hasPartialTime && !current?.error && current?.price == null && (
        <p className="price-quote-message">{NO_PRICE_MESSAGE}</p>
      )}
      {!loading && !hasPartialTime && current?.price != null && (
        <p className="price-quote-amount">{formatPrice(current.price, current.currency)}</p>
      )}
    </section>
  )
}
