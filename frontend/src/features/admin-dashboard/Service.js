import api from '../../components/apiClient';

export const adminService = {
  getUsers: () => api.get('/admin/users'),
  blockUser: (id) => api.patch(`/admin/users/${id}/block`),
  unblockUser: (id) => api.patch(`/admin/users/${id}/unblock`),
  getAllProjects: () => api.get('/admin/projects'),
  getOpenDisputes: () => api.get('/admin/disputes'),
  getDisputeEvidence: (milestoneId) => api.get(`/admin/disputes/${milestoneId}/evidence`),
  resolveDispute: (milestoneId, data) =>
    api.post(`/admin/disputes/${milestoneId}/resolve`, data),
};
