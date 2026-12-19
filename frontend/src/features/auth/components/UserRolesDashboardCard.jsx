import DashboardCard from '../../../shared/layouts/DashboardCard.jsx'

export default function UserRolesDashboardCard() {
  return (
    <DashboardCard title="Rolet e përdoruesve" description="Hap listën e përdoruesve për të menaxhuar rolet e tyre."
      to="/admin/users" action="Menaxho përdoruesit" />
  )
}
