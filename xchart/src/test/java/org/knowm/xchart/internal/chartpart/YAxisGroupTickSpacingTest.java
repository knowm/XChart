package org.knowm.xchart.internal.chartpart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.style.AxesChartStyler;
import org.knowm.xchart.style.XYStyler;

class YAxisGroupTickSpacingTest {

  @Test
  void groupOverridesAreIndependentAndCanBeRemoved() {
    AxesChartStyler styler = new XYStyler();
    styler.setYAxisTickMarkSpacingHint(40);
    assertThat(styler.setYAxisGroupTickMarkSpacingHint(1, 120)).isSameAs(styler);
    assertThat(styler.getYAxisGroupTickMarkSpacingHint(1)).isEqualTo(120);
    assertThat(styler.getYAxisGroupTickMarkSpacingHint(0)).isNull();
    assertThat(styler.getYAxisTickMarkSpacingHint()).isEqualTo(40);
    styler.setYAxisTickMarkSpacingHint(60);
    assertThat(styler.getYAxisGroupTickMarkSpacingHint(1)).isEqualTo(120);
    styler.setYAxisGroupTickMarkSpacingHint(1, null);
    assertThat(styler.getYAxisGroupTickMarkSpacingHint(1)).isNull();
    assertThat(styler.getYAxisTickMarkSpacingHint()).isEqualTo(60);
    styler.setYAxisGroupTickMarkSpacingHint(1, 0);
    assertThat(styler.getYAxisGroupTickMarkSpacingHint(1)).isZero();
    assertThatThrownBy(() -> styler.setYAxisGroupTickMarkSpacingHint(1, -1))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(styler.getYAxisGroupTickMarkSpacingHint(1)).isZero();
  }

  @Test
  void renderedGroupsHaveIndependentSpacingAndRestoreTheirOriginalTicks() {
    XYChart chart = chart();
    paint(chart);
    List<Double> primary = ticks(chart, 0);
    List<Double> secondary = ticks(chart, 1);
    chart.getStyler().setYAxisGroupTickMarkSpacingHint(1, 180);
    paint(chart);
    assertThat(ticks(chart, 0)).isEqualTo(primary);
    assertThat(ticks(chart, 1).size()).isLessThan(secondary.size());
    chart.getStyler().setYAxisGroupTickMarkSpacingHint(1, null);
    paint(chart);
    assertThat(ticks(chart, 1)).isEqualTo(secondary);
  }

  @Test
  void customFormattingKeepsGroupSpecificSpacing() {
    XYChart chart = chart();
    chart.getStyler().setYAxisTickLabelsFormattingFunction(value -> "value " + value);
    chart.getStyler().setYAxisGroupTickMarkSpacingHint(0, 35);
    chart.getStyler().setYAxisGroupTickMarkSpacingHint(1, 180);
    paint(chart);
    assertThat(ticks(chart, 1).size()).isLessThan(ticks(chart, 0).size());
    assertThat(chart.axisPair.getYAxis(1).getAxisTickCalculator().getTickLabels())
        .allMatch(label -> label.startsWith("value "));
  }

  @Test
  void categoryChartUsesNumericYAxisGroupHints() {
    CategoryChart chart = new CategoryChartBuilder().width(800).height(600).build();
    List<String> categories = Arrays.asList("A", "B", "C", "D", "E", "F");
    List<Integer> values = Arrays.asList(0, 20, 40, 60, 80, 100);
    chart.addSeries("first", categories, values);
    chart.addSeries("second", categories, values).setYAxisGroup(1);
    chart.getStyler().setYAxisGroupTickMarkSpacingHint(0, 35);
    chart.getStyler().setYAxisGroupTickMarkSpacingHint(1, 180);
    paint(chart);
    assertThat(chart.axisPair.getYAxis(1).getAxisTickCalculator().getTickLocations().size())
        .isLessThan(chart.axisPair.getYAxis(0).getAxisTickCalculator().getTickLocations().size());
  }

  @Test
  void mergedAxesFollowTheMasterSpacingHint() {
    XYChart chart = chart();
    chart.getStyler().mergeYAxisGroups(0, 1);
    chart.getStyler().setYAxisGroupTickMarkSpacingHint(0, 180);
    chart.getStyler().setYAxisGroupTickMarkSpacingHint(1, 35);
    paint(chart);
    assertThat(ticks(chart, 1)).isEqualTo(ticks(chart, 0));
  }

