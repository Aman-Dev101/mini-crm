import { Component } from 'react'

// Catches rendering errors in the page below it, so one bug does not blank the whole app.
export default class ErrorBoundary extends Component {
  state = { failed: false }

  static getDerivedStateFromError() {
    return { failed: true }
  }

  componentDidCatch(error, info) {
    console.error('UI error:', error, info.componentStack)
  }

  render() {
    if (this.state.failed) {
      return (
        <div className="card">
          <h2>Something went wrong</h2>
          <p className="muted">This page hit an unexpected error. Reloading usually fixes it.</p>
          <button className="btn btn-primary" onClick={() => window.location.reload()}>
            Reload the page
          </button>
        </div>
      )
    }
    return this.props.children
  }
}