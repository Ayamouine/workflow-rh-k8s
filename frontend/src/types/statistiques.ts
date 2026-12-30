import type { TypeDocument } from './demandes'

export interface StatistiquesDTO {
  total: number
  enAttente: number
  enCoursTraitement: number
  modificationDemandee: number
  validees: number
  rejetees: number
  annulees: number
  documentsDisponibles: number
  aTraiterPourMonRole: number
  parType: Partial<Record<TypeDocument, number>>
  delaiMoyenTraitementHeures: number
  tauxValidation: number
}