  @Test
  void smallPlotsKeepExplicitGroupHints() {
    XYStyler styler = new XYStyler();
    styler.setPlotContentSize(1.0);
    styler.setYAxisGroupTickMarkSpacingHint(0, 100);
    AxisTickCalculator_Number wide =
        new AxisTickCalculator_Number(Axis_.Direction.Y, 150, 0, 100, styler, 0);
    styler.setYAxisGroupTickMarkSpacingHint(0, 30);
    AxisTickCalculator_Number narrow =
        new AxisTickCalculator_Number(Axis_.Direction.Y, 150, 0, 100, styler, 0);
    assertThat(wide.getTickLocations().size()).isLessThan(narrow.getTickLocations().size());
    styler.setYAxisGroupTickMarkSpacingHint(0, 200);
    assertThat(
            new AxisTickCalculator_Number(Axis_.Direction.Y, 150, 0, 100, styler, 0)
                .getTickLocations())
        .containsExactly(0.0, 150.0);
  }

  @Test
  void oversizedGroupHintsKeepFormattedEndpoints() {
    XYStyler styler = new XYStyler();
    styler.setPlotContentSize(0.8);
    styler.setYAxisGroupTickMarkSpacingHint(1, Integer.MAX_VALUE);
    AxisTickCalculator_Number numeric =
        new AxisTickCalculator_Number(Axis_.Direction.Y, 150, -2.5, 7.5, styler, 1);
    assertThat(numeric.getTickLabels()).containsExactly("-2.5", "7.5");
    assertThat(numeric.getTickLocations()).containsExactly(15.0, 135.0);
    AxisTickCalculator_Callback callback =
        new AxisTickCalculator_Callback(
            value -> "value " + value, Axis_.Direction.Y, 150, -2.5, 7.5, styler, 1);
    assertThat(callback.getTickLabels()).containsExactly("value -2.5", "value 7.5");
    assertThat(callback.getTickLocations()).containsExactly(15.0, 135.0);
    assertThat(
            new AxisTickCalculator_Number(Axis_.Direction.Y, 0, 0, 1, styler, 1).getTickLocations())
        .isEmpty();
  }

  @Test
  void resizingKeepsLargeGroupHintsVisible() {
    XYChart chart = new XYChartBuilder().width(900).height(600).build();
    double[] x = {0, 1, 2, 3, 4, 5};
    chart.addSeries("Measurement", x, new double[] {0, 20, 40, 60, 80, 100});
    chart.addSeries("Enabled", x, new double[] {0, 0, 1, 1, 0, 1}).setYAxisGroup(1);
    chart.getStyler().setYAxisMin(1, 0.0);
    chart.getStyler().setYAxisMax(1, 1.0);
    chart.getStyler().setYAxisGroupTickMarkSpacingHint(1, 400);
    for (int height : new int[] {600, 500, 400, 300, 600}) {
      paint(chart, 900, height);
      assertThat(chart.axisPair.getYAxis(1).getAxisTickCalculator().getTickLabels())
          .containsExactly("0", "1");
      assertThat(ticks(chart, 1)).hasSize(2);
    }
  }

  @Test
  void globalOversizedHintKeepsExistingBehavior() {
    XYStyler styler = new XYStyler();
    styler.setYAxisTickMarkSpacingHint(400);
    assertThat(
            new AxisTickCalculator_Number(Axis_.Direction.Y, 150, 0, 1, styler).getTickLocations())
        .isEmpty();
  }

  @Test
  void xAxisDoesNotUseYAxisGroupHints() {
    XYStyler styler = new XYStyler();
    AxisTickCalculator_Number before =
        new AxisTickCalculator_Number(Axis_.Direction.X, 800, 0, 100, styler);
    styler.setYAxisGroupTickMarkSpacingHint(0, 500);
    AxisTickCalculator_Number after =
        new AxisTickCalculator_Number(Axis_.Direction.X, 800, 0, 100, styler);
    assertThat(after.getTickLocations()).isEqualTo(before.getTickLocations());
  }

