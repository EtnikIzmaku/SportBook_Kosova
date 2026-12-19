import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { getPendingFacilities, reviewFacility } from '../services/facilityService.js'
import './HomePage.css'
import './OwnerPage.css'

export default function FacilityApprovalPage() {
  const [facilities, setFacilities] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  useEffect(() => {
    getPendingFacilities()
      .then(setFacilities)
      .catch((e) => setError(e.message))
  }, [])

  const decide = (facility, approved) => {
    setError('')
    setNotice('')
    reviewFacility(facility.facilityID, approved)
      .then(() => {
        setFacilities(facilities.filter((f) => f.facilityID !== facility.facilityID))
        setNotice(approved
          ? `Objekti „${facility.name}" u miratua dhe tani shfaqet në kërkim.`
          : `Objekti „${facility.name}" u refuzua.`)
      })
      .catch((err) => setError(err.message))
  }

  return (
    <div className="home">
      <main className="owner">
        <Link className="back-link" to="/admin/dashboard">Kthehu te dashboard-i</Link>
        <h1>Miratimi i objekteve</h1>
        <p className="owner-text">Objektet e reja shfaqen në kërkim vetëm pasi t'i miratosh.</p>
        {error && <p className="court-empty" role="alert">{error}</p>}
        {notice && <p className="court-empty" role="status">{notice}</p>}
        {!facilities && !error && <p className="owner-text">Duke ngarkuar objektet</p>}
        {facilities?.length === 0 && <p className="court-empty">Nuk ka objekte që presin miratim.</p>}
        {facilities?.length > 0 && (
          <table className="owner-table">
            <thead>
              <tr>
                <th scope="col">Objekti</th>
                <th scope="col">Qyteti</th>
                <th scope="col">Adresa</th>
                <th scope="col">Përshkrimi</th>
                <td />
              </tr>
            </thead>
            <tbody>
              {facilities.map((f) => (
                <tr key={f.facilityID}>
                  <th scope="row">{f.name}</th>
                  <td>{f.city}</td>
                  <td>{f.address}</td>
                  <td>{f.description || 'Pa përshkrim'}</td>
                  <td className="row-actions">
                    <button className="button" type="button" onClick={() => decide(f, true)}>Mirato</button>
                    <button className="button-plain" type="button" onClick={() => decide(f, false)}>Refuzo</button>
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
