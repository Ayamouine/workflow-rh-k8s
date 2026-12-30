export interface ApiErrorPayload {
  timestamp?: string
  status?: number
  error?: string
  message?: string
  details?: Record<string, string>
}

export interface ApiError extends Error {
  status?: number
  details?: Record<string, string>
  raw?: unknown
}

export interface PageResponseDTO<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface RechercheParams {
  recherche?: string
  statut?: string
  type?: string
  role?: string
  page?: number
  size?: number
}

export function buildSearchParams(params: RechercheParams): URLSearchParams {
  const searchParams = new URLSearchParams()
  if (params.recherche) searchParams.set('recherche', params.recherche)
  if (params.statut) searchParams.set('statut', params.statut)
  if (params.type) searchParams.set('type', params.type)
  if (params.role) searchParams.set('role', params.role)
  if (params.page !== undefined && params.page >= 0) searchParams.set('page', String(params.page))
  if (params.size !== undefined && params.size > 0) searchParams.set('size', String(params.size))
  return searchParams
}
