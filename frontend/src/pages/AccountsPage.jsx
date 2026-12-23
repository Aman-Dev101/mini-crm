import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import AccountForm from '../components/AccountForm'
import Modal from '../components/Modal'
import Pagination from '../components/Pagination'
import useDebounce from '../hooks/useDebounce'
import { formatDate, isHttpUrl } from '../utils/format'

const PAGE_SIZE = 10

export default function AccountsPage() {
  const [searchText, setSearchText] = useState('')
  const search = useDebounce(searchText)
  const [page, setPage] = useState(0)
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const [editing, setEditing] = useState(undefined) // undefined = form closed, null = new account, object = edit
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    let cancelled = false
    const params = new URLSearchParams({ search, page, size: PAGE_SIZE })
    api(`/api/accounts?${params}`)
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
  }, [search, page, reloadKey])

  function handleSearchChange(event) {
    setSearchText(event.target.value)
    setPage(0)
  }

  function handleSaved() {
    setEditing(undefined)
    setReloadKey((k) => k + 1)
  }

  async function handleDelete(account) {
    const message = `Delete "${account.name}"? Its contacts, deals and activities will be deleted too.`
    if (!window.confirm(message)) return
    try {
      await api(`/api/accounts/${account.id}`, { method: 'DELETE' })
      if (data.items.length === 1 && page > 0) {
        setPage(page - 1) // the last row of the last page was deleted
      } else {
        setReloadKey((k) => k + 1)
      }
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <>
      <h1>Accounts</h1>
      <p className="muted">Companies you sell to.</p>

      <div className="toolbar">
        <input
          type="search"
          placeholder="Search by name..."
          value={searchText}
          onChange={handleSearchChange}
        />
        <span className="spacer" />
        <button className="btn btn-primary" onClick={() => setEditing(null)}>
          New account
        </button>
      </div>

      {error && <p className="error">{error}</p>}

      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>Industry</th>
              <th>Website</th>
              <th>Owner</th>
              <th>Created</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {data?.items.map((a) => (
              <tr key={a.id}>
                <td><strong>{a.name}</strong></td>
                <td>{a.industry ?? '-'}</td>
                <td>
                  {!a.website ? '-' : isHttpUrl(a.website) ? (
                    <a href={a.website} target="_blank" rel="noreferrer">{a.website}</a>
                  ) : (
                    a.website
                  )}
                </td>
                <td>{a.ownerName}</td>
                <td>{formatDate(a.createdAt)}</td>
                <td className="actions">
                  <Link className="btn btn-ghost btn-small" to={`/contacts?accountId=${a.id}`}>
                    Contacts
                  </Link>{' '}
                                    <Link className="btn btn-ghost btn-small" to={`/deals?accountId=${a.id}`}>
                    Deals
                  </Link>{' '}
                  <button className="btn btn-ghost btn-small" onClick={() => setEditing(a)}>
                    Edit
                  </button>{' '}
                  <button className="btn btn-danger btn-small" onClick={() => handleDelete(a)}>
                    Delete
                  </button>
                </td>
              </tr>
            ))}
            {data && data.items.length === 0 && (
              <tr>
                <td className="empty" colSpan={6}>No accounts found.</td>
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
        <Modal title={editing ? 'Edit account' : 'New account'} onClose={() => setEditing(undefined)}>
          <AccountForm
            account={editing}
            onSaved={handleSaved}
            onCancel={() => setEditing(undefined)}
          />
        </Modal>
      )}
    </>
  )
}