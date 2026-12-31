package org.knowm.xchart.internal.chartpart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.knowm.xchart.BubbleChart;
import org.knowm.xchart.BubbleChartBuilder;
import org.knowm.xchart.OHLCChart;
import org.knowm.xchart.OHLCChartBuilder;
import org.knowm.xchart.OHLCSeries.OHLCSeriesRenderStyle;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;

// On a logarithmic X-Axis the tooltip and cursor labels must show the data value, as the axis tick
// labels do, and not its base-10 logarithm.
//
// Exercises the interaction data directly (no XChartPanel / Swing display) so it runs headless on
// CI.
class LogarithmicXAxisLabelTest {

  private static final double[] X = {1, 20, 300};
  private static final double[] Y = {4, 5, 6};
  private static final String[] LABELS = {"1", "20", "300"};

  @Test
  void xyChartToolTipsShowTheDataValue() {

    XYChart chart = xyChart(X);

    assertThat(toolTipXValues(chart)).containsExactly(LABELS);
  }

  @Test
  void xyChartCursorShowsTheDataValue() {

    XYChart chart = xyChart(X);

    assertThat(cursorXValues(chart)).containsExactly(LABELS);
  }

  @Test
  void xyChartCustomCursorFormatterReceivesTheDataValue() {

    XYChart chart = xyChart(X);
    chart.getStyler().setCustomCursorXDataFormattingFunction(x -> "x=" + x);

    assertThat(cursorXValues(chart)).containsExactly("x=1.0", "x=20.0", "x=300.0");
  }

  @Test
  void bubbleChartToolTipsShowTheDataValue() {

    BubbleChart chart = bubbleChart();

    assertThat(toolTipXValues(chart)).containsExactly(LABELS);
  }

  @Test
  void ohlcLineToolTipsShowTheDataValue() {

    OHLCChart chart = ohlcLineChart();

    assertThat(toolTipXValues(chart)).containsExactly(LABELS);
  }

  @Test
  void ohlcCandleToolTipsShowTheDataValue() {

    OHLCChart chart = ohlcCandleChart(null);

    assertThat(toolTipLabels(chart))
        .containsExactly(
            candleLabel("1", 4, 7, 1, 4),
            candleLabel("20", 5, 8, 2, 5),
            candleLabel("300", 6, 9, 3, 6));
  }

  @Test
  void linearXAxisLabelsShowTheDataValue() {

    XYChart xyChart = xyChart(X);
    xyChart.getStyler().setXAxisLogarithmic(false);
    BubbleChart bubbleChart = bubbleChart();
    bubbleChart.getStyler().setXAxisLogarithmic(false);
    OHLCChart lineChart = ohlcLineChart();
    lineChart.getStyler().setXAxisLogarithmic(false);
    OHLCChart candleChart = ohlcCandleChart(null);
    candleChart.getStyler().setXAxisLogarithmic(false);

    assertThat(toolTipXValues(xyChart)).containsExactly(LABELS);
    assertThat(cursorXValues(xyChart)).containsExactly(LABELS);
    assertThat(toolTipXValues(bubbleChart)).containsExactly(LABELS);
    assertThat(toolTipXValues(lineChart)).containsExactly(LABELS);
    assertThat(toolTipLabels(candleChart))
        .containsExactly(
            candleLabel("1", 4, 7, 1, 4),
            candleLabel("20", 5, 8, 2, 5),
            candleLabel("300", 6, 9, 3, 6));
  }

  @Test
  void valuesBelowOne() {

    XYChart chart = xyChart(new double[] {0.001, 0.5, 20});

    assertThat(toolTipXValues(chart)).containsExactly("0.001", "0.5", "20");
    assertThat(cursorXValues(chart)).containsExactly("0.001", "0.5", "20");
  }

  @Test
  void largeValues() {

    XYChart chart = xyChart(new double[] {300, 5000, 2000000});

    assertThat(toolTipXValues(chart)).containsExactly("300", "5E3", "2E6");
    assertThat(cursorXValues(chart)).containsExactly("300", "5E3", "2E6");
  }

  @Test
  void zeroOrNegativeXValuesAreRejected() {

    for (double x : new double[] {0, -5}) {
      XYChart chart = xyChart(new double[] {x, 20, 300});

      assertThatThrownBy(() -> render(chart))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("cannot be less or equal to zero for a logarithmic X-Axis");
    }
  }

