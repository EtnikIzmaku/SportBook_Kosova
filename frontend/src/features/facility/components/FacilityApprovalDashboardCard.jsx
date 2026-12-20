import { useEffect, useState } from 'react'
import DashboardCard from '../../../shared/layouts/DashboardCard.jsx'
import { getPendingFacilities } from '../services/facilityService.js'

export default function FacilityApprovalDashboardCard() {
  const [result, setResult] = useState(null)
  useEffect(() => {
    let active = true
    getPendingFacilities()
      .then((items) => { if (active) setResult({ count: items.length }) })
      .catch((error) => { if (active) setResult({ error: error.message }) })
    return () => { active = false }
  }, [])
  return (
    <DashboardCard icon="approval" title="Miratimi i objekteve" description="Shqyrto objektet e reja dhe vendos për miratimin e tyre."
      to="/admin/facilities" action="Shqyrto objektet">
      {result?.error ? <p role="alert">{result.error}</p> : <p>{result ? `${result.count} në pritje` : 'Duke ngarkuar…'}</p>}
    </DashboardCard>
  )
}
