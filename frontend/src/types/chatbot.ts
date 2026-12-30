export interface ChatbotSource {
  document: string
  page: number | null
  section: string | null
  excerpt: string
}

export type ChatbotMode = 'llm' | 'fallback' | 'no-result' | 'rule'

/** Réponse renvoyée par le backend Spring (lui-même relayé au service IA). */
export interface ChatbotResponseDTO {
  answer: string
  sources: ChatbotSource[]
  relevant: boolean
  confidence: number
  mode: ChatbotMode
}

/** État du service IA RH (GET /api/chatbot/health). */
export interface ChatbotHealth {
  status: string
  vectorstoreLoaded: boolean
  llmAvailable: boolean
  embeddingProvider: string
}

/** Suggestions affichées à l'ouverture de la page assistant. */
export const CHATBOT_SUGGESTIONS = [
  'Comment faire une demande de congé annuel ?',
  'Quels documents sont nécessaires pour un congé maladie ?',
  'Comment fonctionne un ordre de mission ?',
  'Quels types de demandes RH sont disponibles ?',
]