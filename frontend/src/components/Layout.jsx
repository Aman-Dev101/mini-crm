import { useEffect } from 'react'
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import ErrorBoundary from './ErrorBoundary'

const TITLES = {
  '/': 'Dashboard',
  '/accounts': 'Accounts',
  '/contacts': 'Contacts',
  '/deals': 'Deals',
}

export default function Layout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  // The browser tab shows the current page, and resets when the layout goes away (for example on logout).
  useEffect(() => {
    document.title = `${TITLES[location.pathname] ?? 'Page not found'} · Mini CRM`
    return () => {
      document.title = 'Mini CRM'
    }
  }, [location.pathname])

  function handleLogout() {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <div className="app">
      <header className="topbar">
        <span className="brand">Mini CRM</span>
        <nav className="nav">
          <NavLink to="/" end>Dashboard</NavLink>
          <NavLink to="/accounts">Accounts</NavLink>
          <NavLink to="/contacts">Contacts</NavLink>
          <NavLink to="/deals">Deals</NavLink>
        </nav>
        <div className="user">
          <span>{user.fullName}</span>
          <span className={`badge badge-${user.role.toLowerCase()}`}>
            {user.role === 'ADMIN' ? 'Admin' : 'Sales rep'}
          </span>
          <button className="btn btn-ghost" onClick={handleLogout}>Log out</button>
        </div>
      </header>
      <main className="content">
        <ErrorBoundary key={location.pathname}>
          <Outlet />
        </ErrorBoundary>
      </main>
    </div>
  )
}