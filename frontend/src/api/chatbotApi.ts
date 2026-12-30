import { http } from './http'
import type { ChatbotHealth, ChatbotResponseDTO } from '@/types/chatbot'

export const chatbotApi = {
  ask: async (question: string): Promise<ChatbotResponseDTO> =>
    (await http.post<ChatbotResponseDTO>('/api/chatbot/question', { question })).data,

  health: async (): Promise<ChatbotHealth> =>
    (await http.get<ChatbotHealth>('/api/chatbot/health')).data,
}