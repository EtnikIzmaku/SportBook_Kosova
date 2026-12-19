import FacilityApprovalDashboardCard from '../../features/facility/components/FacilityApprovalDashboardCard.jsx'
import UserRolesDashboardCard from '../../features/auth/components/UserRolesDashboardCard.jsx'
import ModerationDashboardCard from '../../features/review/components/ModerationDashboardCard.jsx'
import './AdminDashboard.css'

export default function AdminDashboard() {
  return (
    <main className="admin-dashboard">
      <header className="admin-dashboard-header">
        <p className="admin-dashboard-eyebrow">SportBook Kosova</p>
        <h1>Dashboard-i i Adminit</h1>
        <p>Menaxho miratimet, përdoruesit dhe moderimin nga një vend.</p>
      </header>
      <section className="admin-dashboard-grid" aria-label="Modulet e Adminit">
        <FacilityApprovalDashboardCard />
        <UserRolesDashboardCard />
        <ModerationDashboardCard />
      </section>
    </main>
  )
}
