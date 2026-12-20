import { useState } from 'react'
import { Link } from 'react-router'
import DashboardCard from '../../../shared/layouts/DashboardCard.jsx'

export default function FacilityDashboardCards({ facilities, courts, loading, error, courtsError }) {
  const [courtID, setCourtID] = useState('')
  const selectedCourtID = courts.some((court) => String(court.courtID) === courtID)
    ? courtID : String(courts[0]?.courtID ?? '')

  return (
    <>
      <DashboardCard icon="building" title="Objektet" description="Shiko objektet e regjistruara dhe statusin e tyre."
        to="/owner/facilities" action="Menaxho objektet">
        {error ? <p role="alert">{error}</p> : <p>{loading ? 'Duke ngarkuar…' : `${facilities.length} objekte`}</p>}
      </DashboardCard>
      <DashboardCard icon="court" title="Fushat" description="Shto fusha dhe ndrysho statusin e tyre."
        to="/owner/facilities" action="Zgjidh objektin">
        {error || courtsError ? <p role="alert">{error || courtsError}</p> : <p>{loading ? 'Duke ngarkuar…' : `${courts.length} fusha`}</p>}
      </DashboardCard>
      <DashboardCard id="owner-schedule" icon="calendar" title="Orari" description="Menaxho orarin e punës dhe mbylljet për çdo fushë.">
        {error || courtsError ? <p role="alert">{error || courtsError}</p> : loading ? <p>Duke ngarkuar…</p>
          : courts.length === 0 ? <p>Shto një fushë për të caktuar orarin.</p> : (
            <>
              <label className="owner-dashboard-select">
                Fusha
                <select value={selectedCourtID} onChange={(event) => setCourtID(event.target.value)}>
                  {courts.map((court) => <option key={court.courtID} value={court.courtID}>{court.name} · {court.facilityName}</option>)}
                </select>
              </label>
              <Link className="dashboard-link" to={`/owner/courts/${selectedCourtID}/schedule`}>Hap orarin <span aria-hidden="true">→</span></Link>
            </>
          )}
      </DashboardCard>
    </>
  )
}
