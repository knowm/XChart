package org.knowm.xchart.internal.chartpart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.awt.*;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.SimpleTimeZone;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.knowm.xchart.AnnotationLine;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.BubbleChart;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.style.AxesChartStyler;
import org.knowm.xchart.style.Styler;

public class AxisTickCalculatorDateTest {

  @Test
  public void shouldHonorMaxAxisLabelCount() {
    // given
    AxesChartStyler styler = new AxesChartStyler() {};
    styler.setTimezone(TimeZone.getTimeZone("UTC"));
    styler.setDatePattern("yyyy-MM-dd");
    styler.setLocale(Locale.UK);
    styler.setPlotContentSize(.900d);
    styler.setAxisTickLabelsFont(new Font(Font.SERIF, Font.PLAIN, 11));

    long june1 = 1685577600000L;
    long june2 = 1685664000000L;

    // when
    AxisTickCalculator_Date calculator =
        new AxisTickCalculator_Date(Axis_.Direction.X, 900, june1, june2, styler);

    // test
    assertThat(calculator.tickLabels)
        .isEqualTo(
            // NOTE: I don't fully understand why would it take dates before June 1 and after June
            // 2, but hey, this is how it works currently.
            Arrays.asList("2023-05-31", "2023-06-01", "2023-06-02", "2023-06-03", "2023-06-04"));
  }

  @Test
  public void shouldPlaceJuneAnnotationBetweenTheCorrectYears() {
    XYChart chart = new XYChartBuilder().width(1600).theme(Styler.ChartTheme.GGPlot2).build();
    chart.getStyler().setTimezone(TimeZone.getTimeZone("UTC"));
    chart.getStyler().setLocale(Locale.UK);
    Date start = Date.from(Instant.parse("2011-12-01T00:00:00Z"));
    Date end = Date.from(Instant.parse("2022-12-10T00:00:00Z"));
    chart.addSeries("s1", List.of(start, end), List.of(10, 20));
    long june = Instant.parse("2014-06-01T00:00:00Z").toEpochMilli();
    AnnotationLine line = new AnnotationLine(june, true, false);
    chart.addAnnotation(line);

    BitmapEncoder.getBufferedImage(chart);

    Axis_X<?, ?> axis = chart.axisPair.getXAxis();
    AxisTickCalculator ticks = axis.getAxisTickCalculator();
    int index = ticks.getTickLabels().indexOf("2014");
    assertThat(index).isNotNegative();
    assertThat(ticks.getTickLabels().get(index + 1)).isEqualTo("2015");
    double offset = axis.getBounds().getX();
    assertThat(line.getBounds().getX())
        .isEqualTo((int) axis.getScreenValue(june))
        .isStrictlyBetween(
            offset + ticks.getTickLocations().get(index),
            offset + ticks.getTickLocations().get(index + 1));
  }

  @Test
  public void shouldKeepTheYearTickWhenACustomTimeZoneSkipsMidnight() {
    // The clock jumps from UTC+05:30 to UTC+06:00 at midnight every January 1.
    int halfHour = 30 * 60 * 1000;
    SimpleTimeZone zone =
        new SimpleTimeZone(
            11 * halfHour, "GMT", Calendar.JANUARY, 1, 0, 0, Calendar.OCTOBER, 1, 0, 0, halfHour);
    XYChart chart = new XYChartBuilder().width(1600).theme(Styler.ChartTheme.GGPlot2).build();
    chart.getStyler().setLocale(Locale.UK);
    chart.getStyler().setTimezone(zone);
    chart.getStyler().setXAxisTickMarkSpacingHint(160);
    Date start = Date.from(Instant.parse("2011-12-01T00:00:00Z"));
    Date end = Date.from(Instant.parse("2022-12-10T00:00:00Z"));
    chart.addSeries("s1", List.of(start, end), List.of(10, 20));

    BitmapEncoder.getBufferedImage(chart);

    Axis_X<?, ?> axis = chart.axisPair.getXAxis();
    AxisTickCalculator ticks = axis.getAxisTickCalculator();
    for (int year = 2012; year <= 2022; year++) {
      int index = ticks.getTickLabels().indexOf(Integer.toString(year));
      assertThat(index).as("tick for %s", year).isNotNegative();
      long firstInstant = Instant.parse((year - 1) + "-12-31T18:30:00Z").toEpochMilli();
      assertThat(axis.getBounds().getX() + ticks.getTickLocations().get(index))
          .isCloseTo(chart.getScreenXFromChart(firstInstant), within(1e-8));
    }
  }

