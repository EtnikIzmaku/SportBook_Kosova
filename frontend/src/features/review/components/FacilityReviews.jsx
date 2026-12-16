import { useEffect, useMemo, useState } from 'react'
import { useAuth } from '../../auth/context/AuthContext.jsx'
import { getFacilityReviews } from '../services/reviewService.js'
import ReviewReportForm from './ReviewReportForm.jsx'
import './FacilityReviews.css'

function StarRating({ rating, label }) {
  const roundedRating = Math.round(rating)
  return (
    <span className="facility-reviews-stars" aria-label={label}>
      <span aria-hidden="true">{'★'.repeat(roundedRating)}{'☆'.repeat(5 - roundedRating)}</span>
    </span>
  )
}

function formatDate(value) {
  if (!value) return ''
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '' : date.toLocaleDateString('sq-AL')
}

export default function FacilityReviews({ facilityID }) {
  const { user } = useAuth()
  const [reviews, setReviews] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    setReviews([])

    getFacilityReviews(facilityID)
      .then((items) => { if (active) setReviews(items) })
      .catch((requestError) => { if (active) setError(requestError.message) })
      .finally(() => { if (active) setLoading(false) })

    return () => { active = false }
  }, [facilityID])

  const averageRating = useMemo(() => {
    if (reviews.length === 0) return null
    return reviews.reduce((sum, review) => sum + review.rating, 0) / reviews.length
  }, [reviews])

  return (
    <section className="facility-reviews" aria-labelledby="facility-reviews-title">
      <h2 id="facility-reviews-title">Vlerësimet e objektit</h2>
      {loading && <p className="facility-reviews-message">Duke ngarkuar vlerësimet…</p>}
      {error && <p className="facility-reviews-message" role="alert">Vlerësimet nuk u ngarkuan: {error}</p>}
      {!loading && !error && (
        <>
          {averageRating == null ? (
            <p className="facility-reviews-empty">Ky objekt nuk ka ende vlerësime.</p>
          ) : (
            <div className="facility-reviews-summary">
              <StarRating rating={averageRating} label={`Nota mesatare ${averageRating.toFixed(1)} nga 5`} />
              <strong>{averageRating.toFixed(1)} / 5</strong>
              <span>{reviews.length} {reviews.length === 1 ? 'vlerësim' : 'vlerësime'}</span>
            </div>
          )}
          <div className="facility-reviews-list">
            {reviews.map((review) => (
              <article className="facility-review" key={review.reviewID}>
                <div className="facility-review-heading">
                  <StarRating rating={review.rating} label={`Nota ${review.rating} nga 5`} />
                  {formatDate(review.createdAt) && (
                    <time dateTime={review.createdAt}>{formatDate(review.createdAt)}</time>
                  )}
                </div>
                {review.comment && <p className="facility-review-comment">{review.comment}</p>}
                {review.ownerResponse && (
                  <div className="facility-review-response">
                    <h3>Përgjigjja e pronarit</h3>
                    <p>{review.ownerResponse}</p>
                  </div>
                )}
                {user && <ReviewReportForm reviewID={review.reviewID} />}
              </article>
            ))}
          </div>
        </>
      )}
    </section>
  )
}
