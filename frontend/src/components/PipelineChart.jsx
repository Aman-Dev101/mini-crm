import { useState } from 'react'
import { formatAmount } from '../utils/format'
import { STAGE_LABELS } from '../utils/pipeline'

export default function PipelineChart({ stages }) {
  const [metric, setMetric] = useState('value')

  const values = stages.map((s) => (metric === 'value' ? Number(s.totalAmount) : s.count))
  const max = Math.max(...values, 0)

  return (
    <div className="card">
      <div className="chart-head">
        <h3>Pipeline by stage</h3>
        <div className="segmented" role="group" aria-label="Chart metric">
          <button
            className={metric === 'value' ? 'active' : ''}
            onClick={() => setMetric('value')}
          >
            Value
          </button>
          <button
            className={metric === 'count' ? 'active' : ''}
            onClick={() => setMetric('count')}
          >
            Deals
          </button>
        </div>
      </div>

      <ul className="bars">
        {stages.map((s, i) => {
          // A stage with data always gets a visible sliver, even when it is tiny next to the biggest one.
          const width = max > 0 && values[i] > 0 ? Math.max(2, (values[i] / max) * 100) : 0
          return (
            <li key={s.stage} className="bar-row">
              <span className="bar-label">{STAGE_LABELS[s.stage]}</span>
              <div className="bar-track">
                <div className={`bar-fill bar-${s.stage.toLowerCase()}`} style={{ width: `${width}%` }} />
              </div>
              <span className="bar-value">
                {metric === 'value' ? formatAmount(s.totalAmount) : s.count}
              </span>
            </li>
          )
        })}
      </ul>
    </div>
  )
}