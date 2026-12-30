import type { ReactNode } from 'react'
import type { RoleName } from '@/types/auth'

export const MenuIcons: Record<string, ReactNode> = {
  Dashboard: (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="3" width="7" height="9" rx="1.5" />
      <rect x="14" y="3" width="7" height="5" rx="1.5" />
      <rect x="14" y="12" width="7" height="9" rx="1.5" />
      <rect x="3" y="16" width="7" height="5" rx="1.5" />
    </svg>
  ),
  Utilisateurs: (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
      <circle cx="9" cy="7" r="4" />
      <path d="M22 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75" />
    </svg>
  ),
  'Journal d\'audit': (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="10" />
      <path d="M12 6v6l4 2" />
    </svg>
  ),
  Modèles: (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
      <path d="M14 2v6h6" />
      <path d="M8 13h2M12 13h4M8 17h2M12 17h4" />
    </svg>
  ),
  Demandes: (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M6 2h9l4 4v16H6z" />
      <path d="M15 2v4h4M9 11h6M9 15h6M9 7h2" />
    </svg>
  ),
  'Mes demandes': (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M6 2h9l4 4v16H6z" />
      <path d="M15 2v4h4M9 11h6M9 15h6M9 7h2" />
      <circle cx="19" cy="17" r="3.4" />
      <path d="m21.4 19.4.8.8" />
    </svg>
  ),
  'Nouvelle demande': (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M6 2h9l4 4v16H6z" />
      <path d="M15 2v4h4M12 18v-6M9 15h6" />
    </svg>
  ),
  'Assistant RH': (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
    </svg>
  ),
  'Mon profil': (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
      <circle cx="12" cy="7" r="4" />
    </svg>
  ),
  Notifications: (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9" />
      <path d="M13.73 21a2 2 0 0 1-3.46 0" />
    </svg>
  ),
  'La faculté': (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M3 21h18M3 10h18M5 6l7-3 7 3M4 10v11M20 10v11M8 14v3M12 14v3M16 14v3" />
    </svg>
  ),
  'Mot du Doyen': (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
      <path d="M14 2v6h6M16 13H8M16 17H8M10 9H8" />
    </svg>
  ),
}

export interface MenuSection {
  title: string
  items: Array<{ label: string; to: string }>
}

export const menuSections: Record<RoleName, MenuSection[]> = {
  ADMIN: [
    {
      title: 'Général',
      items: [{ label: 'Dashboard', to: '/dashboard' }],
    },
    {
      title: 'Outils',
      items: [
        { label: 'Demandes', to: '/demandes' },
        { label: 'Utilisateurs', to: '/users' },
        { label: 'Journal d\'audit', to: '/audit' },
        { label: 'Modèles', to: '/modeles' },
      ],
    },
    {
      title: 'Institution',
      items: [
        { label: 'La faculté', to: '/a-propos' },
        { label: 'Mot du Doyen', to: '/mot-du-doyen' },
      ],
    },
    {
      title: 'Compte',
      items: [
        { label: 'Notifications', to: '/notifications' },
        { label: 'Mon profil', to: '/profil' },
      ],
    },
  ],
  EMPLOYE: [
    {
      title: 'Général',
      items: [{ label: 'Dashboard', to: '/dashboard' }],
    },
    {
      title: 'Outils',
      items: [
        { label: 'Mes demandes', to: '/demandes' },
        { label: 'Nouvelle demande', to: '/demandes/new' },
        { label: 'Assistant RH', to: '/chatbot' },
      ],
    },
    {
      title: 'Institution',
      items: [
        { label: 'La faculté', to: '/a-propos' },
        { label: 'Mot du Doyen', to: '/mot-du-doyen' },
      ],
    },
    {
      title: 'Compte',
      items: [
        { label: 'Notifications', to: '/notifications' },
        { label: 'Mon profil', to: '/profil' },
      ],
    },
  ],
  CHEF_SERVICE: [
    {
      title: 'Général',
      items: [{ label: 'Dashboard', to: '/dashboard' }],
    },
    {
      title: 'Outils',
      items: [{ label: 'Demandes', to: '/demandes' }],
    },
    {
      title: 'Institution',
      items: [
        { label: 'La faculté', to: '/a-propos' },
        { label: 'Mot du Doyen', to: '/mot-du-doyen' },
      ],
    },
    {
      title: 'Compte',
      items: [
        { label: 'Notifications', to: '/notifications' },
        { label: 'Mon profil', to: '/profil' },
      ],
    },
  ],
  RH: [
    {
      title: 'Général',
      items: [{ label: 'Dashboard', to: '/dashboard' }],
    },
    {
      title: 'Outils',
      items: [
        { label: 'Demandes', to: '/demandes' },
        { label: 'Modèles', to: '/modeles' },
      ],
    },
    {
      title: 'Institution',
      items: [
        { label: 'La faculté', to: '/a-propos' },
        { label: 'Mot du Doyen', to: '/mot-du-doyen' },
      ],
    },
    {
      title: 'Compte',
      items: [
        { label: 'Notifications', to: '/notifications' },
        { label: 'Mon profil', to: '/profil' },
      ],
    },
  ],
  DIRECTION: [
    {
      title: 'Général',
      items: [{ label: 'Dashboard', to: '/dashboard' }],
    },
    {
      title: 'Outils',
      items: [{ label: 'Demandes', to: '/demandes' }],
    },
    {
      title: 'Institution',
      items: [
        { label: 'La faculté', to: '/a-propos' },
        { label: 'Mot du Doyen', to: '/mot-du-doyen' },
      ],
    },
    {
      title: 'Compte',
      items: [
        { label: 'Notifications', to: '/notifications' },
        { label: 'Mon profil', to: '/profil' },
      ],
    },
  ],
}

export const roleMenu: Record<RoleName, Array<{ label: string; to: string }>> = {
  ADMIN: menuSections.ADMIN.flatMap((s) => s.items),
  EMPLOYE: menuSections.EMPLOYE.flatMap((s) => s.items),
  CHEF_SERVICE: menuSections.CHEF_SERVICE.flatMap((s) => s.items),
  RH: menuSections.RH.flatMap((s) => s.items),
  DIRECTION: menuSections.DIRECTION.flatMap((s) => s.items),
}
