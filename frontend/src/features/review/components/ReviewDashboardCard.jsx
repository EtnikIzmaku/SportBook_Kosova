import { useEffect, useState } from 'react'
import DashboardCard from '../../../shared/layouts/DashboardCard.jsx'
import { getFacilityReviews } from '../services/reviewService.js'

export default function ReviewDashboardCard({ facilities, loading, error }) {
  const [result, setResult] = useState(null)
  useEffect(() => {
    let active = true
    if (!loading && !error) {
      Promise.all(facilities.map((facility) => getFacilityReviews(facility.facilityID)))
        .then((lists) => { if (active) setResult({ count: lists.flat().filter((review) => !review.ownerResponse?.trim()).length }) })
        .catch(() => { if (active) setResult({ error: 'Vlerësimet nuk u ngarkuan.' }) })
    }
    return () => { active = false }
  }, [facilities, loading, error])
  return (
    <DashboardCard icon="review" title="Vlerësimet" description="Lexo vlerësimet e klientëve dhe shkruaj përgjigje."
      to="/owner/reviews" action="Përgjigju vlerësimeve">
      {error || result?.error ? <p role="alert">{error || result.error}</p>
        : <p>{loading || !result ? 'Duke ngarkuar…' : `${result.count} pa përgjigje`}</p>}
    </DashboardCard>
  )
}
