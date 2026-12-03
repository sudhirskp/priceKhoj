# PriceKhoj

PriceKhoj is a full-stack Indian price-comparison foundation. The current vertical slice is intentionally honest about provider access: development mode uses a clearly marked fixture catalog, while marketplace entries without authorized feeds are external-search-only.

## Run locally

### Backend

```powershell
Set-Location backend
mvn spring-boot:run
```

The API runs at `http://localhost:8080`; Swagger is available at `/swagger-ui.html`.

### Frontend

```powershell
Set-Location frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

### PostgreSQL

```powershell
docker compose up postgres
```

Set `SPRING_PROFILES_ACTIVE=prod`, `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` for a PostgreSQL-backed run. The default `dev` profile uses an in-memory H2 database and development fixtures.

## Implemented

- Real React-to-Spring REST API communication.
- Product search with Hindi synonym normalization (`sarso ka tel`, `सरसों का तेल`).
- Quantity normalization and unit prices for weight, volume, and count.
- Offer comparison, sorting, freshness labels, known fees, and external-search links.
- Watchlist and price-alert API actions.
- Shopping-list and basket-comparison API foundations.
- Provider capability/status endpoint.
- Flyway schema for the product, offer, observation, list, alert, and provider domains.
- Responsive comparison UI with demo-data disclosure, stale-data states, theme toggle, and location switcher.

## Provider status

No commercial credentials or partner approvals are present in this workspace. Amazon India, Flipkart, Blinkit, Zepto, Swiggy Instamart, Myntra, AJIO, JioMart, and BigBasket therefore remain external-search-only or approval-required. No live prices, inventory, delivery promises, coupons, or historical observations are claimed. A real production deployment should add only documented, authorized provider adapters behind the common service boundary.

The provider registry is available at `/api/v1/providers` and reports the distinction between demo, external search, and unavailable integrations.

## Production configuration

Copy `.env.example` and set `CORS_ALLOWED_ORIGINS` to the deployed frontend origin. The frontend supports `VITE_PUBLIC_SITE_URL`, `VITE_ADSENSE_PUBLISHER_ID`, and `VITE_ADSENSE_ENABLED`; advertising remains disabled unless an approved publisher ID and explicit `true` flag are supplied. Never put provider credentials in frontend variables.

The public information pages are available at `/about/`, `/contact/`, `/privacy/`, `/terms/`, `/affiliate-disclosure/`, and `/disclaimer/`. Review and customize the operator contact and retention language before public launch.

See [docs/audit.md](docs/audit.md) for the architecture audit, security gaps, verified functionality, and remaining launch prerequisites.

## Verification

`mvn test` passes 3 focused backend tests covering Hindi normalization, unit-price conversion, and mustard-oil search. `npm run build` passes for the frontend. The local development backend and frontend have also been smoke-tested through the search, suggestions, provider registry, and public policy page endpoints.
