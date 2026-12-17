import { useEffect, useState } from 'react';
import { Check, Pencil, Trash2, X } from 'lucide-react';
import { stocklyApi } from '../api/stocklyApi';

export default function CategoriesSuppliersView({ onNotify }) {
  const [categories, setCategories] = useState([]);
  const [suppliers, setSuppliers] = useState([]);

  const [catForm, setCatForm] = useState({ name: '', description: '' });
  const [editingCatId, setEditingCatId] = useState(null);
  const [confirmCatId, setConfirmCatId] = useState(null);

  const [supForm, setSupForm] = useState({ name: '', email: '', phone: '' });
  const [editingSupId, setEditingSupId] = useState(null);
  const [confirmSupId, setConfirmSupId] = useState(null);

  async function loadAll() {
    try {
      const [cats, sups] = await Promise.all([
        stocklyApi.getCategories(),
        stocklyApi.getSuppliers(),
      ]);
      setCategories(cats);
      setSuppliers(sups);
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  useEffect(() => {
    loadAll();
  }, []);

  async function saveCategory(e) {
    e.preventDefault();
    try {
      if (editingCatId) {
        await stocklyApi.updateCategory(editingCatId, catForm);
        onNotify('success', 'Category updated');
      } else {
        await stocklyApi.createCategory(catForm);
        onNotify('success', 'Category created');
      }
      setCatForm({ name: '', description: '' });
      setEditingCatId(null);
      await loadAll();
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  async function removeCategory(id) {
    try {
      await stocklyApi.deleteCategory(id);
      setConfirmCatId(null);
      onNotify('success', 'Category deleted');
      await loadAll();
    } catch (err) {
      setConfirmCatId(null);
      onNotify('error', err.message);
    }
  }

  async function saveSupplier(e) {
    e.preventDefault();
    try {
      if (editingSupId) {
        await stocklyApi.updateSupplier(editingSupId, supForm);
        onNotify('success', 'Supplier updated');
      } else {
        await stocklyApi.createSupplier(supForm);
        onNotify('success', 'Supplier created');
      }
      setSupForm({ name: '', email: '', phone: '' });
      setEditingSupId(null);
      await loadAll();
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  async function removeSupplier(id) {
    try {
      await stocklyApi.deleteSupplier(id);
      setConfirmSupId(null);
      onNotify('success', 'Supplier deleted');
      await loadAll();
    } catch (err) {
      setConfirmSupId(null);
      onNotify('error', err.message);
    }
  }

  return (
    <div className="grid-2">
      <div className="card">
        <div className="section-header">
          <h2>Categories ({categories.length})</h2>
        </div>

        <form onSubmit={saveCategory} className="form-grid" style={{ marginBottom: 18 }}>
          <div className="field">
            <label>Name</label>
            <input
              className="input"
              required
              placeholder="Electronics"
              value={catForm.name}
              onChange={(e) => setCatForm({ ...catForm, name: e.target.value })}
            />
          </div>
          <div className="field">
            <label>Description</label>
            <input
              className="input"
              placeholder="Optional description"
              value={catForm.description}
              onChange={(e) => setCatForm({ ...catForm, description: e.target.value })}
            />
          </div>
          <div style={{ display: 'flex', gap: 8, alignItems: 'flex-end' }}>
            <button type="submit" className="btn btn-primary">
              {editingCatId ? 'Update' : 'Add'}
            </button>
            {editingCatId && (
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => {
                  setEditingCatId(null);
                  setCatForm({ name: '', description: '' });
                }}
              >
                Cancel
              </button>
            )}
          </div>
        </form>

        {categories.length === 0 ? (
          <div className="empty-state">No categories yet.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Description</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {categories.map((c) => (
                  <tr key={c.id}>
                    <td><strong>{c.name}</strong></td>
                    <td>{c.description || '—'}</td>
                    <td>
                      <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                        <button
                          type="button"
                          className="btn btn-edit btn-sm"
                          onClick={() => {
                            setEditingCatId(c.id);
                            setConfirmCatId(null);
                            setCatForm({ name: c.name, description: c.description || '' });
                          }}
                        >
                          <Pencil size={13} /> Edit
                        </button>
                        {confirmCatId === c.id ? (
                          <>
                            <button
                              type="button"
                              className="btn btn-danger-solid btn-sm"
                              onClick={() => removeCategory(c.id)}
                            >
                              <Check size={13} /> Confirm
                            </button>
                            <button
                              type="button"
                              className="btn btn-secondary btn-sm"
                              onClick={() => setConfirmCatId(null)}
                            >
                              <X size={13} />
                            </button>
                          </>
                        ) : (
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={() => setConfirmCatId(c.id)}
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

      <div className="card">
        <div className="section-header">
          <h2>Suppliers ({suppliers.length})</h2>
        </div>

        <form onSubmit={saveSupplier} className="form-grid" style={{ marginBottom: 18 }}>
          <div className="field">
            <label>Supplier Name</label>
            <input
              className="input"
              required
              placeholder="Acme Tech"
              value={supForm.name}
              onChange={(e) => setSupForm({ ...supForm, name: e.target.value })}
            />
          </div>
          <div className="field">
            <label>Email</label>
            <input
              className="input"
              type="email"
              placeholder="sales@acme.example"
              value={supForm.email}
              onChange={(e) => setSupForm({ ...supForm, email: e.target.value })}
            />
          </div>
          <div className="field">
            <label>Phone</label>
            <input
              className="input"
              placeholder="9876543210"
              value={supForm.phone}
              onChange={(e) => setSupForm({ ...supForm, phone: e.target.value })}
            />
          </div>
          <div style={{ display: 'flex', gap: 8, alignItems: 'flex-end' }}>
            <button type="submit" className="btn btn-primary">
              {editingSupId ? 'Update' : 'Add'}
            </button>
            {editingSupId && (
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => {
                  setEditingSupId(null);
                  setSupForm({ name: '', email: '', phone: '' });
                }}
              >
                Cancel
              </button>
            )}
          </div>
        </form>

        {suppliers.length === 0 ? (
          <div className="empty-state">No suppliers yet.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Contact</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {suppliers.map((s) => (
                  <tr key={s.id}>
                    <td><strong>{s.name}</strong></td>
                    <td>
                      <div>{s.email || '—'}</div>
                      <small style={{ color: 'var(--text-muted)' }}>{s.phone || ''}</small>
                    </td>
                    <td>
                      <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                        <button
                          type="button"
                          className="btn btn-edit btn-sm"
                          onClick={() => {
                            setEditingSupId(s.id);
                            setConfirmSupId(null);
                            setSupForm({ name: s.name, email: s.email || '', phone: s.phone || '' });
                          }}
                        >
                          <Pencil size={13} /> Edit
                        </button>
                        {confirmSupId === s.id ? (
                          <>
                            <button
                              type="button"
                              className="btn btn-danger-solid btn-sm"
                              onClick={() => removeSupplier(s.id)}
                            >
                              <Check size={13} /> Confirm
                            </button>
                            <button
                              type="button"
                              className="btn btn-secondary btn-sm"
                              onClick={() => setConfirmSupId(null)}
                            >
                              <X size={13} />
                            </button>
                          </>
                        ) : (
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={() => setConfirmSupId(s.id)}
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
