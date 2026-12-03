# PriceKhoj Production Audit

## Architecture

- Frontend: React 19, TypeScript, Vite, Lucide icons, CSS design system.
- Backend: Java 21-compatible Spring Boot 3.4, REST controllers, Spring Security, Actuator, Flyway, Spring Data JPA dependency.
- Development database: in-memory H2 with PostgreSQL compatibility mode.
- Production database: PostgreSQL through `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD`.
- Deployment: Dockerfiles and Docker Compose for PostgreSQL, backend, and frontend.

## Working functionality

- Search and autocomplete through real frontend-to-backend requests.
- English and Hindi mustard-oil synonym normalization.
- Demonstration catalog search, offer sorting, unit-price calculations, freshness labels, watchlist and alert request flows.
- Provider status endpoint and external-search links.
- Frontend production build and focused backend tests.

## Simulated or unavailable data

- Product catalog and all prices in `ProductService` are development fixtures, not marketplace responses.
- Stock, delivery estimates, and historical timestamps in demo offers are simulated.
- Amazon India, Flipkart, Blinkit, Zepto, Swiggy Instamart, Myntra, AJIO, JioMart, and BigBasket have no configured authorized API credentials or partner feeds.
- No provider is currently live. Production mode disables the demo flag, but provider adapters still need to be implemented and configured before public price claims.

## Security and production gaps

- Existing security configuration permits every request and disables CSRF globally.
- CORS was fixed to localhost origins.
- Watchlists, alerts, and lists are in-memory controller maps rather than authenticated persistent user data.
- No authentication, authorization, rate limiting, consent management, email delivery, or click tracking is implemented.
- Production secrets are environment-based, but deployment secret management remains an operator responsibility.

## Implemented in this audit pass

- Environment-driven frontend origin and backend CORS allow-list.
- Security response headers and explicit public API policy.
- Expanded provider registry with honest capability states for all requested marketplaces.
- SEO metadata, robots, sitemap, public policy page content, and configurable AdSense placeholder settings.

## Remaining manual prerequisites

1. Apply for and receive approval for each provider's official affiliate/API/partner program.
2. Implement and test each adapter against documented provider contracts using server-side credentials.
3. Add a real authentication provider and persist private resources in PostgreSQL.
4. Configure HTTPS, domain, monitoring, backups, email delivery, consent tooling, and production secret storage.
5. Obtain Google AdSense approval before enabling advertisements. No ads are enabled by default.