  @Test
  public void shouldUseTheFirstInstantOfTheYearWhenTheClockJumpsAcrossMidnight() {
    // At 00:00 UTC the local clock jumps from December 31 at 23:30 to January 1 at 00:30.
    int hour = 60 * 60 * 1000;
    SimpleTimeZone zone =
        new SimpleTimeZone(
            -hour / 2,
            "GMT-00:30",
            Calendar.DECEMBER,
            31,
            0,
            23 * hour + hour / 2,
            Calendar.OCTOBER,
            1,
            0,
            hour,
            hour);
    XYChart chart = new XYChartBuilder().width(1600).theme(Styler.ChartTheme.GGPlot2).build();
    chart.getStyler().setLocale(Locale.UK);
    chart.getStyler().setTimezone(zone);
    chart.getStyler().setXAxisTickMarkSpacingHint(160);
    chart.getStyler().setDatePattern("yyyy HH:mm");
    Date start = Date.from(Instant.parse("1969-12-01T00:00:00Z"));
    Date end = Date.from(Instant.parse("1980-12-10T00:00:00Z"));
    chart.addSeries("s1", List.of(start, end), List.of(10, 20));

    assertTimeoutPreemptively(Duration.ofSeconds(15), () -> BitmapEncoder.getBufferedImage(chart));

    Axis_X<?, ?> axis = chart.axisPair.getXAxis();
    AxisTickCalculator ticks = axis.getAxisTickCalculator();
    for (int year = 1970; year <= 1980; year++) {
      int index = ticks.getTickLabels().indexOf(year + " 00:30");
      assertThat(index).as("tick for %s at 00:30", year).isNotNegative();
      long firstInstant = Instant.parse(year + "-01-01T00:00:00Z").toEpochMilli();
      assertThat(axis.getBounds().getX() + ticks.getTickLocations().get(index))
          .isCloseTo(chart.getScreenXFromChart(firstInstant), within(1e-8));
    }
  }

  @ParameterizedTest
  @CsvSource({
    "UTC, 2011, 105, 1, 2010",
    "Asia/Kathmandu, 1981, 105, 1, 1980",
    "America/Mexico_City, 1916, 105, 1, 1915",
    "America/New_York, 1951, 190, 2, 1948",
    "Pacific/Kiritimati, 2011, 470, 5, 2005"
  })
  public void shouldPositionEachTickAtTheStartOfItsLocalYear(
      String zoneName, int startYear, int spacing, int step, int firstTick) {
    ZoneId zone = ZoneId.of(zoneName);
    long min = LocalDate.of(startYear, 12, 1).atStartOfDay(zone).toInstant().toEpochMilli();
    long max = LocalDate.of(startYear + 11, 12, 10).atStartOfDay(zone).toInstant().toEpochMilli();
    AxesChartStyler styler = dateStyler();
    styler.setTimezone(TimeZone.getTimeZone(zone));
    styler.setXAxisTickMarkSpacingHint(spacing);
    styler.setDatePattern("yyyy-MM-dd");

    AxisTickCalculator_Date ticks =
        new AxisTickCalculator_Date(Axis_.Direction.X, 1000, min, max, styler);

    // Kathmandu skipped midnight in 1986. Mexico City observed midnight twice in 1922.
    int index = 0;
    for (int year = firstTick; year <= startYear + 11 + 2 * step; year += step) {
      LocalDate january = LocalDate.of(year, 1, 1);
      long millis = january.atStartOfDay(zone).toInstant().toEpochMilli();
      assertThat(ticks.tickLabels.get(index)).isEqualTo(january.toString());
      assertThat(ticks.tickLocations.get(index))
          .isCloseTo(50 + 900.0 * (millis - min) / (max - min), within(1e-8));
      index++;
    }
    assertThat(ticks.tickLabels).hasSize(index);
    assertThat(ticks.tickLocations).hasSize(index);
  }

