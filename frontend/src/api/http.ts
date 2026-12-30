import axios, { AxiosError, type InternalAxiosRequestConfig } from 'axios'
import type { ApiError, ApiErrorPayload } from '@/types/api'
import { clearAuthSession, loadAuthSession } from '@/utils/authStorage'

const baseURL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

export const http = axios.create({
  baseURL,
})

http.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const session = loadAuthSession()

  if (session?.token) {
    config.headers.Authorization = `Bearer ${session.token}`
  }

  return config
})

const normalizeApiError = (error: unknown): ApiError => {
  if (axios.isAxiosError(error)) {
    const axiosError = error as AxiosError<ApiErrorPayload>
    const apiError = new Error(axiosError.response?.data?.message ?? axiosError.response?.data?.error ?? axiosError.message) as ApiError
    apiError.status = axiosError.response?.status
    apiError.details = axiosError.response?.data?.details
    apiError.raw = axiosError.response?.data ?? error
    return apiError
  }

  const fallback = new Error('Une erreur inattendue est survenue') as ApiError
  fallback.raw = error
  return fallback
}

http.interceptors.response.use(
  (response) => response,
  (error) => {
    const normalized = normalizeApiError(error)

    if (normalized.status === 401) {
      clearAuthSession()
      if (!window.location.pathname.startsWith('/login')) {
        window.location.assign('/login')
      }
    }

    if (normalized.status === 403) {
      window.dispatchEvent(new CustomEvent('workflow-rh:forbidden'))
    }

    return Promise.reject(normalized)
  },
)

export const toApiErrorMessage = (error: unknown) => {
  if (axios.isAxiosError(error)) {
    // En cas d'erreur sur un téléchargement (responseType 'blob'), la réponse
    // d'erreur est un Blob : on ne peut pas lire un message JSON structuré.
    if (error.response?.data instanceof Blob) {
      const status = error.response?.status
      if (status === 403) {
        return 'Accès au document refusé'
      }
      if (status === 404) {
        return 'Document introuvable'
      }
      return `Erreur lors du téléchargement (${status ?? 'inconnu'})`
    }
    return error.response?.data?.message ?? error.response?.data?.error ?? error.message
  }

  if (error instanceof Error) {
    return error.message
  }

  return 'Une erreur est survenue'
}
