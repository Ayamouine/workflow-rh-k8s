import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { Alert, Box, Button, Link, Paper, TextField, Typography } from '@mui/material'
import { Link as RouterLink } from 'react-router-dom'
import { useAuth } from '@/auth/AuthContext'
import { toApiErrorMessage } from '@/api/http'
import { FstLogo, FstWordmark } from '@/components/FstLogo'

const schema = z.object({
  email: z.string().trim().min(1, 'Email obligatoire'),
  password: z.string().min(6, 'Mot de passe trop court'),
})

type LoginFormValues = z.infer<typeof schema>

export const LoginPage = () => {
  const { login } = useAuth()
  const [error, setError] = useState<string | null>(null)
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<LoginFormValues>({
    resolver: zodResolver(schema),
    defaultValues: { email: '', password: '' },
  })

  const onSubmit = async (values: LoginFormValues) => {
    setError(null)
    try {
      await login(values)
    } catch (caughtError) {
      setError(toApiErrorMessage(caughtError))
    }
  }

  return (
    <Box sx={{
      minHeight: '100vh',
      display: 'grid',
      gridTemplateColumns: { xs: '1fr', lg: '1.1fr 0.9fr' },
      bgcolor: 'var(--fsts-bg)',
    }}>
      <Box sx={{
        display: { xs: 'none', lg: 'flex' },
        flexDirection: 'column',
        justifyContent: 'center',
        position: 'relative',
        overflow: 'hidden',
        px: { lg: 8, xl: 10 },
        py: 8,
        color: '#ffffff',
        background:
          'linear-gradient(160deg, rgba(8, 31, 64, 0.86) 0%, rgba(11, 74, 139, 0.78) 55%, rgba(14, 138, 110, 0.7) 100%), url(/assets/fst_hero_img.jpg) center / cover',
      }}>
        <Box sx={{
          position: 'absolute',
          inset: 0,
          background: 'radial-gradient(circle at 85% 15%, rgba(212, 168, 67, 0.15), transparent 40%), radial-gradient(circle at 10% 90%, rgba(14, 138, 110, 0.25), transparent 50%)',
        }} />
        <Box sx={{ position: 'relative', display: 'flex', flexDirection: 'column', gap: 3, maxWidth: 520 }}>
          <FstLogo variant="login" />
          <FstWordmark variant="login" />

          <Typography variant="h1" sx={{ fontSize: { lg: 42, xl: 50 }, fontWeight: 800, lineHeight: 1.15, mt: 2 }}>
            Portail de gestion administrative et RH
          </Typography>
          <Box component="span" className="fsts-gold-rule" sx={{ bgcolor: 'var(--fsts-gold)' }} />

          <Typography variant="body1" sx={{ color: 'rgba(255,255,255,0.85)', maxWidth: 460, fontSize: 16, lineHeight: 1.7 }}>
            Plateforme sécurisée de la Faculté des Sciences et Techniques de Settat. Déposez, suivez et récupérez vos documents administratifs en toute simplicité.
          </Typography>

          <Typography variant="body2" sx={{ color: 'var(--fsts-gold-light)', fontWeight: 600, fontStyle: 'italic', mt: 2 }}>
            L'Excellence Scientifique au Service du Progrès
          </Typography>
        </Box>
      </Box>

      <Box sx={{ display: 'grid', placeItems: 'center', p: { xs: 3, md: 6 } }}>
        <Box sx={{ width: '100%', maxWidth: 440 }}>
          <Box sx={{ display: { xs: 'flex', lg: 'none' }, alignItems: 'center', gap: 1.5, mb: 4 }}>
            <FstLogo variant="footer" />
            <Link component={RouterLink} to="/" sx={{ textDecoration: 'none' }}>
              <Typography variant="subtitle1" sx={{ fontWeight: 800, color: 'var(--fsts-blue-dark)', lineHeight: 1.2 }}>
                Portail RH FSTS
              </Typography>
              <Typography variant="caption" sx={{ color: 'var(--fsts-text-muted)' }}>
                Faculté des Sciences et Techniques · Settat
              </Typography>
            </Link>
          </Box>

          <Paper className="glass-panel" elevation={0} sx={{ width: '100%', p: { xs: 3.5, md: 4.5 }, borderRadius: 3 }}>
            <Typography variant="overline" color="primary" sx={{ fontWeight: 700, letterSpacing: '0.08em' }}>
              Portail RH
            </Typography>
            <Typography variant="h4" sx={{ fontWeight: 800, mt: 0.5 }}>
              Connexion
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 3.5 }}>
              Accédez au portail avec votre compte institutionnel.
            </Typography>

            <Box component="form" onSubmit={handleSubmit(onSubmit)} sx={{ display: 'grid', gap: 2.25 }}>
              {error ? <Alert severity="error" sx={{ borderRadius: 2 }}>{error}</Alert> : null}
              <TextField
                label="Email"
                fullWidth
                autoComplete="email"
                {...register('email')}
                error={Boolean(errors.email)}
                helperText={errors.email?.message}
              />
              <TextField
                label="Mot de passe"
                type="password"
                fullWidth
                autoComplete="current-password"
                {...register('password')}
                error={Boolean(errors.password)}
                helperText={errors.password?.message}
              />
              <Button type="submit" variant="contained" size="large" disabled={isSubmitting} sx={{ py: 1.4 }}>
                {isSubmitting ? 'Connexion...' : 'Se connecter'}
              </Button>
            </Box>

            <Box sx={{ mt: 2.5, textAlign: 'center' }}>
              <Link component={RouterLink} to="/mot-de-passe-oublie" variant="body2" sx={{ color: 'var(--fsts-blue)', fontWeight: 500 }}>
                Mot de passe oublié ?
              </Link>
            </Box>
          </Paper>

          <Typography variant="caption" sx={{ display: 'block', textAlign: 'center', mt: 3, color: 'var(--fsts-text-muted)' }}>
            Université Hassan 1er · Faculté des Sciences et Techniques de Settat
          </Typography>
        </Box>
      </Box>
    </Box>
  )
}

export default LoginPage
