import { useEffect, useState } from 'react'
import { getMyPayments, refundPayment } from '../services/paymentService.js'
import './PaymentHistoryPage.css'

const statusLabels = {
  PENDING: 'Në pritje',
  SUCCESS: 'Sukses',
  FAILED: 'Dështoi',
  PARTIALLY_REFUNDED: 'Rimbursuar pjesërisht',
  REFUNDED: 'Rimbursuar',
}

function formatPrice(amount, currency = 'EUR') {
  return new Intl.NumberFormat('sq-XK', {
    style: 'currency',
    currency,
    minimumFractionDigits: 2,
  }).format(amount ?? 0)
}

function formatDate(value) {
  return value ? new Date(value).toLocaleString('sq-XK') : '—'
}

function refundableBalance(payment) {
  const remaining = Number(payment.amount) - Number(payment.refundAmount ?? 0)
  return Math.max(0, Math.round(remaining * 100) / 100)
}

export default function PaymentHistoryPage() {
  const [payments, setPayments] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [refundError, setRefundError] = useState('')
  const [refundingID, setRefundingID] = useState(null)
  const [confirmingID, setConfirmingID] = useState(null)
  const [refundMessage, setRefundMessage] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    getMyPayments({ signal: controller.signal })
      .then((result) => {
        if (!controller.signal.aborted) setPayments(Array.isArray(result) ? result : [])
      })
      .catch((requestError) => {
        if (!controller.signal.aborted) setError(requestError.message || 'Historiku i pagesave nuk u ngarkua.')
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })
    return () => controller.abort()
  }, [])

  async function handleRefund(payment) {
    const amount = refundableBalance(payment)
    if (amount <= 0) return

    setRefundError('')
    setRefundMessage('')
    setRefundingID(payment.paymentID)
    try {
      const updatedPayment = await refundPayment(payment.paymentID, amount)
      setPayments((current) => current.map((item) => (
        item.paymentID === updatedPayment.paymentID ? updatedPayment : item
      )))
      setConfirmingID(null)
      setRefundMessage(updatedPayment.status === 'REFUNDED'
        ? 'Rimbursimi u krye dhe rezervimi u anulua.'
        : 'Rimbursimi u krye.')
    } catch (requestError) {
      setRefundError(requestError.message || 'Rimbursimi nuk u krye.')
    } finally {
      setRefundingID(null)
    }
  }

  return (
    <main className="payment-history-page">
      <header className="payment-history-header">
        <p className="payment-history-eyebrow">SportBook Kosova</p>
        <h1>Historiku i pagesave</h1>
        <p>Shiko pagesat dhe statusin e tyre.</p>
      </header>

      {loading && <p className="payment-history-message">Duke ngarkuar pagesat…</p>}
      {!loading && error && <p className="payment-history-error" role="alert">{error}</p>}
      {!loading && !error && payments.length === 0 && (
        <p className="payment-history-message">Nuk ke ende pagesa.</p>
      )}
      {refundError && <p className="payment-history-error" role="alert">{refundError}</p>}
      {refundMessage && <p className="payment-history-message" role="status">{refundMessage}</p>}

      {!loading && !error && payments.length > 0 && (
        <ul className="payment-history-list">
          {payments.map((payment) => {
            const canRefund = ['SUCCESS', 'PARTIALLY_REFUNDED'].includes(payment.status)
              && refundableBalance(payment) > 0

            return (
              <li className="payment-history-item" key={payment.paymentID}>
                <div className="payment-history-item-header">
                  <h2>Rezervimi #{payment.bookingID}</h2>
                  <span className={`payment-status payment-status-${payment.status?.toLowerCase()}`}>
                    {statusLabels[payment.status] ?? payment.status}
                  </span>
                </div>
                <dl className="payment-history-details">
                  <div><dt>Shuma</dt><dd>{formatPrice(payment.amount, payment.currency)}</dd></div>
                  <div><dt>Rimbursuar</dt><dd>{formatPrice(payment.refundAmount, payment.currency)}</dd></div>
                  <div><dt>Metoda</dt><dd>{payment.method}</dd></div>
                  <div><dt>Data</dt><dd>{formatDate(payment.createdAt)}</dd></div>
                </dl>
                {canRefund && confirmingID === payment.paymentID ? (
                  <div>
                    <p>Rimbursimi i plotë do ta anulojë rezervimin. A dëshiron të vazhdosh?</p>
                    <button className="payment-refund-button" type="button"
                      disabled={refundingID !== null} onClick={() => handleRefund(payment)}>
                      {refundingID === payment.paymentID ? 'Duke rimbursuar…' : 'Konfirmo rimbursimin'}
                    </button>
                    <button type="button" disabled={refundingID !== null}
                      onClick={() => setConfirmingID(null)}>Kthehu</button>
                  </div>
                ) : canRefund && (
                  <button
                    className="payment-refund-button"
                    type="button"
                    onClick={() => {
                      setRefundError('')
                      setRefundMessage('')
                      setConfirmingID(payment.paymentID)
                    }}
                    disabled={refundingID !== null}
                  >
                    {refundingID === payment.paymentID ? 'Duke kërkuar…' : `Kërko rimbursim (${formatPrice(refundableBalance(payment), payment.currency)})`}
                  </button>
                )}
              </li>
            )
          })}
        </ul>
      )}
    </main>
  )
}
