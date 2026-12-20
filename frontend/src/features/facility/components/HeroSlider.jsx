import { useState } from 'react'
import football from '../../../assets/football-stadium.jpg'
import basketball from '../../../assets/basketball-hero.jpg'
import tennis from '../../../assets/tennis-court.jpg'

const slides = [
  { sport: 'Futboll', image: football },
  { sport: 'Basketboll', image: basketball },
  { sport: 'Tenis', image: tennis },
]

export default function HeroSlider() {
  const [current, setCurrent] = useState(0)

  return (
    <section className="slider" aria-label="Sportet në SportBook Kosova">
      {slides.map((slide, index) => (
        <div key={slide.sport} className={index === current ? 'slide active' : 'slide'} data-sport={slide.sport} aria-hidden="true">
          <img src={slide.image} alt="" fetchPriority={index === 0 ? 'high' : 'auto'} />
        </div>
      ))}
      <div className="slide-text">
        <p className="slide-sport">SportBook Kosova</p>
        <h1>Gjej fushën tënde.</h1>
        <p>Rezervo fusha sportive në Kosovë, në kohën që të përshtatet.</p>
        <a className="button" href="#search">Eksploro fushat <span aria-hidden="true">→</span></a>
      </div>
      <div className="slider-dots" aria-label="Zgjidh fotografinë e sportit">
        {slides.map((slide, index) => (
          <button key={slide.sport} type="button" className={index === current ? 'active' : ''}
            aria-pressed={index === current} onClick={() => setCurrent(index)}>
            {slide.sport}
          </button>
        ))}
      </div>
    </section>
  )
}
