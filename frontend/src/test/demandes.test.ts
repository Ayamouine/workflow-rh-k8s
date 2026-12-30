import { describe, expect, it } from 'vitest'
import { isFinalDemande } from '@/utils/referenceData'

describe('demande helpers', () => {
  it('detects final statuses', () => {
    expect(isFinalDemande('ANNULEE')).toBe(true)
    expect(isFinalDemande('EN_ATTENTE')).toBe(false)
  })
})
