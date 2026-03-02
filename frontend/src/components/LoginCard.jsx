import { useState } from 'react'
import { useAuth } from '../context/AuthContext'

const roles = [
  { key: 'ADMIN', title: 'Admin Login', icon: '👑', description: 'System Controller' },
  { key: 'MANAGER', title: 'Manager Login', icon: '🏢', description: 'Operational Supervisor' },
  { key: 'STAFF', title: 'Staff Login', icon: '👷', description: 'Execution Layer' },
]

export default function LoginCard() {
  const { loginWithCredentials } = useAuth()
  const [selectedRole, setSelectedRole] = useState('ADMIN')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')

  const onSubmit = async (e) => {
    e.preventDefault()
    try {
      setError('')
      await loginWithCredentials({ email, password, role: selectedRole })
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed')
    }
  }

  return (
    <section className="card login-card">
      <p className="eyebrow">Secure Access</p>
      <h1>Logistics Warehouse Management</h1>
      <p className="subtle">Select a role and login with credentials.</p>

      <div className="role-grid">
        {roles.map((role) => (
          <button
            type="button"
            key={role.key}
            className={`role-option ${selectedRole === role.key ? 'role-option-active' : ''}`}
            onClick={() => setSelectedRole(role.key)}
          >
            <strong>{role.icon} {role.title}</strong>
            <small>{role.description}</small>
          </button>
        ))}
      </div>

      <form onSubmit={onSubmit} className="form-grid">
        <input
          type="email"
          placeholder="Email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />
        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />
        <button type="submit">Login as {selectedRole}</button>
      </form>

      <p className="hint">Default users: admin@wms.local / Admin@123, manager@wms.local / Manager@123, staff@wms.local / Staff@123</p>
      {error && <p className="error">{error}</p>}
    </section>
  )
}
