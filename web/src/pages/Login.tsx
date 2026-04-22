import { useAuth } from '../hooks/useAuth'

export function Login() {
  const { login } = useAuth()
  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', marginTop: 120 }}>
      <h1>GymSync</h1>
      <p>Collega i tuoi allenamenti Technogym allo smartwatch</p>
      <button onClick={login} style={{ padding: '12px 24px', fontSize: 16, cursor: 'pointer' }}>
        Accedi con Google
      </button>
    </div>
  )
}
