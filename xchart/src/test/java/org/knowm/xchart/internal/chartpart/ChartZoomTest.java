package org.knowm.xchart.internal.chartpart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.time.Duration;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.knowm.xchart.BubbleChart;
import org.knowm.xchart.BubbleChartBuilder;
import org.knowm.xchart.ChartButtonConfig;
import org.knowm.xchart.OHLCChart;
import org.knowm.xchart.OHLCChartBuilder;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;

class ChartZoomTest {
  @ParameterizedTest
  @ValueSource(ints = {200, 480, 800})
  void resetButtonVisibilityRoundTrips(int width) {
    assertTimeoutPreemptively(
        Duration.ofSeconds(5),
        () -> {
          XYChart chart = sampleChart();
          ChartZoom zoom =
              new ChartZoom(chart, null, new ChartButton(new ChartButtonConfig(), "Reset"));
          ChartButton reset = zoom.getResetButton();
          assertThat(zoom.isWheelZoomEnabled()).isFalse();
          assertThat(reset.isVisible()).isFalse();
          int[] baseline = paint(chart, width, null);
          assertThat(paint(chart, width, zoom)).isEqualTo(baseline);
          reset.setVisible(true);
          assertThat(paint(chart, width, zoom)).isNotEqualTo(baseline);
          reset.setVisible(false);
          assertThat(paint(chart, width, zoom)).isEqualTo(baseline);
        });
  }

  @ParameterizedTest
  @ValueSource(ints = {200, 480, 800})
  void filteringScreenRangeAndResetRestoreSeries(int width) {
    assertTimeoutPreemptively(
        Duration.ofSeconds(5),
        () -> {
          XYChart chart = sampleChart();
          chart.getStyler().setLegendVisible(false);
          ChartZoom zoom =
              new ChartZoom(chart, null, new ChartButton(new ChartButtonConfig(), "Reset"));
          int[] baseline = paint(chart, width, zoom);
          int left = (int) Math.round(chart.getScreenXFromChart(1.5));
          int right = (int) Math.round(chart.getScreenXFromChart(3.5));
          assertThat(zoom.filterXByScreen(left, right)).isTrue();
          assertThat(chart.getSeriesCollection().iterator().next().getXData())
              .containsExactly(2, 3);
          zoom.resetFilter();
          assertThat(chart.getSeriesCollection().iterator().next().getXData())
              .containsExactly(0, 1, 2, 3, 4, 5);
          assertThat(paint(chart, width, zoom)).isEqualTo(baseline);
        });
  }

  @Test
  void unusedZoomMatchesDevelop() {
    // Text-free, unaliased rendering keeps the develop baseline independent of installed fonts.
    XYChart chart = new XYChartBuilder().build();
    chart.addSeries("s", new double[] {1, 2, 3}, new double[] {1, 3, 2});
    chart.getStyler().setAxisTicksVisible(false);
    chart.getStyler().setLegendVisible(false).setChartTitleVisible(false).setAntiAlias(false);
    ChartZoom zoom = new ChartZoom(chart, null, new ChartButton(new ChartButtonConfig(), "Reset"));
    // ARGB buffer from the same chart painted on develop (1366d72c).
    assertThat(Arrays.hashCode(paint(chart, 200, zoom))).isEqualTo(-1737030945);
  }

  static Stream<double[]> ranges() {
    return Stream.of(
        new double[0],
        new double[] {1},
        new double[] {2, 2},
        new double[] {-3, -1},
        new double[] {0, 1},
        new double[] {1e15, 3e15},
        new double[] {1e-15, 3e-15},
        new double[] {1, Double.NaN, 2});
  }

  @ParameterizedTest
  @MethodSource("ranges")
  void hiddenZoomPreservesEdgeCases(double[] values) {
    assertTimeoutPreemptively(
        Duration.ofSeconds(5),
        () -> {
          XYChart chart = new XYChartBuilder().build();
          if (values.length > 0) chart.addSeries("s", null, values);
          checkHiddenOverlay(chart);
        });
  }

