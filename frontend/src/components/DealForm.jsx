import { useEffect, useState } from 'react'
import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'

export default function DealForm({ deal, onSaved, onCancel }) {
  const { isAdmin } = useAuth()
  const [accounts, setAccounts] = useState([])
  const [contacts, setContacts] = useState([])
  const [users, setUsers] = useState([])

  const [accountId, setAccountId] = useState(deal ? String(deal.accountId) : '')
  const [contactId, setContactId] = useState(deal?.contactId ? String(deal.contactId) : '')
  const [ownerId, setOwnerId] = useState(deal ? String(deal.ownerId) : '')
  const [title, setTitle] = useState(deal?.title ?? '')
  const [amount, setAmount] = useState(deal ? String(deal.amount) : '')
  const [closeDate, setCloseDate] = useState(deal?.expectedCloseDate ?? '')

  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    let cancelled = false
    api('/api/accounts?size=100')
      .then((result) => {
        if (!cancelled) setAccounts(result.items)
      })
      .catch((err) => {
        if (!cancelled) setError(err.message)
      })
    return () => {
      cancelled = true
    }
  }, [])

  // The contact list depends on the chosen account, because a deal's contact must belong to its account.
  useEffect(() => {
    if (!accountId) return
    let cancelled = false
    api(`/api/contacts?${new URLSearchParams({ accountId, size: 100 })}`)
      .then((result) => {
        if (!cancelled) setContacts(result.items)
      })
      .catch((err) => {
        if (!cancelled) setError(err.message)
      })
    return () => {
      cancelled = true
    }
  }, [accountId])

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

  function handleAccountChange(event) {
    setAccountId(event.target.value)
    setContactId('') // the old contact belongs to the old account
    setContacts([])
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSaving(true)

    const body = {
      accountId: Number(accountId),
      contactId: contactId ? Number(contactId) : null,
      title: title.trim(),
      amount: Number(amount),
      expectedCloseDate: closeDate || null,
    }
    if (isAdmin && ownerId) body.ownerId = Number(ownerId)

    try {
      if (deal) {
        await api(`/api/deals/${deal.id}`, { method: 'PUT', body })
      } else {
        await api('/api/deals', { method: 'POST', body })
      }
      onSaved()
    } catch (err) {
      setError(err.message)
      setSaving(false)
    }
  }

  return (
    <form onSubmit={handleSubmit}>
      <label htmlFor="deal-title">Title</label>
      <input
        id="deal-title"
        value={title}
        onChange={(e) => setTitle(e.target.value)}
        maxLength={200}
        required
        autoFocus
      />

      <label htmlFor="deal-account">Account</label>
      <select id="deal-account" value={accountId} onChange={handleAccountChange} required>
        <option value="" disabled>Select an account...</option>
        {accounts.map((a) => (
          <option key={a.id} value={a.id}>{a.name}</option>
        ))}
      </select>
      {accounts.length === 0 && <p className="muted">Create an account first.</p>}

      <label htmlFor="deal-contact">Contact (optional)</label>
      <select
        id="deal-contact"
        value={contactId}
        onChange={(e) => setContactId(e.target.value)}
        disabled={!accountId}
      >
        <option value="">No contact</option>
        {contacts.map((c) => (
          <option key={c.id} value={c.id}>{c.firstName} {c.lastName}</option>
        ))}
      </select>

      <div className="form-grid">
        <div>
          <label htmlFor="deal-amount">Amount</label>
          <input
            id="deal-amount"
            type="number"
            min="0"
            step="0.01"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            required
          />
        </div>
        <div>
          <label htmlFor="deal-close">Expected close date</label>
          <input
            id="deal-close"
            type="date"
            value={closeDate}
            onChange={(e) => setCloseDate(e.target.value)}
          />
        </div>
      </div>

      {isAdmin && (
        <>
          <label htmlFor="deal-owner">Owner</label>
          <select id="deal-owner" value={ownerId} onChange={(e) => setOwnerId(e.target.value)}>
            {!deal && <option value="">Me (default)</option>}
            {users.map((u) => (
              <option key={u.id} value={u.id}>
                {u.fullName} ({u.role === 'ADMIN' ? 'admin' : 'sales rep'})
              </option>
            ))}
          </select>
        </>
      )}

      {!deal && <p className="note">New deals start in the Lead stage.</p>}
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