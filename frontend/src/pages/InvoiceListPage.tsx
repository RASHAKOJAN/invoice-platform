import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { invoiceApi } from "../api/client";
import { StatusBadge } from "../components/StatusBadge";
import type { Invoice } from "../types";

export function InvoiceListPage() {
  const [invoices, setInvoices] = useState<Invoice[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    invoiceApi
      .list()
      .then(setInvoices)
      .catch(() => setError("Could not reach the API gateway. Is the backend running (docker compose up)?"))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <p>Loading invoices…</p>;
  if (error) return <p className="error">{error}</p>;

  return (
    <div>
      <div className="page-header">
        <h1>Invoices</h1>
        <Link className="button" to="/invoices/new">
          + New invoice
        </Link>
      </div>

      {invoices.length === 0 ? (
        <p>No invoices yet. Create the first one.</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Number</th>
              <th>Customer</th>
              <th>Status</th>
              <th>Total</th>
              <th>Due date</th>
            </tr>
          </thead>
          <tbody>
            {invoices.map((inv) => (
              <tr key={inv.id}>
                <td>
                  <Link to={`/invoices/${inv.id}`}>{inv.invoiceNumber}</Link>
                </td>
                <td>{inv.customerName}</td>
                <td>
                  <StatusBadge status={inv.status} />
                </td>
                <td>
                  {inv.totalAmount.toFixed(2)} {inv.currency}
                </td>
                <td>{inv.dueDate}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
