import api from '../../components/apiClient';

export const chatService = {
  getHistory: (projectId) => api.get(`/projects/${projectId}/chat`),
  send: (projectId, content) => api.post(`/projects/${projectId}/chat`, { content }),
};
