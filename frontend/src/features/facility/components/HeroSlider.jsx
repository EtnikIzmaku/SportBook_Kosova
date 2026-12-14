import { useEffect, useState } from 'react'

const wiki = (path) => `https://upload.wikimedia.org/wikipedia/commons/thumb/${path}/1920px-${path.split('/').pop()}`

const slides = [
  {
    sport: 'Futboll',
    title: 'Fusha futbolli në gjithë Kosovën',
    text: 'Gjej fushën e lirë dhe rezervo orën që të përshtatet.',
    img: wiki('1/17/Goal_on_the_move_%285772132849%29.jpg'),
    alt: 'Portë futbolli në një fushë me bar',
  },
  {
    sport: 'Basketboll',
    title: 'Salla basketbolli, një klik larg',
    text: 'Shiko oraret e lira të sallave në qytetin tënd.',
    img: 'https://images.unsplash.com/photo-1546519638-68e109498ffc?w=1920&q=70',
    alt: 'Lojtar basketbolli në sallë',
  },
  {
    sport: 'Tenis',
    title: 'Fushat e tenisit, pa telefonata',
    text: 'Rezervo online dhe luaj kur të vjen mirë.',
    img: wiki('a/ab/Rich%C3%A8l_Hogenkamp_-_Masters_de_Madrid_2015_-_11.jpg'),
    alt: 'Lojtare tenisi në fushë me rërë',
  },
]

export default function HeroSlider() {
  const [current, setCurrent] = useState(0)

  useEffect(() => {
    if (matchMedia('(prefers-reduced-motion: reduce)').matches) return
    const timer = setTimeout(() => setCurrent((current + 1) % slides.length), 6000)
    return () => clearTimeout(timer)
  }, [current])

  return (
    <section className="slider" aria-label="Sportet në SportBook Kosova">
      {slides.map((slide, i) => (
        <div key={slide.sport} className={i === current ? 'slide active' : 'slide'} aria-hidden={i !== current}>
          <img src={slide.img} alt={slide.alt} />
          <div className="slide-text">
            <p className="slide-sport">{slide.sport}</p>
            <h1>{slide.title}</h1>
            <p>{slide.text}</p>
            <a className="button" href="#search" tabIndex={i === current ? 0 : -1}>Kërko fushë</a>
          </div>
        </div>
      ))}
      <div className="slider-dots">
        {slides.map((slide, i) => (
          <button
            key={slide.sport}
            type="button"
            className={i === current ? 'active' : ''}
            aria-label={slide.sport}
            aria-current={i === current}
            onClick={() => setCurrent(i)}
          />
        ))}
      </div>
    </section>
  )
}
