# Roadmap / things intentionally left out

Cut for scope, not because they're hard — listed here so it's clear what was a
deliberate choice for a small reference project versus a gap.

- **Observability stack.** Prometheus + Grafana + Loki/OpenTelemetry tracing.
  Every service already exposes `/actuator/prometheus`, so a `kube-prometheus-stack`
  Helm install would scrape them with no application changes — the next thing
  to add if this project grows.
- **Auth.** No login, no JWT validation at the gateway. Would add Spring
  Security + a JWT filter in `api-gateway`, or front the whole thing with
  Keycloak/Cognito.
- **Schema registry.** Kafka events are plain JSON right now. For a system
  with real schema evolution needs, Avro + Confluent/Apicurio Schema Registry
  would replace the hand-written event DTOs.
- **Outbox pattern.** `InvoiceService.createInvoice` saves to Postgres and
  publishes to Kafka in the same method but not in the same transaction —
  there's a small window where a crash after the DB commit loses the Kafka
  publish. The transactional outbox pattern (write the event to an `outbox`
  table in the same transaction, have a separate poller/Debezium publish it)
  closes that gap. Left out here to keep the code readable for a demo.
- **Saga / compensating transactions.** Not needed at this scale (payments
  can't currently "fail" a completed invoice), but would matter if the domain
  grew (e.g. refunds, partial payments, disputes).
