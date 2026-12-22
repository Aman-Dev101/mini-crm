import { useState } from 'react'
import { api } from '../api/client'
import { blankToNull } from '../utils/format'

export default function ContactForm({ contact, accounts, defaultAccountId, onSaved, onCancel }) {
  const [accountId, setAccountId] = useState(contact ? String(contact.accountId) : defaultAccountId ?? '')
  const [firstName, setFirstName] = useState(contact?.firstName ?? '')
  const [lastName, setLastName] = useState(contact?.lastName ?? '')
  const [email, setEmail] = useState(contact?.email ?? '')
  const [phone, setPhone] = useState(contact?.phone ?? '')
  const [jobTitle, setJobTitle] = useState(contact?.jobTitle ?? '')
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSaving(true)

    const body = {
      accountId: Number(accountId),
      firstName: firstName.trim(),
      lastName: lastName.trim(),
      email: blankToNull(email),
      phone: blankToNull(phone),
      jobTitle: blankToNull(jobTitle),
    }

    try {
      if (contact) {
        await api(`/api/contacts/${contact.id}`, { method: 'PUT', body })
      } else {
        await api('/api/contacts', { method: 'POST', body })
      }
      onSaved()
    } catch (err) {
      setError(err.message)
      setSaving(false)
    }
  }

  return (
    <form onSubmit={handleSubmit}>
      <label htmlFor="contact-account">Account</label>
      <select
        id="contact-account"
        value={accountId}
        onChange={(e) => setAccountId(e.target.value)}
        required
      >
        <option value="" disabled>Select an account...</option>
        {accounts.map((a) => (
          <option key={a.id} value={a.id}>{a.name}</option>
        ))}
      </select>
      {accounts.length === 0 && <p className="muted">Create an account first.</p>}

      <div className="form-grid">
        <div>
          <label htmlFor="contact-first">First name</label>
          <input
            id="contact-first"
            value={firstName}
            onChange={(e) => setFirstName(e.target.value)}
            maxLength={100}
            required
          />
        </div>
        <div>
          <label htmlFor="contact-last">Last name</label>
          <input
            id="contact-last"
            value={lastName}
            onChange={(e) => setLastName(e.target.value)}
            maxLength={100}
            required
          />
        </div>
      </div>

      <label htmlFor="contact-email">Email</label>
      <input
        id="contact-email"
        type="email"
        value={email}
        onChange={(e) => setEmail(e.target.value)}
        maxLength={255}
      />

      <div className="form-grid">
        <div>
          <label htmlFor="contact-phone">Phone</label>
          <input
            id="contact-phone"
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
            maxLength={30}
          />
        </div>
        <div>
          <label htmlFor="contact-title">Job title</label>
          <input
            id="contact-title"
            value={jobTitle}
            onChange={(e) => setJobTitle(e.target.value)}
            maxLength={100}
          />
        </div>
      </div>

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