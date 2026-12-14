const days = {
  MONDAY: 'E hënë',
  TUESDAY: 'E martë',
  WEDNESDAY: 'E mërkurë',
  THURSDAY: 'E enjte',
  FRIDAY: 'E premte',
  SATURDAY: 'E shtunë',
  SUNDAY: 'E diel',
}

const dayOrder = Object.keys(days)
const time = (value) => value?.slice(0, 5)
const date = (value) => value.split('-').reverse().join('.')

export default function ScheduleList({ schedules }) {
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
            </li>
          ))}
        </ul>
      )}
    </>
  )
}
