import { http } from './http'
import { buildSearchParams } from '@/types/api'
import type { PageResponseDTO } from '@/types/api'
import type {
  CreateDemandeDocumentDTO,
  DemandeDocumentResponseDTO,
  DemanderModificationDTO,
  DocumentDisponibleDTO,
  HistoriqueDemandeResponseDTO,
  PieceJustificativeResponseDTO,
  RejeterDemandeDocumentDTO,
  TraiterDemandeDocumentDTO,
  UpdateDemandeDocumentDTO,
} from '@/types/demandes'

export const demandeApi = {
  create: async (payload: CreateDemandeDocumentDTO) => (await http.post<DemandeDocumentResponseDTO>('/api/demandes-documents', payload)).data,
  createAvecPieces: async (payload: CreateDemandeDocumentDTO, files: File[]) => {
    const formData = new FormData()
    formData.append('donnees', new Blob([JSON.stringify(payload)], { type: 'application/json' }))
    files.forEach((file) => formData.append('pieces', file))
    return (await http.post<DemandeDocumentResponseDTO>('/api/demandes-documents', formData)).data
  },
  mine: async () => (await http.get<DemandeDocumentResponseDTO[]>('/api/demandes-documents/me')).data,
  list: async () => (await http.get<DemandeDocumentResponseDTO[]>('/api/demandes-documents')).data,
  getById: async (id: number) => (await http.get<DemandeDocumentResponseDTO>(`/api/demandes-documents/${id}`)).data,
  historique: async (id: number) => (await http.get<HistoriqueDemandeResponseDTO[]>(`/api/demandes-documents/${id}/historique`)).data,
  update: async (id: number, payload: UpdateDemandeDocumentDTO) => (await http.put<DemandeDocumentResponseDTO>(`/api/demandes-documents/${id}`, payload)).data,
  takeInCharge: async (id: number, payload: TraiterDemandeDocumentDTO) => (await http.patch<DemandeDocumentResponseDTO>(`/api/demandes-documents/${id}/prendre-en-charge`, payload)).data,
  requestModification: async (id: number, payload: DemanderModificationDTO) => (await http.patch<DemandeDocumentResponseDTO>(`/api/demandes-documents/${id}/demander-modification`, payload)).data,
  validate: async (id: number, payload: TraiterDemandeDocumentDTO) => (await http.patch<DemandeDocumentResponseDTO>(`/api/demandes-documents/${id}/valider`, payload)).data,
  reject: async (id: number, payload: RejeterDemandeDocumentDTO) => (await http.patch<DemandeDocumentResponseDTO>(`/api/demandes-documents/${id}/rejeter`, payload)).data,
  setDocumentAvailable: async (id: number, payload: DocumentDisponibleDTO) => (await http.patch<DemandeDocumentResponseDTO>(`/api/demandes-documents/${id}/document-disponible`, payload)).data,
  uploadDocument: async (id: number, file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return (await http.post<DemandeDocumentResponseDTO>(`/api/demandes-documents/${id}/document`, formData)).data
  },
  genererPdf: async (id: number) => (await http.post<DemandeDocumentResponseDTO>(`/api/demandes-documents/${id}/generer-pdf`)).data,
  apposerCachet: async (id: number) => (await http.post<DemandeDocumentResponseDTO>(`/api/demandes-documents/${id}/cachet`)).data,
  downloadDocument: async (id: number) => (await http.get<Blob>(`/api/demandes-documents/${id}/document`, { responseType: 'blob' })).data,
  listPieces: async (id: number) => (await http.get<PieceJustificativeResponseDTO[]>(`/api/demandes-documents/${id}/pieces-justificatives`)).data,
  uploadPiece: async (id: number, file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return (await http.post<PieceJustificativeResponseDTO>(`/api/demandes-documents/${id}/pieces-justificatives`, formData)).data
  },
  downloadPiece: async (id: number, pieceId: number) => (await http.get<Blob>(`/api/demandes-documents/${id}/pieces-justificatives/${pieceId}`, { responseType: 'blob' })).data,
  deletePiece: async (id: number, pieceId: number) => (await http.delete<void>(`/api/demandes-documents/${id}/pieces-justificatives/${pieceId}`)).data,
  recherche: async (params: { recherche?: string; statut?: string; type?: string; demandeurEmail?: string; dateDebut?: string; dateFin?: string; page?: number; size?: number }) => {
    const searchParams = buildSearchParams(params)
    const query = searchParams.toString()
    return (await http.get<PageResponseDTO<DemandeDocumentResponseDTO>>(`/api/demandes-documents/recherche${query ? `?${query}` : ''}`)).data
  },
  exporter: async (params: { recherche?: string; statut?: string; type?: string; demandeurEmail?: string; dateDebut?: string; dateFin?: string }) => {
    const searchParams = buildSearchParams(params)
    const query = searchParams.toString()
    return (await http.get<Blob>(`/api/demandes-documents/export${query ? `?${query}` : ''}`, { responseType: 'blob' })).data
  },
  cancel: async (id: number) => (await http.patch<void>(`/api/demandes-documents/${id}/annuler`)).data,
}
