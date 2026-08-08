import api from '../../components/apiClient';

export const projectService = {
  getAll: (params) => api.get('/projects', { params }),
  search: (params) => api.get('/projects/search', { params }),
  getById: (id) => api.get(`/projects/${id}`),
  create: (data) => api.post('/projects', data),
  update: (id, data) => api.put(`/projects/${id}`, data),
  delete: (id) => api.delete(`/projects/${id}`),
  getMyProjects: () => api.get('/projects/my'),
  getAssigned: () => api.get('/projects/assigned'),
};
