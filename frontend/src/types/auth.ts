export type RoleName = 'ADMIN' | 'EMPLOYE' | 'CHEF_SERVICE' | 'RH' | 'DIRECTION'

export interface LoginRequestDTO {
  email: string
  password: string
}

export interface LoginResponseDTO {
  token: string
  id: number
  email: string
  firstName: string
  lastName: string
  role: RoleName
  active: boolean
}

export interface AuthSession {
  token: string
  user: LoginResponseDTO
}

export interface DemanderReinitialisationDTO {
  email: string
}

export interface ReinitialiserMotDePasseDTO {
  token: string
  newPassword: string
}
