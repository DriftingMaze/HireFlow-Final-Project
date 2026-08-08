import api from '../../components/apiClient';

export const authService = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  forgotPassword: (data) => api.post('/auth/forgot-password', data),
  resetPassword: (data) => api.post('/auth/reset-password', data),
  logoutServer: (refreshToken) => api.post('/auth/logout', { refreshToken }),
};
