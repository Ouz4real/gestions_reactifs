import api from './axios'

export const login = (data) => api.post('/auth/login', data)
export const register = (data) => api.post('/auth/register', data)
export const updateProfil = (data) => api.put('/auth/profil', data)
export const changerMotDePasse = (data) => api.put('/auth/changer-mot-de-passe', data)
export const demanderResetPassword = (email) => api.post('/auth/password/demander-reset', { email })
export const verifierTokenReset = (token) => api.get('/auth/password/verifier-token', { params: { token } })
export const confirmerResetPassword = (data) => api.post('/auth/password/confirmer-reset', data)
export const soumettreDemandeCompte = (data) => api.post('/demandes-compte/soumettre', data)
export const getDemandesCompte = () => api.get('/demandes-compte')
export const getDemandesCompteEnAttente = () => api.get('/demandes-compte/en-attente')
export const approuverDemandeCompte = (id, roleChoisi) =>
  api.put(`/demandes-compte/${id}/approuver`, null, roleChoisi ? { params: { roleChoisi } } : {})
export const rejeterDemandeCompte = (id, commentaire) =>
  api.put(`/demandes-compte/${id}/rejeter`, null, commentaire ? { params: { commentaire } } : {})
