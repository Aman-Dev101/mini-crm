export default function Pagination({ page, totalPages, totalElements, onChange }) {
  if (!totalElements) return null

  return (
    <div className="pagination">
      <span className="muted">
        {totalElements} result{totalElements === 1 ? '' : 's'}
      </span>
      <div>
        <button className="btn btn-ghost btn-small" disabled={page === 0} onClick={() => onChange(page - 1)}>
          Previous
        </button>
        <span className="page-info">
          Page {page + 1} of {totalPages}
        </span>
        <button
          className="btn btn-ghost btn-small"
          disabled={page + 1 >= totalPages}
          onClick={() => onChange(page + 1)}
        >
          Next
        </button>
      </div>
    </div>
  )
}