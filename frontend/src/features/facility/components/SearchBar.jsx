import { cities } from '../cities.js'
const sports = [
  { id: 1, name: 'Futboll' },
  { id: 2, name: 'Basketboll' },
  { id: 3, name: 'Tenis' },
  { id: 4, name: 'Volejboll' },
  { id: 5, name: 'Hendboll' },
  { id: 6, name: 'Padel' },
]

export default function SearchBar({ onSearch, loading }) {
  const submit = (e) => {
    e.preventDefault()
    const { city, sportID } = Object.fromEntries(new FormData(e.target))
    onSearch({ city, sportID, ...cities[city] })
  }

  return (
    <form className="search" onSubmit={submit}>
      <label>
        Qyteti
        <select name="city">
          {Object.keys(cities).map((c) => <option key={c}>{c}</option>)}
        </select>
      </label>
      <label>
        Sporti
        <select name="sportID">
          {sports.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
        </select>
      </label>
      <button className="button" type="submit" disabled={loading}>
        {loading ? 'Duke kërkuar' : 'Kërko'}
      </button>
    </form>
  )
}
