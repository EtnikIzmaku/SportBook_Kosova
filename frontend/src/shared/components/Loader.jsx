import './components.css'

export default function Loader({ label = 'Duke ngarkuar…', className = '' }) {
  return (
    <div className={`sb-loader ${className}`.trim()} role="status">
      <span className="sb-loader-spinner" aria-hidden="true" />
      <span>{label}</span>
    </div>
  )
}
