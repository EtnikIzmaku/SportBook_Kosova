import AuthLayout from '../components/AuthLayout.jsx'
import PasswordInput from '../components/PasswordInput.jsx'
import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { useAuth } from '../context/AuthContext.jsx'

function homeForRole(roles = []) {
  if (roles.includes('ADMIN')) return '/admin/reviews'
  if (roles.includes('OWNER')) return '/partner/facilities'
  return '/bookings'
}

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const submit = (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    login(Object.fromEntries(new FormData(e.target)))
      .then((user) => {
        const from = location.state?.from
        navigate(from?.pathname || homeForRole(user.roles), { replace: true, state: from?.state })
      })
      .catch((requestError) => setError(requestError.message))
      .finally(() => setLoading(false))
  }

  return (
    <AuthLayout title="Hyr në llogari" text="Rezervo fushën tënde në pak hapa.">
      <form className="auth-form" onSubmit={submit}>
        <label>
          Email-i
          <input name="email" type="email" autoComplete="email" maxLength={320} required />
        </label>
        <label>
          Fjalëkalimi
          <PasswordInput autoComplete="current-password" required />
        </label>
        {error && <p className="auth-error" role="alert">{error}</p>}
        <button className="button" type="submit" disabled={loading}>
          {loading ? 'Duke hyrë' : 'Hyr'}
        </button>
      </form>
      <p className="auth-switch">
        Nuk ke llogari? <Link to="/register" state={location.state}>Regjistrohu</Link>
      </p>
    </AuthLayout>
  )
}
