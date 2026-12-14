import HomeHeader from '../components/HomeHeader.jsx'
import HeroSlider from '../components/HeroSlider.jsx'
import SearchBar from '../components/SearchBar.jsx'
import './HomePage.css'

export default function HomePage() {
  return (
    <div className="home">
      <HomeHeader />
      <main>
        <HeroSlider />
        <section id="search" className="home-search">
          <h2>Gjej fushën</h2>
          <p>Zgjidh qytetin dhe sportin për të parë fushat e lira.</p>
          <SearchBar />
        </section>
      </main>
      <footer className="home-footer">
        <p>© 2026 SportBook Kosova</p>
      </footer>
    </div>
  )
}
