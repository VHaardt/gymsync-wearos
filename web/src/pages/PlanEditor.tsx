import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import { usePlans } from '../hooks/usePlans'
import { ExerciseList } from '../components/ExerciseList'
import { ExerciseForm } from '../components/ExerciseForm'
import { reorderExercises } from '../services/planService'
import type { Plan, Exercise } from '../../../shared/types'

export function PlanEditor() {
  const { planId } = useParams<{ planId: string }>()
  const { user } = useAuth()
  const { plans, update } = usePlans(user?.uid ?? null)
  const navigate = useNavigate()

  const [plan, setPlan] = useState<Plan | null>(null)
  const [editingExercise, setEditingExercise] = useState<Exercise | null | 'new'>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const found = plans.find((p) => p.id === planId)
    if (found) setPlan(found)
  }, [plans, planId])

  if (!plan) return <div style={{ padding: 24 }}>Caricamento...</div>

  const saveExercise = async (exercise: Exercise) => {
    setError(null)
    const existing = plan.exercises.find((e) => e.id === exercise.id)
    const updatedExercises = existing
      ? plan.exercises.map((e) => (e.id === exercise.id ? exercise : e))
      : [...plan.exercises, exercise]
    const updated = { ...plan, exercises: updatedExercises }
    setPlan(updated)
    try {
      await update(updated)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Errore nel salvataggio')
    }
    setEditingExercise(null)
  }

  const deleteExercise = async (exerciseId: string) => {
    setError(null)
    const updated = {
      ...plan,
      exercises: plan.exercises
        .filter((e) => e.id !== exerciseId)
        .map((e, i) => ({ ...e, order: i })),
    }
    setPlan(updated)
    try {
      await update(updated)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Errore nell\'eliminazione')
    }
  }

  const handleReorder = async (fromId: string, toId: string) => {
    setError(null)
    const fromIndex = plan.exercises.findIndex((e) => e.id === fromId)
    const toIndex = plan.exercises.findIndex((e) => e.id === toId)
    const reordered = reorderExercises(plan.exercises, fromIndex, toIndex)
    const updated = { ...plan, exercises: reordered }
    setPlan(updated)
    try {
      await update(updated)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Errore nel riordinamento')
    }
  }

  return (
    <div style={{ maxWidth: 700, margin: '0 auto', padding: 24 }}>
      <button onClick={() => navigate('/')}>← Indietro</button>
      <h1>{plan.name}</h1>

      {error && <p style={{ color: 'red', padding: '8px 0' }}>{error}</p>}

      <ExerciseList
        exercises={[...plan.exercises].sort((a, b) => a.order - b.order)}
        onReorder={handleReorder}
        onEdit={(ex) => setEditingExercise(ex)}
        onDelete={deleteExercise}
      />

      {editingExercise && (
        <ExerciseForm
          exercise={editingExercise === 'new' ? undefined : editingExercise}
          nextOrder={plan.exercises.length}
          onSave={saveExercise}
          onCancel={() => setEditingExercise(null)}
        />
      )}

      {!editingExercise && (
        <button onClick={() => setEditingExercise('new')} style={{ marginTop: 16 }}>
          + Aggiungi esercizio
        </button>
      )}
    </div>
  )
}
