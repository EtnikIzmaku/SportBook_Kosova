import '../../facility/pages/HomePage.css'
import './AuthLayout.css'
import stadium from '../../../assets/fadil-vokrri-stadium.webp'

export default function AuthLayout({ title, text, children }) {
  return (
    <div className="home auth">
      <img className="auth-photo" src={stadium} alt="" />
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
