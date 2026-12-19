import { Link } from 'react-router'
import './DashboardCard.css'

export default function DashboardCard({ title, description, to, action, children }) {
  return (
    <article className="dashboard-card">
      <h2>{title}</h2>
      <p>{description}</p>
      <div className="dashboard-card-details">{children}</div>
      {to && <Link className="dashboard-link" to={to}>{action} <span aria-hidden="true">→</span></Link>}
    </article>
  )
}
