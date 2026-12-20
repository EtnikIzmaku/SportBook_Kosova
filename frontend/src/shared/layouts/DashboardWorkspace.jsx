import { Link, NavLink } from 'react-router'
import DashboardIcon from './DashboardIcon.jsx'
import './DashboardWorkspace.css'

const months = ['janar', 'shkurt', 'mars', 'prill', 'maj', 'qershor', 'korrik', 'gusht', 'shtator', 'tetor', 'nëntor', 'dhjetor']

export default function DashboardWorkspace({ role, title, description, home, navigation, children }) {
  const date = new Date()
  const today = `${date.getDate()} ${months[date.getMonth()]} ${date.getFullYear()}`
  const dateTime = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
  return (
    <main className="workspace-dashboard">
      <aside className="workspace-sidebar">
        <div className="workspace-sidebar-title">
          <span className="workspace-role-icon"><DashboardIcon name="overview" /></span>
          <div><strong>{role}</strong><small>Hapësira e punës</small></div>
        </div>
        <nav className="workspace-nav" aria-label={`Navigimi i ${role}`}>
          <NavLink to={home} end><DashboardIcon name="overview" size={19} /> Përmbledhje</NavLink>
          {navigation.map(({ label, to, icon, anchor }) => anchor
            ? <a key={label} href={to}><DashboardIcon name={icon} size={19} /> {label}</a>
            : <NavLink key={label} to={to}><DashboardIcon name={icon} size={19} /> {label}</NavLink>)}
        </nav>
        <Link className="workspace-back" to="/">← Kthehu te kreu</Link>
      </aside>
      <div className="workspace-content">
        <header className="workspace-heading">
          <div className="workspace-pitch" aria-hidden="true">
            <svg viewBox="0 0 320 180" fill="none"><rect x="5" y="5" width="310" height="170" rx="10"/><path d="M160 5v170M5 43h48v94H5m310-94h-48v94h48"/><circle cx="160" cy="90" r="30"/></svg>
          </div>
          <div className="workspace-heading-content">
            <p className="workspace-eyebrow"><span /> {role} · SportBook Kosova</p>
            <h1>{title}</h1>
            <p>{description}</p>
          </div>
          <time className="workspace-date" dateTime={dateTime}>{today}</time>
        </header>
        <section className="workspace-modules" aria-labelledby="workspace-modules-title">
          <div className="workspace-section-heading">
            <div><h2 id="workspace-modules-title">Modulet e menaxhimit</h2><p>Zgjidh një modul për të vazhduar.</p></div>
          </div>
          <div className={`workspace-card-grid${role === 'Admin' ? ' workspace-card-grid--admin' : ''}`}>{children}</div>
        </section>
      </div>
    </main>
  )
}
