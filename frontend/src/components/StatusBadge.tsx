import type { InvoiceStatus } from "../types";

const COLORS: Record<InvoiceStatus, string> = {
  DRAFT: "#6b7280",
  SENT: "#2563eb",
  PAID: "#16a34a",
  OVERDUE: "#dc2626",
  CANCELLED: "#9ca3af",
};

export function StatusBadge({ status }: { status: InvoiceStatus }) {
  return (
    <span
      style={{
        backgroundColor: COLORS[status],
        color: "white",
        borderRadius: "999px",
        padding: "2px 10px",
        fontSize: "0.75rem",
        fontWeight: 600,
        letterSpacing: "0.02em",
      }}
    >
      {status}
    </span>
  );
}
