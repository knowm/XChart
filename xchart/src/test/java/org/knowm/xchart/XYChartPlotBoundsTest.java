package org.knowm.xchart;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;
import org.knowm.xchart.style.Styler.LegendPosition;

class XYChartPlotBoundsTest {

  private final XYChart chart = createChart();

  private static XYChart createChart() {
    XYChart chart = new XYChart(640, 480);
    chart.addSeries("Measurements", new double[] {1, 2, 3}, new double[] {10, 20, 30});
    chart.getStyler().setLegendVisible(false);
    return chart;
  }

  private static Rectangle2D paint(XYChart chart, int width, int height) {
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    try {
      chart.paint(graphics, width, height);
    } finally {
      graphics.dispose();
    }
    return chart.getPlotBounds();
  }

  @Test
  void boundsAreAvailableAfterFirstPaint() {
    assertThat(chart.getPlotBounds()).isNull();

    Rectangle2D bounds = paint(chart, 640, 480);
    assertThat(bounds.getWidth()).isPositive();
    assertThat(bounds.getHeight()).isPositive();
  }

  @Test
  void widerYAxisLabelsIncreaseLeftMargin() {
    XYChart wide = createChart();
    chart.getStyler().setYAxisTickLabelsFormattingFunction(value -> value.toString());
    wide.getStyler().setYAxisTickLabelsFormattingFunction(value -> "Measurement " + value);

    double left = paint(chart, 640, 480).getMinX();
    assertThat(paint(wide, 640, 480).getMinX()).isGreaterThan(left);
  }

  @Test
  void outsideLegendIncreasesRightMargin() {
    Rectangle2D hidden = paint(chart, 640, 480);
    double right = chart.getWidth() - hidden.getMaxX();

    chart.getStyler().setLegendPosition(LegendPosition.OutsideE);
    chart.getStyler().setLegendVisible(true);
    Rectangle2D visible = paint(chart, 640, 480);
    assertThat(chart.getWidth() - visible.getMaxX()).isGreaterThan(right);
  }

  @Test
  void modifyingReturnedBoundsLeavesPlotUnchanged() {
    Rectangle2D bounds = paint(chart, 640, 480);
    Rectangle2D original = new Rectangle2D.Double();
    original.setRect(bounds);
    bounds.setRect(0, 0, 0, 0);
    assertThat(chart.getPlotBounds()).isEqualTo(original);
  }

  @Test
  void repaintUpdatesPlotWidth() {
    double width = paint(chart, 640, 480).getWidth();
    assertThat(paint(chart, 960, 480).getWidth()).isGreaterThan(width);
  }

  @Test
  void tinyChartHasZeroSizedPlot() {
    Rectangle2D bounds = paint(chart, 1, 1);
    assertThat(bounds.getWidth()).isZero();
    assertThat(bounds.getHeight()).isZero();
  }
}
