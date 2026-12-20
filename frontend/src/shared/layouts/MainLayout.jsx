import { Link, NavLink, useLocation, useNavigate } from 'react-router'
import { useState } from 'react'
import { useAuth } from '../../features/auth/context/AuthContext.jsx'
import './MainLayout.css'

const roleLinks = {
  PLAYER: [
    { to: '/bookings', label: 'Rezervimet e mia' },
    { to: '/payments', label: 'Pagesat e mia' },
  ],
  OWNER: [
    { to: '/owner/dashboard', label: 'Dashboard' },
    { to: '/owner/facilities', label: 'Fushat e mia' },
    { to: '/owner/bookings', label: 'Rezervimet' },
    { to: '/owner/price-rules', label: 'Çmimet' },
    { to: '/owner/reviews', label: 'Vlerësimet' },
  ],
  ADMIN: [
    { to: '/admin/dashboard', label: 'Dashboard' },
    { to: '/admin/users', label: 'Përdoruesit' },
    { to: '/admin/facilities', label: 'Fushat' },
    { to: '/admin/reviews', label: 'Vlerësimet' },
  ],
}

export default function MainLayout({ children }) {
  const { user, logout } = useAuth()
  const [menuOpen, setMenuOpen] = useState(false)
  const navigate = useNavigate()
  const { pathname } = useLocation()
  const roles = Array.isArray(user?.roles) ? user.roles : []
  const onDashboard = pathname === '/owner/dashboard' || pathname === '/admin/dashboard'
  const links = onDashboard ? [] : [...new Map(roles.flatMap((role) => roleLinks[role] ?? []).map((link) => [link.to, link])).values()]
  const name = user?.fullName || [user?.firstName, user?.lastName].filter(Boolean).join(' ') || user?.name || user?.email || 'Përdorues'

  const handleLogout = () => {
    logout()
    setMenuOpen(false)
    navigate('/', { replace: true })
  }

  return (
    <div className="sb-layout">
      <header className={`sb-layout-header${menuOpen ? ' is-open' : ''}`}>
        <div className="sb-layout-bar">
          <Link className="sb-layout-brand" to="/" onClick={() => setMenuOpen(false)}>
            <span className="sb-brand-mark" aria-hidden="true">
              <svg viewBox="0 0 32 32" fill="none"><rect x="5" y="6" width="22" height="20" rx="3" /><path d="M16 6v20M5 12h4v8H5m22-8h-4v8h4" /><circle cx="16" cy="16" r="3.5" /></svg>
            </span>
            <span>SportBook <small>Kosova</small></span>
          </Link>
          <button className="sb-menu-toggle" type="button" aria-expanded={menuOpen} aria-controls="main-navigation"
            onClick={() => setMenuOpen((open) => !open)}>{menuOpen ? 'Mbyll' : 'Menu'}</button>
          <nav id="main-navigation" className="sb-layout-nav" aria-label="Navigimi kryesor" onClick={() => setMenuOpen(false)}>
            <NavLink to="/" end>Kreu</NavLink>
            {links.map(({ to, label }) => <NavLink key={to} to={to}>{label}</NavLink>)}
          </nav>
          <div className="sb-layout-account">
            {user ? <><span>{name}</span><button type="button" onClick={handleLogout}>Dil</button></> : <>
              <NavLink className="sb-login-link" to="/login" onClick={() => setMenuOpen(false)}>Hyr</NavLink>
              <NavLink className="sb-register-link" to="/register" onClick={() => setMenuOpen(false)}>Regjistrohu</NavLink>
            </>}
          </div>
        </div>
      </header>
      <div className="sb-layout-content">{children}</div>
      <footer className="sb-layout-footer">© {new Date().getFullYear()} SportBook Kosova</footer>
    </div>
  )
}
