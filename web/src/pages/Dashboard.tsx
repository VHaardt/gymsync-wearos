import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { usePlans } from '../hooks/usePlans'

export function Dashboard() {
  const { user, logout } = useAuth()
  const { plans, loading, create, remove } = usePlans(user?.uid ?? null)
  const [newName, setNewName] = useState('')
  const [error, setError] = useState<string | null>(null)
  const navigate = useNavigate()

  const handleCreate = async () => {
    const name = newName.trim()
    if (!name) return
    setError(null)
    try {
      const id = await create(name)
      setNewName('')
      navigate(`/plans/${id}`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Errore nella creazione del piano')
    }
  }

  const handleDelete = async (planId: string) => {
    if (!confirm('Eliminare il piano?')) return
    setError(null)
    try {
      await remove(planId)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Errore nell\'eliminazione del piano')
    }
  }

  if (loading) return <div style={{ padding: 24 }}>Caricamento piani...</div>

  return (
    <div style={{ maxWidth: 600, margin: '0 auto', padding: 24 }}>
      {error && <p style={{ color: 'red', padding: '8px 0' }}>{error}</p>}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1>I tuoi piani</h1>
        <button onClick={() => logout().catch((err: Error) => setError(err.message))}>Esci</button>
      </div>

      <div style={{ display: 'flex', gap: 8, marginBottom: 24 }}>
        <input
          value={newName}
          onChange={(e) => setNewName(e.target.value)}
          placeholder="Nome nuovo piano"
          style={{ flex: 1, padding: 8 }}
          onKeyDown={(e) => { if (e.key === 'Enter') handleCreate() }}
        />
        <button onClick={handleCreate}>Crea</button>
      </div>

      {plans.length === 0 && <p>Nessun piano ancora. Creane uno!</p>}

      <ul style={{ listStyle: 'none', padding: 0 }}>
        {plans.map((plan) => (
          <li key={plan.id} style={{ display: 'flex', justifyContent: 'space-between', padding: '12px 0', borderBottom: '1px solid #eee' }}>
            <span
              onClick={() => navigate(`/plans/${plan.id}`)}
              style={{ cursor: 'pointer', fontWeight: 500 }}
            >
              {plan.name}
            </span>
            <div style={{ display: 'flex', gap: 8 }}>
              <button onClick={() => navigate(`/plans/${plan.id}`)}>Modifica</button>
              <button onClick={() => handleDelete(plan.id)} style={{ color: 'red' }}>Elimina</button>
            </div>
          </li>
        ))}
      </ul>
    </div>
  )
}
