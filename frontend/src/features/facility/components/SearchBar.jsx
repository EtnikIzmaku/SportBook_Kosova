const cities = ['Prishtinë', 'Prizren', 'Pejë', 'Gjakovë', 'Ferizaj', 'Gjilan', 'Mitrovicë']
const sports = ['Futboll', 'Basketboll', 'Tenis', 'Volejboll', 'Padel']

export default function SearchBar() {
  return (
    <form className="search" onSubmit={(e) => e.preventDefault()}>
      <label>
        Qyteti
        <select defaultValue="">
          <option value="">Të gjitha qytetet</option>
          {cities.map((c) => <option key={c}>{c}</option>)}
        </select>
      </label>
      <label>
        Sporti
        <select defaultValue="">
          <option value="">Të gjitha sportet</option>
          {sports.map((s) => <option key={s}>{s}</option>)}
        </select>
      </label>
      <button className="button" type="submit">Kërko</button>
    </form>
  )
}
