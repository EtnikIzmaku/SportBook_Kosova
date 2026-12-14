import CourtCard from './CourtCard.jsx'

export default function CourtList({ courts }) {
  if (courts.length === 0) {
    return <p className="court-empty">Nuk u gjet asnjë fushë. Provo një qytet ose sport tjetër.</p>
  }

  return (
    <div className="court-list">
      {courts.map((court) => <CourtCard key={court.courtID} court={court} />)}
    </div>
  )
}
