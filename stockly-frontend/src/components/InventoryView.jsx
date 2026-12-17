import { useEffect, useState } from 'react';
import { stocklyApi } from '../api/stocklyApi';

export default function InventoryView({ onNotify }) {
  const [products, setProducts] = useState([]);
  const [movements, setMovements] = useState([]);
  const [form, setForm] = useState({
    productId: '',
    quantityDelta: '',
    changeType: 'RESTOCK',
    note: '',
  });

  async function loadAll() {
    try {
      const [prods, movs] = await Promise.all([
        stocklyApi.getProducts(),
        stocklyApi.getInventoryMovements(),
      ]);
      setProducts(prods);
      setMovements(movs);
      if (!form.productId && prods.length > 0) {
        setForm((prev) => ({ ...prev, productId: String(prods[0].id) }));
      }
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  useEffect(() => {
    loadAll();
  }, []);

  async function handleAdjust(e) {
    e.preventDefault();
    try {
      await stocklyApi.adjustStock({
        productId: Number(form.productId),
        quantityDelta: Number(form.quantityDelta),
        changeType: form.changeType,
        note: form.note,
      });
      onNotify('success', 'Stock adjusted successfully');
      setForm((prev) => ({ ...prev, quantityDelta: '', note: '' }));
      await loadAll();
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      <div className="card">
        <div className="section-header">
          <h2>Adjust Stock</h2>
        </div>

        <form onSubmit={handleAdjust} className="form-grid">
          <div className="field">
            <label>Product</label>
            <select
              className="select"
              required
              value={form.productId}
              onChange={(e) => setForm({ ...form, productId: e.target.value })}
            >
              <option value="">Select product</option>
              {products.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.name} (Stock: {p.stockQuantity})
                </option>
              ))}
            </select>
          </div>
          <div className="field">
            <label>Quantity Delta (+ or -)</label>
            <input
              className="input"
              type="number"
              required
              placeholder="e.g. 10 or -3"
              value={form.quantityDelta}
              onChange={(e) => setForm({ ...form, quantityDelta: e.target.value })}
            />
          </div>
          <div className="field">
            <label>Type</label>
            <select
              className="select"
              value={form.changeType}
              onChange={(e) => setForm({ ...form, changeType: e.target.value })}
            >
              <option value="RESTOCK">RESTOCK</option>
              <option value="ADJUSTMENT">ADJUSTMENT</option>
              <option value="RETURN">RETURN</option>
            </select>
          </div>
          <div className="field">
            <label>Note</label>
            <input
              className="input"
              placeholder="Reason for adjustment"
              value={form.note}
              onChange={(e) => setForm({ ...form, note: e.target.value })}
            />
          </div>
          <div style={{ display: 'flex', alignItems: 'flex-end' }}>
            <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
              Apply Adjustment
            </button>
          </div>
        </form>
      </div>

      <div className="card">
        <div className="section-header">
          <h2>Inventory Movements ({movements.length})</h2>
        </div>

        {movements.length === 0 ? (
          <div className="empty-state">No inventory movements recorded yet.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Product</th>
                  <th>Type</th>
                  <th>Delta</th>
                  <th>Resulting Stock</th>
                  <th>Note</th>
                </tr>
              </thead>
              <tbody>
                {movements.map((m) => (
                  <tr key={m.id}>
                    <td>{m.recordedAt ? new Date(m.recordedAt).toLocaleString() : '—'}</td>
                    <td><strong>{m.productName}</strong></td>
                    <td>
                      <span className="badge badge-info">{m.changeType}</span>
                    </td>
                    <td>
                      <span className={`badge ${m.quantityDelta >= 0 ? 'badge-success' : 'badge-danger'}`}>
                        {m.quantityDelta >= 0 ? `+${m.quantityDelta}` : m.quantityDelta}
                      </span>
                    </td>
                    <td>{m.resultingStock}</td>
                    <td>{m.note || '—'}</td>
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
