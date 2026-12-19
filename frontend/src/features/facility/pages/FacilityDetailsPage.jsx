import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router'
import ScheduleList from '../components/ScheduleList.jsx'
import FacilityReviews from '../../review/components/FacilityReviews.jsx'
import AvailabilityCalendar from '../../booking/components/AvailabilityCalendar.jsx'
import BookingForm from '../../booking/components/BookingForm.jsx'
import { getCourt, getSchedules } from '../services/courtService.js'
import './HomePage.css'
import './FacilityDetailsPage.css'

const statusLabels = {
  AVAILABLE: 'E lirë për rezervim',
  MAINTENANCE: 'Në mirëmbajtje',
  CLOSED: 'E mbyllur',
}

export default function FacilityDetailsPage({ courtID }) {
  return <CourtDetailsContent key={courtID} courtID={courtID} />
}

function CourtDetailsContent({ courtID }) {
  const location = useLocation()
  const [court, setCourt] = useState(null)
  const [schedules, setSchedules] = useState([])
  const [selectedSlot, setSelectedSlot] = useState(location.state?.selectedSlot ?? null)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([getCourt(courtID), getSchedules(courtID)])
      .then(([courtData, scheduleData]) => {
        setCourt(courtData)
        setSchedules(scheduleData)
      })
      .catch((e) => setError(e.message))
  }, [courtID])

  return (
    <div className="home">
      <main className="details">
        <Link className="details-back" to="/#search">Kthehu te kërkimi</Link>
        {error && <p className="court-empty" role="alert">Fusha nuk u hap: {error}</p>}
        {!court && !error && <p className="details-note">Duke ngarkuar fushën</p>}
        {court && (
          <>
            <h1>{court.name}</h1>
            <p className="details-facility">{court.facilityName}</p>
            <dl className="details-facts">
              <div><dt>Sporti</dt><dd>{court.sportName}</dd></div>
              <div><dt>Kapaciteti</dt><dd>{court.capacity} lojtarë</dd></div>
              <div><dt>Sipërfaqja</dt><dd>{court.surfaceType || 'E pacaktuar'}</dd></div>
              <div><dt>Ambienti</dt><dd>{court.isIndoor ? 'I mbyllur' : 'Në të hapur'}</dd></div>
              <div><dt>Statusi</dt><dd>{statusLabels[court.status]}</dd></div>
            </dl>
            <AvailabilityCalendar courtID={courtID} initialSlot={selectedSlot} onSelectSlot={setSelectedSlot} />
            {selectedSlot && (
              <p className="details-note" role="status">
                Dritarja e lirë e zgjedhur: {selectedSlot.startDateTime.slice(11, 16)}–
                {selectedSlot.endDateTime.slice(11, 16)}.
              </p>
            )}
            {selectedSlot && (
              <BookingForm
                key={`${selectedSlot.startDateTime}-${selectedSlot.endDateTime}`}
                courtID={courtID}
                courtName={court.name}
                slot={selectedSlot}
              />
            )}
            <h2>Orari i punës</h2>
            <ScheduleList schedules={schedules} />
            <FacilityReviews facilityID={court.facilityID} />
          </>
        )}
      </main>
    </div>
  )
}
