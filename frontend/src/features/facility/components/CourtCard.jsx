import { Link } from 'react-router'

export default function CourtCard({ court }) {
  return (
    <Link className="court-card" to={`/courts/${court.courtID}`}>
      <h3>{court.facilityName}</h3>
      <p className="court-name">{court.courtName}</p>
      <p className="court-address">{court.address}</p>
      <div className="court-facts">
        {court.currentPrice != null
          ? <p className="court-price"><span>nga </span>{court.currentPrice} €<span> / orë</span></p>
          : <p className="court-no-price">Pa çmim ende</p>}
        <div className="court-meta">
          <p>{court.distanceKm.toFixed(1)} km larg</p>
          <p>{court.avgRating != null ? `★ ${court.avgRating}` : 'Pa vlerësime'}</p>
        </div>
      </div>
    </Link>
  )
}
