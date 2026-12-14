import AuthLayout from '../components/AuthLayout.jsx'

export default function RegisterPage({ onSubmit, error, loading }) {
  const submit = (e) => {
    e.preventDefault()
    onSubmit?.(Object.fromEntries(new FormData(e.target)))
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
          <input name="password" type="password" autoComplete="new-password" minLength={8} maxLength={72} required />
        </label>
        {error && <p className="auth-error" role="alert">{error}</p>}
        <button className="button" type="submit" disabled={loading}>
          {loading ? 'Duke u regjistruar' : 'Regjistrohu'}
        </button>
      </form>
      <p className="auth-switch">
        Ke llogari? <a href="/login">Hyr</a>
      </p>
    </AuthLayout>
  )
}
