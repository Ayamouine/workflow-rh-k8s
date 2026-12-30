import { useState } from 'react'
import type { ReactNode } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { Alert, Box, Button, Link, Paper, TextField, Typography } from '@mui/material'
import { Link as RouterLink, useSearchParams } from 'react-router-dom'
import { authApi } from '@/api/authApi'
import { toApiErrorMessage } from '@/api/http'
import { FstLogo } from '@/components/FstLogo'

const schema = z.object({
  newPassword: z.string().min(6, 'Le mot de passe doit contenir au moins 6 caractères'),
  confirmation: z.string(),
}).refine((v) => v.newPassword === v.confirmation, { path: ['confirmation'], message: 'Les mots de passe ne correspondent pas' })

type ResetPasswordFormValues = z.infer<typeof schema>

const Shell = ({ children }: { children: ReactNode }) => (
  <Box sx={{ minHeight: '100vh', display: 'grid', placeItems: 'center', p: { xs: 3, md: 6 }, bgcolor: 'var(--fsts-bg)' }}>
    <Box sx={{ width: '100%', maxWidth: 440 }}>
      <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', flexDirection: 'column', gap: 1, mb: 3 }}>
        <FstLogo variant="footer" />
        <Box sx={{ textAlign: 'center' }}>
          <Typography variant="subtitle1" sx={{ fontWeight: 800, color: 'var(--fsts-blue-dark)', lineHeight: 1.2 }}>
            Portail RH FSTS
          </Typography>
          <Typography variant="caption" sx={{ color: 'var(--fsts-text-muted)' }}>
            Faculté des Sciences et Techniques · Settat
          </Typography>
        </Box>
      </Box>
      <Paper className="glass-panel" elevation={0} sx={{ width: '100%', p: { xs: 3.5, md: 4.5 }, borderRadius: 3 }}>
        {children}
      </Paper>
    </Box>
  </Box>
)

export const ResetPasswordPage = () => {
  const [searchParams] = useSearchParams()
  const token = searchParams.get('token') ?? ''
  const [success, setSuccess] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<ResetPasswordFormValues>({
    resolver: zodResolver(schema),
    defaultValues: { newPassword: '', confirmation: '' },
  })

  const onSubmit = async (values: ResetPasswordFormValues) => {
    setError(null); setSuccess(null)
    try {
      const response = await authApi.reinitialiserMotDePasse({ token, newPassword: values.newPassword })
      setSuccess(response.message)
    } catch (caughtError) {
      setError(toApiErrorMessage(caughtError))
    }
  }

  if (!token) {
    return (
      <Shell>
        <Typography variant="h4" sx={{ fontWeight: 800 }}>Lien invalide</Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
          Ce lien de réinitialisation est incomplet. Vérifiez l&apos;e-mail reçu.
        </Typography>
        <Link component={RouterLink} to="/mot-de-passe-oublie" variant="body2" sx={{ color: 'var(--fsts-blue)', fontWeight: 500 }}>
          Demander un nouveau lien
        </Link>
      </Shell>
    )
  }

  return (
    <Shell>
      <Typography variant="overline" color="primary" sx={{ fontWeight: 700, letterSpacing: '0.08em' }}>
        Portail RH
      </Typography>
      <Typography variant="h4" sx={{ fontWeight: 800, mt: 0.5 }}>
        Nouveau mot de passe
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3.5 }}>
        Choisissez un nouveau mot de passe (6 caractères minimum).
      </Typography>

      {success ? (
        <Alert severity="success" sx={{ borderRadius: 2, mb: 2 }}>
          {success} {' '}<Link component={RouterLink} to="/login" sx={{ color: 'var(--fsts-blue)', fontWeight: 600 }}>Se connecter</Link>
        </Alert>
      ) : (
        <Box component="form" onSubmit={handleSubmit(onSubmit)} sx={{ display: 'grid', gap: 2.25 }}>
          {error ? <Alert severity="error" sx={{ borderRadius: 2 }}>{error}</Alert> : null}
          <TextField label="Nouveau mot de passe" type="password" fullWidth autoComplete="new-password" {...register('newPassword')}
            error={Boolean(errors.newPassword)} helperText={errors.newPassword?.message} />
          <TextField label="Confirmation" type="password" fullWidth autoComplete="new-password" {...register('confirmation')}
            error={Boolean(errors.confirmation)} helperText={errors.confirmation?.message} />
          <Button type="submit" variant="contained" size="large" disabled={isSubmitting} sx={{ py: 1.4 }}>
            {isSubmitting ? 'Enregistrement...' : 'Réinitialiser le mot de passe'}
          </Button>
        </Box>
      )}
    </Shell>
  )
}

export default ResetPasswordPage