export const API_BASE_URL = '/api';

export const COLORS = {
  profit: '#10b981',
  loss: '#ef4444',
  accent: '#3b82f6',
  accentCyan: '#06b6d4',
  warning: '#f59e0b',
  purple: '#8b5cf6',
  pink: '#ec4899',
};

export const CHART_COLORS = [
  '#3b82f6', '#10b981', '#f59e0b', '#ef4444',
  '#8b5cf6', '#06b6d4', '#ec4899', '#84cc16',
  '#f97316', '#14b8a6',
];

export const SECTOR_COLORS = {
  'Technology': '#3b82f6',
  'Financial Services': '#10b981',
  'Healthcare': '#ef4444',
  'Consumer Cyclical': '#f59e0b',
  'Consumer Defensive': '#8b5cf6',
  'Communication Services': '#06b6d4',
  'Energy': '#ec4899',
  'Industrials': '#84cc16',
  'Automotive': '#f97316',
  'Other': '#6b7280',
};

export const NAV_ITEMS = [
  { path: '/dashboard', label: 'Dashboard', icon: 'LayoutDashboard' },
  { path: '/portfolio', label: 'Portfolio', icon: 'Briefcase' },
  { path: '/holdings', label: 'Holdings', icon: 'PieChart' },
  { path: '/transactions', label: 'Transactions', icon: 'ArrowLeftRight' },
  { path: '/watchlist', label: 'Watchlist', icon: 'Eye' },
  { path: '/analytics', label: 'Analytics', icon: 'BarChart3' },
  { path: '/market', label: 'Market Overview', icon: 'TrendingUp' },
  { path: '/settings', label: 'Settings', icon: 'Settings' },
];
