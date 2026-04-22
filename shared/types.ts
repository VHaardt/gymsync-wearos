export type ExerciseKind = 'cardio' | 'strength'

export type WearExerciseType =
  | 'RUNNING'
  | 'BIKING'
  | 'STRENGTH_TRAINING'
  | 'HIGH_INTENSITY_INTERVAL_TRAINING'
  | 'YOGA'
  | 'ELLIPTICAL'

export interface Exercise {
  id: string
  name: string
  type: ExerciseKind
  exerciseType: WearExerciseType
  order: number
  // Cardio
  durationSeconds?: number
  targetDistanceMeters?: number
  targetSpeedKmh?: number
  // Strength
  sets?: number
  repsPerSet?: number
  weightKg?: number
  restSeconds?: number
}

export interface Plan {
  id: string
  name: string
  createdAt: number
  exercises: Exercise[]
}

export interface ExerciseLog {
  exerciseId: string
  setsCompleted?: number
  actualWeightKg?: number
  actualDurationSeconds?: number
  actualDistanceMeters?: number
  completedAt: number
}

export interface Session {
  id: string
  planId: string
  startedAt: number
  completedAt?: number
  status: 'in_progress' | 'completed' | 'incomplete'
  exerciseLogs: ExerciseLog[]
}
