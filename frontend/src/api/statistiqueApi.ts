import { http } from './http'
import type { StatistiquesDTO } from '@/types/statistiques'

export const statistiqueApi = {
  get: async () => (await http.get<StatistiquesDTO>('/api/statistiques')).data,
}