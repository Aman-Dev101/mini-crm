export function formatDate(iso) {
  if (!iso) return '-'
  return new Date(iso).toLocaleDateString('en-IN', {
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