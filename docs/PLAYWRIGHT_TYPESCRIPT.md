# Playwright + TypeScript quality layer

This repository retains its Java/Selenium/Cucumber/RestAssured/Karate suite and adds an independent TypeScript Playwright layer.

## Coverage

- API: login response contract (customer identity and numeric ID).
- API: customer-account ownership and response shape.
- UI + API journey: sign in through the browser, retrieve the same customer's accounts through REST, and compare account IDs.
- Diagnostics: HTML report, JUnit XML, trace, screenshot and video on failure.
- Test isolation metadata: each scenario generates a unique run correlation ID. The demo account itself is shared and read-only; the ID does not create a new bank customer.

## Run locally

Prerequisites: Node.js 22+, npm, and a running ParaBank instance.

```bash
docker compose up -d
npm install
npx playwright install chromium
PARABANK_BASE_URL=http://127.0.0.1:8080/parabank npm test
```

To use a different environment, set `PARABANK_BASE_URL`, `PARABANK_USERNAME`, and `PARABANK_PASSWORD`. Do not commit real credentials.

## CI

`.github/workflows/playwright.yml` starts the ParaBank container, installs Chromium, runs API and UI tests, and uploads diagnostics even when tests fail.

## Boundaries and follow-up

- The test target is the public ParaBank demo application, not a real Barclays system.
- The demo credentials are shared. Tests are read-only; parallel account mutations are intentionally avoided.
- The correlation ID is diagnostic metadata, not server-side tracing unless the target application records the header.
- Contract tests currently assert the fields this suite consumes; they are not a full OpenAPI/schema validation.
- Accessibility, performance/volume, cross-browser and mortgage-specific journeys remain future extensions.
