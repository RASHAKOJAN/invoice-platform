import { NavLink, Route, Routes } from "react-router-dom";
import { InvoiceListPage } from "./pages/InvoiceListPage";
import { NewInvoicePage } from "./pages/NewInvoicePage";
import { InvoiceDetailPage } from "./pages/InvoiceDetailPage";
import { NotificationsPage } from "./pages/NotificationsPage";

function App() {
  return (
    <div className="app-shell">
      <nav className="nav">
        <div className="brand">Invoice Platform</div>
        <NavLink to="/" end>
          Invoices
        </NavLink>
        <NavLink to="/notifications">Notifications</NavLink>
      </nav>
      <main className="content">
        <Routes>
          <Route path="/" element={<InvoiceListPage />} />
          <Route path="/invoices/new" element={<NewInvoicePage />} />
          <Route path="/invoices/:id" element={<InvoiceDetailPage />} />
          <Route path="/notifications" element={<NotificationsPage />} />
        </Routes>
      </main>
    </div>
  );
}

export default App;
