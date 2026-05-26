import api from './api';

export const authService = {
  login: (credentials) => api.post('/auth/login', credentials),
  signup: (data) => api.post('/auth/signup', data),
};

export const dashboardService = {
  getStats: () => api.get('/dashboard'),
};

export const portfolioService = {
  getAll: () => api.get('/portfolios'),
  getById: (id) => api.get(`/portfolios/${id}`),
  create: (name) => api.post('/portfolios', { name }),
};

export const holdingService = {
  getAll: () => api.get('/holdings'),
  getByPortfolio: (portfolioId) => api.get(`/holdings/portfolio/${portfolioId}`),
};

export const transactionService = {
  executeTrade: (data) => api.post('/transactions/trade', data),
  getAll: (page = 0, size = 20, type = null) => {
    let url = `/transactions?page=${page}&size=${size}`;
    if (type) url += `&type=${type}`;
    return api.get(url);
  },
  getRecent: (limit = 10) => api.get(`/transactions/recent?limit=${limit}`),
};

export const stockService = {
  getAll: () => api.get('/stocks'),
  getBySymbol: (symbol) => api.get(`/stocks/${symbol}`),
  search: (query) => api.get(`/stocks/search?q=${query}`),
  getGainers: (limit = 5) => api.get(`/stocks/gainers?limit=${limit}`),
  getLosers: (limit = 5) => api.get(`/stocks/losers?limit=${limit}`),
  getPrices: () => api.get('/stocks/prices'),
};

export const watchlistService = {
  getAll: () => api.get('/watchlists'),
  create: (name) => api.post('/watchlists', { name }),
  getItems: (watchlistId) => api.get(`/watchlists/${watchlistId}/items`),
  addStock: (watchlistId, stockSymbol, targetPrice) =>
    api.post(`/watchlists/${watchlistId}/stocks`, { stockSymbol, targetPrice }),
  removeStock: (watchlistId, stockId) =>
    api.delete(`/watchlists/${watchlistId}/stocks/${stockId}`),
  delete: (watchlistId) => api.delete(`/watchlists/${watchlistId}`),
};

export const analyticsService = {
  getAnalytics: () => api.get('/analytics'),
};
