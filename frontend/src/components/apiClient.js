import axios from 'axios';
import { API_BASE_URL } from '../utils/constants';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('hireflow_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

let refreshInFlight = null;

function refreshAccessToken() {
  const refreshToken = localStorage.getItem('hireflow_refresh_token');
  if (!refreshToken) return Promise.reject(new Error('No refresh token available'));

  if (!refreshInFlight) {
    refreshInFlight = axios
      .post(`${API_BASE_URL}/auth/refresh`, { refreshToken })
      .then((res) => {
        const { token, refreshToken: newRefreshToken } = res.data;
        localStorage.setItem('hireflow_token', token);
        localStorage.setItem('hireflow_refresh_token', newRefreshToken);
        return token;
      })
      .finally(() => {
        refreshInFlight = null;
      });
  }
  return refreshInFlight;
}

api.interceptors.response.use(
  (res) => res,
  async (err) => {
    const originalRequest = err.config;

    const isAuthEndpoint = originalRequest?.url?.includes('/auth/login')
      || originalRequest?.url?.includes('/auth/register')
      || originalRequest?.url?.includes('/auth/refresh');

    if (err.response?.status === 401 && !originalRequest._retry && !isAuthEndpoint) {
      originalRequest._retry = true;
      try {
        const newToken = await refreshAccessToken();
        originalRequest.headers.Authorization = `Bearer ${newToken}`;
        return api(originalRequest);
      } catch (refreshError) {
        localStorage.removeItem('hireflow_token');
        localStorage.removeItem('hireflow_refresh_token');
        localStorage.removeItem('hireflow_user');
        window.location.href = '/login';
        return Promise.reject(refreshError);
      }
    }

    if (err.response?.status === 401 && isAuthEndpoint) {
      localStorage.removeItem('hireflow_token');
      localStorage.removeItem('hireflow_refresh_token');
      localStorage.removeItem('hireflow_user');
    }

    return Promise.reject(err);
  }
);

export default api;
