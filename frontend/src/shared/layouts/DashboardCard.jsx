import { Link } from 'react-router'

export default function DashboardCard({ title, description, to, action, children }) {
  return (
    <article className="owner-dashboard-card">
      <h2>{title}</h2>
      <p>{description}</p>
      <div className="owner-dashboard-card-details">{children}</div>
      {to && <Link className="owner-dashboard-link" to={to}>{action} <span aria-hidden="true">→</span></Link>}
    </article>
  )
}
