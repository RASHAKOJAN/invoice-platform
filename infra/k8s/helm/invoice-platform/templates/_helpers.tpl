{{/*
Common labels applied to every resource.
*/}}
{{- define "invoice-platform.labels" -}}
app.kubernetes.io/part-of: invoice-platform
app.kubernetes.io/managed-by: {{ .Release.Service }}
helm.sh/chart: {{ .Chart.Name }}-{{ .Chart.Version }}
{{- end }}

{{/*
Fully-qualified image reference for a given service entry.
Usage: {{ include "invoice-platform.image" (dict "svc" $svc "root" $) }}
*/}}
{{- define "invoice-platform.image" -}}
{{- if .root.Values.image.registry -}}
{{ .root.Values.image.registry }}/{{ .svc.image }}:{{ .root.Values.image.tag }}
{{- else -}}
{{ .svc.image }}:{{ .root.Values.image.tag }}
{{- end -}}
{{- end }}