  @Test
  void fractionalIntervalsFollowThePixelMinimum() {
    XYStyler styler = new XYStyler();
    styler.setPlotContentSize(1);
    styler.setYAxisTickMarkSpacingHint(40);
    List<Double> data = Arrays.asList(-6.0, -3.0, 0.0, 3.0, 6.0);
    for (int height : new int[] {240, 120}) {
      AxisTickCalculator_Number automatic =
          new AxisTickCalculator_Number(Axis_.Direction.Y, height, -6, 6, data, styler, 0);
      assertThat(styler.setYAxisGroupTickInterval(1, 2.5)).isSameAs(styler);
      AxisTickCalculator_Number ticks =
          new AxisTickCalculator_Number(Axis_.Direction.Y, height, -6, 6, data, styler, 1);
      if (height == 240) {
        assertThat(ticks.getTickLabels()).containsExactly("-5", "-2.5", "0", "2.5", "5");
      } else {
        assertThat(ticks.getTickLabels()).containsExactly("-5", "0", "5");
      }
      for (int i = 1; i < ticks.getTickLocations().size(); i++) {
        assertThat(ticks.getTickLocations().get(i) - ticks.getTickLocations().get(i - 1))
            .isGreaterThanOrEqualTo(40.0);
      }
      assertThat(new AxisTickCalculator_Number(Axis_.Direction.Y, height, -6, 6, data, styler, 0)
          .getTickLocations()).isEqualTo(automatic.getTickLocations());
      styler.setYAxisGroupTickInterval(1, null);
      assertThat(new AxisTickCalculator_Number(Axis_.Direction.Y, height, -6, 6, data, styler, 1)
          .getTickLocations()).isEqualTo(automatic.getTickLocations());
    }
    for (double invalid : new double[] {0, -1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
      assertThatThrownBy(() -> styler.setYAxisGroupTickInterval(1, invalid))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Test
  void coarsenedIntervalBeyondNonZeroRangeFallsBackToEndpoints() {
    XYStyler styler = new XYStyler();
    styler.setPlotContentSize(1.0);
    styler.setYAxisTickMarkSpacingHint(40);
    styler.setYAxisGroupTickInterval(1, 3.0);

    AxisTickCalculator_Number positive =
        new AxisTickCalculator_Number(Axis_.Direction.Y, 50, 0.1, 5.1, styler, 1);
    assertThat(positive.getTickLabels()).containsExactly("0.1", "5.1");
    assertThat(positive.getTickLocations()).containsExactly(0.0, 50.0);

    AxisTickCalculator_Number negative =
        new AxisTickCalculator_Number(Axis_.Direction.Y, 50, -5.1, -0.1, styler, 1);
    assertThat(negative.getTickLabels()).containsExactly("-5.1", "-0.1");
    assertThat(negative.getTickLocations()).containsExactly(0.0, 50.0);

    styler.setPlotContentSize(0.8);
    AxisTickCalculator_Number padded =
        new AxisTickCalculator_Number(Axis_.Direction.Y, 62.5, 0.1, 5.1, styler, 1);
    assertThat(padded.getTickLabels()).containsExactly("0.1", "5.1");
    assertThat(padded.getTickLocations()).containsExactly(6.25, 56.25);

    styler.setYAxisDecimalPattern("#0");
    AxisTickCalculator_Number chopped =
        new AxisTickCalculator_Number(Axis_.Direction.Y, 62.5, 0.1, 0.2, styler, 1);
    assertThat(chopped.getTickLabels()).isEmpty();
    assertThat(chopped.getTickLocations()).isEmpty();
  }

  private XYChart chart() {
    XYChart chart = new XYChartBuilder().width(800).height(600).build();
    double[] x = {0, 1, 2, 3, 4, 5};
    double[] y = {0, 20, 40, 60, 80, 100};
    chart.addSeries("first", x, y);
    chart.addSeries("second", x, y).setYAxisGroup(1);
    return chart;
  }

  private List<Double> ticks(XYChart chart, int group) {
    return new ArrayList<>(
        chart.axisPair.getYAxis(group).getAxisTickCalculator().getTickLocations());
  }

  private void paint(Chart<?, ?> chart) {
    paint(chart, 800, 600);
  }

  private void paint(Chart<?, ?> chart, int width, int height) {
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    Graphics2D graphics = image.createGraphics();
    try {
      chart.paint(graphics, width, height);
    } finally {
      graphics.dispose();
    }
  }
}
