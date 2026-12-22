import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { api } from '../api/client'
import ContactForm from '../components/ContactForm'
import Modal from '../components/Modal'
import Pagination from '../components/Pagination'
import useDebounce from '../hooks/useDebounce'

const PAGE_SIZE = 10

export default function ContactsPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const accountId = searchParams.get('accountId') ?? '' // the account filter lives in the URL, so links can target it

  const [searchText, setSearchText] = useState('')
  const search = useDebounce(searchText)
  const [page, setPage] = useState(0)
  const [data, setData] = useState(null)
  const [accounts, setAccounts] = useState([])
  const [error, setError] = useState('')
  const [editing, setEditing] = useState(undefined) // undefined = form closed, null = new contact, object = edit
  const [reloadKey, setReloadKey] = useState(0)

  // Accounts for the filter and the form (the API returns at most 100 per request).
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

  useEffect(() => {
    let cancelled = false
    const params = new URLSearchParams({ search, page, size: PAGE_SIZE })
    if (accountId) params.set('accountId', accountId)
    api(`/api/contacts?${params}`)
      .then((result) => {
        if (!cancelled) {
          setData(result)
          setError('')
        }
      })
      .catch((err) => {
        if (!cancelled) setError(err.message)
      })
    return () => {
      cancelled = true
    }
  }, [search, page, accountId, reloadKey])

  function handleSearchChange(event) {
    setSearchText(event.target.value)
    setPage(0)
  }

  function handleAccountFilter(event) {
    const value = event.target.value
    setSearchParams(value ? { accountId: value } : {})
    setPage(0)
  }

  function handleSaved() {
    setEditing(undefined)
    setReloadKey((k) => k + 1)
  }

  async function handleDelete(contact) {
    if (!window.confirm(`Delete ${contact.firstName} ${contact.lastName}?`)) return
    try {
      await api(`/api/contacts/${contact.id}`, { method: 'DELETE' })
      if (data.items.length === 1 && page > 0) {
        setPage(page - 1)
      } else {
        setReloadKey((k) => k + 1)
      }
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <>
      <h1>Contacts</h1>
      <p className="muted">People you deal with at your accounts.</p>

      <div className="toolbar">
        <input
          type="search"
          placeholder="Search by name or email..."
          value={searchText}
          onChange={handleSearchChange}
        />
        <select value={accountId} onChange={handleAccountFilter} aria-label="Filter by account">
          <option value="">All accounts</option>
          {accounts.map((a) => (
            <option key={a.id} value={a.id}>{a.name}</option>
          ))}
        </select>
        <span className="spacer" />
        <button className="btn btn-primary" onClick={() => setEditing(null)}>
          New contact
        </button>
      </div>

      {error && <p className="error">{error}</p>}

      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>Account</th>
              <th>Email</th>
              <th>Phone</th>
              <th>Job title</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {data?.items.map((c) => (
              <tr key={c.id}>
                <td><strong>{c.firstName} {c.lastName}</strong></td>
                <td>{c.accountName}</td>
                <td>{c.email ? <a href={`mailto:${c.email}`}>{c.email}</a> : '-'}</td>
                <td>{c.phone ?? '-'}</td>
                <td>{c.jobTitle ?? '-'}</td>
                <td className="actions">
                  <button className="btn btn-ghost btn-small" onClick={() => setEditing(c)}>
                    Edit
                  </button>{' '}
                  <button className="btn btn-danger btn-small" onClick={() => handleDelete(c)}>
                    Delete
                  </button>
                </td>
              </tr>
            ))}
            {data && data.items.length === 0 && (
              <tr>
                <td className="empty" colSpan={6}>No contacts found.</td>
              </tr>
            )}
            {!data && !error && (
              <tr>
                <td className="empty" colSpan={6}>Loading...</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {data && (
        <Pagination
          page={data.page}
          totalPages={data.totalPages}
          totalElements={data.totalElements}
          onChange={setPage}
        />
      )}

      {editing !== undefined && (
        <Modal title={editing ? 'Edit contact' : 'New contact'} onClose={() => setEditing(undefined)}>
          <ContactForm
            contact={editing}
            accounts={accounts}
            defaultAccountId={accountId}
            onSaved={handleSaved}
            onCancel={() => setEditing(undefined)}
          />
        </Modal>
      )}
    </>
  )
}