  @Test
  void ohlcCandleWithVolumeToolTipsShowTheDataValue() {

    OHLCChart chart = ohlcCandleChart(new long[] {1000, 2000, 3000});

    assertThat(toolTipLabels(chart))
        .containsExactly(
            volumeLabel("1", 1000) + candleLabel("1", 4, 7, 1, 4),
            volumeLabel("20", 2000) + candleLabel("20", 5, 8, 2, 5),
            volumeLabel("300", 3000) + candleLabel("300", 6, 9, 3, 6));
  }

  @Test
  void logarithmicXAndYAxis() {

    XYChart chart = new XYChartBuilder().width(800).height(600).build();
    chart.addSeries("s", X, new double[] {2, 50, 700});
    chart.getStyler().setXAxisLogarithmic(true);
    chart.getStyler().setYAxisLogarithmic(true);

    PlotInteractionData data = render(chart);
    assertThat(data.getToolTipDataList())
        .extracting(toolTip -> toolTip.xValue, toolTip -> toolTip.yValue)
        .containsExactly(tuple("1", "2"), tuple("20", "50"), tuple("300", "700"));
    assertThat(data.getCursorDataList())
        .extracting(cursorPoint -> cursorPoint.xValue, cursorPoint -> cursorPoint.yValue)
        .containsExactly(tuple("1", "2"), tuple("20", "50"), tuple("300", "700"));
  }

  @Test
  void customXAxisTickLabelsFormattingFunctionReceivesTheDataValue() {

    XYChart chart = xyChart(X);
    chart.getStyler().setXAxisTickLabelsFormattingFunction(x -> x + " Hz");

    assertThat(toolTipXValues(chart)).containsExactly("1.0 Hz", "20.0 Hz", "300.0 Hz");
    assertThat(cursorXValues(chart)).containsExactly("1.0 Hz", "20.0 Hz", "300.0 Hz");
  }

  @Test
  void xAxisDecimalPatternIsAppliedToTheDataValue() {

    XYChart chart = xyChart(X);
    chart.getStyler().setXAxisDecimalPattern("0.00");

    assertThat(toolTipXValues(chart)).containsExactly("1.00", "20.00", "300.00");
    assertThat(cursorXValues(chart)).containsExactly("1.00", "20.00", "300.00");
  }

  @Test
  void eachSeriesShowsItsOwnDataValues() {

    XYChart chart = xyChart(X);
    chart.addSeries("t", new double[] {2, 40, 500}, Y);

    PlotInteractionData data = render(chart);
    assertThat(data.getToolTipDataList())
        .extracting(toolTip -> toolTip.seriesName, toolTip -> toolTip.xValue)
        .containsExactly(
            tuple("s", "1"),
            tuple("s", "20"),
            tuple("s", "300"),
            tuple("t", "2"),
            tuple("t", "40"),
            tuple("t", "500"));
    assertThat(data.getCursorDataList())
        .extracting(cursorPoint -> cursorPoint.seriesName, cursorPoint -> cursorPoint.xValue)
        .containsExactly(
            tuple("s", "1"),
            tuple("s", "20"),
            tuple("s", "300"),
            tuple("t", "2"),
            tuple("t", "40"),
            tuple("t", "500"));
  }

  @Test
  void singleValueAndEqualValues() {

    XYChart single = new XYChartBuilder().width(800).height(600).build();
    single.addSeries("s", new double[] {20}, new double[] {5});
    single.getStyler().setXAxisLogarithmic(true);
    XYChart equal = xyChart(new double[] {20, 20, 20});

    assertThat(toolTipXValues(single)).containsExactly("20");
    assertThat(cursorXValues(single)).containsExactly("20");
    assertThat(toolTipXValues(equal)).containsOnly("20");
    assertThat(cursorXValues(equal)).containsOnly("20");
  }

  @Test
  void veryNarrowAndVeryWideRange() {

    XYChart narrow = xyChart(new double[] {100, 100.001, 100.002});
    XYChart wide = xyChart(new double[] {1e-9, 1, 1e9});
    narrow.getStyler().setXAxisTickLabelsFormattingFunction(String::valueOf);
    wide.getStyler().setXAxisTickLabelsFormattingFunction(String::valueOf);

    assertThat(toolTipXValues(narrow)).containsExactly("100.0", "100.001", "100.002");
    assertThat(toolTipXValues(wide)).containsExactly("1.0E-9", "1.0", "1.0E9");
  }

