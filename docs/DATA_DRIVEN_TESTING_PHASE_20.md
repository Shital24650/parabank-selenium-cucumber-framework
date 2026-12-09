# Phase 20 — Advanced data-driven testing

## Purpose

Extend the existing TestNG data-driven checks with an external CSV dataset. Each CSV row is loaded by a TestNG @DataProvider and executed as an independent invocation.

## Dataset

Resource: `src/test/resources/data/phase-20-api-response-cases.csv`

Coverage includes login statuses 200, 400, 401, 403, 404, 429, 500 and 503; empty, single, multiple, mixed-length, large and duplicate account IDs; and stable case IDs in assertion messages. The provider validates the header, resource availability and non-empty dataset groups.

## Defensive edge case

A null account ID list is treated as empty by ApiResponseParser.accountIds. A dedicated regression test verifies this behavior.

## Run

`mvn -B test -Dtest=unit.CsvDrivenApiResponseParserTest`

Run both data-driven classes:

`mvn -B test -Dtest=unit.DataDrivenApiResponseParserTest,unit.CsvDrivenApiResponseParserTest`

## Test design and limitations

TestNG DataProvider creates independent parameterized invocations. Mockito supplies deterministic responses; tests use no browser or external network. Account IDs are compared in order and duplicates are preserved. This validates the local response parser against synthetic fixtures; it does not validate live ParaBank behavior or production banking APIs. The CSV uses semicolons inside list-valued cells and is intentionally not a general-purpose quoted CSV parser.
