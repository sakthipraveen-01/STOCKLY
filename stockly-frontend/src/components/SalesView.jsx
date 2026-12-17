import { useEffect, useState } from 'react';
import { jsPDF } from 'jspdf';
import autoTable from 'jspdf-autotable';
import { Check, FileDown, Plus, Trash2, X } from 'lucide-react';
import { stocklyApi } from '../api/stocklyApi';

export default function SalesView({ onNotify }) {
  const [products, setProducts] = useState([]);
  const [sales, setSales] = useState([]);
  const [customerName, setCustomerName] = useState('');
  const [items, setItems] = useState([{ productId: '', quantity: 1 }]);
  const [confirmClearAll, setConfirmClearAll] = useState(false);
  const [confirmDeleteSaleId, setConfirmDeleteSaleId] = useState(null);

  async function loadAll() {
    try {
      const [prods, salesData] = await Promise.all([
        stocklyApi.getProducts(),
        stocklyApi.getSales(),
      ]);
      setProducts(prods);
      setSales(salesData);
      if (prods.length > 0 && !items[0].productId) {
        setItems([{ productId: String(prods[0].id), quantity: 1 }]);
      }
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  useEffect(() => {
    loadAll();
  }, []);

  function updateItem(index, field, value) {
    setItems((prev) => prev.map((item, idx) => (idx === index ? { ...item, [field]: value } : item)));
  }

  function addLineItem() {
    setItems((prev) => [...prev, { productId: products[0]?.id ? String(products[0].id) : '', quantity: 1 }]);
  }

  function removeLineItem(index) {
    setItems((prev) => prev.filter((_, idx) => idx !== index));
  }

  const estimatedTotal = items.reduce((sum, item) => {
    const product = products.find((p) => String(p.id) === String(item.productId));
    return sum + (product ? product.price * Number(item.quantity || 0) : 0);
  }, 0);

  async function handleRecordSale(e) {
    e.preventDefault();
    try {
      await stocklyApi.recordSale({
        customerName,
        items: items.map((i) => ({
          productId: Number(i.productId),
          quantity: Number(i.quantity),
        })),
      });
      onNotify('success', 'Sale recorded and stock updated');
      setCustomerName('');
      setItems([{ productId: products[0]?.id ? String(products[0].id) : '', quantity: 1 }]);
      await loadAll();
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  function handleDownloadPdf() {
    if (sales.length === 0) return;

    const doc = new jsPDF();
    const totalRevenue = sales.reduce((sum, s) => sum + Number(s.totalAmount || 0), 0);

    // Header banner
    doc.setFillColor(79, 70, 229);
    doc.rect(0, 0, 210, 28, 'F');
    doc.setTextColor(255, 255, 255);
    doc.setFontSize(18);
    doc.text('Stockly - Sales History Report', 14, 14);
    doc.setFontSize(10);
    doc.text(`Generated: ${new Date().toLocaleString()}`, 14, 22);

    // Summary line
    doc.setTextColor(15, 23, 42);
    doc.setFontSize(11);
    doc.text(
      `Total Sales: ${sales.length}    |    Total Revenue: Rs. ${totalRevenue.toFixed(2)}`,
      14,
      38
    );

    const rows = sales.map((s) => [
      `#${s.id}`,
      s.customerName || '-',
      s.saleDate ? new Date(s.saleDate).toLocaleString() : '-',
      (s.items || []).map((it) => `${it.productName} x ${it.quantity}`).join(', '),
      `Rs. ${Number(s.totalAmount || 0).toFixed(2)}`,
    ]);

    autoTable(doc, {
      startY: 44,
      head: [['Sale #', 'Customer', 'Date', 'Items', 'Total']],
      body: rows,
      headStyles: { fillColor: [99, 102, 241], textColor: 255, fontStyle: 'bold' },
      alternateRowStyles: { fillColor: [245, 243, 255] },
      styles: { fontSize: 9, cellPadding: 4 },
      columnStyles: {
        0: { cellWidth: 20 },
        4: { halign: 'right', fontStyle: 'bold' },
      },
    });

    const dateStamp = new Date().toISOString().slice(0, 10);
    doc.save(`stockly-sales-history-${dateStamp}.pdf`);
    onNotify('success', 'Sales history PDF downloaded');
  }

  async function handleDeleteSale(id) {
    try {
      await stocklyApi.deleteSale(id);
      setConfirmDeleteSaleId(null);
      onNotify('success', `Sale #${id} deleted`);
      await loadAll();
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  async function handleClearAllSales() {
    try {
      await stocklyApi.clearSales();
      setConfirmClearAll(false);
      onNotify('success', 'Sales history cleared');
      await loadAll();
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
      <div className="card">
        <div className="section-header">
          <h2>Record Sale</h2>
          <span className="badge badge-info">Estimated Total: ₹{estimatedTotal.toFixed(2)}</span>
        </div>

        <form onSubmit={handleRecordSale} style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          <div className="field" style={{ maxWidth: 340 }}>
            <label>Customer Name</label>
            <input
              className="input"
              required
              placeholder="Acme Retail"
              value={customerName}
              onChange={(e) => setCustomerName(e.target.value)}
            />
          </div>

          {items.map((item, index) => (
            <div key={index} className="form-grid" style={{ alignItems: 'flex-end' }}>
              <div className="field">
                <label>Product</label>
                <select
                  className="select"
                  required
                  value={item.productId}
                  onChange={(e) => updateItem(index, 'productId', e.target.value)}
                >
                  <option value="">Select product</option>
                  {products.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.name} — ₹{p.price} (Stock: {p.stockQuantity})
                    </option>
                  ))}
                </select>
              </div>
              <div className="field" style={{ maxWidth: 160 }}>
                <label>Quantity</label>
                <input
                  className="input"
                  type="number"
                  min="1"
                  required
                  value={item.quantity}
                  onChange={(e) => updateItem(index, 'quantity', e.target.value)}
                />
              </div>
              <div>
                {items.length > 1 && (
                  <button
                    type="button"
                    className="btn btn-danger btn-sm"
                    onClick={() => removeLineItem(index)}
                  >
                    <Trash2 size={14} /> Remove
                  </button>
                )}
              </div>
            </div>
          ))}

          <div className="toolbar">
            <button type="button" className="btn btn-secondary" onClick={addLineItem}>
              <Plus size={15} /> Add Line Item
            </button>
            <button type="submit" className="btn btn-primary">
              Complete Sale
            </button>
          </div>
        </form>
      </div>

      <div className="card">
        <div className="section-header">
          <h2>Sales History ({sales.length})</h2>
          <div className="toolbar">
            {confirmClearAll ? (
              <>
                <button
                  type="button"
                  className="btn btn-danger-solid"
                  onClick={handleClearAllSales}
                >
                  <Check size={15} /> Confirm Clear All
                </button>
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setConfirmClearAll(false)}
                >
                  <X size={15} /> Cancel
                </button>
              </>
            ) : (
              <button
                type="button"
                className="btn btn-danger"
                disabled={sales.length === 0}
                onClick={() => setConfirmClearAll(true)}
              >
                <Trash2 size={15} /> Clear History
              </button>
            )}
            <button
              type="button"
              className="btn btn-primary"
              disabled={sales.length === 0}
              onClick={handleDownloadPdf}
            >
              <FileDown size={16} /> Download PDF
            </button>
          </div>
        </div>

        {sales.length === 0 ? (
          <div className="empty-state">No sales recorded yet.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Sale #</th>
                  <th>Customer</th>
                  <th>Date</th>
                  <th>Items</th>
                  <th>Total</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {sales.map((s) => (
                  <tr key={s.id}>
                    <td>#{s.id}</td>
                    <td><strong>{s.customerName}</strong></td>
                    <td>{s.saleDate ? new Date(s.saleDate).toLocaleString() : '—'}</td>
                    <td>
                      {s.items?.map((it, idx) => (
                        <div key={idx} style={{ fontSize: '0.83rem' }}>
                          {it.productName} × {it.quantity}
                        </div>
                      ))}
                    </td>
                    <td><strong>₹{Number(s.totalAmount).toFixed(2)}</strong></td>
                    <td>
                      <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                        {confirmDeleteSaleId === s.id ? (
                          <>
                            <button
                              type="button"
                              className="btn btn-danger-solid btn-sm"
                              onClick={() => handleDeleteSale(s.id)}
                            >
                              <Check size={13} /> Confirm
                            </button>
                            <button
                              type="button"
                              className="btn btn-secondary btn-sm"
                              onClick={() => setConfirmDeleteSaleId(null)}
                            >
                              <X size={13} />
                            </button>
                          </>
                        ) : (
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={() => setConfirmDeleteSaleId(s.id)}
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
