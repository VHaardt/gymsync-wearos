import { describe, it, expect, vi, beforeEach } from 'vitest'
import { createPlan, updatePlan, deletePlan, reorderExercises } from './planService'
import type { Plan, Exercise } from '../../../shared/types'

const {
  mockSetDoc,
  mockUpdateDoc,
  mockDeleteDoc,
  mockDoc,
  mockCollection,
} = vi.hoisted(() => ({
  mockSetDoc: vi.fn().mockResolvedValue(undefined),
  mockUpdateDoc: vi.fn().mockResolvedValue(undefined),
  mockDeleteDoc: vi.fn().mockResolvedValue(undefined),
  mockDoc: vi.fn().mockReturnValue('docRef'),
  mockCollection: vi.fn().mockReturnValue('colRef'),
}))

vi.mock('firebase/firestore', () => ({
  doc: mockDoc,
  collection: mockCollection,
  setDoc: mockSetDoc,
  updateDoc: mockUpdateDoc,
  deleteDoc: mockDeleteDoc,
  serverTimestamp: vi.fn(() => 123456789),
  onSnapshot: vi.fn(),
  query: vi.fn(),
  orderBy: vi.fn(),
}))
vi.mock('../firebase', () => ({ db: {} }))

const userId = 'user123'

const mockExercise: Exercise = {
  id: 'ex1',
  name: 'Curl con bilancere',
  type: 'strength',
  exerciseType: 'STRENGTH_TRAINING',
  order: 0,
  sets: 3,
  repsPerSet: 8,
  weightKg: 10,
  restSeconds: 60,
}

describe('planService', () => {
  beforeEach(() => { vi.clearAllMocks() })

  it('createPlan chiama setDoc con i dati corretti', async () => {
    await createPlan(userId, 'Piano A')
    expect(mockSetDoc).toHaveBeenCalledTimes(1)
    const callArg = mockSetDoc.mock.calls[0][1]
    expect(callArg.name).toBe('Piano A')
    expect(callArg.exercises).toEqual([])
  })

  it('updatePlan chiama updateDoc con exercises aggiornati', async () => {
    const plan: Plan = {
      id: 'plan1',
      name: 'Piano A',
      createdAt: Date.now(),
      exercises: [mockExercise],
    }
    await updatePlan(userId, plan)
    expect(mockUpdateDoc).toHaveBeenCalledTimes(1)
    const callArg = mockUpdateDoc.mock.calls[0][1]
    expect(callArg.exercises).toHaveLength(1)
    expect(callArg.exercises[0].id).toBe('ex1')
  })

  it('deletePlan chiama deleteDoc con il path corretto', async () => {
    await deletePlan(userId, 'plan1')
    expect(mockDeleteDoc).toHaveBeenCalledTimes(1)
    expect(mockDoc).toHaveBeenCalledWith({}, 'users/user123/plans/plan1')
  })

  it('reorderExercises aggiorna il campo order correttamente', () => {
    const exercises: Exercise[] = [
      { ...mockExercise, id: 'ex1', order: 0 },
      { ...mockExercise, id: 'ex2', order: 1 },
      { ...mockExercise, id: 'ex3', order: 2 },
    ]
    const reordered = reorderExercises(exercises, 0, 2)
    expect(reordered[0].id).toBe('ex2')
    expect(reordered[1].id).toBe('ex3')
    expect(reordered[2].id).toBe('ex1')
    expect(reordered[0].order).toBe(0)
    expect(reordered[1].order).toBe(1)
    expect(reordered[2].order).toBe(2)
  })
})
