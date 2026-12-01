package org.knowm.xchart.standalone.issues;

import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;

/**
 * Demonstrates issue #1053: series added after other series were removed must not repeat the color
 * and marker of an existing series. Series C, D and E should all look different.
 */
public class TestForIssue1053 {

  public static void main(String[] args) {
    new SwingWrapper<>(getChart()).displayChart();
  }

  /** Constructs and returns the chart without launching a window (headless-safe). */
  public static XYChart getChart() {

    XYChart chart =
        new XYChartBuilder()
            .width(720)
            .height(480)
            .title("Issue #1053 - remove and add series")
            .xAxisTitle("Count")
            .yAxisTitle("Value")
            .build();
    chart.addSeries("A", new double[] {10, 20, 30}, new double[] {10, 20, 30});
    chart.addSeries("B", new double[] {11, 21, 31}, new double[] {10, 20, 30});
    chart.addSeries("C", new double[] {12, 22, 32}, new double[] {10, 20, 30});
    BitmapEncoder.getBufferedImage(chart); // the styles are assigned when the chart is painted

    chart.removeSeries("A");
    chart.addSeries("D", new double[] {13, 23, 33}, new double[] {10, 20, 30});
    BitmapEncoder.getBufferedImage(chart);

    chart.removeSeries("B");
    chart.addSeries("E", new double[] {14, 24, 34}, new double[] {10, 20, 30});
    return chart;
  }
}
