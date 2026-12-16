import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import HomeHeader from '../components/HomeHeader.jsx'
import ScheduleList from '../components/ScheduleList.jsx'
import { days } from '../days.js'
import { addSchedule, getCourt, getSchedules, removeSchedule } from '../services/courtService.js'
import './HomePage.css'
import './FacilityDetailsPage.css'
import './PartnerPage.css'

const messages = {
  'The schedule overlaps an existing schedule of this court': 'Ky orar mbivendoset me një orar ekzistues të fushës.',
}

export default function CourtSchedulePage() {
  const { courtID } = useParams()
  const [court, setCourt] = useState(null)
  const [schedules, setSchedules] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    Promise.all([getCourt(courtID), getSchedules(courtID)])
      .then(([courtData, scheduleList]) => {
        setCourt(courtData)
        setSchedules(scheduleList)
      })
      .catch((e) => setError(e.message))
  }, [courtID])

  const save = (requests, message, form) => {
    setError('')
    setNotice('')
    setLoading(true)
    requests
      .reduce((chain, schedule) => chain.then((saved) => addSchedule(courtID, schedule).then((s) => [...saved, s])), Promise.resolve([]))
      .then((saved) => {
        setSchedules([...schedules, ...saved])
        setNotice(message)
        form.reset()
      })
      .catch((err) => getSchedules(courtID).then(setSchedules).finally(() => setError(messages[err.message] ?? err.message)))
      .finally(() => setLoading(false))
  }

  const remove = (schedule) => {
    setError('')
    setNotice('')
    removeSchedule(courtID, schedule.scheduleID)
      .then(() => {
        setSchedules(schedules.filter((s) => s.scheduleID !== schedule.scheduleID))
        setNotice(schedule.scheduleType === 'CLOSURE' ? 'Mbyllja u fshi.' : 'Orari u fshi.')
      })
      .catch((err) => setError(err.message))
  }

  const submitHours = (e) => {
    e.preventDefault()
    const { day, startTime, endTime } = Object.fromEntries(new FormData(e.target))
    const selected = day === 'ALL' ? Object.keys(days) : [day]
    save(
      selected.map((dayOfWeek) => ({ scheduleType: 'REGULAR', dayOfWeek, startTime, endTime })),
      'Orari i punës u ruajt.',
      e.target,
    )
  }

  const submitClosure = (e) => {
    e.preventDefault()
    const { validFrom, validTo, closureReason } = Object.fromEntries(new FormData(e.target))
    save(
      [{ scheduleType: 'CLOSURE', validFrom, validTo: validTo || validFrom, closureReason }],
      'Mbyllja u ruajt.',
      e.target,
    )
  }

  return (
    <div className="home">
      <HomeHeader />
      <main className="partner">
        {court && (
          <Link className="back-link" to={`/partner/facilities/${court.facilityID}/courts`}>
            Kthehu te fushat e objektit
          </Link>
        )}
        <h1>{court ? `Orari: ${court.name}` : 'Orari i fushës'}</h1>
        <p className="partner-text">Sportistët mund të rezervojnë vetëm brenda orarit të punës.</p>
        {error && <p className="court-empty" role="alert">{error}</p>}
        {notice && <p className="court-empty" role="status">{notice}</p>}
        {schedules && <ScheduleList schedules={schedules} onRemove={remove} />}
        <h2>Shto orar pune</h2>
        <form className="partner-form" onSubmit={submitHours}>
          <label>
            Dita
            <select name="day">
              <option value="ALL">Çdo ditë (E hënë – E diel)</option>
              {Object.entries(days).map(([value, label]) => (
                <option key={value} value={value}>{label}</option>
              ))}
            </select>
          </label>
          <div className="form-row">
            <label>
              Hapet
              <input name="startTime" type="time" required />
            </label>
            <label>
              Mbyllet
              <input name="endTime" type="time" required />
            </label>
          </div>
          <button className="button" type="submit" disabled={loading}>
            {loading ? 'Duke ruajtur' : 'Ruaj orarin'}
          </button>
        </form>
        <h2>Shto mbyllje</h2>
        <form className="partner-form" onSubmit={submitClosure}>
          <div className="form-row">
            <label>
              Nga data
              <input name="validFrom" type="date" required />
            </label>
            <label>
              <span>Deri më <small>(opsionale)</small></span>
              <input name="validTo" type="date" />
            </label>
          </div>
          <label>
            Arsyeja
            <input name="closureReason" maxLength={255} placeholder="p.sh. Punime në fushë" required />
          </label>
          <button className="button" type="submit" disabled={loading}>
            {loading ? 'Duke ruajtur' : 'Ruaj mbylljen'}
          </button>
        </form>
      </main>
      <footer className="home-footer">
        <p>© 2026 SportBook Kosova</p>
      </footer>
    </div>
  )
}
