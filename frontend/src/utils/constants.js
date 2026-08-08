export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:5000/api';

export const ROLES = {
  CLIENT: 'Client',
  FREELANCER: 'Freelancer',
  ADMIN: 'Admin',
};

export const MILESTONE_STATUS_COLORS = {
  Created: 'secondary',
  Funded: 'info',
  Delivered: 'primary',
  Released: 'success',
  Disputed: 'danger',
};
