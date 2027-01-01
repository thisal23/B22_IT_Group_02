## Summary
What this PR adds and why (2-3 lines).

## Test cases covered
| Sheet ID | Layer | Tool | Result |
|---|---|---|---|
| M0X-API-01 | API | Cucumber + RestAssured | Pass |

## How to run
1. Start the app (Deployment Guide). Base URL is in config.properties.
2. `mvn test -Dcucumber.filter.tags="@m0X"`
3. Open the Cucumber report in target/, or run `mvn allure:serve` for the Allure report.

## Results
| Total | Passed | Failed (known bug) | Failed (new) |
|---|---|---|---|
| | | | |

## Known failures
| Test | Bug / Issue | Severity / Priority | Why it fails |
|---|---|---|---|
| | Refs # | | |

## Checklist (Week 11 reviewer list)
- [ ] Scenario names match the sheet, every scenario tagged with its ID
- [ ] No hard-coded URLs, passwords or sleeps
- [ ] No assertions inside page objects
- [ ] Own test data only, nothing else deleted
- [ ] Suite run locally, results above
- [ ] No "Co-authored-by" lines from AI tools in the commits
