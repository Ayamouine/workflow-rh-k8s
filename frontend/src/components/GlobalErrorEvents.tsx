import { useEffect } from 'react'
import { useNavigate } from 'react-router-dom'

export const GlobalErrorEvents = () => {
  const navigate = useNavigate()

  useEffect(() => {
    const onForbidden = () => navigate('/not-authorized', { replace: true })
    window.addEventListener('workflow-rh:forbidden', onForbidden)
    return () => window.removeEventListener('workflow-rh:forbidden', onForbidden)
  }, [navigate])

  return null
}
