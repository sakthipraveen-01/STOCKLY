import { useEffect, useState } from 'react';
import { Check, Pencil, Plus, Trash2, X } from 'lucide-react';
import { stocklyApi } from '../api/stocklyApi';

const EMPTY_FORM = {
  name: '',
  sku: '',
  price: '',
  stockQuantity: '',
  categoryId: '',
  supplierId: '',
};

export default function ProductsView({ onNotify }) {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [categoryFilter, setCategoryFilter] = useState('');
  const [search, setSearch] = useState('');
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [confirmDeleteId, setConfirmDeleteId] = useState(null);
  const [deletingId, setDeletingId] = useState(null);
  const [showForm, setShowForm] = useState(false);

  async function loadData(filter = categoryFilter) {
    try {
      const [prods, cats, sups] = await Promise.all([
        stocklyApi.getProducts(filter),
        stocklyApi.getCategories(),
        stocklyApi.getSuppliers(),
      ]);
      setProducts(prods);
      setCategories(cats);
      setSuppliers(sups);
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  useEffect(() => {
    loadData('');
  }, []);

  function openCreate() {
    setEditingId(null);
    setConfirmDeleteId(null);
    setForm({
      ...EMPTY_FORM,
      categoryId: categories[0]?.id ? String(categories[0].id) : '',
      supplierId: suppliers[0]?.id ? String(suppliers[0].id) : '',
    });
    setShowForm(true);
  }

  function openEdit(product) {
    setEditingId(product.id);
    setConfirmDeleteId(null);
    setForm({
      name: product.name,
      sku: product.sku || '',
      price: String(product.price),
      stockQuantity: String(product.stockQuantity),
      categoryId: product.categoryId ? String(product.categoryId) : '',
      supplierId: product.supplierId ? String(product.supplierId) : '',
    });
    setShowForm(true);
  }

  async function handleSubmit(e) {
    e.preventDefault();
    const payload = {
      name: form.name,
      sku: form.sku,
      price: Number(form.price),
      stockQuantity: Number(form.stockQuantity),
      categoryId: form.categoryId ? Number(form.categoryId) : null,
      supplierId: form.supplierId ? Number(form.supplierId) : null,
    };

    try {
      if (editingId) {
        await stocklyApi.updateProduct(editingId, payload);
        onNotify('success', 'Product updated');
      } else {
        await stocklyApi.createProduct(payload);
        onNotify('success', 'Product created');
      }
      setShowForm(false);
      setEditingId(null);
      setForm(EMPTY_FORM);
      await loadData(categoryFilter);
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  async function handleDelete(id) {
    setDeletingId(id);
    try {
      await stocklyApi.deleteProduct(id);
      setConfirmDeleteId(null);
      onNotify('success', 'Product deleted');
      await loadData(categoryFilter);
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setDeletingId(null);
    }
  }

  const filtered = products.filter((p) => {
    if (!search.trim()) return true;
    const q = search.toLowerCase();
    return (
      p.name.toLowerCase().includes(q) ||
      (p.sku && p.sku.toLowerCase().includes(q))
    );
  });

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      {showForm && (
        <div className="card">
          <div className="section-header">
            <h3>{editingId ? 'Edit Product' : 'New Product'}</h3>
            <button className="btn btn-secondary btn-sm" onClick={() => setShowForm(false)}>
              <X size={14} /> Cancel
            </button>
          </div>

          <form onSubmit={handleSubmit} className="form-grid">
            <div className="field">
              <label>Product Name</label>
              <input
                className="input"
                required
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
              />
            </div>
            <div className="field">
              <label>SKU</label>
              <input
                className="input"
                required
                value={form.sku}
                onChange={(e) => setForm({ ...form, sku: e.target.value })}
              />
            </div>
            <div className="field">
              <label>Price</label>
              <input
                className="input"
                type="number"
                step="0.01"
                min="0"
                required
                value={form.price}
                onChange={(e) => setForm({ ...form, price: e.target.value })}
              />
            </div>
            <div className="field">
              <label>Stock Quantity</label>
              <input
                className="input"
                type="number"
                min="0"
                required
                value={form.stockQuantity}
                onChange={(e) => setForm({ ...form, stockQuantity: e.target.value })}
              />
            </div>
            <div className="field">
              <label>Category</label>
              <select
                className="select"
                required
                value={form.categoryId}
                onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
              >
                <option value="">Select category</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label>Supplier</label>
              <select
                className="select"
                value={form.supplierId}
                onChange={(e) => setForm({ ...form, supplierId: e.target.value })}
              >
                <option value="">None</option>
                {suppliers.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name}
                  </option>
                ))}
              </select>
            </div>
            <div style={{ display: 'flex', alignItems: 'flex-end' }}>
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
                {editingId ? 'Save Changes' : 'Add Product'}
              </button>
            </div>
          </form>
        </div>
      )}

      <div className="card">
        <div className="section-header">
          <h2>Products ({filtered.length})</h2>
          <div className="toolbar">
            <input
              className="input"
              placeholder="Search name or SKU..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <select
              className="select"
              value={categoryFilter}
              onChange={(e) => {
                const val = e.target.value;
                setCategoryFilter(val);
                loadData(val);
              }}
            >
              <option value="">All Categories</option>
              {categories.map((c) => (
                <option key={c.id} value={c.name}>
                  {c.name}
                </option>
              ))}
            </select>
            <button className="btn btn-primary" onClick={openCreate}>
              <Plus size={16} /> Add Product
            </button>
          </div>
        </div>

        {filtered.length === 0 ? (
          <div className="empty-state">No products found. Add a category first, then create your first product.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>Name</th>
                  <th>Category</th>
                  <th>Supplier</th>
                  <th>Price</th>
                  <th>Stock</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((p) => (
                  <tr key={p.id}>
                    <td><code>{p.sku}</code></td>
                    <td><strong>{p.name}</strong></td>
                    <td><span className="badge badge-purple">{p.categoryName || '—'}</span></td>
                    <td>{p.supplierName || '—'}</td>
                    <td><strong>₹{Number(p.price).toFixed(2)}</strong></td>
                    <td>
                      <span
                        className={`badge ${
                          p.stockQuantity <= 5 ? 'badge-warning' : 'badge-success'
                        }`}
                      >
                        {p.stockQuantity}
                      </span>
                    </td>
                    <td>
                      <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                        <button
                          type="button"
                          className="btn btn-edit btn-sm"
                          onClick={() => openEdit(p)}
                        >
                          <Pencil size={13} /> Edit
                        </button>

                        {confirmDeleteId === p.id ? (
                          <>
                            <button
                              type="button"
                              className="btn btn-danger-solid btn-sm"
                              disabled={deletingId === p.id}
                              onClick={() => handleDelete(p.id)}
                            >
                              <Check size={13} />
                              {deletingId === p.id ? 'Deleting...' : 'Confirm'}
                            </button>
                            <button
                              type="button"
                              className="btn btn-secondary btn-sm"
                              onClick={() => setConfirmDeleteId(null)}
                            >
                              <X size={13} />
                            </button>
                          </>
                        ) : (
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={() => setConfirmDeleteId(p.id)}
                          >
                            <Trash2 size={13} /> Delete
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
