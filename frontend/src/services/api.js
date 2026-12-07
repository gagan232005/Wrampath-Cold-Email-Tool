
import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';
const GET_CACHE_TTL_MS = 8000;
const getResponseCache = new Map();

// Clear cached GET responses
export const clearGetCache = () => getResponseCache.clear();

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('wrampath_token');

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  // Cache only anonymous GET requests.
  // Authenticated/private data is always fetched fresh.
  if (!token && (config.method || 'get').toLowerCase() === 'get') {
    const cacheKey = `anonymous:${api.getUri(config)}`;
    const cached = getResponseCache.get(cacheKey);

    if (cached && Date.now() - cached.createdAt < GET_CACHE_TTL_MS) {
      return Promise.reject({
        __wrampathCachedResponse: cached.response,
      });
    }

    config.__wrampathCacheKey = cacheKey;
  } else {
    // Clear cache on mutations and authenticated requests.
    clearGetCache();
  }

  return config;
});

// Response interceptor
api.interceptors.response.use(
  (response) => {
    if (response.config?.__wrampathCacheKey) {
      getResponseCache.set(response.config.__wrampathCacheKey, {
        createdAt: Date.now(),
        response,
      });
    }

    return response;
  },
  (error) => {
    // Return cached response when available.
    if (error?.__wrampathCachedResponse) {
      return Promise.resolve(error.__wrampathCachedResponse);
    }

    // Handle expired or invalid authentication.
    if (
      error.response?.status === 401 &&
      !window.location.pathname.startsWith('/login') &&
      !window.location.pathname.startsWith('/register')
    ) {
      clearGetCache();

      localStorage.removeItem('wrampath_token');
      localStorage.removeItem('wrampath_user');

      window.location.href = '/login';
    }

    return Promise.reject(error);
  }
);

// Authentication APIs
export const authApi = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  me: () => api.get('/auth/me'),
  forgotPassword: (email) =>
    api.post('/auth/forgot-password', { email }),
  resetPassword: (data) =>
    api.post('/auth/reset-password', data),
};

// Profile APIs
export const profileApi = {
  get: () => api.get('/profile'),
  update: (data) => api.put('/profile', data),

  uploadResume: (file) => {
    const formData = new FormData();
    formData.append('file', file);

    return api.post('/profile/resume', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },
};

// Startup APIs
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
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },
};

// Founder APIs
export const founderApi = {
  list: (params) => api.get('/founders', { params }),
  get: (id) => api.get(`/founders/${id}`),
  create: (data) => api.post('/founders', data),
  update: (id, data) => api.put(`/founders/${id}`, data),
  remove: (id) => api.delete(`/founders/${id}`),
};

// Matching APIs
export const matchApi = {
  list: (recalculate = false) =>
    api.get('/matches', { params: { recalculate } }),
  recommended: (recalculate = false) =>
    api.get('/matches/recommended', { params: { recalculate } }),

  top: (limit = 10) =>
    api.get('/matches/top', { params: { limit } }),
};

// Email APIs
export const emailApi = {
  generate: (founderId, data) =>
    api.post(`/emails/generate/${founderId}`, data),

  list: () => api.get('/emails'),
  get: (id) => api.get(`/emails/${id}`),
  update: (id, data) => api.put(`/emails/${id}`, data),

  regenerate: (id, data) =>
    api.post(`/emails/${id}/regenerate`, data),

  testSend: (id, data) =>
    api.post(`/emails/${id}/test-send`, data),
};

// Outreach APIs
export const outreachApi = {
  list: (params) => api.get('/outreach', { params }),
  create: (data) => api.post('/outreach', data),

  updateStatus: (id, data) =>
    api.put(`/outreach/${id}/status`, data),
};

// Dashboard APIs
export const dashboardApi = {
  stats: () => api.get('/dashboard/stats'),
};

export default api;
