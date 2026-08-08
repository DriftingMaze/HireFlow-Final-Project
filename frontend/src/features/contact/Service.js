import api from '../../components/apiClient';

export const contactService = {
  send: (data) => api.post('/contact', data),
};
