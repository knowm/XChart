package org.knowm.xchart.internal.style;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.BubbleChart;
import org.knowm.xchart.BubbleSeries;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategorySeries;
import org.knowm.xchart.HorizontalBarChart;
import org.knowm.xchart.HorizontalBarSeries;
import org.knowm.xchart.OHLCChart;
import org.knowm.xchart.OHLCSeries;
import org.knowm.xchart.PieChart;
import org.knowm.xchart.PieSeries;
import org.knowm.xchart.RadarChart;
import org.knowm.xchart.RadarSeries;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYSeries;
import org.knowm.xchart.internal.chartpart.Chart;
import org.knowm.xchart.internal.series.Series;
import org.knowm.xchart.style.markers.Marker;

/**
 * Regression test for <a href="https://github.com/knowm/XChart/issues/1053">issue 1053</a>.
 *
 * <p>A series added after another series was removed got the style of its position in the cycle,
 * even when an existing series already had that style, so several series ended up with the same
 * color and marker.
 */
public class RegressionIssue1053Test {

  private static final double[] DATA = {10, 20, 30};

  /**
   * Follows the steps of the issue: adds A, B and C, then replaces A by D and B by E, painting the
   * chart after each step.
   *
   * @return the remaining series C, D and E
   */
  private static <S extends Series, C extends Chart<?, S>> List<S> replaceSeries(
      C chart, BiFunction<C, String, S> addSeries) {

    addSeries.apply(chart, "A");
    addSeries.apply(chart, "B");
    S c = addSeries.apply(chart, "C");
    BitmapEncoder.getBufferedImage(chart);

    chart.removeSeries("A");
    S d = addSeries.apply(chart, "D");
    BitmapEncoder.getBufferedImage(chart);

    chart.removeSeries("B");
    S e = addSeries.apply(chart, "E");
    BitmapEncoder.getBufferedImage(chart);

    return Arrays.asList(c, d, e);
  }

  private static <S, T> void assertDistinct(List<S> series, Function<S, T> property) {

    assertThat(series.stream().map(property)).doesNotContainNull().doesNotHaveDuplicates();
  }

  @Test
  public void xySeriesAddedAfterRemovalDoNotRepeatStyles() {

    XYChart chart = new XYChart(400, 300);
    List<XYSeries> series = replaceSeries(chart, (ch, name) -> ch.addSeries(name, DATA, DATA));

    assertDistinct(series, XYSeries::getLineColor);
    assertDistinct(series, XYSeries::getMarker);
  }

  @Test
  public void xySeriesAddedAfterRemovalGetNextUnusedStyle() {

    XYChart chart = new XYChart(400, 300);
    List<XYSeries> series = replaceSeries(chart, (ch, name) -> ch.addSeries(name, DATA, DATA));

    // C keeps style 2; D (position 2) and E (position 2) skip the styles already in use
    Color[] colors = chart.getStyler().getSeriesColors();
    Marker[] markers = chart.getStyler().getSeriesMarkers();
    assertThat(series.stream().map(XYSeries::getLineColor))
        .containsExactly(colors[2], colors[3], colors[4]);
    assertThat(series.stream().map(XYSeries::getMarker))
        .containsExactly(markers[2], markers[3], markers[4]);
  }

  @Test
  public void xySeriesWithoutRemovalKeepPositionalStyles() {

    XYChart chart = new XYChart(400, 300);
    XYSeries a = chart.addSeries("A", DATA, DATA);
    a.setLineColor(Color.BLACK);
    XYSeries b = chart.addSeries("B", DATA, DATA);
    BitmapEncoder.getBufferedImage(chart);
    XYSeries c = chart.addSeries("C", DATA, DATA);
    BitmapEncoder.getBufferedImage(chart);

    Color[] colors = chart.getStyler().getSeriesColors();
    Marker[] markers = chart.getStyler().getSeriesMarkers();
    assertThat(Arrays.asList(a.getLineColor(), b.getLineColor(), c.getLineColor()))
        .containsExactly(Color.BLACK, colors[1], colors[2]);
    assertThat(Arrays.asList(a.getMarker(), b.getMarker(), c.getMarker()))
        .containsExactly(markers[0], markers[1], markers[2]);
  }

  @Test
  public void categorySeriesAddedAfterRemovalDoNotRepeatStyles() {

    CategoryChart chart = new CategoryChart(400, 300);
    List<CategorySeries> series =
        replaceSeries(chart, (ch, name) -> ch.addSeries(name, DATA, DATA));

    assertDistinct(series, CategorySeries::getFillColor);
    assertDistinct(series, CategorySeries::getMarker);
  }

  @Test
  public void horizontalBarSeriesAddedAfterRemovalDoNotRepeatStyles() {

    HorizontalBarChart chart = new HorizontalBarChart(400, 300);
    List<HorizontalBarSeries> series =
        replaceSeries(chart, (ch, name) -> ch.addSeries(name, DATA, DATA));

    assertDistinct(series, HorizontalBarSeries::getFillColor);
  }

  @Test
  public void bubbleSeriesAddedAfterRemovalDoNotRepeatStyles() {

    BubbleChart chart = new BubbleChart(400, 300);
    List<BubbleSeries> series =
        replaceSeries(chart, (ch, name) -> ch.addSeries(name, DATA, DATA, DATA));

    assertDistinct(series, BubbleSeries::getFillColor);
  }

  @Test
  public void ohlcSeriesAddedAfterRemovalDoNotRepeatStyles() {

    OHLCChart chart = new OHLCChart(400, 300);
    List<OHLCSeries> series = replaceSeries(chart, (ch, name) -> ch.addSeries(name, DATA, DATA));

    assertDistinct(series, OHLCSeries::getLineColor);
    assertDistinct(series, OHLCSeries::getMarker);
  }

  @Test
  public void radarSeriesAddedAfterRemovalDoNotRepeatStyles() {

    RadarChart chart = new RadarChart(400, 300);
    chart.setRadiiLabels(new String[] {"x", "y", "z"});
    List<RadarSeries> series =
        replaceSeries(chart, (ch, name) -> ch.addSeries(name, new double[] {0.2, 0.5, 0.8}));

    assertDistinct(series, RadarSeries::getLineColor);
    assertDistinct(series, RadarSeries::getMarker);
  }

  @Test
  public void pieSeriesAddedAfterRemovalDoNotRepeatColors() {

    PieChart chart = new PieChart(400, 300);
    List<PieSeries> series = replaceSeries(chart, (ch, name) -> ch.addSeries(name, 10));

    assertDistinct(series, PieSeries::getFillColor);
  }
}
