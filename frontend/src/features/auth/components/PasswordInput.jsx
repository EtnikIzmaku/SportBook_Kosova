import { useState } from 'react'

export default function PasswordInput(props) {
  const [visible, setVisible] = useState(false)

  return (
    <span className="password-field">
      <input {...props} name="password" type={visible ? 'text' : 'password'} />
      <button
        type="button"
        onClick={() => setVisible(!visible)}
        aria-label={visible ? 'Fshih fjalëkalimin' : 'Shfaq fjalëkalimin'}
        aria-pressed={visible}
      >
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12Z" />
          <circle cx="12" cy="12" r="3" />
          {visible && <path d="M4 4l16 16" />}
        </svg>
      </button>
    </span>
  )
}
