import React from 'react'
import Dashboard from './components/Dashboard'
import LoginCard from './components/LoginCard'
import { AuthProvider, useAuth } from './context/AuthContext'

function Shell() {
  const { isAuthenticated, profile, logout } = useAuth()
  const [view, setView] = React.useState('home')
  const navBtnClass = (target) => `nav-btn ${view === target ? 'nav-btn-active' : ''}`

  return (
    <main className="app-shell">
      <header className="topbar">
        <div className="brand-block">
          <p className="brand-kicker">Logistics Control</p>
          <h1>WMS Portal</h1>
        </div>
        {isAuthenticated && (
          <div className="topbar-right">
            <span className="user-pill">{profile?.name} ({profile?.email}) [{profile?.role}]</span>
            {profile?.role === 'ADMIN' && (
              <>
                <button className={navBtnClass('orders')} type="button" onClick={() => setView('orders')}>Past Orders</button>
                <button className={navBtnClass('inventory')} type="button" onClick={() => setView('inventory')}>Inventory Catalog</button>
                <button className={navBtnClass('tracking')} type="button" onClick={() => setView('tracking')}>Past Tracking</button>
                <button className={navBtnClass('home')} type="button" onClick={() => setView('home')}>Home</button>
              </>
            )}
            {profile?.role === 'MANAGER' && (
              <>
                <button className={navBtnClass('tracking')} type="button" onClick={() => setView('tracking')}>Past Tracking</button>
                <button className={navBtnClass('home')} type="button" onClick={() => setView('home')}>Home</button>
              </>
            )}
            <button className="danger-btn" onClick={logout}>Logout</button>
          </div>
        )}
      </header>

      {!isAuthenticated ? <LoginCard /> : <Dashboard view={view} />}
    </main>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <Shell />
    </AuthProvider>
  )
}
