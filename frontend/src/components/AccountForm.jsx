import { useEffect, useState } from 'react'
import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import { blankToNull } from '../utils/format'

export default function AccountForm({ account, onSaved, onCancel }) {
  const { isAdmin } = useAuth()
  const [name, setName] = useState(account?.name ?? '')
  const [industry, setIndustry] = useState(account?.industry ?? '')
  const [website, setWebsite] = useState(account?.website ?? '')
  const [ownerId, setOwnerId] = useState(account ? String(account.ownerId) : '')
  const [users, setUsers] = useState([])
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  // Only admins can choose an owner, so only admins load the user list.
  useEffect(() => {
    if (!isAdmin) return
    let cancelled = false
    api('/api/users')
      .then((list) => {
        if (!cancelled) setUsers(list)
      })
      .catch((err) => {
        if (!cancelled) setError(err.message)
      })
    return () => {
      cancelled = true
    }
  }, [isAdmin])

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSaving(true)

    const body = {
      name: name.trim(),
      industry: blankToNull(industry),
      website: blankToNull(website),
    }
    // Reps never send ownerId: the server keeps the existing owner or uses the caller.
    if (isAdmin && ownerId) body.ownerId = Number(ownerId)

    try {
      if (account) {
        await api(`/api/accounts/${account.id}`, { method: 'PUT', body })
      } else {
        await api('/api/accounts', { method: 'POST', body })
      }
      onSaved()
    } catch (err) {
      setError(err.message)
      setSaving(false)
    }
  }

  return (
    <form onSubmit={handleSubmit}>
      <label htmlFor="account-name">Name</label>
      <input
        id="account-name"
        value={name}
        onChange={(e) => setName(e.target.value)}
        maxLength={200}
        required
        autoFocus
      />

      <label htmlFor="account-industry">Industry</label>
      <input
        id="account-industry"
        value={industry}
        onChange={(e) => setIndustry(e.target.value)}
        maxLength={100}
      />

      <label htmlFor="account-website">Website</label>
      <input
        id="account-website"
        value={website}
        onChange={(e) => setWebsite(e.target.value)}
        maxLength={255}
        placeholder="https://example.com"
      />

      {isAdmin && (
        <>
          <label htmlFor="account-owner">Owner</label>
          <select id="account-owner" value={ownerId} onChange={(e) => setOwnerId(e.target.value)}>
            {!account && <option value="">Me (default)</option>}
            {users.map((u) => (
              <option key={u.id} value={u.id}>
                {u.fullName} ({u.role === 'ADMIN' ? 'admin' : 'sales rep'})
              </option>
            ))}
          </select>
        </>
      )}

      {error && <p className="error" role="alert">{error}</p>}

      <div className="form-actions">
        <button type="button" className="btn btn-ghost" onClick={onCancel}>
          Cancel
        </button>
        <button type="submit" className="btn btn-primary" disabled={saving}>
          {saving ? 'Saving...' : 'Save'}
        </button>
      </div>
    </form>
  )
}