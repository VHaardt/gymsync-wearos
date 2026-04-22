import { doc, collection, setDoc, updateDoc, deleteDoc, onSnapshot, query, orderBy } from 'firebase/firestore'
import { db } from '../firebase'
import type { Plan, Exercise } from '../../../shared/types'

function plansPath(userId: string) {
  return `users/${userId}/plans`
}

export async function createPlan(userId: string, name: string): Promise<string> {
  const id = crypto.randomUUID()
  const ref = doc(db, `${plansPath(userId)}/${id}`)
  await setDoc(ref, { id, name, createdAt: Date.now(), exercises: [] })
  return id
}

export async function updatePlan(userId: string, plan: Plan): Promise<void> {
  const ref = doc(db, `${plansPath(userId)}/${plan.id}`)
  await updateDoc(ref, { name: plan.name, exercises: plan.exercises })
}

export async function deletePlan(userId: string, planId: string): Promise<void> {
  const ref = doc(db, `users/${userId}/plans/${planId}`)
  await deleteDoc(ref)
}

export function subscribePlans(userId: string, onChange: (plans: Plan[]) => void): () => void {
  const q = query(collection(db, plansPath(userId)), orderBy('createdAt', 'desc'))
  return onSnapshot(q, (snap) => {
    const plans = snap.docs.map((d) => d.data() as Plan)
    onChange(plans)
  })
}

export function reorderExercises(exercises: Exercise[], fromIndex: number, toIndex: number): Exercise[] {
  const updated = [...exercises]
  const [moved] = updated.splice(fromIndex, 1)
  updated.splice(toIndex, 0, moved)
  return updated.map((ex, i) => ({ ...ex, order: i }))
}
