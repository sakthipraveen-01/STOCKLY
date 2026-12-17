const API_BASE = import.meta.env.VITE_API_BASE || '/api';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const message = data?.detail || data?.message || `Request failed (${response.status})`;
    const error = new Error(message);
    error.status = response.status;
    error.errorCode = data?.errorCode;
    throw error;
  }

  return data;
}

export const stocklyApi = {
  health: () => request('/health'),

  login: (payload) =>
    request('/auth/login', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  register: (payload) =>
    request('/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  getDashboardSummary: (lowStockThreshold = 10) =>
    request(`/dashboard/summary?lowStockThreshold=${encodeURIComponent(lowStockThreshold)}`),

  getProducts: (category = '') => {
    const query = category ? `?category=${encodeURIComponent(category)}` : '';
    return request(`/products${query}`);
  },
  createProduct: (payload) =>
    request('/products', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updateProduct: (id, payload) =>
    request(`/products/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  deleteProduct: (id) =>
    request(`/products/${id}`, {
      method: 'DELETE',
    }),

  getCategories: () => request('/categories'),
  createCategory: (payload) =>
    request('/categories', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updateCategory: (id, payload) =>
    request(`/categories/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  deleteCategory: (id) =>
    request(`/categories/${id}`, {
      method: 'DELETE',
    }),

  getSuppliers: () => request('/suppliers'),
  createSupplier: (payload) =>
    request('/suppliers', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  updateSupplier: (id, payload) =>
    request(`/suppliers/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  deleteSupplier: (id) =>
    request(`/suppliers/${id}`, {
      method: 'DELETE',
    }),

  getLowStockProducts: (threshold = 10) =>
    request(`/inventory/low-stock?threshold=${encodeURIComponent(threshold)}`),
  getInventoryMovements: () => request('/inventory/movements'),
  adjustStock: (payload) =>
    request('/inventory/adjust', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  getSales: () => request('/sales'),
  getSaleById: (id) => request(`/sales/${id}`),
  recordSale: (payload) =>
    request('/sales', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  deleteSale: (id) =>
    request(`/sales/${id}`, {
      method: 'DELETE',
    }),
  clearSales: () =>
    request('/sales', {
      method: 'DELETE',
    }),
};
