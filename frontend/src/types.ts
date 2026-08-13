export type InvoiceStatus = "DRAFT" | "SENT" | "PAID" | "OVERDUE" | "CANCELLED";

export interface LineItem {
  description: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
}

export interface Invoice {
  id: string;
  invoiceNumber: string;
  customerName: string;
  customerEmail: string;
  status: InvoiceStatus;
  currency: string;
  totalAmount: number;
  dueDate: string;
  createdAt: string;
  updatedAt: string;
  lineItems: LineItem[];
}

export interface LineItemInput {
  description: string;
  quantity: number;
  unitPrice: number;
}

export interface CreateInvoiceInput {
  customerName: string;
  customerEmail: string;
  currency: string;
  dueDate: string;
  lineItems: LineItemInput[];
}

export interface Payment {
  id: string;
  invoiceId: string;
  invoiceNumber: string;
  amount: number;
  method: string;
  paidAt: string;
}

export interface NotificationRecord {
  id: string;
  recipient: string;
  channel: string;
  eventType: string;
  subject: string;
  body: string;
  relatedInvoice: string | null;
  sentAt: string;
}
