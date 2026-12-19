import './components.css'

export default function Button({
  children, variant = 'primary', loading = false, loadingText = 'Duke pritur…',
  disabled = false, type = 'button', className = '', ...props
}) {
  const style = ['primary', 'secondary', 'danger'].includes(variant) ? variant : 'primary'

  return (
    <button
      {...props}
      type={type}
      className={`sb-button sb-button--${style} ${className}`.trim()}
      disabled={disabled || loading}
      aria-busy={loading || undefined}
    >
      {loading ? loadingText : children}
    </button>
  )
}
