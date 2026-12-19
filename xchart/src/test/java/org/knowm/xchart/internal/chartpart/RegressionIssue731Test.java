package org.knowm.xchart.internal.chartpart;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;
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
        new AxisTickCalculator_Callback(
            x -> "x" + x.intValue(),
            Axis_.Direction.X,
            600,
            0,
            6,
            List.of(0.0, 1.0, 2.0, 3.0, 4.0, 5.0, 6.0),
            styler);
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

  private AxisTickCalculator paint(AxesChart<?, ?> chart) {
    Graphics2D g = new BufferedImage(800, 500, BufferedImage.TYPE_INT_ARGB).createGraphics();
    try {
      chart.paint(g, 800, 500);
      return chart.getXAxis().getAxisTickCalculator();
    } finally {
      g.dispose();
    }
  }
}
