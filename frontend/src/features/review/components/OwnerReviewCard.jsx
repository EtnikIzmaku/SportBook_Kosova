import { useState } from 'react'

export default function OwnerReviewCard({ review, onReply }) {
  const [response, setResponse] = useState(review.ownerResponse ?? '')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setNotice('')
    setSaving(true)

    try {
      await onReply(review.reviewID, response.trim())
      setNotice('Përgjigjja u ruajt.')
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <article className="owner-review-card">
      <div className="owner-review-card-heading">
        <span className="owner-review-stars" aria-label={`Nota ${review.rating} nga 5`}>
          <span aria-hidden="true">{'★'.repeat(review.rating)}{'☆'.repeat(5 - review.rating)}</span>
        </span>
        <time dateTime={review.createdAt}>
          {new Date(review.createdAt).toLocaleDateString('sq-AL')}
        </time>
      </div>
      <p className="owner-review-comment">{review.comment || 'Pa koment.'}</p>
      <form className="owner-review-reply-form" onSubmit={submit}>
        <label htmlFor={`reply-${review.reviewID}`}>Përgjigjja juaj</label>
        <textarea
          id={`reply-${review.reviewID}`}
          value={response}
          onChange={(event) => setResponse(event.target.value)}
          maxLength={2000}
          rows={4}
          required
        />
        <small>{response.length}/2000 karaktere</small>
        {error && <p className="owner-review-error" role="alert">Përgjigjja nuk u ruajt: {error}</p>}
        {notice && <p className="owner-review-notice" role="status">{notice}</p>}
        <button className="button" type="submit" disabled={saving || !response.trim()}>
          {saving ? 'Duke ruajtur…' : review.ownerResponse ? 'Përditëso përgjigjen' : 'Dërgo përgjigjen'}
        </button>
      </form>
    </article>
  )
}
