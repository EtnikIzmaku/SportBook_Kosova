import { useState } from 'react'
import HomeHeader from '../components/HomeHeader.jsx'
import HeroSlider from '../components/HeroSlider.jsx'
import SearchBar from '../components/SearchBar.jsx'
import CourtList from '../components/CourtList.jsx'
import { getUserLocation, searchCourts } from '../services/courtService.js'
import './HomePage.css'

export default function HomePage() {
  const [courts, setCourts] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const search = async ({ city, sportID, latitude, longitude }) => {
    setLoading(true)
    setError('')
    try {
      const location = await getUserLocation({ latitude, longitude })
      setCourts(await searchCourts({ city, sportID, ...location }))
    } catch (e) {
      setCourts(null)
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="home">
      <HomeHeader />
      <main>
        <HeroSlider />
        <section id="search" className="home-search">
          <h2>Gjej fushën</h2>
          <p>Zgjidh qytetin dhe sportin për të parë fushat e lira.</p>
          <SearchBar onSearch={search} loading={loading} />
          {error && <p className="court-empty" role="alert">Kërkimi nuk u krye: {error}</p>}
          {courts && <CourtList courts={courts} />}
        </section>
      </main>
      <footer className="home-footer">
        <p>© 2026 SportBook Kosova</p>
      </footer>
    </div>
  )
}
