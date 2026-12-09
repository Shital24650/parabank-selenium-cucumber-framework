# Data-driven testing with TestNG

## Purpose

`DataDrivenApiResponseParserTest` demonstrates reusable API parser checks with TestNG `@DataProvider`. Each row is executed as an individual test invocation, so a failure identifies the input dataset that caused it.

The tests use Mockito response objects. They do not start a browser, call the public ParaBank site, or depend on shared customer data.

## Dataset 1: login response status

The `loginStatuses` provider supplies six cases:

| HTTP status | Mock customer ID | Expected parser result |
|---:|---:|---:|
| 200 | 12212 | 12212 |
| 400 | 0 | 0 |
| 401 | 0 | 0 |
| 403 | 0 | 0 |
| 500 | 0 | 0 |
| 503 | 0 | 0 |

The test also verifies that JSON is parsed only for HTTP 200. For non-success statuses, `ApiResponseParser.customerId` must return zero without reading the response body.

## Dataset 2: account ID response sizes

The `accountIdLists` provider covers:
- An empty account list.
- One account ID.
- Two account IDs.
- Four account IDs with different digit lengths.

Each integer ID must be converted to its string representation in the same order.

## Run the tests

Run only this data-driven test class:

```bash
mvn -B test -Dtest=unit.DataDrivenApiResponseParserTest
```

Run the full browser-free unit and lifecycle group used by CI:

```bash
mvn -B test -Dtest="unit.*Test,utils.*Test"
```

## Scope and limitations

These are deterministic unit/component tests of the framework's response parser, not tests of the live ParaBank server. The datasets validate parser behavior for the listed statuses and response shapes; they do not establish the correctness or availability of the external banking service.
