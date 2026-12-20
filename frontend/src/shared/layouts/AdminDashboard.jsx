import FacilityApprovalDashboardCard from '../../features/facility/components/FacilityApprovalDashboardCard.jsx'
import UserRolesDashboardCard from '../../features/auth/components/UserRolesDashboardCard.jsx'
import ModerationDashboardCard from '../../features/review/components/ModerationDashboardCard.jsx'
import DashboardWorkspace from './DashboardWorkspace.jsx'

const navigation = [
  { label: 'Miratimi i objekteve', to: '/admin/facilities', icon: 'approval' },
  { label: 'Përdoruesit', to: '/admin/users', icon: 'users' },
  { label: 'Moderimi', to: '/admin/reviews', icon: 'review' },
]

export default function AdminDashboard() {
  return (
    <DashboardWorkspace role="Admin" title="Dashboard-i i Adminit" home="/admin/dashboard" navigation={navigation}
      description="Menaxho miratimet, përdoruesit dhe moderimin nga një vend.">
        <FacilityApprovalDashboardCard />
        <UserRolesDashboardCard />
        <ModerationDashboardCard />
    </DashboardWorkspace>
  )
}
