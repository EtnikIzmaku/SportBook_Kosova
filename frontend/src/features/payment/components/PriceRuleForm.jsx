import { useState } from 'react'

const days = [
  ['MONDAY', 'E hënë'],
  ['TUESDAY', 'E martë'],
  ['WEDNESDAY', 'E mërkurë'],
  ['THURSDAY', 'E enjte'],
  ['FRIDAY', 'E premte'],
  ['SATURDAY', 'E shtunë'],
  ['SUNDAY', 'E diel'],
]

function formatLocalDate(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function toLocalDate(value) {
  return value ? value : formatLocalDate(new Date())
}

function defaultValidTo() {
  const date = new Date()
  date.setFullYear(date.getFullYear() + 1)
  return formatLocalDate(date)
}

export default function PriceRuleForm({ courtID, rule, saving, onSave, onCancel }) {
  const [day, setDay] = useState(rule?.dayOfWeek ?? 'MONDAY')
  const [allDay, setAllDay] = useState(true)
  const weekly = day === 'ALL_DAYS'

  function submit(event) {
    event.preventDefault()
    const values = Object.fromEntries(new FormData(event.currentTarget))
    onSave({
      courtID: Number(courtID),
      name: values.name.trim(),
      dayOfWeek: weekly ? 'MONDAY' : day,
      startTime: weekly && allDay ? '00:00:00' : values.startTime,
      endTime: weekly && allDay ? '23:59:59' : values.endTime,
      pricePerHour: Number(values.pricePerHour),
      currency: values.currency,
      validFrom: values.validFrom,
      validTo: values.validTo,
      active: values.active === 'on',
    }, weekly)
  }

  return (
    <form className="owner-form price-rule-form" onSubmit={submit}>
      <label>
        Emri i çmimit
        <input name="name" maxLength={255} defaultValue={rule?.name ?? ''} required />
      </label>
      <label>
        Dita e javës
        <select name="dayOfWeek" value={day} onChange={(event) => setDay(event.target.value)} required>
          {!rule && <option value="ALL_DAYS">E hënë – E diel (të gjitha ditët)</option>}
          {days.map(([value, label]) => <option key={value} value={value}>{label}</option>)}
        </select>
      </label>
      {weekly && (
        <>
          <label className="check">
            <input type="checkbox" checked={allDay} onChange={(event) => setAllDay(event.target.checked)} />
            Tërë ditën
          </label>
          <small>Çmimi krijohet për secilën nga shtatë ditët.</small>
        </>
      )}
      {weekly && allDay ? <small>Orari 00:00–23:59, çdo ditë.</small> : <div className="form-row">
        <label>
          Ora e fillimit
          <input name="startTime" type="time" defaultValue={rule?.startTime?.slice(0, 5) ?? '09:00'}
            disabled={weekly && allDay} required />
        </label>
        <label>
          Ora e përfundimit
          <input name="endTime" type="time" defaultValue={rule?.endTime?.slice(0, 5) ?? '10:00'}
            disabled={weekly && allDay} required />
        </label>
      </div>}
      <div className="form-row">
        <label>
          Çmimi për orë
          <input name="pricePerHour" type="number" min="0.01" step="0.01" defaultValue={rule?.pricePerHour ?? ''} required />
        </label>
        <label>
          Monedha
          <select name="currency" defaultValue={rule?.currency ?? 'EUR'} required>
            <option value="EUR">EUR</option>
            <option value="USD">USD</option>
            <option value="GBP">GBP</option>
          </select>
        </label>
      </div>
      <div className="form-row">
        <label>
          E vlefshme nga
          <input name="validFrom" type="date" defaultValue={toLocalDate(rule?.validFrom)} required />
        </label>
        <label>
          E vlefshme deri
          <input name="validTo" type="date" defaultValue={rule?.validTo ?? defaultValidTo()} required />
        </label>
      </div>
      <label className="check">
        <input name="active" type="checkbox" defaultChecked={rule?.active ?? true} />
        Rregulli është aktiv
      </label>
      <div className="price-rule-form-actions">
        <button className="button" type="submit" disabled={saving}>
          {saving ? 'Duke ruajtur…' : rule ? 'Ruaj ndryshimet' : 'Krijo çmimin'}
        </button>
        {rule && <button className="button-plain" type="button" onClick={onCancel}>Anulo</button>}
      </div>
    </form>
  )
}
