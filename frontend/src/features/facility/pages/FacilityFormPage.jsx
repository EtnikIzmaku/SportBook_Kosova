import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import HomeHeader from '../components/HomeHeader.jsx'
import { cities } from '../cities.js'
import { getMyFacilities, saveFacility } from '../services/facilityService.js'
import './HomePage.css'
import './PartnerPage.css'

export default function FacilityFormPage() {
  const { facilityID } = useParams()
  const navigate = useNavigate()
  const [facility, setFacility] = useState(facilityID ? null : {})
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (!facilityID) return
    getMyFacilities()
      .then((list) => {
        const found = list.find((f) => String(f.facilityID) === facilityID)
        if (found) setFacility(found)
        else setError('Objekti nuk u gjet te objektet e tua.')
      })
      .catch((e) => setError(e.message))
  }, [facilityID])

  const submit = (e) => {
    e.preventDefault()
    const data = Object.fromEntries(new FormData(e.target))
    setError('')
    setLoading(true)
    saveFacility(facilityID, { ...data, ...cities[data.city] })
      .then(() => navigate('/partner/facilities'))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }

  return (
    <div className="home">
      <HomeHeader />
      <main className="partner">
        <Link className="back-link" to="/partner/facilities">Kthehu te objektet e mia</Link>
        <h1>{facilityID ? 'Ndrysho objektin' : 'Shto objekt'}</h1>
        <p className="partner-text">
          {facilityID
            ? 'Ndryshimet ruhen menjëherë te objekti yt.'
            : 'Objekti i ri shfaqet në kërkim pasi ta miratojë administratori.'}
        </p>
        {!facility && !error && <p className="partner-text">Duke ngarkuar objektin</p>}
        {facility && (
          <form className="partner-form" onSubmit={submit}>
            <label>
              Emri i objektit
              <input name="name" defaultValue={facility.name} maxLength={255} required />
            </label>
            <label>
              Qyteti
              <select name="city" defaultValue={facility.city ?? 'Prishtinë'}>
                {Object.keys(cities).map((city) => <option key={city}>{city}</option>)}
              </select>
            </label>
            <label>
              Adresa
              <input name="address" defaultValue={facility.address} maxLength={255} required />
            </label>
            <label>
              <span>Përshkrimi <small>(opsional)</small></span>
              <textarea name="description" defaultValue={facility.description ?? ''} rows={4} maxLength={255} />
            </label>
            {error && <p className="court-empty" role="alert">{error}</p>}
            <button className="button" type="submit" disabled={loading}>
              {loading ? 'Duke ruajtur' : facilityID ? 'Ruaj ndryshimet' : 'Shto objektin'}
            </button>
          </form>
        )}
        {!facility && error && <p className="court-empty" role="alert">{error}</p>}
      </main>
      <footer className="home-footer">
        <p>© 2026 SportBook Kosova</p>
      </footer>
    </div>
  )
}
