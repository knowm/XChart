<!-- Please read CONTRIBUTING.md first. Pull requests missing the items below will be sent back. -->

## What this changes

<!-- One or two sentences. Link the issue: "Fixes #123". For a new feature, describe the chart you could not make before. -->

## Screenshots

<!-- Required if the change affects what a chart looks like. Render both from the same code and data. -->

| Before (`develop`) | After (this branch) |
|---|---|
| <!-- image --> | <!-- image --> |

<!-- If nothing rendered changes, delete the table and say why in one line. -->

## Tests

<!-- Which tests did you add? Which of them fail on develop? -->

## Checklist

- [ ] `mvn clean verify` passes locally
- [ ] At least one new test fails on `develop` and passes on this branch
- [ ] Before and after screenshots are attached, or the change does not affect rendering
- [ ] Tests are headless (no `XChartPanel`, `SwingWrapper` or windows)
- [ ] A runnable demo is added (`TestForIssueNNN` or `TestForPRNNN` in `xchart-demo`)
- [ ] The change works on Java 11 and adds no dependencies
- [ ] Only files related to this change are modified (no unrelated reformatting)

**If this touches tick calculation, axis layout or plot painting** (`internal/chartpart`):

- [ ] Edge cases are tested: no data, one value, equal values, negatives, very large and very small ranges
- [ ] Charts are painted at several sizes, including small ones
- [ ] Other chart types and both linear and logarithmic axes still paint
- [ ] Any loop that runs until a condition is met is covered by a test with a timeout
