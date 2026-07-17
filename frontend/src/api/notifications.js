import api from './axios'

export const getNonLues = () => api.get('/notifications/non-lues')
export const marquerLue = (id) => api.put(`/notifications/${id}/lire`)
export const marquerToutesLues = () => api.put('/notifications/tout-lire')
