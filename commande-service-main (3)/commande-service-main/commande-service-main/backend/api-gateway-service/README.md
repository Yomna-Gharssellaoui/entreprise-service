# api-gateway-service (Keycloak)

This module adds an **API Gateway** in front of the microservices and secures it with **Keycloak**.

- API calls: validated as an **OAuth2 Resource Server (JWT)**
- Browser access: **redirects to Keycloak** (OAuth2 Login)

## Run

Because Maven is not installed globally on this machine, run it with the existing wrapper from `backend/order-invoice-service`:

```powershell
cmd /c ""%CD%\backend\order-invoice-service\mvnw.cmd" -f "%CD%\backend\api-gateway-service\pom.xml" -DskipTests spring-boot:run"
```

Gateway listens on `http://localhost:8081`.

## Configure Keycloak

- Create a Realm (example: `JobBoardKeycloack`)
- Create a client with ID `gateway` (used for browser redirect / OAuth2 Login)
  - If you set it as **Confidential**, export `KEYCLOAK_GATEWAY_CLIENT_SECRET`
  - If you set it as **Public**, you can leave `KEYCLOAK_GATEWAY_CLIENT_SECRET` empty

Keycloak base realm URL is configured in:

- `backend/api-gateway-service/src/main/resources/application.properties`
- key: `app.keycloak.issuer-uri`

Note: on some Windows setups, port `8080` is already used (e.g. Oracle Listener). In that case, run Keycloak on `8180`.

## Test

Without token (browser-style behavior):

```powershell
Invoke-WebRequest -UseBasicParsing "http://localhost:8081/api/commande/customers"
```

Should redirect (`302`) to Keycloak.

With token (Bearer / API call):

```powershell
$token = "<PASTE_ACCESS_TOKEN_HERE>"
Invoke-WebRequest -UseBasicParsing "http://localhost:8081/api/commande/customers" -Headers @{ Authorization = "Bearer $token" }
```

If your downstream services are running, you should get `200`.
