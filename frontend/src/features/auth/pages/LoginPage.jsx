import AuthLayout from '../components/AuthLayout.jsx'

export default function LoginPage({ onSubmit, error, loading }) {
  const submit = (e) => {
    e.preventDefault()
    onSubmit?.(Object.fromEntries(new FormData(e.target)))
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
          <input name="password" type="password" autoComplete="current-password" required />
        </label>
        {error && <p className="auth-error" role="alert">{error}</p>}
        <button className="button" type="submit" disabled={loading}>
          {loading ? 'Duke hyrë' : 'Hyr'}
        </button>
      </form>
      <p className="auth-switch">
        Nuk ke llogari? <a href="/register">Regjistrohu</a>
      </p>
    </AuthLayout>
  )
}
