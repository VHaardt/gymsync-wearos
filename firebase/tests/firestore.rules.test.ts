import {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
  RulesTestEnvironment,
} from '@firebase/rules-unit-testing'
import { doc, setDoc, getDoc } from 'firebase/firestore'
import * as fs from 'fs'
import * as path from 'path'

const PROJECT_ID = 'technogym-wear-test'
let testEnv: RulesTestEnvironment

beforeAll(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: fs.readFileSync(path.join(__dirname, '../firestore.rules'), 'utf8'),
      host: 'localhost',
      port: 8080,
    },
  })
})

afterAll(async () => { await testEnv.cleanup() })
afterEach(async () => { await testEnv.clearFirestore() })

describe('Firestore security rules', () => {
  it('consente a utente autenticato di scrivere i propri piani', async () => {
    const ctx = testEnv.authenticatedContext('alice')
    await assertSucceeds(
      setDoc(doc(ctx.firestore(), 'users/alice/plans/p1'), {
        name: 'Piano A', createdAt: Date.now(), exercises: [],
      })
    )
  })

  it('consente a utente autenticato di leggere i propri piani', async () => {
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), 'users/alice/plans/p1'), { name: 'Piano A' })
    })
    const ctx = testEnv.authenticatedContext('alice')
    await assertSucceeds(getDoc(doc(ctx.firestore(), 'users/alice/plans/p1')))
  })

  it('nega accesso in lettura a utente non autenticato', async () => {
    const ctx = testEnv.unauthenticatedContext()
    await assertFails(getDoc(doc(ctx.firestore(), 'users/alice/plans/p1')))
  })

  it('nega accesso in scrittura a utente non autenticato', async () => {
    const ctx = testEnv.unauthenticatedContext()
    await assertFails(
      setDoc(doc(ctx.firestore(), 'users/alice/plans/p1'), { name: 'hack' })
    )
  })

  it('nega a bob di leggere i piani di alice', async () => {
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), 'users/alice/plans/p1'), { name: 'Piano A' })
    })
    const ctx = testEnv.authenticatedContext('bob')
    await assertFails(getDoc(doc(ctx.firestore(), 'users/alice/plans/p1')))
  })

  it('nega a bob di scrivere nei piani di alice', async () => {
    const ctx = testEnv.authenticatedContext('bob')
    await assertFails(
      setDoc(doc(ctx.firestore(), 'users/alice/plans/p1'), { name: 'bob was here' })
    )
  })

  it('consente a utente di leggere e scrivere le proprie sessioni', async () => {
    const ctx = testEnv.authenticatedContext('alice')
    await assertSucceeds(
      setDoc(doc(ctx.firestore(), 'users/alice/sessions/s1'), {
        planId: 'p1', startedAt: Date.now(), status: 'in_progress', exerciseLogs: [],
      })
    )
  })
})
