import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { getMyFacilities } from '../../facility/services/facilityService.js'
import { getFacilityReviews, replyToReview } from '../services/reviewService.js'
import OwnerReviewCard from '../components/OwnerReviewCard.jsx'
import './OwnerReviewsPage.css'

export default function OwnerReviewsPage() {
  const [facilities, setFacilities] = useState(null)
  const [facilityID, setFacilityID] = useState('')
  const [reviews, setReviews] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    getMyFacilities()
      .then((items) => {
        setFacilities(items)
        if (items.length > 0) setFacilityID(String(items[0].facilityID))
      })
      .catch((requestError) => setError(requestError.message))
  }, [])

  useEffect(() => {
    if (!facilityID) {
      setReviews([])
      return undefined
    }

    let active = true
    setLoading(true)
    setError('')
    getFacilityReviews(facilityID)
      .then((items) => { if (active) setReviews(items) })
      .catch((requestError) => { if (active) setError(requestError.message) })
      .finally(() => { if (active) setLoading(false) })

    return () => { active = false }
  }, [facilityID])

  const saveReply = (reviewID, response) => replyToReview(reviewID, response)

  return (
    <div className="home">
      <main className="owner-reviews-page">
        <Link to="/owner/dashboard">Kthehu te dashboard-i</Link>
        <h1>Vlerësimet e objektit</h1>
        <p className="owner-reviews-intro">Shiko vlerësimet e aprovuara dhe përgjigju klientëve.</p>

        {error && <p className="owner-reviews-error" role="alert">{error}</p>}
        {facilities === null && !error && <p>Duke ngarkuar objektet…</p>}
        {facilities?.length === 0 && <p>Nuk ke ende objekte të regjistruara.</p>}

        {facilities?.length > 0 && (
          <label className="owner-reviews-facility-select">
            Zgjidh objektin
            <select value={facilityID} onChange={(event) => setFacilityID(event.target.value)}>
              {facilities.map((facility) => (
                <option key={facility.facilityID} value={facility.facilityID}>{facility.name}</option>
              ))}
            </select>
          </label>
        )}

        {loading && <p>Duke ngarkuar vlerësimet…</p>}
        {!loading && !error && facilityID && reviews.length === 0 && (
          <p>Nuk ka ende vlerësime të aprovuara për këtë objekt.</p>
        )}
        {!loading && !error && reviews.length > 0 && (
          <div className="owner-reviews-list">
            {reviews.map((review) => (
              <OwnerReviewCard key={review.reviewID} review={review} onReply={saveReply} />
            ))}
          </div>
        )}
      </main>
    </div>
  )
}
