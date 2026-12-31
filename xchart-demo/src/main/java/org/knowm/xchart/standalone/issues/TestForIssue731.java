package org.knowm.xchart.standalone.issues;

import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.XYChart;

public class TestForIssue731 {

  public static void main(String[] args) {
    new SwingWrapper<>(getChart()).displayChart();
  }

  public static XYChart getChart() {
    XYChart chart = new XYChart(800, 500);
    double[] x = new double[401];
    double[] y = new double[x.length];
    for (int i = 0; i < x.length; i++) {
      x[i] = i;
      y[i] = Math.sin(i / 20.0);
    }
    chart.addSeries("samples", x, y);
    chart.getStyler().setXAxisTickMarkSpacingHint(160);
    return chart;
  }
}
