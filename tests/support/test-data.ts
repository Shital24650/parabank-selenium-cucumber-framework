import { randomUUID } from "node:crypto";

/**
 * Credentials are configurable for a private test environment.
 * The public ParaBank demo defaults are read-only test credentials.
 * Never print passwords or include them in test titles/reports.
 */
export const testUser = {
  username: process.env.PARABANK_USERNAME ?? "john",
  password: process.env.PARABANK_PASSWORD ?? "demo"
};

export function testRunId(): string {
  return `pw-${randomUUID()}`;
}
