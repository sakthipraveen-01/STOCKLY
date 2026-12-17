import { useState } from 'react';
import {
  ArrowLeftRight,
  LayoutDashboard,
  LogIn,
  LogOut,
  Package,
  ShoppingCart,
  Sparkles,
  Tags,
} from 'lucide-react';
import AuthView from './components/AuthView';
import CategoriesSuppliersView from './components/CategoriesSuppliersView';
import DashboardView from './components/DashboardView';
import InventoryView from './components/InventoryView';
import ProductsView from './components/ProductsView';
import SalesView from './components/SalesView';

const NAV_ITEMS = [
  { id: 'dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { id: 'products', label: 'Products', icon: Package },
  { id: 'catalog', label: 'Categories & Suppliers', icon: Tags },
  { id: 'inventory', label: 'Inventory', icon: ArrowLeftRight },
  { id: 'sales', label: 'Sales', icon: ShoppingCart },
];

export default function App() {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('stockly_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [showAuth, setShowAuth] = useState(false);
  const [activeTab, setActiveTab] = useState('dashboard');
  const [notice, setNotice] = useState(null);

  function notify(type, text) {
    setNotice({ type, text });
  }

  function handleAuthenticated(authResponse) {
    localStorage.setItem('stockly_user', JSON.stringify(authResponse));
    setUser(authResponse);
    setShowAuth(false);
    notify('success', authResponse.message || 'Signed in');
  }

  function handleLogout() {
    localStorage.removeItem('stockly_user');
    setUser(null);
    setShowAuth(true);
  }

  if (showAuth) {
    return (
      <AuthView
        onAuthenticated={handleAuthenticated}
        onSkip={() => setShowAuth(false)}
      />
    );
  }

  const currentNav = NAV_ITEMS.find((n) => n.id === activeTab);

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-icon">
            <Package size={19} />
          </div>
          <span>Stockly</span>
        </div>

        <nav className="nav-list">
          {NAV_ITEMS.map((item) => {
            const Icon = item.icon;
            return (
              <button
                key={item.id}
                className={`nav-item ${activeTab === item.id ? 'active' : ''}`}
                onClick={() => {
                  setActiveTab(item.id);
                  setNotice(null);
                }}
              >
                <Icon size={17} />
                <span>{item.label}</span>
              </button>
            );
          })}
        </nav>

        <div className="sidebar-footer">
          {user ? (
            <>
              <div className="user-pill">
                <div className="user-avatar">
                  {(user.fullName || 'S').charAt(0).toUpperCase()}
                </div>
                <div style={{ minWidth: 0 }}>
                  <strong>{user.fullName}</strong>
                  <span>{user.email}</span>
                </div>
              </div>
              <button className="nav-item" onClick={handleLogout}>
                <LogOut size={16} />
                <span>Sign Out</span>
              </button>
            </>
          ) : (
            <button className="nav-item" onClick={() => setShowAuth(true)}>
              <LogIn size={16} />
              <span>Sign In / Register</span>
            </button>
          )}
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <h1 className="topbar-title">{currentNav?.label}</h1>
          </div>
          <div className="topbar-accent-pill">
            <Sparkles size={14} />
            <span>{user ? `Welcome, ${user.fullName}` : 'Stockly Workspace'}</span>
          </div>
        </header>

        <main className="content">
          {notice && (
            <div className={`alert ${notice.type === 'error' ? 'alert-error' : 'alert-success'}`}>
              <span>{notice.text}</span>
              <button
                className="btn btn-secondary btn-sm"
                onClick={() => setNotice(null)}
              >
                Dismiss
              </button>
            </div>
          )}

          {activeTab === 'dashboard' && <DashboardView onNotify={notify} />}
          {activeTab === 'products' && <ProductsView onNotify={notify} />}
          {activeTab === 'catalog' && <CategoriesSuppliersView onNotify={notify} />}
          {activeTab === 'inventory' && <InventoryView onNotify={notify} />}
          {activeTab === 'sales' && <SalesView onNotify={notify} />}
        </main>
      </div>
    </div>
  );
}
