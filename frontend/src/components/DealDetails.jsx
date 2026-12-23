import { formatAmount, formatDate, formatDateTime } from '../utils/format'
import { STAGE_LABELS } from '../utils/pipeline'
import ActivityTimeline from './ActivityTimeline'

export default function DealDetails({ deal }) {
  return (
    <>
      <div className="detail-head">
        <span className={`stage-pill stage-${deal.stage.toLowerCase()}`}>
          {STAGE_LABELS[deal.stage]}
        </span>
        <span className="deal-amount-lg">{formatAmount(deal.amount)}</span>
      </div>

      <dl className="detail-grid">
        <dt>Account</dt>
        <dd>{deal.accountName}</dd>
        <dt>Contact</dt>
        <dd>{deal.contactName ?? '-'}</dd>
        <dt>Owner</dt>
        <dd>{deal.ownerName}</dd>
        <dt>Expected close</dt>
        <dd>{formatDate(deal.expectedCloseDate)}</dd>
        <dt>Created</dt>
        <dd>{formatDateTime(deal.createdAt)}</dd>
        <dt>Last updated</dt>
        <dd>{formatDateTime(deal.updatedAt)}</dd>
      </dl>

      <h3>Activity</h3>
      <ActivityTimeline dealId={deal.id} />
    </>
  )
}