import { describe, expect, it, vi, beforeEach } from 'vitest'
import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { ThemeProvider, createTheme } from '@mui/material/styles'
import { NotificationBell } from '@/components/NotificationBell'
import { notificationApi } from '@/api/notificationApi'
import type { NotificationDTO } from '@/types/notifications'

vi.mock('@/api/notificationApi', () => ({
  notificationApi: {
    mine: vi.fn(),
    markAllRead: vi.fn(),
    markOneRead: vi.fn(),
    subscribe: vi.fn(),
  },
}))

const renderPage = () => render(
  <ThemeProvider theme={createTheme()}>
    <NotificationBell />
  </ThemeProvider>,
)

describe('NotificationBell', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    vi.mocked(notificationApi.mine).mockResolvedValue([])
    vi.mocked(notificationApi.subscribe).mockResolvedValue(undefined)
  })

  it('shows unread count and lists notifications', async () => {
    vi.mocked(notificationApi.mine).mockResolvedValue([
      { id: 1, type: 'NOUVELLE_DEMANDE', message: 'Nouvelle demande a traiter', lu: false, createdAt: '2026-09-04T10:00:00' },
      { id: 2, type: 'VALIDEE', message: 'Votre demande a ete validee', lu: true, createdAt: '2026-09-04T11:00:00' },
    ])

    renderPage()

    fireEvent.click(screen.getByRole('button', { name: /notifications/i }))

    expect(await screen.findByText(/nouvelle demande/i)).toBeInTheDocument()
    expect(screen.getByText(/validee/i)).toBeInTheDocument()
  })

  it('marks all as read', async () => {
    vi.mocked(notificationApi.mine).mockResolvedValue([
      { id: 1, type: 'NOUVELLE_DEMANDE', message: 'Nouvelle demande a traiter', lu: false, createdAt: '2026-09-04T10:00:00' },
    ])
    vi.mocked(notificationApi.markAllRead).mockResolvedValue(undefined)

    renderPage()
    fireEvent.click(screen.getByRole('button', { name: /notifications/i }))
    expect(await screen.findByText(/nouvelle demande/i)).toBeInTheDocument()

    fireEvent.click(screen.getByRole('button', { name: /tout marquer lu/i }))

    await waitFor(() => expect(notificationApi.markAllRead).toHaveBeenCalled())
    await waitFor(() => expect(notificationApi.mine).toHaveBeenCalledTimes(3))
  })

  it('subscribes to the realtime stream and reloads on each notification', async () => {
    const direct: NotificationDTO = { id: 3, type: 'VALIDEE', message: 'Nouvelle notification recue en direct', lu: false, createdAt: '2026-09-04T12:00:00' }
    const listeners: Array<(notification: NotificationDTO) => void> = []
    vi.mocked(notificationApi.subscribe).mockImplementation((_signal, onNotification) => {
      listeners.push(onNotification as (notification: NotificationDTO) => void)
      return Promise.resolve()
    })
    vi.mocked(notificationApi.mine)
      .mockResolvedValueOnce([])
      .mockResolvedValueOnce([])
      .mockResolvedValueOnce([direct])
      .mockResolvedValue([])

    renderPage()

    await waitFor(() => expect(notificationApi.subscribe).toHaveBeenCalled())
    expect(listeners.length).toBeGreaterThan(0)

    fireEvent.click(screen.getByRole('button', { name: /notifications/i }))
    await waitFor(() => expect(screen.getByText(/aucune notification/i)).toBeInTheDocument())

    listeners[0]?.(direct)

    expect(await screen.findByText(/recue en direct/i)).toBeInTheDocument()
    await waitFor(() => expect(notificationApi.mine).toHaveBeenCalledTimes(3))
  })

  it('marks a single notification as read when clicked', async () => {
    vi.mocked(notificationApi.mine).mockResolvedValue([
      { id: 1, type: 'NOUVELLE_DEMANDE', message: 'Nouvelle demande a traiter', lu: false, createdAt: '2026-09-04T10:00:00' },
    ])
    vi.mocked(notificationApi.markOneRead).mockResolvedValue(undefined)

    renderPage()
    fireEvent.click(screen.getByRole('button', { name: /notifications/i }))
    expect(await screen.findByText(/nouvelle demande/i)).toBeInTheDocument()

    fireEvent.click(screen.getByText(/nouvelle demande/i))

    await waitFor(() => expect(notificationApi.markOneRead).toHaveBeenCalledWith(1))
  })
})