import Logo from '../../facility/components/Logo.jsx'
import '../../facility/pages/HomePage.css'
import './AuthLayout.css'

const stadium = 'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f6/Fadil_Vokrri_Stadium_2024.jpg/1920px-Fadil_Vokrri_Stadium_2024.jpg'

export default function AuthLayout({ title, text, children }) {
  return (
    <div className="home auth">
      <img className="auth-photo" src={stadium} alt="" />
      <header className="auth-bar">
        <Logo />
      </header>
      <main className="auth-main">
        <section className="auth-panel">
          <h1>{title}</h1>
          <p className="auth-text">{text}</p>
          {children}
        </section>
      </main>
    </div>
  )
}
