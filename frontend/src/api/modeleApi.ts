import { http } from './http'
import type { CreateModeleDocumentDTO, ModeleDocumentDTO, UpdateModeleDocumentDTO } from '@/types/modeles'

export const modeleApi = {
  lister: async () => (await http.get<ModeleDocumentDTO[]>('/api/modeles-documents')).data,
  getById: async (id: number) => (await http.get<ModeleDocumentDTO>(`/api/modeles-documents/${id}`)).data,
  creer: async (payload: CreateModeleDocumentDTO) => (await http.post<ModeleDocumentDTO>('/api/modeles-documents', payload)).data,
  modifier: async (id: number, payload: UpdateModeleDocumentDTO) => (await http.put<ModeleDocumentDTO>(`/api/modeles-documents/${id}`, payload)).data,
  changerActivation: async (id: number, actif: boolean) => (await http.patch<ModeleDocumentDTO>(`/api/modeles-documents/${id}/activation`, actif)).data,
  supprimer: async (id: number) => (await http.delete<void>(`/api/modeles-documents/${id}`)).data,
}