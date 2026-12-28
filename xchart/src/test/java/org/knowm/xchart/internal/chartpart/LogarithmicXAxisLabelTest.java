package org.knowm.xchart.internal.chartpart;

import static org.assertj.core.api.Assertions.assertThat;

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

    XYChart chart = xyChart();

    assertThat(toolTipXValues(chart)).containsExactly(LABELS);
  }

  @Test
  void xyChartCursorShowsTheDataValue() {

    XYChart chart = xyChart();

    assertThat(cursorXValues(chart)).containsExactly(LABELS);
  }

  @Test
  void xyChartCustomCursorFormatterReceivesTheDataValue() {

    XYChart chart = xyChart();
    chart.getStyler().setCustomCursorXDataFormattingFunction(x -> "x=" + x);

    assertThat(cursorXValues(chart)).containsExactly("x=1.0", "x=20.0", "x=300.0");
  }

  @Test
  void bubbleChartToolTipsShowTheDataValue() {

    BubbleChart chart = new BubbleChartBuilder().width(800).height(600).build();
    chart.addSeries("s", X, Y, new double[] {10, 10, 10});
    chart.getStyler().setXAxisLogarithmic(true);

    assertThat(toolTipXValues(chart)).containsExactly(LABELS);
  }

  @Test
  void ohlcLineToolTipsShowTheDataValue() {

    OHLCChart chart = new OHLCChartBuilder().width(800).height(600).build();
    chart.addSeries("s", X, Y).setOhlcSeriesRenderStyle(OHLCSeriesRenderStyle.Line);
    chart.getStyler().setXAxisLogarithmic(true);

    assertThat(toolTipXValues(chart)).containsExactly(LABELS);
  }

  @Test
  void ohlcCandleToolTipsShowTheDataValue() {

    OHLCChart chart = new OHLCChartBuilder().width(800).height(600).build();
    chart.addSeries(
        "s", X, new double[] {4, 5, 6}, new double[] {7, 8, 9}, new double[] {1, 2, 3}, Y);
    chart.getStyler().setXAxisLogarithmic(true);

    List<PlotInteractionData.ToolTipData> toolTips = render(chart).getToolTipDataList();
    assertThat(toolTips).hasSize(3);
    for (int i = 0; i < X.length; i++) {
      assertThat(toolTips.get(i).label).startsWith(LABELS[i] + System.lineSeparator());
    }
  }

  private static XYChart xyChart() {

    XYChart chart = new XYChartBuilder().width(800).height(600).build();
    chart.addSeries("s", X, Y);
    chart.getStyler().setXAxisLogarithmic(true);
    return chart;
  }

  private static List<String> toolTipXValues(Chart<?, ?> chart) {

    return render(chart).getToolTipDataList().stream()
        .map(toolTip -> toolTip.xValue)
        .collect(Collectors.toList());
  }

  private static List<String> cursorXValues(Chart<?, ?> chart) {

    return render(chart).getCursorDataList().stream()
        .map(cursorPoint -> cursorPoint.xValue)
        .collect(Collectors.toList());
  }

  /** Paints the chart into an off-screen image so the interaction data gets collected. */
  private static PlotInteractionData render(Chart<?, ?> chart) {

    chart.enableInteractionData();
    BufferedImage image =
        new BufferedImage(chart.getWidth(), chart.getHeight(), BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    chart.paint(g, chart.getWidth(), chart.getHeight());
    g.dispose();
    return chart.getInteractionData();
  }
}
