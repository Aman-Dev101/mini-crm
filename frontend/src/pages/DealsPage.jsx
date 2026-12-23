import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { api } from '../api/client'
import DealCard from '../components/DealCard'
import DealDetails from '../components/DealDetails'
import DealForm from '../components/DealForm'
import Modal from '../components/Modal'
import useDebounce from '../hooks/useDebounce'
import { formatAmount } from '../utils/format'
import { ALLOWED_MOVES, STAGES, STAGE_LABELS, isFinalStage } from '../utils/pipeline'

const COLUMN_LIMIT = 100

export default function DealsPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const accountId = searchParams.get('accountId') ?? '' // the filter lives in the URL, so links can target it

  const [searchText, setSearchText] = useState('')
  const search = useDebounce(searchText)
  const [accounts, setAccounts] = useState([])
  const [board, setBoard] = useState(null)
  const [error, setError] = useState('')
  const [dragged, setDragged] = useState(null)
  const [editing, setEditing] = useState(undefined) // undefined = form closed, null = new deal, object = edit
  const [viewing, setViewing] = useState(null)
  const [reloadKey, setReloadKey] = useState(0)

  // Accounts for the filter dropdown (the API returns at most 100 per request).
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

  // One request per column, all in parallel.
  useEffect(() => {
    let cancelled = false
    Promise.all(
      STAGES.map((stage) => {
        const params = new URLSearchParams({ stage, search, size: COLUMN_LIMIT })
        if (accountId) params.set('accountId', accountId)
        return api(`/api/deals?${params}`)
      }),
    )
      .then((results) => {
        if (!cancelled) {
          setBoard(Object.fromEntries(STAGES.map((stage, i) => [stage, results[i]])))
          setError('')
        }
      })
      .catch((err) => {
        if (!cancelled) setError(err.message)
      })
    return () => {
      cancelled = true
    }
  }, [search, accountId, reloadKey])

  function handleAccountFilter(event) {
    const value = event.target.value
    setSearchParams(value ? { accountId: value } : {})
  }

  async function moveDeal(deal, stage) {
    if (isFinalStage(stage)) {
      const label = STAGE_LABELS[stage].toLowerCase()
      if (!window.confirm(`Mark "${deal.title}" as ${label}? This is final.`)) return
    }
    setError('')
    try {
      await api(`/api/deals/${deal.id}/stage`, { method: 'PATCH', body: { stage } })
    } catch (err) {
      setError(err.message)
    }
    setReloadKey((k) => k + 1)
  }

  async function deleteDeal(deal) {
    if (!window.confirm(`Delete deal "${deal.title}"? Its activities will be deleted too.`)) return
    setError('')
    try {
      await api(`/api/deals/${deal.id}`, { method: 'DELETE' })
    } catch (err) {
      setError(err.message)
    }
    setReloadKey((k) => k + 1)
  }

  function handleSaved() {
    setEditing(undefined)
    setReloadKey((k) => k + 1)
  }

  function startDrag(deal) {
    setTimeout(() => setDragged(deal), 0)
  }

  return (
    <>
      <h1>Deals</h1>
      <p className="muted">Drag a card to the next stage, or use the buttons on the card.</p>

      <div className="toolbar">
        <input
          type="search"
          placeholder="Search deals by title..."
          value={searchText}
          onChange={(e) => setSearchText(e.target.value)}
        />
        <select value={accountId} onChange={handleAccountFilter} aria-label="Filter by account">
          <option value="">All accounts</option>
          {accounts.map((a) => (
            <option key={a.id} value={a.id}>{a.name}</option>
          ))}
        </select>
        <span className="spacer" />
        <button className="btn btn-primary" onClick={() => setEditing(null)}>
          New deal
        </button>
      </div>

      {error && <p className="error">{error}</p>}
      {!board && !error && <p className="muted">Loading...</p>}

      <div className="board">
        {STAGES.map((stage) => {
          const column = board?.[stage]
          const items = column?.items ?? []
          const total = items.reduce((sum, d) => sum + Number(d.amount), 0)

          const canDrop = dragged !== null && ALLOWED_MOVES[dragged.stage].includes(stage)
          let dropClass = ''
          if (dragged) {
            if (canDrop) dropClass = ' drop-ok'
            else if (dragged.stage !== stage) dropClass = ' drop-no'
          }

          return (
            <section
              key={stage}
              className={`column column-${stage.toLowerCase()}${dropClass}`}
              onDragOver={(e) => {
                if (canDrop) e.preventDefault()
              }}
              onDrop={(e) => {
                e.preventDefault()
                if (canDrop) moveDeal(dragged, stage)
                setDragged(null)
              }}
            >
              <div className="column-header">
                <span className="column-title">
                  {STAGE_LABELS[stage]}
                  <span className="column-count">{column?.totalElements ?? 0}</span>
                </span>
                <span className="column-total">{formatAmount(total)}</span>
              </div>

              {items.map((deal) => (
                <DealCard
                  key={deal.id}
                  deal={deal}
                  dragging={dragged?.id === deal.id}
                  onMove={moveDeal}
                  onDragStart={startDrag}
                  onDragEnd={() => setDragged(null)}
                  onEdit={setEditing}
                  onDelete={deleteDeal}
                  onOpen={setViewing}
                />
              ))}

              {board && items.length === 0 && <p className="column-empty">No deals</p>}
              {column && column.totalElements > items.length && (
                <p className="note">Showing the first {items.length} of {column.totalElements}</p>
              )}
            </section>
          )
        })}
      </div>

      {editing !== undefined && (
        <Modal title={editing ? 'Edit deal' : 'New deal'} onClose={() => setEditing(undefined)}>
          <DealForm
            deal={editing}
            onSaved={handleSaved}
            onCancel={() => setEditing(undefined)}
          />
        </Modal>
      )}

      {viewing && (
        <Modal title={viewing.title} wide onClose={() => setViewing(null)}>
          <DealDetails deal={viewing} />
        </Modal>
      )}
    </>
  )
}