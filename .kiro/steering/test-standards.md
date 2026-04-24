---
inclusion: always
---

# Test Standards

These rules govern how automated tests are written, reported, and validated in this project. Follow them for all test-related code generation and modifications.

## Test process

Follow a test-first approach

## Allure Test Reporting

All automated tests (unit, integration, E2E, and property-based) MUST use **Allure Report** for test reporting.

### Setup Requirements

- Configure the active test framework (e.g. Vitest, Jest, Playwright, Cypress) with the corresponding Allure adapter/reporter.
- Allure result artifacts MUST be written to the `allure-results/` directory.
- Both `allure-results/` and `allure-report/` MUST be listed in `.gitignore`.

### Allure Annotations

Apply Allure metadata to tests where it adds clarity:

- `@allure.suite` / `@allure.parentSuite` — group tests by area or module.
- `@allure.story` / `@allure.feature` — map tests to user stories or features.
- `@allure.severity` — classify as `critical`, `normal`, or `minor`.
- Use `allure.step()` to break complex test flows into readable steps in the report.

## Architecture Tests (ArchUnit)

ArchUnit tests enforce architectural constraints and are defined exclusively by the user.

- **NEVER** modify, delete, or skip ArchUnit tests.
- **NEVER** ignore ArchUnit test failures.
- A task is only considered complete when **all** ArchUnit tests pass.
- If an ArchUnit test fails due to a code change, fix the production code to comply — do not alter the test.
