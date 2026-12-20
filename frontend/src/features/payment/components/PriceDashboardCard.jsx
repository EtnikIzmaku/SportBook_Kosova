import { useEffect, useState } from 'react'
import DashboardCard from '../../../shared/layouts/DashboardCard.jsx'
import { getPriceRules } from '../services/priceRuleService.js'

export default function PriceDashboardCard({ courts, loading, error }) {
  const [result, setResult] = useState(null)
  useEffect(() => {
    let active = true
    if (!loading && !error) {
      Promise.all(courts.map((court) => getPriceRules(court.courtID)))
        .then((lists) => { if (active) setResult({ count: lists.flat().filter((rule) => rule.active).length }) })
        .catch(() => { if (active) setResult({ error: 'Rregullat nuk u ngarkuan.' }) })
    }
    return () => { active = false }
  }, [courts, loading, error])
  return (
    <DashboardCard icon="price" title="Rregullat e çmimeve" description="Krijo dhe menaxho çmimet sipas fushës dhe orarit."
      to="/owner/price-rules" action="Menaxho çmimet">
      {error || result?.error ? <p role="alert">{error || result.error}</p>
        : <p>{loading || !result ? 'Duke ngarkuar…' : `${result.count} rregulla aktive`}</p>}
    </DashboardCard>
  )
}
