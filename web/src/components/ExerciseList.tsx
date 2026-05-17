import { DndContext, closestCenter } from '@dnd-kit/core'
import type { DragEndEvent } from '@dnd-kit/core'
import { SortableContext, verticalListSortingStrategy, useSortable } from '@dnd-kit/sortable'
import { CSS } from '@dnd-kit/utilities'
import type { Exercise } from '../../../shared/types'

function SortableExercise({ exercise, onEdit, onDelete }: {
  exercise: Exercise
  onEdit: () => void
  onDelete: () => void
}) {
  const { attributes, listeners, setNodeRef, transform, transition } = useSortable({ id: exercise.id })
  const style = { transform: CSS.Transform.toString(transform), transition }

  return (
    <li ref={setNodeRef} style={{ ...style, display: 'flex', alignItems: 'center', gap: 8, padding: '8px 0', borderBottom: '1px solid #eee' }}>
      <span {...attributes} {...listeners} style={{ cursor: 'grab', fontSize: 18 }}>⠿</span>
      <span style={{ flex: 1 }}>
        <strong>{exercise.name}</strong>
        {exercise.type === 'strength'
          ? ` — ${exercise.sets}×${exercise.repsPerSet} a ${exercise.weightKg}kg, ${exercise.restSeconds}s pausa`
          : ` — ${exercise.durationSeconds}s`}
      </span>
      <button onClick={onEdit}>Modifica</button>
      <button onClick={onDelete} style={{ color: 'red' }}>✕</button>
    </li>
  )
}

interface Props {
  exercises: Exercise[]
  onReorder: (fromId: string, toId: string) => void
  onEdit: (exercise: Exercise) => void
  onDelete: (exerciseId: string) => void
}

export function ExerciseList({ exercises, onReorder, onEdit, onDelete }: Props) {
  const handleDragEnd = (event: DragEndEvent) => {
    const { active, over } = event
    if (over && active.id !== over.id) {
      onReorder(active.id as string, over.id as string)
    }
  }

  return (
    <DndContext collisionDetection={closestCenter} onDragEnd={handleDragEnd}>
      <SortableContext items={exercises.map((e) => e.id)} strategy={verticalListSortingStrategy}>
        <ul style={{ listStyle: 'none', padding: 0 }}>
          {exercises.map((ex) => (
            <SortableExercise
              key={ex.id}
              exercise={ex}
              onEdit={() => onEdit(ex)}
              onDelete={() => onDelete(ex.id)}
            />
          ))}
        </ul>
      </SortableContext>
    </DndContext>
  )
}
