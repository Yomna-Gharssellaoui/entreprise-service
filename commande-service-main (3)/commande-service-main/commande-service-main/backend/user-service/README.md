# user-service (NestJS)

Service users/auth pour Mini ERP.

## Config (env)

- `USER_DB_HOST` (default: `localhost`)
- `USER_DB_PORT` (default: `3306`)
- `USER_DB_USER` (default: `root`)
- `USER_DB_PASSWORD` (default: empty)
- `USER_DB_NAME` (default: `mini_erp_user`)
- `ORDER_DB_NAME` (default: `mini_erp`) — utilisé pour créer un `customer` à l'inscription client
- `JWT_SECRET` (default: `0123456789abcdef0123456789abcdef`)
- `PORT` (default: `3000`)

## Démarrer

```bash
npm install
npm run db:init
npm run start:dev
```

La commande `start` / `start:dev` exécute aussi automatiquement `scripts/ensure-db.js` (via `prestart*`).

Endpoints:
- `POST /auth/register`
- `POST /auth/login`
- `GET/POST/PATCH/DELETE /users`
