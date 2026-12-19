import { useId } from 'react'
import './components.css'

export default function Input({
  label, error, hint, id, className = '', 'aria-describedby': describedBy, ...props
}) {
  const generatedId = useId()
  const inputId = id || generatedId
  const messageId = `${inputId}-message`
  const description = [describedBy, error || hint ? messageId : null].filter(Boolean).join(' ') || undefined

  return (
    <div className="sb-field">
      {label && <label className="sb-field-label" htmlFor={inputId}>{label}</label>}
      <input
        {...props}
        id={inputId}
        className={`sb-input ${error ? 'sb-input--error' : ''} ${className}`.trim()}
        aria-invalid={error ? true : props['aria-invalid']}
        aria-describedby={description}
      />
      {(error || hint) && <span id={messageId} className={error ? 'sb-field-error' : 'sb-field-hint'}>{error || hint}</span>}
    </div>
  )
}
