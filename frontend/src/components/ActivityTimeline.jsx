import { useEffect, useState } from 'react'
import { api } from '../api/client'
import { TYPE_LABELS } from '../utils/activity'
import { formatDateTime } from '../utils/format'
import Pagination from './Pagination'

const PAGE_SIZE = 10

export default function ActivityTimeline({ dealId }) {
  const [page, setPage] = useState(0)
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    let cancelled = false
    api(`/api/deals/${dealId}/activities?${new URLSearchParams({ page, size: PAGE_SIZE })}`)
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
  }, [dealId, page])

  return (
    <>
      {error && <p className="error">{error}</p>}
      {!data && !error && <p className="muted">Loading...</p>}
      {data && data.items.length === 0 && <p className="muted">No activity logged yet.</p>}

      <ul className="timeline">
        {data?.items.map((a) => (
          <li key={a.id} className="timeline-item">
            <div className="timeline-head">
              <span className={`type-badge type-${a.type.toLowerCase()}`}>{TYPE_LABELS[a.type]}</span>
              <span className="timeline-meta">
                {a.userName} · {formatDateTime(a.activityDate)}
              </span>
            </div>
            {a.notes && <p className="timeline-notes">{a.notes}</p>}
          </li>
        ))}
      </ul>

      {data && (
        <Pagination
          page={data.page}
          totalPages={data.totalPages}
          totalElements={data.totalElements}
          onChange={setPage}
        />
      )}
    </>
  )
}