import { describe, expect, it, vi, beforeEach } from 'vitest'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { ThemeProvider, createTheme } from '@mui/material/styles'
import { ChatbotPage } from '@/pages/ChatbotPage'
import { chatbotApi } from '@/api/chatbotApi'
import { CHATBOT_SUGGESTIONS, type ChatbotResponseDTO } from '@/types/chatbot'

vi.mock('@/api/chatbotApi', () => ({
  chatbotApi: {
    ask: vi.fn(),
  },
}))

const renderPage = () =>
  render(
    <ThemeProvider theme={createTheme()}>
      <ChatbotPage />
    </ThemeProvider>,
  )

describe('ChatbotPage', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('displays welcome message and suggestions when empty', () => {
    renderPage()
    expect(screen.getByText('Assistant RH intelligent')).toBeInTheDocument()
    expect(screen.getByText('Bonjour, comment puis-je vous aider ?')).toBeInTheDocument()
    CHATBOT_SUGGESTIONS.forEach((s) => expect(screen.getByText(s)).toBeInTheDocument())
  })

  it('sends a question and shows assistant answer', async () => {
    const response: ChatbotResponseDTO = {
      answer: 'Réponse IA générique.',
      sources: [],
      relevant: false,
      confidence: 0.1,
      mode: 'rule',
    }
    vi.mocked(chatbotApi.ask).mockResolvedValue(response)

    renderPage()
    fireEvent.change(screen.getByLabelText('Votre question RH'), { target: { value: 'Question test' } })
    fireEvent.click(screen.getByRole('button', { name: /envoyer la question/i }))

    await waitFor(() => expect(chatbotApi.ask).toHaveBeenCalledWith('Question test'))
    expect(await screen.findByText('Réponse IA générique.')).toBeInTheDocument()
  })
})