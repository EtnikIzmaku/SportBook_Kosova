import useOwnerFacilities from '../../features/facility/hooks/useOwnerFacilities.js'
import FacilityDashboardCards from '../../features/facility/components/FacilityDashboardCards.jsx'
import BookingDashboardCard from '../../features/booking/components/BookingDashboardCard.jsx'
import PriceDashboardCard from '../../features/payment/components/PriceDashboardCard.jsx'
import ReviewDashboardCard from '../../features/review/components/ReviewDashboardCard.jsx'
import DashboardWorkspace from './DashboardWorkspace.jsx'

const navigation = [
  { label: 'Objektet dhe fushat', to: '/owner/facilities', icon: 'building' },
  { label: 'Orari', to: '#owner-schedule', icon: 'calendar', anchor: true },
  { label: 'Rezervimet', to: '/owner/bookings', icon: 'booking' },
  { label: 'Çmimet', to: '/owner/price-rules', icon: 'price' },
  { label: 'Vlerësimet', to: '/owner/reviews', icon: 'review' },
]

export default function OwnerDashboard() {
  const data = useOwnerFacilities()
  return (
    <DashboardWorkspace role="Owner" title="Dashboard-i i Pronarit" home="/owner/dashboard" navigation={navigation}
      description="Menaxho objektet, fushat dhe aktivitetin e tyre nga një vend.">
        <FacilityDashboardCards {...data} />
        <BookingDashboardCard />
        <PriceDashboardCard courts={data.courts} loading={data.loading} error={data.error || data.courtsError} />
        <ReviewDashboardCard facilities={data.facilities} loading={data.loading} error={data.error} />
    </DashboardWorkspace>
  )
}
