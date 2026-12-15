import { expect, test } from "@playwright/test";
import { testRunId, testUser } from "../support/test-data";

test.describe("ParaBank REST API", () => {
  test("login returns a customer identity with a numeric id", async ({ request, baseURL }) => {
    const runId = testRunId();
    const response = await request.get(
      `${baseURL}/services/bank/login/${encodeURIComponent(testUser.username)}/${encodeURIComponent(testUser.password)}`,
      { headers: { Accept: "application/json", "X-Test-Run-Id": runId } }
    );

    expect(response.status(), "login endpoint should return HTTP 200").toBe(200);
    const customer = await response.json();

    expect(customer).toEqual(expect.objectContaining({
      id: expect.any(Number),
      firstName: expect.any(String),
      lastName: expect.any(String)
    }));
  });

  test("customer accounts belong to the authenticated customer", async ({ request, baseURL }) => {
    const login = await request.get(
      `${baseURL}/services/bank/login/${encodeURIComponent(testUser.username)}/${encodeURIComponent(testUser.password)}`,
      { headers: { Accept: "application/json", "X-Test-Run-Id": testRunId() } }
    );
    expect(login.status()).toBe(200);
    const customer = await login.json();

    const accountsResponse = await request.get(
      `${baseURL}/services/bank/customers/${customer.id}/accounts`,
      { headers: { Accept: "application/json", "X-Test-Run-Id": testRunId() } }
    );

    expect(accountsResponse.status()).toBe(200);
    const accounts = await accountsResponse.json();
    expect(Array.isArray(accounts)).toBe(true);
    expect(accounts.length).toBeGreaterThan(0);
    for (const account of accounts) {
      expect(account).toEqual(expect.objectContaining({
        id: expect.any(Number),
        customerId: customer.id
      }));
    }
  });
});
