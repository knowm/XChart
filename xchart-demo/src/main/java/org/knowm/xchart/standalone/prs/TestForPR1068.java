package org.knowm.xchart.standalone.prs;

import org.knowm.xchart.BubbleChart;
import org.knowm.xchart.BubbleChartBuilder;
import org.knowm.xchart.OHLCChart;
import org.knowm.xchart.OHLCChartBuilder;
import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;

/**
 * Demonstrates PR #1068: tooltips on a logarithmic X axis show the data value.
 *
 * <p>PR: https://github.com/knowm/XChart/pull/1068
 *
 * <p>The points are at x = 1, 20 and 300. Without the fix, the tooltips show log10(x) instead: 0E0,
 * 1.301 and 2.477. The tooltips are always visible, so they are also part of a saved image.
 */
public class TestForPR1068 {

  private static final double[] X = {1, 20, 300};
  private static final double[] Y = {4, 5, 6};

  public static void main(String[] args) {

    new SwingWrapper<>(getChart()).displayChart();
    new SwingWrapper<>(getBubbleChart()).displayChart();
    new SwingWrapper<>(getOHLCChart()).displayChart();
  }

  /** XY chart with a logarithmic X axis. */
  public static XYChart getChart() {

    XYChart chart =
        new XYChartBuilder().width(800).height(600).title("PR #1068 - XY, x = 1, 20, 300").build();
    chart.getStyler().setXAxisLogarithmic(true);
    chart.getStyler().setToolTipsAlwaysVisible(true);
    chart.addSeries("a", X, Y);
    return chart;
  }

  /** Bubble chart with a logarithmic X axis. */
  public static BubbleChart getBubbleChart() {

    BubbleChart chart =
        new BubbleChartBuilder()
            .width(800)
            .height(600)
            .title("PR #1068 - Bubble, x = 1, 20, 300")
            .build();
    chart.getStyler().setXAxisLogarithmic(true);
    chart.getStyler().setToolTipsAlwaysVisible(true);
    chart.addSeries("a", X, Y, new double[] {20, 30, 40});
    return chart;
  }

  /** OHLC chart with a logarithmic X axis. */
  public static OHLCChart getOHLCChart() {

    OHLCChart chart =
        new OHLCChartBuilder()
            .width(800)
            .height(600)
            .title("PR #1068 - OHLC, x = 1, 20, 300")
            .build();
    chart.getStyler().setXAxisLogarithmic(true);
    chart.getStyler().setToolTipsAlwaysVisible(true);
    chart.addSeries(
        "a", X, Y, new double[] {7, 8, 9}, new double[] {1, 2, 3}, new double[] {5, 4, 7});
    return chart;
  }
}
