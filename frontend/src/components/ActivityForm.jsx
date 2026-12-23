import { useState } from 'react'
import { api } from '../api/client'
import { ACTIVITY_TYPES, TYPE_LABELS } from '../utils/activity'

export default function ActivityForm({ dealId, onAdded }) {
  const [type, setType] = useState('CALL')
  const [notes, setNotes] = useState('')
  const [when, setWhen] = useState('') // empty means "now", the server fills it in
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSaving(true)

    const body = { type, notes: notes.trim() === '' ? null : notes.trim() }
    if (when) body.activityDate = new Date(when).toISOString()

    try {
      await api(`/api/deals/${dealId}/activities`, { method: 'POST', body })
      setNotes('')
      setWhen('')
      onAdded()
    } catch (err) {
      setError(err.message)
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="activity-form" onSubmit={handleSubmit}>
      <div className="form-grid">
        <div>
          <label htmlFor="activity-type">Type</label>
          <select id="activity-type" value={type} onChange={(e) => setType(e.target.value)}>
            {ACTIVITY_TYPES.map((t) => (
              <option key={t} value={t}>{TYPE_LABELS[t]}</option>
            ))}
          </select>
        </div>
        <div>
          <label htmlFor="activity-when">When (optional)</label>
          <input
            id="activity-when"
            type="datetime-local"
            value={when}
            onChange={(e) => setWhen(e.target.value)}
          />
        </div>
      </div>

      <label htmlFor="activity-notes">Notes</label>
      <textarea
        id="activity-notes"
        rows={3}
        maxLength={2000}
        value={notes}
        onChange={(e) => setNotes(e.target.value)}
        required={type === 'NOTE'}
        placeholder={type === 'NOTE' ? 'A note needs some text' : 'What happened?'}
      />

      {error && <p className="error" role="alert">{error}</p>}

      <div className="form-actions">
        <button type="submit" className="btn btn-primary" disabled={saving}>
          {saving ? 'Saving...' : 'Log activity'}
        </button>
      </div>
    </form>
  )
}