import Logo from './Logo.jsx'

const links = [
  { label: 'Kreu', href: '/' },
  { label: 'Fushat', href: '/facilities' },
  { label: 'Rezervimet', href: '/bookings' },
  { label: 'Vlerësimet', href: '/reviews' },
]

export default function HomeHeader() {
  return (
    <header className="home-bar">
      <Logo />
      <nav className="home-nav">
        {links.map((link) => (
          <a key={link.href} href={link.href} aria-current={link.href === '/' ? 'page' : undefined}>
            {link.label}
          </a>
        ))}
        <a className="profile" href="/login" aria-label="Hyr në llogari">
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <circle cx="12" cy="8" r="4" />
            <path d="M4 21c0-4.4 3.6-7 8-7s8 2.6 8 7" />
          </svg>
        </a>
      </nav>
    </header>
  )
}
