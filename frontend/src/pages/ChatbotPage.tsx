import { useEffect, useRef, useState } from 'react'
import {
  Accordion,
  AccordionSummary,
  AccordionDetails,
  Alert,
  Box,
  Chip,
  CircularProgress,
  IconButton,
  Paper,
  Stack,
  TextField,
  Tooltip,
  Typography,
} from '@mui/material'
import { chatbotApi } from '@/api/chatbotApi'
import { toApiErrorMessage } from '@/api/http'
import { PageHeader } from '@/components/PageHeader'
import { MonogramFsts } from '@/components/FstLogo'
import { CHATBOT_SUGGESTIONS, type ChatbotMode, type ChatbotSource } from '@/types/chatbot'

/* -------------------------------------------------------------------------- */
/*  Types internes                                                            */
/* -------------------------------------------------------------------------- */

interface ChatMessage {
  id: number
  role: 'user' | 'assistant'
  text: string
  createdAt: Date
  sources?: ChatbotSource[]
  mode?: ChatbotMode
  error?: boolean
}

/* -------------------------------------------------------------------------- */
/*  Constantes                                                                */
/* -------------------------------------------------------------------------- */

const MODE_LABELS: Record<ChatbotMode | string, string> = {
  llm: 'IA (LLM)',
  fallback: 'Extrait documentaire (mode dégradé)',
  rule: 'Réponse automatique (hors périmètre)',
  'no-result': 'Aucune correspondance trouvée',
}

const MODE_COLOR: Record<string, 'primary' | 'warning' | 'info' | 'default'> = {
  llm: 'primary',
  fallback: 'warning',
  rule: 'info',
  'no-result': 'default',
}

const timeLabel = (date: Date) => date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })

let nextId = 1

/* -------------------------------------------------------------------------- */
/*  Sous-composants                                                          */
/* -------------------------------------------------------------------------- */

const SendIcon = () => (
  <svg width="22" height="22" viewBox="0 0 24 24" fill="currentColor">
    <path d="M2.01 21L23 12 2.01 3 2 10l15 2-15 2z" />
  </svg>
)

const SourceList = ({ sources }: { sources: ChatbotSource[] }) => (
  <Stack spacing={1} sx={{ mt: 1.5 }}>
    <Typography variant="subtitle2" sx={{ color: 'var(--fsts-blue-dark)', fontWeight: 700 }}>
      Sources documentaires
    </Typography>
    {sources.map((src, idx) => (
      <Accordion key={idx} disableGutters sx={{ bgcolor: 'transparent', boxShadow: 'none', border: '1px solid var(--fsts-border)', '&:before': { display: 'none' } }}>
        <AccordionSummary sx={{ py: 0.5, minHeight: 40, '& .MuiAccordionSummary-content': { m: 0 } }}>
          <Stack direction="row" spacing={1} sx={{ alignItems: 'center', flexWrap: 'wrap' }}>
            <Chip size="small" label={`${idx + 1}`} sx={{ fontWeight: 700, bgcolor: 'var(--fsts-gold)', color: 'var(--fsts-blue-dark)', minWidth: 28 }} />
            <Typography variant="body2" sx={{ fontWeight: 600 }}>
              {src.document}
            </Typography>
            {src.page != null ? <Chip size="small" variant="outlined" label={`p. ${src.page}`} /> : null}
            {src.section ? (
              <Typography variant="caption" color="text.secondary" noWrap sx={{ maxWidth: { xs: 200, md: 320 } }}>
                {src.section}
              </Typography>
            ) : null}
          </Stack>
        </AccordionSummary>
        <AccordionDetails sx={{ pt: 0 }}>
          <Typography variant="body2" sx={{ whiteSpace: 'pre-line', color: 'text.secondary', lineHeight: 1.65 }}>
            {src.excerpt}
          </Typography>
        </AccordionDetails>
      </Accordion>
    ))}
  </Stack>
)

const SuggestionChip = ({ text, onClick, disabled }: { text: string; onClick: () => void; disabled?: boolean }) => (
  <Chip
    label={text}
    onClick={onClick}
    disabled={disabled}
    clickable
    sx={{
      fontWeight: 600,
      borderRadius: 999,
      border: '1px solid var(--fsts-blue)',
      color: 'var(--fsts-blue)',
      bgcolor: 'transparent',
      transition: 'all 0.2s',
      '&:hover': { bgcolor: 'rgba(11,74,139,0.08)', color: 'var(--fsts-blue-dark)' },
      '&.Mui-disabled': { opacity: 0.5 },
    }}
  />
)

