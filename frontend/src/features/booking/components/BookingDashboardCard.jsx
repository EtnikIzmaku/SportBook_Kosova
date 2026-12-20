import { useEffect, useState } from 'react'
import DashboardCard from '../../../shared/layouts/DashboardCard.jsx'
import { getOwnerBookings } from '../services/bookingService.js'

export default function BookingDashboardCard() {
  const [result, setResult] = useState({ loading: true, bookings: [], error: '' })
  useEffect(() => {
    const controller = new AbortController()
    getOwnerBookings({ signal: controller.signal })
      .then((bookings) => { if (!controller.signal.aborted) setResult({ loading: false, bookings, error: '' }) })
      .catch((error) => { if (!controller.signal.aborted) setResult({ loading: false, bookings: [], error: error.message }) })
    return () => controller.abort()
  }, [])
  return (
    <DashboardCard icon="booking" title="Rezervimet" description="Shiko rezervimet e fushave dhe filtroji sipas datës."
      to="/owner/bookings" action="Shiko rezervimet">
      {result.error ? <p role="alert">{result.error}</p> : <p>{result.loading ? 'Duke ngarkuar…' : `${result.bookings.length} rezervime`}</p>}
    </DashboardCard>
  )
}
