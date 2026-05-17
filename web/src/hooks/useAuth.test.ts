import { renderHook, act } from '@testing-library/react'
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { useAuth } from './useAuth'

const mockUser = { uid: 'user123', email: 'test@test.com', displayName: 'Test User' }
let authStateCallback: ((user: any) => void) | null = null

vi.mock('firebase/auth', () => ({
  onAuthStateChanged: vi.fn((_auth, cb) => {
    authStateCallback = cb
    return vi.fn()
  }),
  signInWithPopup: vi.fn().mockResolvedValue({ user: { uid: 'user123', email: 'test@test.com', displayName: 'Test User' } }),
  signOut: vi.fn().mockResolvedValue(undefined),
  GoogleAuthProvider: vi.fn(function () { return {} }),
}))

vi.mock('../firebase', () => ({ auth: {} }))

describe('useAuth', () => {
  beforeEach(() => { authStateCallback = null })

  it('inizia con user null e loading true', () => {
    const { result } = renderHook(() => useAuth())
    expect(result.current.user).toBeNull()
    expect(result.current.loading).toBe(true)
  })

  it('aggiorna user quando Firebase notifica il login', () => {
    const { result } = renderHook(() => useAuth())
    act(() => { authStateCallback?.(mockUser) })
    expect(result.current.user).toEqual(mockUser)
    expect(result.current.loading).toBe(false)
  })

  it('user diventa null al logout', () => {
    const { result } = renderHook(() => useAuth())
    act(() => { authStateCallback?.(mockUser) })
    act(() => { authStateCallback?.(null) })
    expect(result.current.user).toBeNull()
  })
})
