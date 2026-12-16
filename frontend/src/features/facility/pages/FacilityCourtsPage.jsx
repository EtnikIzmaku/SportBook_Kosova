import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import HomeHeader from '../components/HomeHeader.jsx'
import { getMyFacilities } from '../services/facilityService.js'
import { addCourt, changeCourtStatus, getFacilityCourts, getSports } from '../services/courtService.js'
import './HomePage.css'
import './PartnerPage.css'

const statusLabels = {
  AVAILABLE: 'E lirë për rezervim',
  MAINTENANCE: 'Në mirëmbajtje',
  CLOSED: 'E mbyllur',
}

export default function FacilityCourtsPage() {
  const { facilityID } = useParams()
  const [facility, setFacility] = useState(null)
  const [courts, setCourts] = useState(null)
  const [sports, setSports] = useState([])
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    Promise.all([getMyFacilities(), getFacilityCourts(facilityID), getSports()])
      .then(([facilities, courtList, sportList]) => {
        setFacility(facilities.find((f) => String(f.facilityID) === facilityID))
        setCourts(courtList)
        setSports(sportList)
      })
      .catch((e) => setError(e.message))
  }, [facilityID])

  const submit = (e) => {
    e.preventDefault()
    const form = e.target
    const data = Object.fromEntries(new FormData(form))
    setError('')
    setNotice('')
    setLoading(true)
    addCourt(facilityID, {
      ...data,
      sportID: Number(data.sportID),
      capacity: Number(data.capacity),
      isIndoor: data.isIndoor === 'on',
    })
      .then((court) => {
        setCourts([...courts, court])
        setNotice(`Fusha „${court.name}" u shtua.`)
        form.reset()
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }

  const updateStatus = (court, status) => {
    setError('')
    setNotice('')
    changeCourtStatus(court.courtID, status)
      .then(({ hasActiveBookings }) => {
        setCourts(courts.map((c) => (c.courtID === court.courtID ? { ...c, status } : c)))
        setNotice(hasActiveBookings
          ? `Statusi i fushës „${court.name}" u ndryshua. Kujdes: fusha ka rezervime aktive.`
          : `Statusi i fushës „${court.name}" u ndryshua.`)
      })
      .catch((err) => setError(err.message))
  }

  return (
    <div className="home">
      <HomeHeader />
      <main className="partner">
        <Link className="back-link" to="/partner/facilities">Kthehu te objektet e mia</Link>
        <h1>{facility?.name ?? 'Fushat e objektit'}</h1>
        <p className="partner-text">Fushat e këtij objekti dhe statusi i tyre për rezervim.</p>
        {error && <p className="court-empty" role="alert">{error}</p>}
        {notice && <p className="court-empty" role="status">{notice}</p>}
        {!courts && !error && <p className="partner-text">Duke ngarkuar fushat</p>}
        {courts?.length === 0 && <p className="court-empty">Ky objekt nuk ka ende fusha. Shto të parën më poshtë.</p>}
        {courts?.length > 0 && (
          <table className="partner-table">
            <thead>
              <tr>
                <th scope="col">Fusha</th>
                <th scope="col">Sporti</th>
                <th scope="col">Kapaciteti</th>
                <th scope="col">Sipërfaqja</th>
                <th scope="col">Ambienti</th>
                <th scope="col">Statusi</th>
                <td />
              </tr>
            </thead>
            <tbody>
              {courts.map((c) => (
                <tr key={c.courtID}>
                  <th scope="row">{c.name}</th>
                  <td>{c.sportName}</td>
                  <td>{c.capacity} lojtarë</td>
                  <td>{c.surfaceType || 'E pacaktuar'}</td>
                  <td>{c.isIndoor ? 'I mbyllur' : 'Në të hapur'}</td>
                  <td><Link to={`/partner/courts/${c.courtID}/schedule`}>Orari</Link></td>
                  <td>
                    <select
                      className="status-select"
                      value={c.status}
                      onChange={(e) => updateStatus(c, e.target.value)}
                      aria-label={`Statusi i fushës ${c.name}`}
                    >
                      {Object.entries(statusLabels).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
        <h2>Shto fushë</h2>
        <form className="partner-form" onSubmit={submit}>
          <label>
            Emri i fushës
            <input name="name" maxLength={255} required />
          </label>
          <label>
            Sporti
            <select name="sportID" required>
              {sports.map((s) => <option key={s.sportID} value={s.sportID}>{s.name}</option>)}
            </select>
          </label>
          <label>
            Kapaciteti (numri i lojtarëve)
            <input name="capacity" type="number" min={1} required />
          </label>
          <label>
            <span>Sipërfaqja <small>(p.sh. bar artificial, parket)</small></span>
            <input name="surfaceType" maxLength={255} />
          </label>
          <label className="check">
            <input name="isIndoor" type="checkbox" />
            Fushë e mbyllur (në sallë)
          </label>
          <button className="button" type="submit" disabled={loading}>
            {loading ? 'Duke shtuar' : 'Shto fushën'}
          </button>
        </form>
      </main>
      <footer className="home-footer">
        <p>© 2026 SportBook Kosova</p>
      </footer>
    </div>
  )
}
