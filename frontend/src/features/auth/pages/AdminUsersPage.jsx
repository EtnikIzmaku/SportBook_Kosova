import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import HomeHeader from '../../facility/components/HomeHeader.jsx'
import { useAuth } from '../context/AuthContext.jsx'
import { getUsers, updateUserRoles } from '../services/authService.js'
import './AdminUsersPage.css'

const roleOptions = [
  { value: 'PLAYER', label: 'Sportist' },
  { value: 'OWNER', label: 'Partner / pronar' },
  { value: 'ADMIN', label: 'Administrator' },
]

export default function AdminUsersPage() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [users, setUsers] = useState([])
  const [roleDrafts, setRoleDrafts] = useState({})
  const [rowErrors, setRowErrors] = useState({})
  const [savingUserID, setSavingUserID] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    getUsers({ signal: controller.signal })
      .then((result) => {
        const accounts = Array.isArray(result) ? result : []
        setUsers(accounts)
        setRoleDrafts(Object.fromEntries(accounts.map((account) => [account.userID, account.roles])))
      })
      .catch((requestError) => {
        if (requestError.name !== 'AbortError') setError(requestError.message)
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })
    return () => controller.abort()
  }, [])

  const toggleRole = (account, role) => {
    const currentRoles = roleDrafts[account.userID] ?? account.roles
    const nextRoles = currentRoles.includes(role)
      ? currentRoles.filter((currentRole) => currentRole !== role)
      : [...currentRoles, role]
    setRoleDrafts((drafts) => ({ ...drafts, [account.userID]: nextRoles }))
    setRowErrors((errors) => ({ ...errors, [account.userID]: '' }))
  }

  const saveRoles = async (account) => {
    const roles = roleDrafts[account.userID] ?? account.roles
    setRowErrors((errors) => ({ ...errors, [account.userID]: '' }))
    if (roles.length === 0) {
      setRowErrors((errors) => ({ ...errors, [account.userID]: 'Përdoruesi duhet të ketë të paktën një rol.' }))
      return
    }

    setSavingUserID(account.userID)
    try {
      const updated = await updateUserRoles(account.userID, roles)
      setUsers((currentUsers) => currentUsers.map((current) => (
        current.userID === updated.userID ? updated : current
      )))
      setRoleDrafts((drafts) => ({ ...drafts, [updated.userID]: updated.roles }))

      if (Number(user?.userID) === updated.userID && !updated.roles.includes('ADMIN')) {
        logout()
        navigate('/login', { replace: true })
      }
    } catch (requestError) {
      setRowErrors((errors) => ({ ...errors, [account.userID]: requestError.message }))
    } finally {
      setSavingUserID(null)
    }
  }

  return (
    <div className="home">
      <HomeHeader />
      <main className="admin-users-page">
        <Link className="admin-users-back" to="/admin/reviews">Kthehu te administrimi</Link>
        <h1>Rolet e përdoruesve</h1>
        <p className="admin-users-intro">Cakto rolet Sportist, Partner/pronar dhe Administrator.</p>

        {loading && <p role="status">Duke ngarkuar përdoruesit…</p>}
        {error && <p className="admin-users-error" role="alert">Përdoruesit nuk u ngarkuan: {error}</p>}
        {!loading && !error && users.length === 0 && <p>Nuk ka përdorues.</p>}

        {!loading && !error && users.length > 0 && (
          <div className="admin-users-list">
            {users.map((account) => {
              const selectedRoles = roleDrafts[account.userID] ?? account.roles
              const changed = [...selectedRoles].sort().join('|') !== [...account.roles].sort().join('|')
              const isSaving = savingUserID === account.userID
              return (
                <section className="admin-user-card" key={account.userID}>
                  <div className="admin-user-heading">
                    <div>
                      <h2>{account.fullName}</h2>
                      <p>{account.email} · ID {account.userID}</p>
                    </div>
                    {Number(user?.userID) === account.userID && <span className="admin-user-self">Llogaria jote</span>}
                  </div>

                  <fieldset className="admin-user-roles" disabled={isSaving}>
                    <legend>Rolet</legend>
                    {roleOptions.map((role) => (
                      <label key={role.value}>
                        <input
                          type="checkbox"
                          checked={selectedRoles.includes(role.value)}
                          onChange={() => toggleRole(account, role.value)}
                        />
                        {role.label}
                      </label>
                    ))}
                  </fieldset>

                  {rowErrors[account.userID] && (
                    <p className="admin-users-error" role="alert">{rowErrors[account.userID]}</p>
                  )}
                  <button
                    className="admin-user-save"
                    type="button"
                    disabled={!changed || isSaving}
                    onClick={() => saveRoles(account)}
                  >
                    {isSaving ? 'Duke ruajtur…' : 'Ruaj rolet'}
                  </button>
                </section>
              )
            })}
          </div>
        )}
      </main>
    </div>
  )
}
