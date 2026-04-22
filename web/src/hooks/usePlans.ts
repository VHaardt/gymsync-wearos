import { useState, useEffect } from 'react'
import { subscribePlans, createPlan, updatePlan, deletePlan } from '../services/planService'
import type { Plan } from '../../../shared/types'

export function usePlans(userId: string | null) {
  const [plans, setPlans] = useState<Plan[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    if (!userId) { setPlans([]); setLoading(false); return }
    setLoading(true)
    const unsub = subscribePlans(userId, (p) => {
      setPlans(p)
      setLoading(false)
    })
    return unsub
  }, [userId])

  return {
    plans,
    loading,
    create: (name: string) => createPlan(userId!, name),
    update: (plan: Plan) => updatePlan(userId!, plan),
    remove: (planId: string) => deletePlan(userId!, planId),
  }
}
