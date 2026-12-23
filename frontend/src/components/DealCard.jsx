import { ALLOWED_MOVES, MOVE_LABELS } from '../utils/pipeline'
import { formatAmount, formatDate } from '../utils/format'

export default function DealCard({
  deal,
  dragging,
  onMove,
  onDragStart,
  onDragEnd,
  onEdit,
  onDelete,
  onOpen,
}) {
  const moves = ALLOWED_MOVES[deal.stage]
  const movable = moves.length > 0

  function handleDragStart(event) {
    event.dataTransfer.effectAllowed = 'move'
    event.dataTransfer.setData('text/plain', String(deal.id)) // Firefox needs some data to start a drag
    onDragStart(deal)
  }

  return (
    <div
      className={`deal-card${movable ? ' movable' : ''}${dragging ? ' dragging' : ''}`}
      draggable={movable}
      onDragStart={handleDragStart}
      onDragEnd={onDragEnd}
    >
      <div
        className="deal-title clickable"
        role="button"
        tabIndex={0}
        onClick={() => onOpen?.(deal)}
        onKeyDown={(e) => {
          if (e.key === 'Enter') onOpen?.(deal)
        }}
      >
        {deal.title}
      </div>
      <div className="deal-meta">
        {deal.accountName}
        {deal.contactName ? ` · ${deal.contactName}` : ''}
      </div>
      <div className="deal-amount">{formatAmount(deal.amount)}</div>
      <div className="deal-meta">
        {deal.expectedCloseDate ? `Close ${formatDate(deal.expectedCloseDate)}` : 'No close date'}
        {' · '}
        {deal.ownerName}
      </div>

      <div className="deal-actions">
        {moves.map((stage) => (
          <button
            key={stage}
            className={`btn btn-small ${stage === 'LOST' ? 'btn-danger' : 'btn-ghost'}`}
            onClick={() => onMove(deal, stage)}
          >
            {MOVE_LABELS[stage]}
          </button>
        ))}
        {onEdit && (
          <button className="btn btn-ghost btn-small" onClick={() => onEdit(deal)}>
            Edit
          </button>
        )}
        {onDelete && (
          <button className="btn btn-danger btn-small" onClick={() => onDelete(deal)}>
            Delete
          </button>
        )}
      </div>
    </div>
  )
}