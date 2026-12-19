import useOwnerFacilities from '../../features/facility/hooks/useOwnerFacilities.js'
import FacilityDashboardCards from '../../features/facility/components/FacilityDashboardCards.jsx'
import BookingDashboardCard from '../../features/booking/components/BookingDashboardCard.jsx'
import PriceDashboardCard from '../../features/payment/components/PriceDashboardCard.jsx'
import ReviewDashboardCard from '../../features/review/components/ReviewDashboardCard.jsx'
import './OwnerDashboard.css'

export default function OwnerDashboard() {
  const data = useOwnerFacilities()
  return (
    <main className="owner-dashboard">
      <header className="owner-dashboard-header">
        <p className="owner-dashboard-eyebrow">SportBook Kosova</p>
        <h1>Dashboard-i i Pronarit</h1>
        <p>Menaxho objektet, fushat dhe aktivitetin e tyre nga një vend.</p>
      </header>
      <section className="owner-dashboard-grid" aria-label="Modulet e Pronarit">
        <FacilityDashboardCards {...data} />
        <BookingDashboardCard />
        <PriceDashboardCard courts={data.courts} loading={data.loading} error={data.error || data.courtsError} />
        <ReviewDashboardCard facilities={data.facilities} loading={data.loading} error={data.error} />
      </section>
    </main>
  )
}
