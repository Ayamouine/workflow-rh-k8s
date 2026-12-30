import type { RoleName } from './auth'

export interface UserProfileDTO {
  id?: number | null
  userId?: number | null
  telephone?: string | null
  cin?: string | null
  etablissement?: string | null
}

export interface CreateUserDTO {
  firstName: string
  lastName: string
  email: string
  password: string
  roleId: number
  profile?: UserProfileDTO
}

export interface UpdateUserDTO {
  firstName?: string
  lastName?: string
  email?: string
  password?: string
  roleId?: number
  profile?: UserProfileDTO
}

export interface UserResponseDTO {
  id: number
  firstName: string
  lastName: string
  email: string
  role: RoleName
  active: boolean
  createdAt: string
  profile?: UserProfileDTO | null
}

export interface RoleOption {
  id: number
  name: RoleName
  label: string
}

export interface RoleResponseDTO {
  id: number
  name: RoleName
}