  @Test
  public void shouldKeepExistingMonthlySpacing() {
    AxesChartStyler styler = dateStyler();
    styler.setDatePattern("yyyy-MM-dd");
    long min = Instant.parse("2020-01-01T00:00:00Z").toEpochMilli();
    long max = Instant.parse("2020-12-31T00:00:00Z").toEpochMilli();

    AxisTickCalculator_Date ticks =
        new AxisTickCalculator_Date(Axis_.Direction.X, 1000, min, max, styler);

    assertThat(ticks.tickLabels)
        .hasSize(16)
        .startsWith("2019-11-10", "2019-12-10", "2020-01-09", "2020-02-08")
        .endsWith("2021-01-03", "2021-02-02");
  }

  @Test
  public void shouldFinishWhenOnlyTheLargestStepFitsAndYearLabelsRepeat() {
    AxesChartStyler styler = dateStyler();
    styler.setXAxisTickMarkSpacingHint(74);
    styler.setDatePattern("D");
    long min = Instant.parse("2020-01-01T00:00:00Z").toEpochMilli();
    long max = Instant.parse("6620-01-01T00:00:00Z").toEpochMilli();

    AxisTickCalculator_Date ticks =
        assertTimeoutPreemptively(
            Duration.ofSeconds(5),
            () -> new AxisTickCalculator_Date(Axis_.Direction.X, 100, min, max, styler));

    assertThat(ticks.tickLabels).hasSize(8).containsOnly("1");
    assertThat(ticks.tickLocations).hasSize(8).isSorted().doesNotHaveDuplicates();
  }

  @Test
  public void shouldUseYearLabelsForSpansBeyondTheLargestStep() {
    long min = Instant.parse("2020-01-01T00:00:00Z").toEpochMilli();
    long max = Instant.parse("6620-01-01T00:00:00Z").toEpochMilli();

    AxisTickCalculator_Date ticks =
        new AxisTickCalculator_Date(Axis_.Direction.X, 1000, min, max, dateStyler());

    assertThat(ticks.tickLabels).startsWith("1500", "2000", "2500").endsWith("7000", "7500");
  }

  @ParameterizedTest
  @CsvSource({"200, 150", "800, 600", "2000, 1500"})
  public void shouldAlignTheYearTickWithTheJanuaryPointBeforeTheEpoch(int width, int height) {
    XYChart chart = new XYChart(width, height);
    chart.getStyler().setLegendVisible(false);
    chart.getStyler().setTimezone(TimeZone.getTimeZone("UTC"));
    chart.getStyler().setLocale(Locale.UK);
    chart.getStyler().setDatePattern("yyyy");
    chart.getStyler().setXAxisTickMarkSpacingHint(50);
    chart.addSeries(
        "dates",
        List.of(
            LocalDate.of(1950, 1, 1),
            LocalDate.of(1955, 1, 1),
            LocalDate.of(1960, 1, 1),
            LocalDate.of(1970, 1, 1)),
        List.of(-1.0, Double.NaN, 0.0, 1.0));

    assertThat(render(chart).getToolTipDataList())
        .extracting(p -> p.xValue)
        .containsExactly("1950", "1960", "1970");
    Axis_X<?, ?> axis = chart.axisPair.getXAxis();
    AxisTickCalculator ticks = axis.getAxisTickCalculator();
    int index = ticks.getTickLabels().indexOf("1960");
    assertThat(index).isNotNegative();
    long january = Instant.parse("1960-01-01T00:00:00Z").toEpochMilli();
    assertThat(axis.getBounds().getX() + ticks.getTickLocations().get(index))
        .isCloseTo(chart.getScreenXFromChart(january), within(1e-8));
  }

  @Test
  public void shouldPaintAnEmptyPlotButRejectAnEmptySeries() {
    XYChart chart = new XYChart(200, 150);
    assertThat(render(chart).getToolTipDataList()).isEmpty();
    Axis_X<?, ?> axis = chart.axisPair.getXAxis();
    assertThat(axis.getMin()).isEqualTo(-1.0);
    assertThat(axis.getMax()).isEqualTo(1.0);
    assertThatThrownBy(() -> chart.addSeries("empty", new double[0], new double[0]))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Y-Axis data cannot be empty");
  }

