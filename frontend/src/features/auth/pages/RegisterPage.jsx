import AuthLayout from '../components/AuthLayout.jsx'
import PasswordInput from '../components/PasswordInput.jsx'
import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { useAuth } from '../context/AuthContext.jsx'

export default function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const submit = (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    register(Object.fromEntries(new FormData(e.target)))
      .then(() => {
        const from = location.state?.from
        navigate(from?.pathname || '/bookings', { replace: true, state: from?.state })
      })
      .catch((requestError) => setError(requestError.message))
      .finally(() => setLoading(false))
  }

  return (
    <AuthLayout title="Krijo llogari" text="Regjistrohu dhe rezervo fushat në gjithë Kosovën.">
      <form className="auth-form" onSubmit={submit}>
        <label>
          Emri dhe mbiemri
          <input name="fullName" autoComplete="name" maxLength={120} required />
        </label>
        <label>
          Email-i
          <input name="email" type="email" autoComplete="email" maxLength={320} required />
        </label>
        <label>
          <span>Telefoni <small>(opsional)</small></span>
          <input name="phone" type="tel" autoComplete="tel" maxLength={40} />
        </label>
        <label>
          <span>Fjalëkalimi <small>të paktën 8 karaktere</small></span>
          <PasswordInput autoComplete="new-password" minLength={8} maxLength={72} required />
        </label>
        {error && <p className="auth-error" role="alert">{error}</p>}
        <button className="button" type="submit" disabled={loading}>
          {loading ? 'Duke u regjistruar' : 'Regjistrohu'}
        </button>
      </form>
      <p className="auth-switch">
        Ke llogari? <Link to="/login" state={location.state}>Hyr</Link>
      </p>
    </AuthLayout>
  )
}
