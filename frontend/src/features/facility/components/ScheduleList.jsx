import { days } from '../days.js'

const dayOrder = Object.keys(days)
const time = (value) => value?.slice(0, 5)
const date = (value) => value.split('-').reverse().join('.')

export default function ScheduleList({ schedules, onRemove }) {
  if (schedules.length === 0) {
    return <p className="details-note">Orari i kësaj fushe nuk është caktuar ende.</p>
  }

  const regular = schedules
    .filter((s) => s.scheduleType === 'REGULAR')
    .sort((a, b) => dayOrder.indexOf(a.dayOfWeek) - dayOrder.indexOf(b.dayOfWeek))
  const closures = schedules.filter((s) => s.scheduleType === 'CLOSURE')

  return (
    <>
      <table className="schedule">
        <tbody>
          {regular.map((s) => (
            <tr key={s.scheduleID}>
              <th scope="row">{days[s.dayOfWeek]}</th>
              <td>{time(s.startTime)}–{time(s.endTime)}</td>
              {onRemove && <td><RemoveButton onClick={() => onRemove(s)} /></td>}
            </tr>
          ))}
        </tbody>
      </table>
      {closures.length > 0 && (
        <ul className="closures">
          {closures.map((s) => (
            <li key={s.scheduleID}>
              Mbyllur më {date(s.validFrom)}
              {s.validTo && s.validTo !== s.validFrom && ` deri më ${date(s.validTo)}`}
              {s.closureReason && `: ${s.closureReason}`}
              {onRemove && <RemoveButton onClick={() => onRemove(s)} />}
            </li>
          ))}
        </ul>
      )}
    </>
  )
}

function RemoveButton({ onClick }) {
  return <button className="button-plain" type="button" onClick={onClick}>Fshi</button>
}
