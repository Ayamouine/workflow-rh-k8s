import { http } from './http'
import type { LoginRequestDTO, LoginResponseDTO, DemanderReinitialisationDTO, ReinitialiserMotDePasseDTO } from '@/types/auth'

export const authApi = {
  login: async (payload: LoginRequestDTO): Promise<LoginResponseDTO> => {
    const response = await http.post<LoginResponseDTO>('/api/auth/login', payload)
    return response.data
  },

  demanderReinitialisation: async (payload: DemanderReinitialisationDTO): Promise<{ message: string }> => {
    const response = await http.post<{ message: string }>('/api/auth/reset-password/request', payload)
    return response.data
  },

  reinitialiserMotDePasse: async (payload: ReinitialiserMotDePasseDTO): Promise<{ message: string }> => {
    const response = await http.post<{ message: string }>('/api/auth/reset-password', payload)
    return response.data
  },
}
