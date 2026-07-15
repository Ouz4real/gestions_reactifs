import { Navigate } from 'react-router-dom'
import { useAuth } from './AuthContext'

export default function PrivateRoute({ children, roles }) {
  const { user } = useAuth()

  if (!user) return <Navigate to="/login" replace />

  // Forcer le changement de mot de passe si première connexion
  if (user.premierConnexion && window.location.pathname !== '/changer-mot-de-passe') {
    return <Navigate to="/changer-mot-de-passe" replace />
  }

  // Admin passe toujours
  if (roles && user.role !== 'ROLE_ADMIN' && !roles.includes(user.role)) {
    return <Navigate to="/dashboard" replace />
  }

  return children
}
