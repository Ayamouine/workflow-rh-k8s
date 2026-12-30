import type { TypeDocument } from '@/types/demandes'

export interface ModeleDocumentDTO {
  id: number
  code: string
  nom: string
  typeDocument: TypeDocument
  contenu: string
  active: boolean
  createdAt: string
  updatedAt: string
}

export interface CreateModeleDocumentDTO {
  code: string
  nom: string
  typeDocument: TypeDocument
  contenu: string
}

export interface UpdateModeleDocumentDTO {
  code?: string
  nom?: string
  typeDocument?: TypeDocument
  contenu?: string
}