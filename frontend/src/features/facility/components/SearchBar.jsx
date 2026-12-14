const cities = ['Prishtinë', 'Prizren', 'Pejë', 'Gjakovë', 'Ferizaj', 'Gjilan', 'Mitrovicë']
const sports = ['Futboll', 'Basketboll', 'Tenis', 'Volejboll', 'Hendboll', 'Padel']

export default function SearchBar({ onSearch }) {
  const submit = (e) => {
    e.preventDefault()
    onSearch?.(Object.fromEntries(new FormData(e.target)))
  }

  return (
    <form className="search" onSubmit={submit}>
      <label>
        Qyteti
        <select name="city" defaultValue="">
          <option value="">Të gjitha qytetet</option>
          {cities.map((c) => <option key={c}>{c}</option>)}
        </select>
      </label>
      <label>
        Sporti
        <select name="sport" defaultValue="">
          <option value="">Të gjitha sportet</option>
          {sports.map((s) => <option key={s}>{s}</option>)}
        </select>
      </label>
      <button className="button" type="submit">Kërko</button>
    </form>
  )
}
