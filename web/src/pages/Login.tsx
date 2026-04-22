import { useState } from 'react'
import { useAuth } from '../hooks/useAuth'

export function Login() {
  const { login } = useAuth()
  const [error, setError] = useState<string | null>(null)

  const handleLogin = () => {
    setError(null)
    login().catch((err: Error) => setError(err.message))
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', marginTop: 120 }}>
      <h1>GymSync</h1>
      <p>Collega i tuoi allenamenti Technogym allo smartwatch</p>
      <button onClick={handleLogin} style={{ padding: '12px 24px', fontSize: 16, cursor: 'pointer' }}>
        Accedi con Google
      </button>
      {error && <p style={{ color: 'red', marginTop: 12 }}>{error}</p>}
    </div>
  )
}