const TypingIndicator = () => (
  <Stack direction="row" spacing={1} sx={{ alignItems: 'center', color: 'var(--fsts-text-muted)' }}>
    <CircularProgress size={16} color="inherit" />
    <Typography variant="body2">Le chatbot réfléchit…</Typography>
  </Stack>
)

/* -------------------------------------------------------------------------- */
/*  Page principale                                                           */
/* -------------------------------------------------------------------------- */

export const ChatbotPage = () => {
  const [messages, setMessages] = useState<ChatMessage[]>([])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const scrollRef = useRef<HTMLDivElement>(null)

  /* Auto-scroll au dernier message */
  useEffect(() => {
    const el = scrollRef.current
    if (el) {
      el.scrollTop = el.scrollHeight
    }
  }, [messages, loading])

  /* Envoi d'une question */
  const handleSend = async (questionText?: string) => {
    const text = (questionText ?? input).trim()
    if (!text || loading) return

    setError(null)
    setInput('')
    setMessages((prev) => [...prev, { id: nextId++, role: 'user', text, createdAt: new Date() }])
    setLoading(true)

    try {
      const response = await chatbotApi.ask(text)
      setMessages((prev) => [
        ...prev,
        {
          id: nextId++,
          role: 'assistant',
          text: response.answer,
          createdAt: new Date(),
          sources: response.sources,
          mode: response.mode,
        },
      ])
    } catch (caughtError) {
      setError(toApiErrorMessage(caughtError))
      setMessages((prev) => [
        ...prev,
        {
          id: nextId++,
          role: 'assistant',
          text: 'Une erreur est survenue lors de la communication avec le service IA.',
          createdAt: new Date(),
          error: true,
        },
      ])
    } finally {
      setLoading(false)
    }
  }

  const handleKeyDown = (event: React.KeyboardEvent<HTMLDivElement>) => {
    if (event.key === 'Enter' && !event.shiftKey && !event.nativeEvent.isComposing) {
      event.preventDefault()
      handleSend()
    }
  }

  const hasChat = messages.length > 0

  return (
    <Stack spacing={3} sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
      <PageHeader
        title="Assistant RH intelligent"
        subtitle="Posez vos questions sur les procédures RH documentées de la FST Settat : réponses sourcées et documentées."
      />

      <Alert severity="info" sx={{ borderRadius: 2 }}>
        Les documents utilisés par l'assistant sont des fichiers de démonstration. Les réponses n'ont aucune valeur officielle.
      </Alert>

      {error ? <Alert severity="error" onClose={() => setError(null)} sx={{ borderRadius: 2 }}>{error}</Alert> : null}

      {/* Zone de chat */}
      <Paper
        className="glass-panel"
        elevation={0}
        sx={{
          flex: 1,
          display: 'flex',
          flexDirection: 'column',
          minHeight: 300,
          maxHeight: 'calc(100vh - 340px)',
          overflow: 'hidden',
          p: 0,
        }}
      >
        <Box ref={scrollRef} sx={{ flex: 1, overflowY: 'auto', p: { xs: 2, md: 3 }, display: 'flex', flexDirection: 'column', gap: 2 }}>
          {/* Écran d'accueil (avant le premier message) */}
          {!hasChat ? (
            <Stack spacing={3} sx={{ alignItems: 'center', textAlign: 'center', py: { xs: 3, md: 6 } }}>
              <MonogramFsts size={64} />
              <Box>
                <Typography variant="h5" sx={{ fontWeight: 800, color: 'var(--fsts-blue-dark)' }}>
                  Bonjour, comment puis-je vous aider ?
                </Typography>
                <Typography variant="body1" color="text.secondary" sx={{ mt: 0.5, maxWidth: 520, mx: 'auto' }}>
                  Je réponds aux questions sur les procédures RH de la FST Settat en me basant sur les documents officiels indexés.
                </Typography>
              </Box>
              <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1} sx={{ flexWrap: 'wrap', justifyContent: 'center', mt: 1 }}>
                {CHATBOT_SUGGESTIONS.map((s) => (
                  <SuggestionChip key={s} text={s} onClick={() => handleSend(s)} disabled={loading} />
                ))}
              </Stack>
            </Stack>
          ) : (
            <>
              {messages.map((msg) => (
                <Box
                  key={msg.id}
                  sx={{
                    alignSelf: msg.role === 'user' ? 'flex-end' : 'flex-start',
                    maxWidth: { xs: '100%', md: '80%' },
                  }}
                >
                  {msg.role === 'user' ? (
                    <Paper
                      sx={{
                        p: 1.5,
                        bgcolor: 'var(--fsts-blue)',
                        color: '#fff',
                        borderRadius: '18px 18px 4px 18px',
                        boxShadow: '0 2px 8px rgba(11,74,139,0.18)',
                      }}
                    >
                      <Typography variant="body2" sx={{ whiteSpace: 'pre-line', lineHeight: 1.6 }}>
                        {msg.text}
                      </Typography>
                    </Paper>
                  ) : (
                    <Stack spacing={1} sx={{ width: '100%' }}>
                      <Paper
                        className="glass-panel"
                        elevation={0}
                        sx={{
                          p: { xs: 1.5, md: 2 },
                          borderRadius: '18px 18px 18px 4px',
                          border: msg.error ? '1px solid var(--fsts-danger)' : '1px solid var(--fsts-border)',
                          bgcolor: msg.error ? 'rgba(194,65,12,0.04)' : '#fff',
                          width: '100%',
                        }}
                      >
                        <Typography variant="body2" sx={{ whiteSpace: 'pre-line', lineHeight: 1.65, color: 'var(--fsts-text)' }}>
                          {msg.text}
                        </Typography>

                        {msg.mode && msg.sources && msg.sources.length > 0 ? <SourceList sources={msg.sources} /> : null}

                        {msg.mode ? (
                          <Stack direction="row" spacing={1} sx={{ mt: 1.5, alignItems: 'center', flexWrap: 'wrap' }}>
                            <Chip
                              size="small"
                              label={MODE_LABELS[msg.mode] ?? msg.mode}
                              color={MODE_COLOR[msg.mode] ?? 'default'}
                              variant="outlined"
                              sx={{ fontWeight: 600 }}
                            />
                          </Stack>
                        ) : null}
                      </Paper>
                    </Stack>
                  )}

                  <Typography variant="caption" color="text.secondary" sx={{ mt: 0.5, display: 'block', px: 1, textAlign: msg.role === 'user' ? 'right' : 'left' }}>
                    {timeLabel(msg.createdAt)}
                  </Typography>
                </Box>
              ))}

              {loading ? (
                <Box sx={{ alignSelf: 'flex-start', pl: 1 }}>
                  <TypingIndicator />
                </Box>
              ) : null}
            </>
          )}
        </Box>
      </Paper>

      {/* Zone de saisie */}
      <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 1.5, md: 2 } }}>
        <Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5} sx={{ alignItems: { xs: 'stretch', md: 'flex-end' } }}>
          <TextField
            label="Votre question RH"
            placeholder="Ex. : Comment demander un congé annuel ?"
            multiline
            maxRows={6}
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onKeyDown={handleKeyDown}
            disabled={loading}
            fullWidth
            sx={{ '& .MuiOutlinedInput-root': { borderRadius: 3 } }}
          />
          <Tooltip title={input.trim() ? 'Envoyer la question (Entrée)' : 'Saisissez une question'}>
            <span>
              <IconButton
                onClick={() => handleSend()}
                disabled={!input.trim() || loading}
                aria-label="Envoyer la question"
                sx={{
                  alignSelf: { xs: 'flex-end', md: 'center' },
                  bgcolor: 'var(--fsts-blue)',
                  color: '#fff',
                  width: 48,
                  height: 48,
                  '&:hover': { bgcolor: 'var(--fsts-blue-dark)' },
                  '&.Mui-disabled': { bgcolor: 'rgba(11,74,139,0.25)', color: 'rgba(255,255,255,0.6)' },
                }}
              >
                {loading ? <CircularProgress size={20} color="inherit" /> : <SendIcon />}
              </IconButton>
            </span>
          </Tooltip>
        </Stack>
      </Paper>
    </Stack>
  )
}

export default ChatbotPage