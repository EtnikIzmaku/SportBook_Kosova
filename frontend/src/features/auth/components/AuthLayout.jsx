import '../../facility/pages/HomePage.css'
import './AuthLayout.css'
import pitch from '../../../assets/football-pitch-night.jpg'

export default function AuthLayout({ title, text, children }) {
  return (
    <div className="home auth">
      <img className="auth-photo" src={pitch} alt="" />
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
