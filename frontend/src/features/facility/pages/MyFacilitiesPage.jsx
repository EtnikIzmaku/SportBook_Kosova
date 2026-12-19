import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { getMyFacilities } from '../services/facilityService.js'
import './HomePage.css'
import './OwnerPage.css'

const statusLabels = {
  PENDING: 'Në pritje të miratimit',
  APPROVED: 'I miratuar',
  REJECTED: 'I refuzuar',
  INACTIVE: 'Joaktiv',
}

export default function MyFacilitiesPage() {
  const [facilities, setFacilities] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    getMyFacilities()
      .then(setFacilities)
      .catch((e) => setError(e.message))
  }, [])

  return (
    <div className="home">
      <main className="owner">
        <Link className="back-link" to="/owner/dashboard">Kthehu te dashboard-i</Link>
        <div className="owner-head">
          <h1>Objektet e mia</h1>
          <Link className="button" to="/owner/facilities/new">Shto objekt</Link>
        </div>
        <p className="owner-text">Objektet që ke regjistruar dhe statusi i miratimit të tyre.</p>
        {error && <p className="court-empty" role="alert">Objektet nuk u hapën: {error}</p>}
        {!facilities && !error && <p className="owner-text">Duke ngarkuar objektet</p>}
        {facilities?.length === 0 && <p className="court-empty">Nuk ke ende asnjë objekt të regjistruar.</p>}
        {facilities?.length > 0 && (
          <table className="owner-table">
            <thead>
              <tr>
                <th scope="col">Objekti</th>
                <th scope="col">Qyteti</th>
                <th scope="col">Adresa</th>
                <th scope="col">Nota</th>
                <th scope="col">Statusi</th>
                <td />
              </tr>
            </thead>
            <tbody>
              {facilities.map((f) => (
                <tr key={f.facilityID}>
                  <th scope="row">{f.name}</th>
                  <td>{f.city}</td>
                  <td>{f.address}</td>
                  <td>{f.avgRating != null ? `★ ${f.avgRating}` : 'Pa vlerësime'}</td>
                  <td><span className={`status status-${f.status.toLowerCase()}`}>{statusLabels[f.status]}</span></td>
                  <td className="row-links">
                    <Link to={`/owner/facilities/${f.facilityID}/courts`}>Fushat</Link>
                    <Link to={`/owner/facilities/${f.facilityID}/edit`}>Ndrysho</Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </main>
    </div>
  )
}
