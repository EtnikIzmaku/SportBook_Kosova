import { useEffect, useRef, useState } from 'react'
import { getAvailableSlots } from '../services/bookingService.js'
import './AvailabilityCalendar.css'

function localDateValue() {
  const today = new Date()
  const year = today.getFullYear()
  const month = String(today.getMonth() + 1).padStart(2, '0')
  const day = String(today.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function formatTime(dateTime) {
  return dateTime?.slice(11, 16) ?? ''
}

export default function AvailabilityCalendar({ courtID, initialSlot = null, onSelectSlot }) {
  const today = localDateValue()
  const [date, setDate] = useState(initialSlot?.startDateTime?.slice(0, 10) || today)
  const requestKey = `${courtID}:${date}`
  const [availability, setAvailability] = useState({ requestKey: null, slots: [], error: '' })
  const [selectedSlot, setSelectedSlot] = useState(initialSlot)
  const restoredSlot = useRef(initialSlot)

  useEffect(() => {
    const controller = new AbortController()
    getAvailableSlots(courtID, date, { signal: controller.signal })
      .then((availableSlots) => {
        const slots = Array.isArray(availableSlots) ? availableSlots : []
        setAvailability({ requestKey, slots, error: '' })
        const previous = restoredSlot.current
        restoredSlot.current = null
        if (previous && !slots.some((slot) => slot.startDateTime === previous.startDateTime
          && slot.endDateTime === previous.endDateTime)) {
          setSelectedSlot(null)
          onSelectSlot?.(null)
        }
      })
      .catch((requestError) => {
        if (requestError.name !== 'AbortError') {
          setAvailability({ requestKey, slots: [], error: requestError.message })
          if (restoredSlot.current) {
            restoredSlot.current = null
            setSelectedSlot(null)
            onSelectSlot?.(null)
          }
        }
      })

    return () => controller.abort()
  }, [courtID, date, requestKey, onSelectSlot])

  const loading = availability.requestKey !== requestKey
  const slots = loading ? [] : availability.slots
  const error = loading ? '' : availability.error

  const changeDate = (event) => {
    setDate(event.target.value)
    setSelectedSlot(null)
    onSelectSlot?.(null)
  }

  const selectSlot = (slot) => {
    setSelectedSlot(slot)
    onSelectSlot?.(slot)
  }

  return (
    <section className="availability-calendar" aria-labelledby="availability-title">
      <h2 id="availability-title">Terminet e lira</h2>
      <label className="availability-date-label" htmlFor="availability-date">
        Zgjedh datën
      </label>
      <input
        id="availability-date"
        className="availability-date"
        type="date"
        value={date}
        min={today}
        onChange={changeDate}
      />

      <p className="availability-legend">
        Intervalet e paraqitura janë të lira. Kohët që mungojnë nuk mund të rezervohen atë ditë.
      </p>

      {loading && <p role="status">Duke kërkuar terminet…</p>}
      {error && <p className="availability-error" role="alert">Terminet nuk u ngarkuan: {error}</p>}
      {!loading && !error && slots.length === 0 && (
        <p className="availability-empty">Nuk ka intervale të lira për këtë datë.</p>
      )}

      {!loading && !error && slots.length > 0 && (
        <ul className="availability-slots" aria-label="Intervalet e lira">
          {slots.map((slot) => {
            const isSelected = selectedSlot?.startDateTime === slot.startDateTime
              && selectedSlot?.endDateTime === slot.endDateTime
            return (
              <li key={`${slot.startDateTime}-${slot.endDateTime}`}>
                <button
                  className={`availability-slot${isSelected ? ' is-selected' : ''}`}
                  type="button"
                  aria-pressed={isSelected}
                  onClick={() => selectSlot(slot)}
                >
                  <span>{formatTime(slot.startDateTime)}–{formatTime(slot.endDateTime)}</span>
                  <span className="availability-slot-status">E lirë</span>
                </button>
              </li>
            )
          })}
        </ul>
      )}

    </section>
  )
}
