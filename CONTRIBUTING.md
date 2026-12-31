# Contributing to XChart

Thanks for wanting to improve XChart. This page says what a pull request needs before it can be reviewed and merged. A pull request that is missing these will be sent back with a link to this page.

## Before you start

- **Bug fixes:** link the issue you are fixing. If there isn't one, describe how to reproduce the bug in the pull request.
- **New features:** open an issue first and describe the chart you are trying to make and why you can't make it today. A feature needs a concrete use case. Features that add API without one are usually declined.
- **Keep it small.** One fix or one feature per pull request. Don't mix in refactoring, formatting or unrelated changes.

## What every pull request needs

### 1. Screenshots, if the change affects what a chart looks like

Include two images rendered from the same code and data:

- **before** — the chart on the current `develop` branch, showing the problem
- **after** — the same chart on your branch

For a new feature, show a chart with the feature off and with it on. If your change doesn't alter any rendered output (build changes, documentation, a fix for an exception), say so in one line instead.

Both images should come from the demo class described in [section 4](#4-a-runnable-demo), so a reviewer can reproduce them. You can render a chart to a PNG without opening a window:

```java
BitmapEncoder.saveBitmap(chart, "./after", BitmapFormat.PNG);
```

### 2. Tests

- Add at least one test that fails on `develop` and passes on your branch.
- Tests use JUnit 5 and AssertJ and live in `xchart/src/test/java`, mirroring the package of the code they test.
- CI is headless. Never create an `XChartPanel`, `SwingWrapper` or any window in a test. Paint to a `BufferedImage` instead:

  ```java
  BufferedImage image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_ARGB);
  Graphics2D g = image.createGraphics();
  chart.paint(g, 800, 600);
  g.dispose();
  ```

### 3. Extra tests for core rendering code

Some code runs for every chart, so a mistake there breaks everyone. This covers everything under `org.knowm.xchart.internal.chartpart` that calculates ticks, lays out axes or paints plot content (`AxisTickCalculator_*`, `Axis*`, `Plot_*`, `PlotContent_*`), plus `Chart`, `Styler`, `Series` and `Utils`.

If you change any of it, your tests must also cover:

- **Edge cases:** no data, a single value, all values equal, negative values, zero, very large and very small ranges, `NaN` where the series allows it.
- **Small and large charts:** paint at several sizes, including small ones (for example 200 × 150). Tick and layout bugs often only appear when space is tight.
- **Other chart types:** paint at least two chart types other than the one you are targeting, and both linear and logarithmic axes where they apply.
- **Loops must finish:** if you add or change a loop that runs until a condition is met, wrap a test that exercises it in `assertTimeoutPreemptively` so that a hang fails the build instead of blocking it.

### 4. A runnable demo

Add a small class to `xchart-demo` that draws the chart showing the flaw (or the new feature). The same class produces both screenshots: run it on `develop` for the "before" image and on your branch for the "after" image.

| Change | Folder | Class name |
|---|---|---|
| Fixes a numbered issue | [`xchart-demo/src/main/java/org/knowm/xchart/standalone/issues/`](xchart-demo/src/main/java/org/knowm/xchart/standalone/issues) | `TestForIssue123` (the issue number) |
| Feature with no issue | [`xchart-demo/src/main/java/org/knowm/xchart/standalone/prs/`](xchart-demo/src/main/java/org/knowm/xchart/standalone/prs) | `TestForPR123` (the pull request number) |

There are over a hundred examples in the `issues` folder to copy from. The class needs a `main` method that displays the chart and a `public static getChart()` method that builds and returns it without opening a window:

```java
package org.knowm.xchart.standalone.issues;

public class TestForIssue123 {

  public static void main(String[] args) {
    new SwingWrapper<>(getChart()).displayChart();
  }

  /** Builds the chart that shows the problem. No window is opened here. */
  public static XYChart getChart() {
    XYChart chart = new XYChartBuilder().width(800).height(600).title("Issue 123").build();
    chart.addSeries("a", new double[] {1, 2, 3}, new double[] {1, 2, 3});
    return chart;
  }
}
```

To run it (the demo module uses the installed `xchart` jar, so install that first):

```sh
mvn install -pl xchart -DskipTests
mvn exec:java -Djava.awt.headless=false -pl xchart-demo -Dexec.mainClass=org.knowm.xchart.standalone.issues.TestForIssue123
```

## Design rules

- **Java 11.** Don't use newer language features or APIs, and don't add dependencies that need a newer JDK.
- **Be general.** An option that makes sense for the X axis should work for the Y axis too, and for every chart type that has that axis. Options that only work in one place are usually declined.
- **Clear, distinct names.** A new method name should not be easy to confuse with an existing one.
- **Fluent setters.** Styler setters return the styler so calls can be chained.
- **Deprecate, don't delete.** If you replace public API, keep the old method, mark it `@Deprecated` and point to the replacement.
- **No new dependencies** in the `xchart` module without discussing it in an issue first.

## Code style

The project uses [google-java-format](https://github.com/google/google-java-format). Format the files you changed, and only those. Please don't reformat files you didn't otherwise touch; it makes the diff hard to review and causes conflicts with other pull requests.

## Building

```sh
mvn clean verify
```

This is what CI runs. It must pass before your pull request is reviewed. Pull requests from forks need a maintainer to start the CI run, so the checks may not appear straight away.

## AI-assisted contributions

You are welcome to use AI tools. You are still responsible for the result: run the code, look at the charts it produces, and make sure the description matches what the change does. The screenshots and tests above are required either way.
