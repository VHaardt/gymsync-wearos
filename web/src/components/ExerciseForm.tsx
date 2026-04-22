import { useState } from 'react'
import type { Exercise, ExerciseKind, WearExerciseType } from '../../../shared/types'

const EXERCISE_TYPES: { label: string; value: WearExerciseType }[] = [
  { label: 'Corsa', value: 'RUNNING' },
  { label: 'Bici / Cyclette', value: 'BIKING' },
  { label: 'Forza / Pesi', value: 'STRENGTH_TRAINING' },
  { label: 'HIIT', value: 'HIGH_INTENSITY_INTERVAL_TRAINING' },
  { label: 'Yoga', value: 'YOGA' },
  { label: 'Ellittica', value: 'ELLIPTICAL' },
]

interface Props {
  exercise?: Exercise
  nextOrder: number
  onSave: (exercise: Exercise) => void
  onCancel: () => void
}

export function ExerciseForm({ exercise, nextOrder, onSave, onCancel }: Props) {
  const [name, setName] = useState(exercise?.name ?? '')
  const [kind, setKind] = useState<ExerciseKind>(exercise?.type ?? 'strength')
  const [exerciseType, setExerciseType] = useState<WearExerciseType>(exercise?.exerciseType ?? 'STRENGTH_TRAINING')
  // Strength
  const [sets, setSets] = useState(exercise?.sets ?? 3)
  const [reps, setReps] = useState(exercise?.repsPerSet ?? 10)
  const [weight, setWeight] = useState(exercise?.weightKg ?? 0)
  const [rest, setRest] = useState(exercise?.restSeconds ?? 60)
  // Cardio
  const [duration, setDuration] = useState(exercise?.durationSeconds ?? 600)
  const [distance, setDistance] = useState(exercise?.targetDistanceMeters ?? 0)
  const [speed, setSpeed] = useState(exercise?.targetSpeedKmh ?? 0)

  const handleSave = () => {
    if (!name.trim()) { alert('Inserisci un nome'); return }
    const base = {
      id: exercise?.id ?? crypto.randomUUID(),
      name: name.trim(),
      type: kind,
      exerciseType,
      order: exercise?.order ?? nextOrder,
    }
    if (kind === 'strength') {
      onSave({ ...base, sets, repsPerSet: reps, weightKg: weight, restSeconds: rest })
    } else {
      onSave({
        ...base,
        durationSeconds: duration,
        ...(distance > 0 && { targetDistanceMeters: distance }),
        ...(speed > 0 && { targetSpeedKmh: speed }),
      })
    }
  }

  return (
    <div style={{ border: '1px solid #ccc', padding: 16, borderRadius: 8, marginBottom: 16 }}>
      <div style={{ marginBottom: 8 }}>
        <label>Nome: </label>
        <input value={name} onChange={(e) => setName(e.target.value)} style={{ width: '100%', padding: 6 }} />
      </div>

      <div style={{ marginBottom: 8 }}>
        <label>Tipo: </label>
        <select value={kind} onChange={(e) => setKind(e.target.value as ExerciseKind)}>
          <option value="strength">Forza</option>
          <option value="cardio">Cardio</option>
        </select>
      </div>

      <div style={{ marginBottom: 8 }}>
        <label>Tracker WearOS: </label>
        <select value={exerciseType} onChange={(e) => setExerciseType(e.target.value as WearExerciseType)}>
          {EXERCISE_TYPES.map((t) => (
            <option key={t.value} value={t.value}>{t.label}</option>
          ))}
        </select>
      </div>

      {kind === 'strength' && (
        <>
          <div style={{ display: 'flex', gap: 12, marginBottom: 8 }}>
            <label>Serie: <input type="number" value={sets} onChange={(e) => setSets(+e.target.value)} style={{ width: 60 }} /></label>
            <label>Rip.: <input type="number" value={reps} onChange={(e) => setReps(+e.target.value)} style={{ width: 60 }} /></label>
            <label>Peso (kg): <input type="number" value={weight} step="0.5" onChange={(e) => setWeight(+e.target.value)} style={{ width: 70 }} /></label>
          </div>
          <div style={{ marginBottom: 8 }}>
            <label>Pausa (sec): <input type="number" value={rest} onChange={(e) => setRest(+e.target.value)} style={{ width: 70 }} /></label>
          </div>
        </>
      )}

      {kind === 'cardio' && (
        <>
          <div style={{ display: 'flex', gap: 12, marginBottom: 8 }}>
            <label>Durata (sec): <input type="number" value={duration} onChange={(e) => setDuration(+e.target.value)} style={{ width: 80 }} /></label>
            <label>Distanza (m): <input type="number" value={distance} onChange={(e) => setDistance(+e.target.value)} style={{ width: 80 }} /></label>
            <label>Vel. target (km/h): <input type="number" value={speed} step="0.5" onChange={(e) => setSpeed(+e.target.value)} style={{ width: 80 }} /></label>
          </div>
        </>
      )}

      <div style={{ display: 'flex', gap: 8 }}>
        <button onClick={handleSave}>Salva esercizio</button>
        <button onClick={onCancel}>Annulla</button>
      </div>
    </div>
  )
}
