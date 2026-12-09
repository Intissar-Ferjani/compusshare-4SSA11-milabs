# exchange-service (CampusShare+)

Spring Boot 3.3 / Java 17 / MySQL. Port **8083**, database **exchange_db** (created automatically).

## Run
1. Start MySQL (user `root`). If root has a password: set the `DB_PASSWORD` environment variable
   (Run > Edit Configurations > Environment variables).
2. Run `ExchangeServiceApplication`.
3. Swagger UI: http://localhost:8083/swagger-ui.html
4. Eureka is optional for now: if it is not running you will see connection warnings, nothing breaks.

## Caller identity
Until the Gateway/JWT exists, the caller is the `X-User-Id` header (a UUID).

## Endpoints
| Method | Path | Notes |
| --- | --- | --- |
| POST | /api/exchanges | create (requester = X-User-Id) |
| GET | /api/exchanges?status= | list all (admin/debug) |
| GET | /api/exchanges/me | my exchanges |
| GET | /api/exchanges/{id} | participants only |
| PUT | /api/exchanges/{id} | requester, PENDING only |
| PATCH | /api/exchanges/{id}/accept | provider, PENDING -> ACCEPTED |
| PATCH | /api/exchanges/{id}/confirm | each party; both -> DONE |
| PATCH | /api/exchanges/{id}/cancel | participants, before DONE |
| DELETE | /api/exchanges/{id} | requester, PENDING or CANCELLED |
| GET / POST | /api/exchanges/{id}/messages | conversation |
| PUT / DELETE | /api/exchanges/{id}/messages/{messageId} | sender only |
| POST / GET | /api/availabilities, ?userId= | planning |
| GET / PUT / DELETE | /api/availabilities/{id} | |
| GET | /api/availabilities/check?userId=&slot= | is the user free at this slot |

Errors: 400 validation, 401 missing header, 403 not a participant, 404 not found, 409 invalid state.

## Quick test (replace the UUIDs)
```
curl -X POST localhost:8083/api/exchanges -H "Content-Type: application/json" \
  -H "X-User-Id: 11111111-1111-1111-1111-111111111111" \
  -d '{"listingId":"abc","providerId":"22222222-2222-2222-2222-222222222222","type":"HELP","urgent":false,"creditAmount":2}'

curl -X PATCH localhost:8083/api/exchanges/<id>/accept  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"
curl -X PATCH localhost:8083/api/exchanges/<id>/confirm -H "X-User-Id: 11111111-1111-1111-1111-111111111111"
curl -X PATCH localhost:8083/api/exchanges/<id>/confirm -H "X-User-Id: 22222222-2222-2222-2222-222222222222"
```

## Not included yet (next phase)
Feign calls (Catalogue, Credits, User), RabbitMQ events, WebSocket chat, Spring Security/JWT.
They are marked with `TODO` comments in `ExchangeService`.
