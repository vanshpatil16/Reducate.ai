# API Documentation

OpenAPI JSON is available at `http://localhost:8080/v3/api-docs`, and Swagger UI at `http://localhost:8080/swagger-ui/index.html`.

## Upload
`POST /api/documents/upload` with multipart field `file`.

## List/status/delete
- `GET /api/documents`
- `GET /api/documents/{id}`
- `DELETE /api/documents/{id}`
- `GET /api/documents/{id}/file`

## Chat
`POST /api/chat/ask`

```json
{"documentId":"uuid","sessionId":"uuid-or-null","question":"What is explained on page 24?"}
```

## Evaluation
- `POST /api/evaluation/run`
- `GET /api/evaluation/results`
- `GET /api/evaluation/compare`
- `GET /api/evaluation/failures`
- `GET /api/evaluation/metrics`
- `GET /api/evaluation/history`

## Analytics
- `GET /api/analytics/dashboard`
- `GET /api/universities`
- `GET /api/configuration`
