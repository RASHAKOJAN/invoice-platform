import axios from "axios";
import type {
  CreateInvoiceInput,
  Invoice,
  NotificationRecord,
  Payment,
} from "../types";

// The frontend only ever talks to the API Gateway — it has no direct
// knowledge of invoice-service / payment-service / notification-service
// hostnames or ports. That routing detail lives entirely in the gateway.
const baseURL = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

const http = axios.create({ baseURL });

export const invoiceApi = {
  list: () => http.get<Invoice[]>("/api/v1/invoices").then((r) => r.data),
  get: (id: string) => http.get<Invoice>(`/api/v1/invoices/${id}`).then((r) => r.data),
  create: (input: CreateInvoiceInput) =>
    http.post<Invoice>("/api/v1/invoices", input).then((r) => r.data),
  cancel: (id: string) =>
    http.post<Invoice>(`/api/v1/invoices/${id}/cancel`).then((r) => r.data),
};

export const paymentApi = {
  listByInvoice: (invoiceId: string) =>
    http.get<Payment[]>("/api/v1/payments", { params: { invoiceId } }).then((r) => r.data),
  record: (invoiceId: string, amount: number, method: string) =>
    http.post<Payment>("/api/v1/payments", { invoiceId, amount, method }).then((r) => r.data),
};

export const notificationApi = {
  list: () => http.get<NotificationRecord[]>("/api/v1/notifications").then((r) => r.data),
};
