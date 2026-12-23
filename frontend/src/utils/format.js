const amountFormat = new Intl.NumberFormat('en-IN', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
})

export function formatAmount(value) {
  return amountFormat.format(Number(value))
}

// Handles both timestamps ("2026-12-19T02:47:17Z") and date-only values ("2027-02-15").
export function formatDate(value) {
  if (!value) return '-'
  const date = /^\d{4}-\d{2}-\d{2}$/.test(value) ? new Date(`${value}T00:00:00`) : new Date(value)
  return date.toLocaleDateString('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  })
}

// Only http(s) links are rendered as clickable, so a saved "javascript:..." value can never become a link.
export function isHttpUrl(value) {
  return /^https?:\/\//i.test(value ?? '')
}

export function blankToNull(value) {
  const trimmed = value.trim()
  return trimmed === '' ? null : trimmed
}
export function formatDateTime(iso) {
  if (!iso) return '-'
  return new Date(iso).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })
}