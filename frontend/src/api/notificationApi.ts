import { http } from './http'
import { loadAuthSession } from '@/utils/authStorage'
import type { NotificationDTO } from '@/types/notifications'

const baseURL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

export const notificationApi = {
  mine: async () => (await http.get<NotificationDTO[]>('/api/notifications/me')).data,
  markAllRead: async () => (await http.patch<void>('/api/notifications/me/lues')).data,
  markOneRead: async (id: number) => (await http.patch<void>(`/api/notifications/${id}/lu`)).data,

  /**
   * FN15 - Consommation du flux SSE temps réel (fetch natif, pas d'axios :
   * nécessite une lecture en continu). L'abonnement se reconnecte
   * automatiquement tant que `signal` n'est pas annulé.
   */
  subscribe: async (signal: AbortSignal, onNotification: (notification: NotificationDTO) => void) => {
    const sleep = (ms: number) =>
      new Promise<void>((resolve) => {
        const timer = window.setTimeout(resolve, ms)
        signal.addEventListener('abort', () => {
          window.clearTimeout(timer)
          resolve()
        }, { once: true })
      })

    while (!signal.aborted) {
      try {
        const session = loadAuthSession()
        if (!session?.token) {
          return
        }

        const response = await fetch(`${baseURL}/api/notifications/stream`, {
          headers: { Authorization: `Bearer ${session.token}` },
          signal,
        })

        if (response.status === 401) {
          if (!window.location.pathname.startsWith('/login')) {
            window.location.assign('/login')
          }
          return
        }

        if (!response.ok || !response.body) {
          throw new Error(`HTTP ${response.status}`)
        }

        const reader = response.body.getReader()
        const decoder = new TextDecoder()
        let buffer = ''

        const dispatchFrame = (raw: string) => {
          let eventName = 'message'
          const dataLines: string[] = []
          for (const line of raw.split('\n')) {
            if (line.startsWith('event:')) {
              eventName = line.slice('event:'.length).trim()
            } else if (line.startsWith('data:')) {
              dataLines.push(line.slice('data:'.length).trim())
            }
          }
          if (eventName !== 'notification' || dataLines.length === 0) {
            return
          }
          try {
            onNotification(JSON.parse(dataLines.join('\n')) as NotificationDTO)
          } catch {
            // trame ignorée si non décodable
          }
        }

        while (!signal.aborted) {
          const { done, value } = await reader.read()
          if (done) {
            break
          }
          buffer += decoder.decode(value, { stream: true })
          let boundary = buffer.indexOf('\n\n')
          while (boundary >= 0) {
            dispatchFrame(buffer.slice(0, boundary))
            buffer = buffer.slice(boundary + 2)
            boundary = buffer.indexOf('\n\n')
          }
        }
      } catch {
        // connexion rompue ou erreur réseau : on retente après une pause
      }

      if (!signal.aborted) {
        await sleep(3000)
      }
    }
  },
}