  @Test
  void pointWithNaNYValueHasNoLabel() {

    XYChart chart = new XYChartBuilder().width(800).height(600).build();
    chart.addSeries("s", X, new double[] {4, Double.NaN, 6});
    chart.getStyler().setXAxisLogarithmic(true);

    assertThat(toolTipXValues(chart)).containsExactly("1", "300");
    assertThat(cursorXValues(chart)).containsExactly("1", "300");
  }

  @Test
  void labelsDoNotDependOnTheChartSize() {

    for (int[] size : new int[][] {{200, 150}, {2000, 1500}}) {
      assertThat(toolTipXValues(xyChart(X), size[0], size[1])).containsExactly(LABELS);
      assertThat(toolTipXValues(bubbleChart(), size[0], size[1])).containsExactly(LABELS);
      assertThat(toolTipXValues(ohlcLineChart(), size[0], size[1])).containsExactly(LABELS);
    }
  }

  private static XYChart xyChart(double[] xData) {

    XYChart chart = new XYChartBuilder().width(800).height(600).build();
    chart.addSeries("s", xData, Y);
    chart.getStyler().setXAxisLogarithmic(true);
    return chart;
  }

  private static BubbleChart bubbleChart() {

    BubbleChart chart = new BubbleChartBuilder().width(800).height(600).build();
    chart.addSeries("s", X, Y, new double[] {10, 10, 10});
    chart.getStyler().setXAxisLogarithmic(true);
    return chart;
  }

  private static OHLCChart ohlcLineChart() {

    OHLCChart chart = new OHLCChartBuilder().width(800).height(600).build();
    chart.addSeries("s", X, Y).setOhlcSeriesRenderStyle(OHLCSeriesRenderStyle.Line);
    chart.getStyler().setXAxisLogarithmic(true);
    return chart;
  }

  private static OHLCChart ohlcCandleChart(long[] volume) {

    double[] high = {7, 8, 9};
    double[] low = {1, 2, 3};
    OHLCChart chart = new OHLCChartBuilder().width(800).height(600).build();
    if (volume == null) {
      chart.addSeries("s", X, Y, high, low, Y);
    } else {
      chart.addSeries("s", X, Y, high, low, Y, volume);
    }
    chart.getStyler().setXAxisLogarithmic(true);
    return chart;
  }

  private static String volumeLabel(String x, long volume) {

    return String.join(System.lineSeparator(), x, "Volume: " + volume, " ", "");
  }

  private static String candleLabel(String x, int open, int high, int low, int close) {

    return String.join(
        System.lineSeparator(),
        x,
        "s:",
        "open: " + open,
        "close: " + close,
        "low: " + low,
        "high: " + high);
  }

  private static List<String> toolTipXValues(Chart<?, ?> chart) {

    return toolTipXValues(chart, chart.getWidth(), chart.getHeight());
  }

  private static List<String> toolTipXValues(Chart<?, ?> chart, int width, int height) {

    return render(chart, width, height).getToolTipDataList().stream()
        .map(toolTip -> toolTip.xValue)
        .collect(Collectors.toList());
  }

  private static List<String> cursorXValues(Chart<?, ?> chart) {

    return render(chart).getCursorDataList().stream()
        .map(cursorPoint -> cursorPoint.xValue)
        .collect(Collectors.toList());
  }

  private static List<String> toolTipLabels(Chart<?, ?> chart) {

    return render(chart).getToolTipDataList().stream()
        .map(toolTip -> toolTip.label)
        .collect(Collectors.toList());
  }

  /** Paints the chart into an off-screen image so the interaction data gets collected. */
  private static PlotInteractionData render(Chart<?, ?> chart) {

    return render(chart, chart.getWidth(), chart.getHeight());
  }

  private static PlotInteractionData render(Chart<?, ?> chart, int width, int height) {

    chart.enableInteractionData();
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    chart.paint(g, width, height);
    g.dispose();
    return chart.getInteractionData();
  }
}
