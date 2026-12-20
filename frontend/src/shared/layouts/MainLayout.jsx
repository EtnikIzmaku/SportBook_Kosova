import { NavLink, useNavigate } from 'react-router'
import { useState } from 'react'
import { useAuth } from '../../features/auth/context/AuthContext.jsx'
import Logo from '../../features/facility/components/Logo.jsx'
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
  const roles = Array.isArray(user?.roles) ? user.roles : []
  const links = [...new Map(roles.flatMap((role) => roleLinks[role] ?? []).map((link) => [link.to, link])).values()]
  const name = user?.fullName || [user?.firstName, user?.lastName].filter(Boolean).join(' ') || user?.name || user?.email || 'Përdorues'

  const goHome = () => {
    setMenuOpen(false)
    window.scrollTo(0, 0)
  }

  const handleLogout = () => {
    logout()
    setMenuOpen(false)
    navigate('/', { replace: true })
  }

  return (
    <div className="sb-layout">
      <header className={`sb-layout-header${menuOpen ? ' is-open' : ''}`}>
        <div className="sb-layout-bar">
          <Logo onClick={goHome} />
          <button className="sb-menu-toggle" type="button" aria-expanded={menuOpen} aria-controls="main-navigation"
            onClick={() => setMenuOpen((open) => !open)}>{menuOpen ? 'Mbyll' : 'Menu'}</button>
          <nav id="main-navigation" className="sb-layout-nav" aria-label="Navigimi kryesor" onClick={() => setMenuOpen(false)}>
            <NavLink to="/" end onClick={goHome}>Kreu</NavLink>
            {user ? links.map(({ to, label }) => <NavLink key={to} to={to}>{label}</NavLink>) : <a href="/#search">Kërko fushë</a>}
          </nav>
          <div className="sb-layout-account">
            {user ? <><span className="sb-user-name" title={name}>{name}</span><button type="button" onClick={handleLogout}>Dil</button></> : <>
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
