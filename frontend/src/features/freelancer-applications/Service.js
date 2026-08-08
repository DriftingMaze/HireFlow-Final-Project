import api from '../../components/apiClient';

export const applicationService = {
  apply: (projectId, data) => api.post(`/projects/${projectId}/apply`, data),
  getApplicants: (projectId) => api.get(`/projects/${projectId}/applicants`),
  selectFreelancer: (projectId, freelancerId) =>
    api.post(`/projects/${projectId}/select/${freelancerId}`),
  getMyApplications: () => api.get('/applications/my'),
};
