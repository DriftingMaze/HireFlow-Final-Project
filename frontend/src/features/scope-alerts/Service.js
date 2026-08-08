import api from '../../components/apiClient';

export const scopeAlertService = {
  getForProject: (projectId) => api.get(`/projects/${projectId}/scope-alerts`),
  dismiss: (alertId) => api.delete(`/scope-alerts/${alertId}`),
};
