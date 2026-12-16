import { useState } from 'react'
import { reportReview } from '../services/reviewService.js'

export default function ReviewReportForm({ reviewID }) {
  const [open, setOpen] = useState(false)
  const [reason, setReason] = useState('')
  const [details, setDetails] = useState('')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [submitted, setSubmitted] = useState(false)

  const submit = async (event) => {
    event.preventDefault()
    setSaving(true)
    setError('')

    try {
      await reportReview(reviewID, {
        reason: reason.trim(),
        details: details.trim() || null,
      })
      setSubmitted(true)
      setOpen(false)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSaving(false)
    }
  }

  if (submitted) {
    return <p className="facility-review-report-notice" role="status">Raportimi u dërgua për shqyrtim.</p>
  }

  return (
    <div className="facility-review-report">
      {!open ? (
        <button className="facility-review-report-toggle" type="button" onClick={() => setOpen(true)}>
          Raporto vlerësimin
        </button>
      ) : (
        <form className="facility-review-report-form" onSubmit={submit}>
          <label htmlFor={`report-reason-${reviewID}`}>Arsyeja</label>
          <input
            id={`report-reason-${reviewID}`}
            value={reason}
            onChange={(event) => setReason(event.target.value)}
            maxLength={200}
            required
          />
          <small>{reason.length}/200 karaktere</small>

          <label htmlFor={`report-details-${reviewID}`}>Detaje (opsionale)</label>
          <textarea
            id={`report-details-${reviewID}`}
            value={details}
            onChange={(event) => setDetails(event.target.value)}
            maxLength={2000}
            rows={3}
          />
          <small>{details.length}/2000 karaktere</small>

          {error && <p className="facility-review-report-error" role="alert">Raportimi dështoi: {error}</p>}
          <div className="facility-review-report-actions">
            <button className="button" type="submit" disabled={saving || !reason.trim()}>
              {saving ? 'Duke dërguar…' : 'Dërgo raportimin'}
            </button>
            <button
              className="facility-review-report-cancel"
              type="button"
              onClick={() => { setOpen(false); setError('') }}
              disabled={saving}
            >
              Anulo
            </button>
          </div>
        </form>
      )}
    </div>
  )
}
