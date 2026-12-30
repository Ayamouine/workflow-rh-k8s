import { Navigate, Route, Routes } from 'react-router-dom'
import { AppLayout } from '@/layouts/AppLayout'
import { RequireAuth } from '@/auth/RequireAuth'
import { RequireRole } from '@/auth/RequireRole'
import { LoginPage } from '@/pages/LoginPage'
import { ForgotPasswordPage } from '@/pages/ForgotPasswordPage'
import { ResetPasswordPage } from '@/pages/ResetPasswordPage'
import { NotAuthorizedPage } from '@/pages/NotAuthorizedPage'
import { NotFoundPage } from '@/pages/NotFoundPage'
import { DashboardPage } from '@/pages/DashboardPage'
import { AuditPage } from '@/pages/AuditPage'
import { UsersPage } from '@/pages/UsersPage'
import { ModelesPage } from '@/pages/ModelesPage'
import { DemandesPage } from '@/pages/DemandesPage'
import { DemandeFormPage } from '@/pages/DemandeFormPage'
import { DemandeDetailPage } from '@/pages/DemandeDetailPage'
import { ChatbotPage } from '@/pages/ChatbotPage'
import { ProfilPage } from '@/pages/ProfilPage'
import { NotificationsPage } from '@/pages/NotificationsPage'
import { MotDuDoyenPage } from '@/pages/MotDuDoyenPage'
import { AboutFstsPage } from '@/pages/AboutFstsPage'

export const AppRouter = () => (
  <Routes>
    <Route path="/login" element={<LoginPage />} />
    <Route path="/mot-de-passe-oublie" element={<ForgotPasswordPage />} />
    <Route path="/reset-password" element={<ResetPasswordPage />} />
    <Route path="/not-authorized" element={<NotAuthorizedPage />} />
    <Route
      path="/"
      element={
        <RequireAuth>
          <AppLayout />
        </RequireAuth>
      }
    >
      <Route index element={<Navigate to="/dashboard" replace />} />
      <Route path="dashboard" element={<DashboardPage />} />
      <Route path="chatbot" element={<RequireRole allowedRoles={['EMPLOYE']}><ChatbotPage /></RequireRole>} />
      <Route path="users" element={<RequireRole allowedRoles={['ADMIN']}><UsersPage /></RequireRole>} />
      <Route path="modeles" element={<RequireRole allowedRoles={['ADMIN', 'RH']}><ModelesPage /></RequireRole>} />
      <Route path="audit" element={<RequireRole allowedRoles={['ADMIN']}><AuditPage /></RequireRole>} />
      <Route path="demandes" element={<DemandesPage />} />
      <Route path="demandes/new" element={<RequireRole allowedRoles={['EMPLOYE']}><DemandeFormPage mode="create" /></RequireRole>} />
      <Route path="demandes/:id/edit" element={<RequireRole allowedRoles={['EMPLOYE']}><DemandeFormPage mode="edit" /></RequireRole>} />
      <Route path="demandes/:id" element={<DemandeDetailPage />} />
      <Route path="profil" element={<ProfilPage />} />
      <Route path="notifications" element={<NotificationsPage />} />
      <Route path="mot-du-doyen" element={<MotDuDoyenPage />} />
      <Route path="a-propos" element={<AboutFstsPage />} />
    </Route>
    <Route path="*" element={<NotFoundPage />} />
  </Routes>
)
