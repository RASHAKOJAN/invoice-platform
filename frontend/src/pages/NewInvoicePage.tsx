import { useState } from "react";
import type { FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { invoiceApi } from "../api/client";
import type { LineItemInput } from "../types";

const emptyLineItem = (): LineItemInput => ({ description: "", quantity: 1, unitPrice: 0 });

export function NewInvoicePage() {
  const navigate = useNavigate();
  const [customerName, setCustomerName] = useState("");
  const [customerEmail, setCustomerEmail] = useState("");
  const [currency, setCurrency] = useState("USD");
  const [dueDate, setDueDate] = useState("");
  const [lineItems, setLineItems] = useState<LineItemInput[]>([emptyLineItem()]);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const updateLineItem = (index: number, patch: Partial<LineItemInput>) => {
    setLineItems((items) => items.map((item, i) => (i === index ? { ...item, ...patch } : item)));
  };

  const total = lineItems.reduce((sum, li) => sum + li.quantity * li.unitPrice, 0);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    try {
      const invoice = await invoiceApi.create({
        customerName,
        customerEmail,
        currency,
        dueDate,
        lineItems,
      });
      navigate(`/invoices/${invoice.id}`);
    } catch {
      setError("Failed to create invoice. Check that all fields are valid and the backend is reachable.");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      <h1>New invoice</h1>
      <form onSubmit={handleSubmit} className="form">
        <label>
          Customer name
          <input value={customerName} onChange={(e) => setCustomerName(e.target.value)} required />
        </label>
        <label>
          Customer email
          <input
            type="email"
            value={customerEmail}
            onChange={(e) => setCustomerEmail(e.target.value)}
            required
          />
        </label>
        <label>
          Currency
          <input value={currency} onChange={(e) => setCurrency(e.target.value.toUpperCase())} maxLength={3} required />
        </label>
        <label>
          Due date
          <input type="date" value={dueDate} onChange={(e) => setDueDate(e.target.value)} required />
        </label>

        <h3>Line items</h3>
        {lineItems.map((item, index) => (
          <div className="line-item-row" key={index}>
            <input
              placeholder="Description"
              value={item.description}
              onChange={(e) => updateLineItem(index, { description: e.target.value })}
              required
            />
            <input
              type="number"
              min={0.01}
              step="0.01"
              placeholder="Qty"
              value={item.quantity}
              onChange={(e) => updateLineItem(index, { quantity: Number(e.target.value) })}
              required
            />
            <input
              type="number"
              min={0}
              step="0.01"
              placeholder="Unit price"
              value={item.unitPrice}
              onChange={(e) => updateLineItem(index, { unitPrice: Number(e.target.value) })}
              required
            />
            <span>{(item.quantity * item.unitPrice).toFixed(2)}</span>
          </div>
        ))}
        <button type="button" className="button-secondary" onClick={() => setLineItems((li) => [...li, emptyLineItem()])}>
          + Add line item
        </button>

        <p className="total">Total: {total.toFixed(2)} {currency}</p>

        {error && <p className="error">{error}</p>}

        <button className="button" type="submit" disabled={submitting}>
          {submitting ? "Creating…" : "Create invoice"}
        </button>
      </form>
    </div>
  );
}
