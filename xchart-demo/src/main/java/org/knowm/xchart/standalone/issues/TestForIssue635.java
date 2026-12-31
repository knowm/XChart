package org.knowm.xchart.standalone.issues;

import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.SwingWrapper;

public class TestForIssue635 {

  public static void main(String[] args) {
    new SwingWrapper<>(getChart()).displayChart();
  }

  /** Constructs a chart whose second series has an extra category. */
  public static CategoryChart getChart() {
    CategoryChart chart = new CategoryChartBuilder().width(400).height(400).build();
    chart.addSeries("one", new double[] {0.0}, new double[] {0.0});
    chart.addSeries("two", new double[] {0.0, 1.0}, new double[] {0.0, 1.0});
    return chart;
  }
}
