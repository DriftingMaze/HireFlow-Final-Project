import api from '../../components/apiClient';

export const ratingService = {
  rate: (projectId, data) => api.post(`/projects/${projectId}/ratings`, data),
  canRate: (projectId) => api.get(`/projects/${projectId}/ratings/can-rate`),
  getForUser: (userId) => api.get(`/users/${userId}/ratings`),
  getGivenByUser: (userId) => api.get(`/users/${userId}/ratings/given`),
  getSummaryForUser: (userId) => api.get(`/users/${userId}/ratings/summary`),
};