  @Test
  public void shouldCenterTheEpochTickWhenDateBoundsAreUnset() {
    AxesChartStyler styler = dateStyler();
    styler.setDatePattern("yyyy-MM-dd");
    AxisTickCalculator_Date ticks =
        new AxisTickCalculator_Date(
            Axis_.Direction.X, 1000, Double.MAX_VALUE, -Double.MAX_VALUE, styler);
    assertThat(ticks.tickLabels).containsExactly("1970-01-01");
    assertThat(ticks.tickLocations).containsExactly(500.0);
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3})
  public void shouldCenterPointsWhenAllDatesAreTheSame(int count) {
    XYChart chart = new XYChart(800, 600);
    chart.addSeries(
        "epoch", Collections.nCopies(count, new Date(0)), Collections.nCopies(count, 0));

    PlotInteractionData data = render(chart);
    assertThat(data.getToolTipDataList())
        .hasSize(count)
        .allSatisfy(
            point -> {
              assertThat(point.x).isCloseTo(data.getPlotBounds().getCenterX(), within(1e-8));
              assertThat(point.y).isCloseTo(data.getPlotBounds().getCenterY(), within(1e-8));
            });
  }

  @Test
  public void shouldKeepMillisecondTicksAcrossTheEpoch() {
    AxisTickCalculator_Date ticks =
        assertTimeoutPreemptively(
            Duration.ofSeconds(5),
            () -> new AxisTickCalculator_Date(Axis_.Direction.X, 1000, -1, 0, dateStyler()));
    assertThat(ticks.tickLabels).containsSequence("59.999", "00.000");
    assertThat(ticks.tickLocations.get(ticks.tickLabels.indexOf("00.000"))).isEqualTo(950.0);
  }

  @Test
  public void shouldSpaceUnevenDatesEquallyOnACategoryChart() {
    CategoryChart chart = new CategoryChart(800, 600);
    chart.getStyler().setTimezone(TimeZone.getTimeZone("UTC"));
    chart.getStyler().setLocale(Locale.UK);
    chart.getStyler().setDatePattern("yyyy");
    chart.addSeries(
        "dates",
        List.of(
            new Date(0),
            Date.from(Instant.parse("1971-01-01T00:00:00Z")),
            Date.from(Instant.parse("2000-01-01T00:00:00Z"))),
        List.of(1, 2, 3));

    BitmapEncoder.getBufferedImage(chart);
    AxisTickCalculator ticks = chart.axisPair.getXAxis().getAxisTickCalculator();
    assertThat(ticks.getTickLabels()).containsExactly("1970", "1971", "2000");
    List<Double> x = ticks.getTickLocations();
    assertThat(x.get(1) - x.get(0)).isCloseTo(x.get(2) - x.get(1), within(1e-8));
  }

  @Test
  public void shouldCenterTheMiddleBubbleOnLogarithmicXAndLinearYAxes() {
    BubbleChart chart = new BubbleChart(800, 600);
    chart.getStyler().setXAxisLogarithmic(true);
    chart.addSeries(
        "bubbles", new double[] {1, 10, 100}, new double[] {-1, 0, 1}, new double[] {8, 8, 8});

    List<PlotInteractionData.ToolTipData> points = render(chart).getToolTipDataList();
    assertThat(points).hasSize(3);
    assertThat(points.get(1).x)
        .isStrictlyBetween(points.get(0).x, points.get(2).x)
        .isCloseTo((points.get(0).x + points.get(2).x) / 2, within(1e-8));
    assertThat(points.get(1).y)
        .isStrictlyBetween(points.get(2).y, points.get(0).y)
        .isCloseTo((points.get(0).y + points.get(2).y) / 2, within(1e-8));
  }

  private static PlotInteractionData render(Chart<?, ?> chart) {
    chart.enableInteractionData();
    BitmapEncoder.getBufferedImage(chart);
    return chart.getInteractionData();
  }

  private static AxesChartStyler dateStyler() {
    AxesChartStyler styler = new AxesChartStyler() {};
    styler.setTimezone(TimeZone.getTimeZone("UTC"));
    styler.setLocale(Locale.UK);
    styler.setPlotContentSize(0.9);
    styler.setXAxisTickMarkSpacingHint(105);
    styler.setAxisTickLabelsFont(new Font(Font.SERIF, Font.PLAIN, 8));
    return styler;
  }
}
