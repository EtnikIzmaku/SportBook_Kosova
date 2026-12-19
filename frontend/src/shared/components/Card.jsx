import './components.css'

export default function Card({ title, children, className = '', ...props }) {
  return (
    <div {...props} className={`sb-card ${className}`.trim()}>
      {title && <h2 className="sb-card-title">{title}</h2>}
      {children}
    </div>
  )
}
