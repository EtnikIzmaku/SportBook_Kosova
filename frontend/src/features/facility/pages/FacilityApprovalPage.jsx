import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { deactivateFacility, getFacilities, reviewFacility } from '../services/facilityService.js'
import './HomePage.css'
import './OwnerPage.css'

const tabs = [
  { status: 'PENDING', label: 'Në pritje', empty: 'Nuk ka objekte që presin miratim.' },
  { status: 'APPROVED', label: 'Të miratuara', empty: 'Nuk ka objekte të miratuara.' },
  { status: 'INACTIVE', label: 'Të çaktivizuara', empty: 'Nuk ka objekte të çaktivizuara.' },
  { status: 'REJECTED', label: 'Të refuzuara', empty: 'Nuk ka objekte të refuzuara.' },
]

export default function FacilityApprovalPage() {
  const [tab, setTab] = useState(tabs[0])
  const [data, setData] = useState({ status: null, list: [] })
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const loaded = data.status === tab.status

  useEffect(() => {
    let active = true
    getFacilities(tab.status)
      .then((list) => { if (active) setData({ status: tab.status, list }) })
      .catch((e) => { if (active) setError(e.message) })
    return () => { active = false }
  }, [tab])

  const openTab = (next) => {
    setTab(next)
    setError('')
    setNotice('')
  }

  const run = (request, facility, message) => {
    setError('')
    setNotice('')
    request
      .then(() => {
        setData({ status: tab.status, list: data.list.filter((f) => f.facilityID !== facility.facilityID) })
        setNotice(message)
      })
      .catch((err) => setError(err.message))
  }

  const approve = (f) => run(reviewFacility(f.facilityID, true), f, `Objekti „${f.name}" u miratua dhe tani shfaqet në kërkim.`)
  const reject = (f) => run(reviewFacility(f.facilityID, false), f, `Objekti „${f.name}" u refuzua.`)
  const deactivate = (f) => run(deactivateFacility(f.facilityID), f, `Objekti „${f.name}" u çaktivizua dhe nuk shfaqet më në kërkim.`)

  return (
    <div className="home">
      <main className="owner">
        <Link className="back-link" to="/admin/dashboard">Kthehu te dashboard-i</Link>
        <h1>Miratimi i objekteve</h1>
        <p className="owner-text">Mirato objektet e reja dhe menaxho ato që janë miratuar më parë.</p>
        <div className="status-tabs" role="group" aria-label="Statusi i objekteve">
          {tabs.map((t) => (
            <button key={t.status} type="button" aria-pressed={t.status === tab.status} onClick={() => openTab(t)}>
              {t.label}
            </button>
          ))}
        </div>
        {error && <p className="court-empty" role="alert">{error}</p>}
        {notice && <p className="court-empty" role="status">{notice}</p>}
        {!loaded && !error && <p className="owner-text">Duke ngarkuar objektet</p>}
        {loaded && data.list.length === 0 && <p className="court-empty">{tab.empty}</p>}
        {loaded && data.list.length > 0 && (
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
              {data.list.map((f) => (
                <tr key={f.facilityID}>
                  <th scope="row">{f.name}</th>
                  <td>{f.city}</td>
                  <td>{f.address}</td>
                  <td>{f.description || 'Pa përshkrim'}</td>
                  <td className="row-actions">
                    {tab.status === 'PENDING' && <>
                      <button className="button" type="button" onClick={() => approve(f)}>Mirato</button>
                      <button className="button-plain" type="button" onClick={() => reject(f)}>Refuzo</button>
                    </>}
                    {tab.status === 'APPROVED' && (
                      <button className="button-plain" type="button" onClick={() => deactivate(f)}>Çaktivizo</button>
                    )}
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
