import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import HomeHeader from '../../facility/components/HomeHeader.jsx'
import { submitReview } from '../services/reviewService.js'
import './SubmitReviewPage.css'

export default function SubmitReviewPage() {
  const { bookingID } = useParams()
  const navigate = useNavigate()
  const [rating, setRating] = useState('5')
  const [comment, setComment] = useState('')
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  const validBookingID = /^\d+$/.test(bookingID ?? '') && Number(bookingID) > 0

  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setSaving(true)

    try {
      await submitReview({ bookingID, rating, comment: comment.trim() || null })
      navigate('/bookings', { replace: true, state: { notice: 'Vlerësimi u dërgua për miratim.' } })
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="home">
      <HomeHeader />
      <main className="submit-review-page">
        <Link className="details-back" to="/bookings">Kthehu te rezervimet</Link>
        <h1>Vlerëso rezervimin</h1>
        {!validBookingID ? (
          <p className="submit-review-error" role="alert">Numri i rezervimit nuk është i vlefshëm.</p>
        ) : (
          <>
            <p>Vlerësimin mund ta dërgosh pasi rezervimi të jetë përfunduar.</p>
            {error && <p className="submit-review-error" role="alert">Vlerësimi nuk u dërgua: {error}</p>}
            <form className="submit-review-form" onSubmit={submit}>
              <label htmlFor="review-rating">Nota</label>
              <select
                id="review-rating"
                value={rating}
                onChange={(event) => setRating(event.target.value)}
                required
              >
                {[5, 4, 3, 2, 1].map((value) => (
                  <option key={value} value={value}>{value} / 5</option>
                ))}
              </select>

              <label htmlFor="review-comment">Komenti (opsional)</label>
              <textarea
                id="review-comment"
                value={comment}
                onChange={(event) => setComment(event.target.value)}
                maxLength={2000}
                rows={5}
              />
              <small>{comment.length}/2000 karaktere</small>

              <button className="button" type="submit" disabled={saving}>
                {saving ? 'Duke dërguar…' : 'Dërgo vlerësimin'}
              </button>
            </form>
          </>
        )}
      </main>
    </div>
  )
}
