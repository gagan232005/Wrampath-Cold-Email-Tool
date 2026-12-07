import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('wrampath_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !window.location.pathname.startsWith('/login') && !window.location.pathname.startsWith('/register')) {
      localStorage.removeItem('wrampath_token');
      localStorage.removeItem('wrampath_user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const authApi = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  me: () => api.get('/auth/me'),
  forgotPassword: (email) => api.post('/auth/forgot-password', { email }),
  resetPassword: (data) => api.post('/auth/reset-password', data),
};

export const profileApi = {
  get: () => api.get('/profile'),
  update: (data) => api.put('/profile', data),
  uploadResume: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post('/profile/resume', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

export const startupApi = {
  list: (params) => api.get('/startups', { params }),
  filters: () => api.get('/startups/filters'),
  get: (id) => api.get(`/startups/${id}`),
  create: (data) => api.post('/startups', data),
  update: (id, data) => api.put(`/startups/${id}`, data),
  remove: (id) => api.delete(`/startups/${id}`),
  importCsv: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post('/startups/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

export const founderApi = {
  list: (params) => api.get('/founders', { params }),
  get: (id) => api.get(`/founders/${id}`),
  create: (data) => api.post('/founders', data),
  update: (id, data) => api.put(`/founders/${id}`, data),
  remove: (id) => api.delete(`/founders/${id}`),
};

export const matchApi = {
  list: (recalculate = false) => api.get('/matches', { params: { recalculate } }),
  top: (limit = 10) => api.get('/matches/top', { params: { limit } }),
};

export const emailApi = {
  generate: (founderId, data) => api.post(`/emails/generate/${founderId}`, data),
  list: () => api.get('/emails'),
  get: (id) => api.get(`/emails/${id}`),
  update: (id, data) => api.put(`/emails/${id}`, data),
  regenerate: (id, data) => api.post(`/emails/${id}/regenerate`, data),
  testSend: (id, data) => api.post(`/emails/${id}/test-send`, data),
};

export const outreachApi = {
  list: (params) => api.get('/outreach', { params }),
  create: (data) => api.post('/outreach', data),
  updateStatus: (id, data) => api.put(`/outreach/${id}/status`, data),
};

export const dashboardApi = {
  stats: () => api.get('/dashboard/stats'),
};

export default api;
