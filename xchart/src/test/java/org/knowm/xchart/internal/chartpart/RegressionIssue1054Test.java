package org.knowm.xchart.internal.chartpart;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYSeries;

class RegressionIssue1054Test {

  @Test
  void newSeriesUseTheSelectedBoundsEvenBetweenSamples() {
    XYChart chart = new XYChart(800, 500);
    AxesChart<?, ?> axes = chart;
    XYSeries first = chart.addSeries("first", new double[] {0, 2, 4, 6}, new double[] {1, 2, 3, 4});
    axes.filterXByValue(1.5, 4.5);

    double[] x = {0, 1.75, 3, 4.25, 6};
    XYSeries added =
        chart.addSeries("added", x, new double[] {1, 2, 3, 4, 5}, new double[] {5, 4, 3, 2, 1});
    XYSeries outside = chart.addSeries("outside", new double[] {0, 6}, new double[] {2, 3});
    BitmapEncoder.getBufferedImage(chart);

    assertThat(first.getXData()).containsExactly(2, 4);
    assertThat(added.getXData()).containsExactly(1.75, 3, 4.25);
    assertThat(added.getYData()).containsExactly(2, 3, 4);
    assertThat(added.getExtraValues()).containsExactly(4, 3, 2);
    assertThat(outside.getXData()).isEmpty();

    axes.resetFilter();
    assertThat(added.getXData()).containsExactly(x);
    assertThat(outside.getXData()).containsExactly(0, 6);
    assertThat(chart.addSeries("later", x, x).getXData()).containsExactly(x);
  }

  @Test
  void removingTheOnlyFilteredSeriesClearsTheZoom() {
    XYChart chart = new XYChart(800, 500);
    AxesChart<?, ?> axes = chart;
    double[] x = {0, 1, 2, 3};
    chart.addSeries("filtered", x, x);
    chart.addSeries("inside", new double[] {1, 2}, new double[] {3, 4});
    axes.filterXByValue(1, 2);

    chart.removeSeries("filtered");

    assertThat(axes.hasXZoom()).isFalse();
    assertThat(chart.addSeries("later", x, x).getXData()).containsExactly(x);
  }
}
