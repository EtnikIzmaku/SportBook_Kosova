import './components.css'

export default function ErrorMessage({ message, children, className = '' }) {
  const content = message || children
  if (!content) return null

  return <div className={`sb-error-message ${className}`.trim()} role="alert">{content}</div>
}
