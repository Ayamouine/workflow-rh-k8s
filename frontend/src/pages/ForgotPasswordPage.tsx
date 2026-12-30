import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { Alert, Box, Button, Link, Paper, TextField, Typography } from '@mui/material'
import { Link as RouterLink } from 'react-router-dom'
import { authApi } from '@/api/authApi'
import { FstLogo } from '@/components/FstLogo'

const schema = z.object({
  email: z.string().trim().min(1, 'Email obligatoire').email('L\'email doit être valide'),
})

type ForgotPasswordFormValues = z.infer<typeof schema>

export const ForgotPasswordPage = () => {
  const [info, setInfo] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<ForgotPasswordFormValues>({
    resolver: zodResolver(schema),
    defaultValues: { email: '' },
  })

  const onSubmit = async (values: ForgotPasswordFormValues) => {
    setError(null); setInfo(null)
    try {
      await authApi.demanderReinitialisation(values)
      setInfo('Si un compte existe pour cet e-mail, un lien de réinitialisation a été envoyé.')
    } catch {
      setError('Une erreur est survenue. Veuillez réessayer.')
    }
  }

  return (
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
          <Typography variant="overline" color="primary" sx={{ fontWeight: 700, letterSpacing: '0.08em' }}>
            Portail RH
          </Typography>
          <Typography variant="h4" sx={{ fontWeight: 800, mt: 0.5 }}>
            Mot de passe oublié
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 3.5 }}>
            Saisissez votre adresse e-mail : un lien de réinitialisation temporaire vous sera envoyé.
          </Typography>

          <Box component="form" onSubmit={handleSubmit(onSubmit)} sx={{ display: 'grid', gap: 2.25 }}>
            {error ? <Alert severity="error" sx={{ borderRadius: 2 }}>{error}</Alert> : null}
            {info ? <Alert severity="success" sx={{ borderRadius: 2 }}>{info}</Alert> : null}
            <TextField label="Email" fullWidth autoComplete="email" {...register('email')} error={Boolean(errors.email)} helperText={errors.email?.message} />
            <Button type="submit" variant="contained" size="large" disabled={isSubmitting} sx={{ py: 1.4 }}>
              {isSubmitting ? 'Envoi...' : 'Envoyer le lien'}
            </Button>
          </Box>

          <Box sx={{ mt: 2.5, textAlign: 'center' }}>
            <Link component={RouterLink} to="/login" variant="body2" sx={{ color: 'var(--fsts-blue)', fontWeight: 500 }}>
              Retour à la connexion
            </Link>
          </Box>
        </Paper>
      </Box>
    </Box>
  )
}

export default ForgotPasswordPage