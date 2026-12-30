import { http } from './http'
import type { RoleResponseDTO } from '@/types/users'

export const roleApi = {
  list: async () => (await http.get<RoleResponseDTO[]>('/api/roles')).data,
}