import { expect, test } from "@playwright/test";
import { testRunId, testUser } from "../support/test-data";

test("customer can sign in and view accounts that match the REST API", async ({ page, request, baseURL }) => {
  const runId = testRunId();

  const apiLogin = await request.get(
    `${baseURL}/services/bank/login/${encodeURIComponent(testUser.username)}/${encodeURIComponent(testUser.password)}`,
    { headers: { Accept: "application/json", "X-Test-Run-Id": runId } }
  );
  expect(apiLogin.status()).toBe(200);
  const customer = await apiLogin.json();

  await page.goto(`${baseURL.replace(/\/$/, "")}/index.htm`);
  await page.locator('input[name="username"]').fill(testUser.username);
  await page.locator('input[name="password"]').fill(testUser.password);
  await page.locator('input[value="Log In"]').click();

  await expect(page.getByRole("heading", { name: "Accounts Overview" })).toBeVisible();
  const accountLinks = page.locator("#accountTable tbody tr td:first-child a");
  await expect(accountLinks.first()).toBeVisible();

  const uiAccountIds = (await accountLinks.allTextContents()).map(value => value.trim()).filter(Boolean);
  const apiAccountsResponse = await request.get(
    `${baseURL}/services/bank/customers/${customer.id}/accounts`,
    { headers: { Accept: "application/json", "X-Test-Run-Id": runId } }
  );
  expect(apiAccountsResponse.status()).toBe(200);
  const apiAccounts = await apiAccountsResponse.json();
  const apiAccountIds = apiAccounts.map((account: { id: number }) => String(account.id));

  expect([...uiAccountIds].sort()).toEqual([...apiAccountIds].sort());
});
