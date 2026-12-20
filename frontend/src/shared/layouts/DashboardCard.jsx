import { Link } from 'react-router'
import DashboardIcon from './DashboardIcon.jsx'
import './DashboardCard.css'

export default function DashboardCard({ title, description, to, action, icon, id, children }) {
  return (
    <article className="dashboard-card" id={id}>
      <div className="dashboard-card-heading">
        <span className="dashboard-card-icon"><DashboardIcon name={icon} /></span>
        <h3>{title}</h3>
      </div>
      <p>{description}</p>
      {children && <div className="dashboard-card-details">{children}</div>}
      {to && <Link className="dashboard-link" to={to}>{action} <span aria-hidden="true">→</span></Link>}
    </article>
  )
}
