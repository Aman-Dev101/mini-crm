import { useEffect, useState } from 'react'
import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'

const number = new Intl.NumberFormat('en-IN', { maximumFractionDigits: 2 })

export default function HomePage() {
  const { user } = useAuth()
  const [summary, setSummary] = useState(null)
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

  return (
    <>
      <h1>Welcome, {user.fullName}</h1>
      <p className="muted">
        {user.role === 'ADMIN' ? 'Showing all deals.' : 'Showing your own deals.'}
      </p>

      {error && <p className="error">{error}</p>}
      {!summary && !error && <p className="muted">Loading...</p>}

      {summary && (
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
      )}
    </>
  )
}