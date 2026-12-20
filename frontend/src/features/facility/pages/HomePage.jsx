import { useEffect, useState } from 'react'
import { useLocation } from 'react-router'
import HeroSlider from '../components/HeroSlider.jsx'
import SearchBar from '../components/SearchBar.jsx'
import CourtList from '../components/CourtList.jsx'
import { getUserLocation, searchCourts } from '../services/courtService.js'
import './HomePage.css'

export default function HomePage() {
  const { hash } = useLocation()
  const [courts, setCourts] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (hash === '#search') document.getElementById('search')?.scrollIntoView()
  }, [hash])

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
      <main>
        <HeroSlider />
        <section id="search" className="home-search">
          <h2>Kërko një fushë</h2>
          <p>Zgjidh qytetin dhe sportin për të parë fushat e lira.</p>
          <SearchBar onSearch={search} loading={loading} />
          {error && <p className="court-empty" role="alert">Kërkimi nuk u krye: {error}</p>}
          {courts && <>
            <p className="search-result-count" role="status">{courts.length} rezultate</p>
            <CourtList courts={courts} />
          </>}
        </section>
      </main>
    </div>
  )
}