  @ParameterizedTest
  @CsvSource({"bubble,false", "bubble,true", "ohlc,false", "ohlc,true"})
  void hiddenZoomPreservesOtherAxes(String kind, boolean log) {
    assertTimeoutPreemptively(
        Duration.ofSeconds(5),
        () -> {
          double[] values = {1, 2, 10};
          AxesChart<?, ?> chart;
          if (kind.equals("bubble")) {
            BubbleChart bubble = new BubbleChartBuilder().build();
            bubble.addSeries("s", values, values, values);
            chart = bubble;
          } else {
            OHLCChart ohlc = new OHLCChartBuilder().build();
            ohlc.addSeries("s", values, values, values, values, values);
            chart = ohlc;
          }
          chart.getStyler().setXAxisLogarithmic(log);
          chart.getStyler().setYAxisLogarithmic(log);
          checkHiddenOverlay(chart);
        });
  }

  private static void checkHiddenOverlay(AxesChart<?, ?> chart) {
    ChartZoom zoom = new ChartZoom(chart, null, new ChartButton(new ChartButtonConfig(), "Reset"));
    int[] baseline = paint(chart, 480, null);
    assertThat(paint(chart, 480, zoom)).isEqualTo(baseline);
    zoom.filterXByScreen(100, 300);
    zoom.resetFilter();
    assertThat(paint(chart, 480, zoom)).isEqualTo(baseline);
  }

  private static int[] paint(AxesChart<?, ?> chart, int width, ChartZoom overlay) {
    int height = width * 3 / 4;
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    try {
      g.setClip(0, 0, width, height);
      chart.paint(g, width, height);
      if (overlay != null) overlay.paint(g);
    } finally {
      g.dispose();
    }
    return ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
  }

  @Test
  void axesCoordinateConversionsRoundTripAfterPaint() {

    XYChart chart = sampleChart();
    BufferedImage image =
        new BufferedImage(chart.getWidth(), chart.getHeight(), BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    chart.paint(g, chart.getWidth(), chart.getHeight());
    g.dispose();

    assertThat(chart.getScreenXFromChart(4)).isGreaterThan(chart.getScreenXFromChart(1));
    double screenX = chart.getScreenXFromChart(2.5);
    assertThat(chart.getChartXFromCoordinate((int) Math.round(screenX)))
        .isCloseTo(2.5, within(0.05));
    assertThat(chart.getScreenXFromChart(chart.getChartXFromCoordinate((int) Math.round(screenX))))
        .isCloseTo(screenX, within(1.0));

    // Screen Y grows downward, so a larger chart value sits higher on the screen.
    assertThat(chart.getScreenYFromChart(2)).isGreaterThan(chart.getScreenYFromChart(5));
    double screenY = chart.getScreenYFromChart(3.5);
    assertThat(chart.getChartYFromCoordinate((int) Math.round(screenY)))
        .isCloseTo(3.5, within(0.05));
    assertThat(chart.getChartYFromCoordinate((int) Math.round(screenY), 0))
        .isCloseTo(3.5, within(0.05));
    assertThat(chart.getScreenYFromChart(3.5, 0)).isCloseTo(screenY, within(0.001));
    assertThat(chart.getScreenYFromChart(chart.getChartYFromCoordinate((int) Math.round(screenY))))
        .isCloseTo(screenY, within(1.0));
  }

  private static XYChart sampleChart() {

    XYChart chart =
        new XYChartBuilder()
            .width(800)
            .height(600)
            .title("zoom")
            .xAxisTitle("X")
            .yAxisTitle("Y")
            .build();
    chart.addSeries("s", new double[] {0, 1, 2, 3, 4, 5}, new double[] {1, 3, 2, 6, 4, 5});
    return chart;
  }
}
