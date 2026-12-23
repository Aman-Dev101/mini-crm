import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import PipelineChart from '../components/PipelineChart'
import { formatAmount, formatDate } from '../utils/format'

const number = new Intl.NumberFormat('en-IN', { maximumFractionDigits: 2 })

export default function HomePage() {
  const { user } = useAuth()
  const [summary, setSummary] = useState(null)
  const [closing, setClosing] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    let cancelled = false
    api('/api/dashboard')
      .then((data) => {
        if (!cancelled) setSummary(data)
      })
      .catch((err) => {
        if (!cancelled) setError(err.message)
      })
    return () => {
      cancelled = true
    }
  }, [])

  // Open deals with a close date, earliest first. Built from the existing deals API, no new endpoint needed.
  useEffect(() => {
    let cancelled = false
    Promise.all([
      api('/api/deals?stage=LEAD&size=100'),
      api('/api/deals?stage=QUALIFIED&size=100'),
    ])
      .then(([leads, qualified]) => {
        if (cancelled) return
        const open = [...leads.items, ...qualified.items]
          .filter((d) => d.expectedCloseDate)
          .sort((a, b) => a.expectedCloseDate.localeCompare(b.expectedCloseDate)) // ISO dates sort as text
        setClosing({
          today: new Date().toLocaleDateString('en-CA'), // YYYY-MM-DD in local time
          items: open.slice(0, 5),
        })
      })
      .catch((err) => {
        if (!cancelled) setError(err.message)
      })
    return () => {
      cancelled = true
    }
  }, [])

  return (
    <>
      <h1>Welcome, {user.fullName}</h1>
      <p className="muted">
        {user.role === 'ADMIN' ? 'Showing all deals.' : 'Showing your own deals.'}
      </p>

      {error && <p className="error">{error}</p>}
      {!summary && !error && <p className="muted">Loading...</p>}

      {summary && (
        <>
          <div className="stats">
            <div className="card stat">
              <span className="stat-label">Deals</span>
              <span className="stat-value">{summary.totalDeals}</span>
            </div>
            <div className="card stat">
              <span className="stat-label">Open pipeline</span>
              <span className="stat-value">{number.format(summary.openPipelineValue)}</span>
            </div>
            <div className="card stat">
              <span className="stat-label">Won</span>
              <span className="stat-value">{number.format(summary.wonValue)}</span>
            </div>
            <div className="card stat">
              <span className="stat-label">Win rate</span>
              <span className="stat-value">
                {summary.winRatePercent == null ? '-' : `${summary.winRatePercent}%`}
              </span>
            </div>
          </div>

          <div className="dashboard-grid">
            <PipelineChart stages={summary.stages} />

            <div className="card">
              <h3>Closing soon</h3>
              {!closing && <p className="muted">Loading...</p>}
              {closing && closing.items.length === 0 && (
                <p className="muted">No open deals with a close date.</p>
              )}
              <ul className="closing-list">
                {closing?.items.map((d) => {
                  const overdue = d.expectedCloseDate < closing.today
                  return (
                    <li key={d.id} className="closing-item">
                      <div>
                        <div className="closing-title">{d.title}</div>
                        <div className="deal-meta">
                          {d.accountName} · {formatAmount(d.amount)}
                        </div>
                      </div>
                      <span className={overdue ? 'overdue' : 'muted'}>
                        {formatDate(d.expectedCloseDate)}
                        {overdue ? ' · overdue' : ''}
                      </span>
                    </li>
                  )
                })}
              </ul>
              <Link to="/deals">Open the pipeline board</Link>
            </div>
          </div>
        </>
      )}
    </>
  )
}