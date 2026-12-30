import { http } from './http'
import type { HistoriqueDemandeResponseDTO } from '@/types/demandes'

export const auditApi = {
  journal: async () => (await http.get<HistoriqueDemandeResponseDTO[]>('/api/audit')).data,
}
