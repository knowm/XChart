package org.knowm.xchart.internal.chartpart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.knowm.xchart.BubbleChart;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.style.XYStyler;

class RegressionIssue731Test {

  @Test
  void largerHintSpacesEquallySampledTicksWithoutMovingThem() {
    XYChart chart = new XYChart(800, 500);
    double[] samples = new double[401];
    for (int i = 0; i < samples.length; i++) {
      samples[i] = i;
    }
    chart.addSeries("samples", samples, samples);
    List<Double> original = List.copyOf(paint(chart).getTickLocations());
    chart.getStyler().setXAxisTickMarkSpacingHint(160);
    List<Double> spaced = paint(chart).getTickLocations();
    assertThat(spaced).hasSizeGreaterThan(1).hasSizeLessThan(original.size());
    assertThat(original).containsSubsequence(spaced);
    for (int i = 1; i < spaced.size(); i++) {
      assertThat(spaced.get(i) - spaced.get(i - 1)).isGreaterThanOrEqualTo(160.0);
    }
  }

  @Test
  void customLabelsStayWithTheirSamples() {
    XYStyler styler = new XYStyler();
    styler.setPlotContentSize(1.0);
    styler.setXAxisTickMarkSpacingHint(200);
    AxisTickCalculator ticks =
        assertTimeoutPreemptively(
            Duration.ofSeconds(5),
            () ->
                new AxisTickCalculator_Callback(
                    x -> "x" + x.intValue(),
                    Axis_.Direction.X,
                    600,
                    0,
                    6,
                    List.of(0.0, 1.0, 2.0, 3.0, 4.0, 5.0, 6.0),
                    styler));
    assertThat(ticks.getTickLocations()).containsExactly(0.0, 200.0, 400.0, 600.0);
    assertThat(ticks.getTickLabels()).containsExactly("x0", "x2", "x4", "x6");
  }

  @Test
  void exactSpacingSurvivesPixelRounding() {
    XYStyler styler = new XYStyler();
    styler.setPlotContentSize(1.0);
    styler.setXAxisTickMarkSpacingHint(80);
    List<Double> samples = List.of(0.0, 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0, 11.0);
    AxisTickCalculator ticks =
        new AxisTickCalculator_Number(Axis_.Direction.X, 880, 0, 11, samples, styler);
    assertThat(ticks.getTickLocations()).hasSameSizeAs(samples);
  }

  @Test
  void handlesSparseAndExtremeData() {
    assertTimeoutPreemptively(
        Duration.ofSeconds(5),
        () -> {
          for (double[] values :
              new double[][] {
                {},
                {7},
                {2, 2, 2},
                {-3, -2, -1},
                {-1, 0, 1},
                {1e-12, 2e-12, 3e-12},
                {1e50, 2e50, 3e50}
              }) {
            XYChart chart = new XYChart(800, 500);
            chart.getStyler().setXAxisTickMarkSpacingHint(160);
            if (values.length > 0) {
              chart.addSeries("samples", values, values);
            }
            assertFiniteTicks(paint(chart));
          }
        });
  }

  @Test
  void keepsTicksAlignedAcrossSizes() {
    for (int width : new int[] {200, 800, 1200}) {
      XYChart chart = new XYChart(width, width * 3 / 4);
      chart.getStyler().setLegendVisible(false);
      chart.addSeries("s", new double[] {0, 1, 2, 3, 4}, new double[] {1, 2, Double.NaN, 4, 5});
      AxisTickCalculator initial = paint(chart);
      List<Double> original = List.copyOf(initial.getTickLocations());
      List<String> labels = List.copyOf(initial.getTickLabels());
      chart.getStyler().setXAxisTickMarkSpacingHint(100);
      AxisTickCalculator ticks = paint(chart);
      assertFiniteTicks(ticks);
      List<Double> locations = ticks.getTickLocations();
      assertThat(locations).hasSizeGreaterThanOrEqualTo(2);
      assertThat(original).containsSubsequence(locations);
      for (int i = 0; i < locations.size(); i++) {
        int sample = original.indexOf(locations.get(i));
        assertThat(ticks.getTickLabels().get(i)).isEqualTo(labels.get(sample));
        if (i > 0) {
          assertThat(locations.get(i) - locations.get(i - 1)).isGreaterThanOrEqualTo(100.0);
        }
      }
      if (width >= 800) {
        assertThat(locations).isEqualTo(original);
      }
    }
  }

  @Test
  void logarithmicAndOtherChartsStillPaintWithLargerHints() {
    double[] data = {1, 2, 3, 4};
    CategoryChart bars = new CategoryChart(800, 500);
    bars.addSeries("bars", data, data);
    bars.getStyler().setYAxisMin(0.5);
    XYChart xy = new XYChart(800, 500);
    xy.addSeries("line", data, data);
    xy.getStyler().setXAxisTickMarkSpacingHint(160);
    xy.getStyler().setXAxisLogarithmic(true);
    assertFiniteTicks(paint(xy));
    BubbleChart bubbles = new BubbleChart(800, 500);
    bubbles.addSeries("bubbles", data, data, data);
    for (boolean log : new boolean[] {false, true}) {
      bars.getStyler().setXAxisTickMarkSpacingHint(160);
      bars.getStyler().setYAxisLogarithmic(log);
      bubbles.getStyler().setXAxisTickMarkSpacingHint(160);
      bubbles.getStyler().setXAxisLogarithmic(log);
      assertFiniteTicks(paint(bars));
      assertFiniteTicks(paint(bubbles));
    }
  }

  private void assertFiniteTicks(AxisTickCalculator ticks) {
    assertThat(ticks.getTickLocations())
        .isNotEmpty()
        .hasSameSizeAs(ticks.getTickLabels())
        .allMatch(Double::isFinite);
  }

  private AxisTickCalculator paint(AxesChart<?, ?> chart) {
    Graphics2D g =
        new BufferedImage(chart.getWidth(), chart.getHeight(), BufferedImage.TYPE_INT_ARGB)
            .createGraphics();
    try {
      chart.paint(g, chart.getWidth(), chart.getHeight());
      return chart.getXAxis().getAxisTickCalculator();
    } finally {
      g.dispose();
    }
  }
}
