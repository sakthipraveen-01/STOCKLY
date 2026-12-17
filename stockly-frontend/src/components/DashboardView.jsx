import { useEffect, useState } from 'react';
import {
  AlertTriangle,
  IndianRupee,
  Layers,
  Package,
  RefreshCw,
  ShoppingBag,
  TrendingUp,
  Truck,
} from 'lucide-react';
import { stocklyApi } from '../api/stocklyApi';

export default function DashboardView({ onNotify }) {
  const [threshold, setThreshold] = useState(10);
  const [summary, setSummary] = useState(null);
  const [lowStock, setLowStock] = useState([]);
  const [loading, setLoading] = useState(true);

  async function loadDashboard(targetThreshold = threshold) {
    setLoading(true);
    try {
      const [summaryData, lowStockData] = await Promise.all([
        stocklyApi.getDashboardSummary(targetThreshold),
        stocklyApi.getLowStockProducts(targetThreshold),
      ]);
      setSummary(summaryData);
      setLowStock(lowStockData);
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadDashboard(threshold);
  }, []);

  const formatCurrency = (val) =>
    new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 2,
    }).format(Number(val || 0));

  return (
    <div>
      <div className="section-header">
        <h2>Overview</h2>
        <div className="toolbar">
          <label style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 500 }}>
            Low Stock Threshold:
          </label>
          <input
            className="input"
            type="number"
            min={0}
            style={{ width: 84 }}
            value={threshold}
            onChange={(e) => setThreshold(Number(e.target.value) || 0)}
          />
          <button
            className="btn btn-primary"
            onClick={() => loadDashboard(threshold)}
            disabled={loading}
          >
            <RefreshCw size={15} />
            Refresh
          </button>
        </div>
      </div>

      {summary && (
        <div className="kpi-grid">
          <div className="card kpi-card kpi-indigo">
            <div className="kpi-top">
              <span className="kpi-label">Total Products</span>
              <div className="kpi-icon"><Package size={17} /></div>
            </div>
            <span className="kpi-value">{summary.totalProducts}</span>
          </div>

          <div className="card kpi-card kpi-purple">
            <div className="kpi-top">
              <span className="kpi-label">Categories</span>
              <div className="kpi-icon"><Layers size={17} /></div>
            </div>
            <span className="kpi-value">{summary.totalCategories}</span>
          </div>

          <div className="card kpi-card kpi-cyan">
            <div className="kpi-top">
              <span className="kpi-label">Suppliers</span>
              <div className="kpi-icon"><Truck size={17} /></div>
            </div>
            <span className="kpi-value">{summary.totalSuppliers}</span>
          </div>

          <div className="card kpi-card kpi-amber">
            <div className="kpi-top">
              <span className="kpi-label">Low Stock Alerts (&le; {threshold})</span>
              <div className="kpi-icon"><AlertTriangle size={17} /></div>
            </div>
            <span className={`kpi-value ${summary.lowStockCount > 0 ? 'warning' : 'success'}`}>
              {summary.lowStockCount}
            </span>
          </div>

          <div className="card kpi-card kpi-emerald">
            <div className="kpi-top">
              <span className="kpi-label">Inventory Value</span>
              <div className="kpi-icon"><IndianRupee size={17} /></div>
            </div>
            <span className="kpi-value">{formatCurrency(summary.totalInventoryValue)}</span>
          </div>

          <div className="card kpi-card kpi-pink">
            <div className="kpi-top">
              <span className="kpi-label">Total Sales</span>
              <div className="kpi-icon"><ShoppingBag size={17} /></div>
            </div>
            <span className="kpi-value">{summary.totalSalesCount}</span>
          </div>

          <div className="card kpi-card kpi-teal">
            <div className="kpi-top">
              <span className="kpi-label">Total Revenue</span>
              <div className="kpi-icon"><TrendingUp size={17} /></div>
            </div>
            <span className="kpi-value success">{formatCurrency(summary.totalRevenue)}</span>
          </div>
        </div>
      )}

      <div className="card">
        <div className="section-header">
          <h3>Low Stock Watchlist</h3>
          <span className={`badge ${lowStock.length > 0 ? 'badge-warning' : 'badge-success'}`}>
            {lowStock.length} item(s)
          </span>
        </div>

        {lowStock.length === 0 ? (
          <div className="empty-state">All products are above the low-stock threshold.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>Product</th>
                  <th>Category</th>
                  <th>Supplier</th>
                  <th>Stock</th>
                  <th>Unit Price</th>
                </tr>
              </thead>
              <tbody>
                {lowStock.map((item) => (
                  <tr key={item.id}>
                    <td><code>{item.sku}</code></td>
                    <td><strong>{item.name}</strong></td>
                    <td><span className="badge badge-purple">{item.categoryName || '—'}</span></td>
                    <td>{item.supplierName || '—'}</td>
                    <td>
                      <span className={`badge ${item.stockQuantity === 0 ? 'badge-danger' : 'badge-warning'}`}>
                        {item.stockQuantity} left
                      </span>
                    </td>
                    <td>{formatCurrency(item.price)}</td>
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
