import { useEffect, useState } from "react";
import type { FormEvent } from "react";
import { useParams } from "react-router-dom";
import { invoiceApi, paymentApi } from "../api/client";
import { StatusBadge } from "../components/StatusBadge";
import type { Invoice, Payment } from "../types";

export function InvoiceDetailPage() {
  const { id } = useParams<{ id: string }>();
  const [invoice, setInvoice] = useState<Invoice | null>(null);
  const [payments, setPayments] = useState<Payment[]>([]);
  const [amount, setAmount] = useState("");
  const [method, setMethod] = useState("CARD");
  const [error, setError] = useState<string | null>(null);
  const [recording, setRecording] = useState(false);

  const load = () => {
    if (!id) return;
    invoiceApi.get(id).then(setInvoice);
    paymentApi.listByInvoice(id).then(setPayments);
  };

  useEffect(load, [id]);

  const handleRecordPayment = async (e: FormEvent) => {
    e.preventDefault();
    if (!id) return;
    setRecording(true);
    setError(null);
    try {
      await paymentApi.record(id, Number(amount), method);
      setAmount("");
      // Payment triggers PaymentReceivedEvent -> invoice-service updates status
      // asynchronously, so poll once after a short delay to reflect the change.
      load();
      setTimeout(load, 1500);
    } catch {
      setError(
        "Could not record payment yet — payment-service may not have consumed the InvoiceCreatedEvent for this invoice. Try again in a moment."
      );
    } finally {
      setRecording(false);
    }
  };

  if (!invoice) return <p>Loading…</p>;

  return (
    <div>
      <div className="page-header">
        <h1>{invoice.invoiceNumber}</h1>
        <StatusBadge status={invoice.status} />
      </div>

      <p>
        Billed to <strong>{invoice.customerName}</strong> ({invoice.customerEmail})
      </p>
      <p>Due {invoice.dueDate}</p>

      <table className="table">
        <thead>
          <tr>
            <th>Description</th>
            <th>Qty</th>
            <th>Unit price</th>
            <th>Line total</th>
          </tr>
        </thead>
        <tbody>
          {invoice.lineItems.map((li, i) => (
            <tr key={i}>
              <td>{li.description}</td>
              <td>{li.quantity}</td>
              <td>{li.unitPrice.toFixed(2)}</td>
              <td>{li.lineTotal.toFixed(2)}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <p className="total">
        Total: {invoice.totalAmount.toFixed(2)} {invoice.currency}
      </p>

      <h3>Payments</h3>
      {payments.length === 0 ? (
        <p>No payments recorded yet.</p>
      ) : (
        <ul>
          {payments.map((p) => (
            <li key={p.id}>
              {p.amount.toFixed(2)} via {p.method} at {new Date(p.paidAt).toLocaleString()}
            </li>
          ))}
        </ul>
      )}

      {invoice.status !== "PAID" && invoice.status !== "CANCELLED" && (
        <form onSubmit={handleRecordPayment} className="form">
          <h4>Record a payment</h4>
          <label>
            Amount
            <input
              type="number"
              min={0.01}
              step="0.01"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              required
            />
          </label>
          <label>
            Method
            <select value={method} onChange={(e) => setMethod(e.target.value)}>
              <option value="CARD">Card</option>
              <option value="BANK_TRANSFER">Bank transfer</option>
              <option value="CASH">Cash</option>
            </select>
          </label>
          {error && <p className="error">{error}</p>}
          <button className="button" type="submit" disabled={recording}>
            {recording ? "Recording…" : "Record payment"}
          </button>
        </form>
      )}
    </div>
  );
}
