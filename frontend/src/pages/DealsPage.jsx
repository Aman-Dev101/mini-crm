import { useEffect, useState } from 'react'
import { api } from '../api/client'
import DealCard from '../components/DealCard'
import useDebounce from '../hooks/useDebounce'
import { formatAmount } from '../utils/format'
import { ALLOWED_MOVES, STAGES, STAGE_LABELS, isFinalStage } from '../utils/pipeline'

const COLUMN_LIMIT = 100

export default function DealsPage() {
  const [searchText, setSearchText] = useState('')
  const search = useDebounce(searchText)
  const [board, setBoard] = useState(null)
  const [error, setError] = useState('')
  const [dragged, setDragged] = useState(null)
  const [reloadKey, setReloadKey] = useState(0)

  // One request per column, all in parallel.
  useEffect(() => {
    let cancelled = false
    Promise.all(
      STAGES.map((stage) =>
        api(`/api/deals?${new URLSearchParams({ stage, search, size: COLUMN_LIMIT })}`),
      ),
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
  }, [search, reloadKey])

  async function moveDeal(deal, stage) {
    if (isFinalStage(stage)) {
      const label = STAGE_LABELS[stage].toLowerCase()
      if (!window.confirm(`Mark "${deal.title}" as ${label}? This is final.`)) return
    }
    setError('')
    try {
      await api(`/api/deals/${deal.id}/stage`, { method: 'PATCH', body: { stage } })
    } catch (err) {
      setError(err.message) // for example a 409 if the server rejects the move
    }
    setReloadKey((k) => k + 1) // reload either way, so the board always shows the server's truth
  }

  function startDrag(deal) {
    // Deferred so the re-render does not interfere with the browser starting the drag.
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
        <span className="spacer" />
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
                if (canDrop) e.preventDefault() // tells the browser this is a valid drop target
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
    </>
  )
}