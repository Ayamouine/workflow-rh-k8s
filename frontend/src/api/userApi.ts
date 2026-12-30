import { http } from './http'
import { buildSearchParams } from '@/types/api'
import type { PageResponseDTO } from '@/types/api'
import type { CreateUserDTO, UpdateUserDTO, UserResponseDTO } from '@/types/users'

export const userApi = {
  me: async () => (await http.get<UserResponseDTO>('/api/profil/me')).data,
  list: async () => (await http.get<UserResponseDTO[]>('/api/users')).data,
  recherche: async (params: { recherche?: string; role?: string; page?: number; size?: number }) => {
    const searchParams = buildSearchParams(params)
    const query = searchParams.toString()
    return (await http.get<PageResponseDTO<UserResponseDTO>>(`/api/users/recherche${query ? `?${query}` : ''}`)).data
  },
  getById: async (id: number) => (await http.get<UserResponseDTO>(`/api/users/${id}`)).data,
  create: async (payload: CreateUserDTO) => (await http.post<UserResponseDTO>('/api/users', payload)).data,
  update: async (id: number, payload: UpdateUserDTO) => (await http.put<UserResponseDTO>(`/api/users/${id}`, payload)).data,
  remove: async (id: number) => (await http.delete<void>(`/api/users/${id}`)).data,
}
