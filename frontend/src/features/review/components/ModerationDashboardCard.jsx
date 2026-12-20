import { useEffect, useState } from 'react'
import DashboardCard from '../../../shared/layouts/DashboardCard.jsx'
import { getPendingReports, getPendingReviews } from '../services/reviewService.js'

export default function ModerationDashboardCard() {
  const [queues, setQueues] = useState(null)
  useEffect(() => {
    let active = true
    Promise.allSettled([getPendingReviews(), getPendingReports()]).then(([reviews, reports]) => {
      if (active) setQueues({ reviews, reports })
    })
    return () => { active = false }
  }, [])
  return (
    <DashboardCard icon="review" title="Moderimi i vlerësimeve" description="Shqyrto vlerësimet dhe raportimet në pritje."
      to="/admin/reviews" action="Hap moderimin">
      {!queues ? <p>Duke ngarkuar…</p> : <>
        {queues.reviews.status === 'fulfilled'
          ? <p>{queues.reviews.value.length} vlerësime në pritje</p>
          : <p role="alert">Vlerësimet nuk u ngarkuan.</p>}
        {queues.reports.status === 'fulfilled'
          ? <p>{queues.reports.value.length} raportime në pritje</p>
          : <p role="alert">Raportimet nuk u ngarkuan.</p>}
      </>}
    </DashboardCard>
  )
}
